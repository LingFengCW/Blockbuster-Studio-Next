package lingfeng.bbsnext.eval;

import lingfeng.bbsnext.BBSMod;
import org.mozilla.javascript.Context;
import org.mozilla.javascript.Function;
import org.mozilla.javascript.ImporterTopLevel;
import org.mozilla.javascript.Script;
import org.mozilla.javascript.Scriptable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 统一求值脚本运行时：easeScript / pathScript / transitionScript / 用户函数 / 组件
 * 都通过这里执行，拿到的内置组合子是同一套（任务书 §4）。
 *
 * <p>确定性：脚本里能拿到的随机只有 {@code ctx.rand(seed)}（由 tick + assetHash 派生），
 * 不暴露 Math.random 之外的系统随机源；浮点结果按需要量化。脚本按源码缓存编译，
 * 每帧执行不重新编译。出错回退并写日志，不静默吞掉。</p>
 */
public final class EvalScriptRuntime
{
    private static final Map<String, Script> COMPILED = new ConcurrentHashMap<>();
    private static final Map<String, Script> FN_COMPILED = new ConcurrentHashMap<>();

    private EvalScriptRuntime()
    {}

    /** 内置组合子 + 上下文对象，注入到每次执行的 scope。 */
    private static void install(Context cx, Scriptable scope, EvalContext ctx, PartialState patch)
    {
        /* 上下文字段 */
        scope.put("tick", scope, ctx.tick);
        scope.put("localTick", scope, ctx.localTick);
        scope.put("duration", scope, ctx.duration);
        scope.put("params", scope, toScriptable(cx, scope, ctx.params));
        if (ctx.replayId != null && !ctx.replayId.isEmpty()) scope.put("replayId", scope, ctx.replayId);

        /* ctx 对象（rand / param / state） */
        Scriptable ctxObj = cx.newObject(scope);
        ctxObj.put("tick", ctxObj, ctx.tick);
        ctxObj.put("localTick", ctxObj, ctx.localTick);
        ctxObj.put("duration", ctxObj, ctx.duration);
        ctxObj.put("rand", ctxObj, new org.mozilla.javascript.BaseFunction()
        {
            @Override
            public Object call(Context c, Scriptable s, Scriptable thisObj, Object[] args)
            {
                int seed = args.length > 0 && args[0] instanceof Number n ? n.intValue() : 0;
                return ctx.rand(seed);
            }
        });
        ctxObj.put("param", ctxObj, new org.mozilla.javascript.BaseFunction()
        {
            @Override
            public Object call(Context c, Scriptable s, Scriptable thisObj, Object[] args)
            {
                if (args.length < 1) return 0;
                return ctx.param(String.valueOf(args[0]), args.length > 1 && args[1] instanceof Number n ? n.floatValue() : 0F);
            }
        });

        /* 控制台上下文：state / actor / prev / next。缺失给空对象，绝不抛 NPE。 */
        Scriptable ctxStateObj = cx.newObject(scope);
        ctxStateObj.put("tick", ctxStateObj, ctx.tick);
        Scriptable actorsObj = cx.newObject(scope);
        if (ctx.state != null)
        {
            for (Map.Entry<String, FrameState.ActorFrame> e : ctx.state.actors.entrySet())
            {
                actorsObj.put(e.getKey(), actorsObj, actorToScriptable(cx, scope, e.getValue()));
            }
        }
        ctxStateObj.put("actors", ctxStateObj, actorsObj);
        ctxStateObj.put("scene", ctxStateObj, sceneToScriptable(cx, scope, ctx.state == null ? null : ctx.state.scene));
        ctxObj.put("state", ctxObj, ctxStateObj);

        FrameState.ActorFrame af = ctx.state == null ? null : ctx.state.actors.get(ctx.replayId);
        ctxObj.put("actor", ctxObj, actorToScriptable(cx, scope, af));
        ctxObj.put("prev", ctxObj, patchToScriptable(cx, scope, ctx.prev));
        ctxObj.put("next", ctxObj, patchToScriptable(cx, scope, ctx.next));

        scope.put("ctx", scope, ctxObj);

        /* 内置组合子 */
        putFn(scope, "ease", 2, args -> EvalContext.ease(str(args, 0), num(args, 1)));
        putFn(scope, "lerp", 3, args -> EvalContext.lerp(num(args, 0), num(args, 1), num(args, 2)));
        putFn(scope, "clamp", 3, args -> EvalContext.clamp(num(args, 0), num(args, 1), num(args, 2)));
        putFn(scope, "repeat", 2, args -> EvalContext.repeat(num(args, 0), num(args, 1)));
        putFn(scope, "pingpong", 2, args -> EvalContext.pingpong(num(args, 0), num(args, 1)));
        putFn(scope, "noise1d", 2, args -> EvalContext.noise1d(num(args, 0), args.length > 1 && args[1] instanceof Number n ? n.intValue() : 0));
        putFn(scope, "maskRange", 3, args -> {
            float t = num(args, 0), a = num(args, 1), b = num(args, 2);
            return t >= a && t <= b ? 1F : 0F;
        });
        putFn(scope, "timeWarp", 2, args -> {
            /* timeWarp(t, fn)：fn 是 JS 函数，调用它拿 0..1 的进度 */
            float t = num(args, 0);
            if (args.length > 1 && args[1] instanceof Function f)
            {
                Object r = f.call(cx, scope, scope, new Object[]{t});
                if (r instanceof Number n) return EvalContext.clamp(n.floatValue(), 0F, 1F);
            }
            return t;
        });

        /* state.patch({...})：把对象字段写进补丁 */
        Scriptable stateObj = cx.newObject(scope);
        stateObj.put("patch", stateObj, new org.mozilla.javascript.BaseFunction()
        {
            @Override
            public Object call(Context c, Scriptable s, Scriptable thisObj, Object[] args)
            {
                if (args.length > 0 && args[0] instanceof Scriptable o)
                {
                    applyObjectToPatch(patch, o);
                }
                return patch;
            }
        });
        scope.put("state", scope, stateObj);
    }

    /** 动画控制台注入点：函数库 / 组件 / 节点图 / 指定 tick 求值 / 帧状态打印。 */
    public interface ConsoleHooks
    {
        Object fn(String id, Object args);
        Object component(String id, Object args);
        Object graph(String id);
        Object evalAt(int tick);
        Object stateInspect(int tick);
    }

    private static Scriptable actorToScriptable(Context cx, Scriptable scope, FrameState.ActorFrame a)
    {
        Scriptable o = cx.newObject(scope);
        if (a == null) return o;
        if (a.x != null) o.put("x", o, a.x);
        if (a.y != null) o.put("y", o, a.y);
        if (a.z != null) o.put("z", o, a.z);
        if (a.yaw != null) o.put("yaw", o, a.yaw);
        if (a.pitch != null) o.put("pitch", o, a.pitch);
        if (a.scale != null) o.put("scale", o, a.scale);
        if (a.actionFrame != null) o.put("actionFrame", o, a.actionFrame);
        if (a.actionName != null) o.put("actionName", o, a.actionName);
        if (a.blendWeight != null) o.put("blendWeight", o, a.blendWeight);
        if (a.visible != null) o.put("visible", o, a.visible);
        if (a.masked != null) o.put("masked", o, a.masked);
        return o;
    }

    private static Scriptable patchToScriptable(Context cx, Scriptable scope, PartialState p)
    {
        Scriptable o = cx.newObject(scope);
        if (p == null) return o;
        if (p.replayId != null) o.put("replayId", o, p.replayId);
        if (p.actor.x != null) o.put("x", o, p.actor.x);
        if (p.actor.y != null) o.put("y", o, p.actor.y);
        if (p.actor.z != null) o.put("z", o, p.actor.z);
        if (p.actor.yaw != null) o.put("yaw", o, p.actor.yaw);
        if (p.actor.actionName != null) o.put("actionName", o, p.actor.actionName);
        return o;
    }

    private static Scriptable sceneToScriptable(Context cx, Scriptable scope, FrameState.SceneFrame s)
    {
        Scriptable o = cx.newObject(scope);
        if (s == null) return o;
        if (s.light != null) o.put("light", o, s.light);
        if (s.amb != null) o.put("amb", o, s.amb);
        if (s.fog != null) o.put("fog", o, s.fog);
        if (s.time != null) o.put("time", o, s.time);
        return o;
    }

    /**
     * 控制台用的详细求值：保留返回值、帧状态和错误信息，出错不静默吞掉。
     * 普通求值链路（ease/path/transition）继续走 {@link #eval}，行为不变。
     */
    public static ConsoleResult evalDetailed(String src, EvalContext ctx, ConsoleHooks hooks)
    {
        ConsoleResult res = new ConsoleResult();
        if (src == null || src.isBlank()) return res;

        Context cx = Context.enter();
        try
        {
            cx.setOptimizationLevel(-1);
            cx.setLanguageVersion(Context.VERSION_ES6);

            Script script = cx.compileString(src, "<console>", 1, null);
            Scriptable scope = new ImporterTopLevel(cx);
            install(cx, scope, ctx, res.patch);

            if (hooks != null)
            {
                putFn(scope, "fn", 2, args -> hooks.fn(str(args, 0), args.length > 1 ? args[1] : null));
                putFn(scope, "component", 2, args -> hooks.component(str(args, 0), args.length > 1 ? args[1] : null));
                putFn(scope, "graph", 1, args -> hooks.graph(str(args, 0)));
                putFn(scope, "evalAt", 1, args -> hooks.evalAt(args.length > 0 && args[0] instanceof Number n ? n.intValue() : ctx.tick));
                putFn(scope, "stateInspect", 1, args -> hooks.stateInspect(args.length > 0 && args[0] instanceof Number n ? n.intValue() : ctx.tick));
            }

            Object result = script.exec(cx, scope);

            /* 控制台允许脚本直接改 ctx.actor / 用 state.patch，两种都收进补丁。 */
            if (result instanceof Number n)
            {
                res.patch.actor.y = n.floatValue();
            }
            else if (result instanceof Scriptable o)
            {
                applyObjectToPatch(res.patch, o);
            }
            res.returnValue = ConsoleResult.stringify(result);

            FrameState frame = new FrameState(ctx.tick);
            if (ctx.state != null)
            {
                for (Map.Entry<String, FrameState.ActorFrame> e : ctx.state.actors.entrySet())
                {
                    frame.actors.put(e.getKey(), e.getValue().copy());
                }
                frame.cameras.putAll(ctx.state.cameras);
                frame.scene.copyFrom(ctx.state.scene);
            }
            res.patch.mergeInto(frame);
            res.frame = frame.toJson();
        }
        catch (Exception e)
        {
            String msg = e.getMessage();
            res.error = e.getClass().getSimpleName() + (msg == null ? "" : ": " + msg);
            BBSMod.LOGGER.warn("[console] {}", res.error);
        }
        finally
        {
            Context.exit();
        }
        return res;
    }

    /** 执行任意求值脚本，返回它对帧状态的补丁。 */
    public static PartialState eval(String src, EvalContext ctx)
    {
        PartialState patch = new PartialState();

        if (src == null || src.isBlank())
        {
            return patch;
        }

        Context cx = Context.enter();

        try
        {
            cx.setOptimizationLevel(-1);
            cx.setLanguageVersion(Context.VERSION_ES6);

            Script script = COMPILED.computeIfAbsent(src, s -> cx.compileString(s, "<eval-script>", 1, null));
            Scriptable scope = new ImporterTopLevel(cx);
            install(cx, scope, ctx, patch);

            Object result = script.exec(cx, scope);

            /* 约定：脚本最后返回数值/对象即补丁内容；也可用 state.patch() 直接写。 */
            if (result instanceof Number n)
            {
                patch.actor.y = n.floatValue();
            }
            else if (result instanceof Scriptable o)
            {
                applyObjectToPatch(patch, o);
            }

            return patch;
        }
        catch (Exception e)
        {
            BBSMod.LOGGER.error("[eval-script] error: {}", e.getMessage(), e);
            return patch;
        }
        finally
        {
            Context.exit();
        }
    }

    /** 从函数库按 id 调用用户函数（fn("bounce", {t, params})）。 */
    public static Object callFunction(String id, String source, EvalContext ctx)
    {
        if (source == null || source.isBlank()) return null;

        Context cx = Context.enter();

        try
        {
            cx.setOptimizationLevel(-1);
            cx.setLanguageVersion(Context.VERSION_ES6);

            Script script = FN_COMPILED.computeIfAbsent(id + "\u0000" + source,
                s -> cx.compileString(source, "<eval-fn:" + id + ">", 1, null));
            Scriptable scope = new ImporterTopLevel(cx);
            PartialState patch = new PartialState();
            install(cx, scope, ctx, patch);

            Object r = script.exec(cx, scope);
            return r instanceof Number n ? n.floatValue() : r;
        }
        catch (Exception e)
        {
            BBSMod.LOGGER.error("[eval-fn] {} error: {}", id, e.getMessage(), e);
            return null;
        }
        finally
        {
            Context.exit();
        }
    }

    private static void applyObjectToPatch(PartialState patch, Scriptable o)
    {
        putNumber(o, "x", v -> patch.actor.x = v);
        putNumber(o, "y", v -> patch.actor.y = v);
        putNumber(o, "z", v -> patch.actor.z = v);
        putNumber(o, "yaw", v -> patch.actor.yaw = v);
        putNumber(o, "pitch", v -> patch.actor.pitch = v);
        putNumber(o, "scale", v -> patch.actor.scale = v);
        putNumber(o, "blendWeight", v -> patch.actor.blendWeight = v);
        putNumber(o, "weight", v -> patch.weight = v);
        putNumber(o, "fov", v -> patch.camera.fov = v);
        putNumber(o, "roll", v -> patch.camera.roll = v);
        putNumber(o, "light", v -> patch.scene.light = v);
        putNumber(o, "fog", v -> patch.scene.fog = v);
        putNumber(o, "amb", v -> patch.scene.amb = v);
    }

    @FunctionalInterface
    private interface FloatSetter { void set(float v); }

    private static void putNumber(Scriptable o, String key, FloatSetter setter)
    {
        Object v = o.get(key, o);
        if (v instanceof Number n && Double.isFinite(n.doubleValue()))
        {
            setter.set(n.floatValue());
        }
    }

    private static Scriptable toScriptable(Context cx, Scriptable scope, Map<String, Float> map)
    {
        Scriptable o = cx.newObject(scope);
        for (Map.Entry<String, Float> e : map.entrySet())
        {
            o.put(e.getKey(), o, e.getValue());
        }
        return o;
    }

    private static void putFn(Scriptable scope, String name, int arity, Fn body)
    {
        scope.put(name, scope, new org.mozilla.javascript.BaseFunction()
        {
            @Override
            public Object call(Context cx, Scriptable s, Scriptable thisObj, Object[] args)
            {
                return body.apply(args);
            }
        });
    }

    @FunctionalInterface
    private interface Fn { Object apply(Object[] args); }

    private static float num(Object[] args, int i)
    {
        return args.length > i && args[i] instanceof Number n ? n.floatValue() : 0F;
    }

    private static String str(Object[] args, int i)
    {
        return args.length > i ? String.valueOf(args[i]) : "";
    }
}
