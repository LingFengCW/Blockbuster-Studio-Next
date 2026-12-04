package lingfeng.bbsnext.film.replays;

import lingfeng.bbsnext.BBSMod;
import org.mozilla.javascript.Context;
import org.mozilla.javascript.ImporterTopLevel;
import org.mozilla.javascript.Scriptable;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 动作组状态机求值器：每帧读当前状态 → 检查转换条件 → 决定播哪个动作。
 *
 * <p>脚本注入：prev（上一个动作的完整状态 title/tick/duration/id）、
 * state（帧状态）、params、vars（可写的自定义变量）、ctx。脚本返回 true 表示条件成立。
 * onEnter/onExit 可执行并写 vars。转换 rule.when 为真则切到 to，blend 作为混合权重。</p>
 */
public final class StateMachineRuntime
{
    private StateMachineRuntime()
    {}

    /** 一帧的求值结果。 */
    public static class Result
    {
        public String activeClipId = "";
        public float blend = 1F;
        /** 当前状态的 vars（含脚本刚写入的），回写用。 */
        public final Map<String, Float> vars = new LinkedHashMap<>();
    }

    /**
     * 求当前帧应播的状态。
     *
     * @param def      状态机定义
     * @param tick     组内相对 tick
     * @param prev     上一个动作的摘要（可为 null）
     * @param params   外部参数
     * @param persistentVars 上一次的 vars（会被复制，不修改原对象）
     */
    public static Result evaluate(StateMachineDef def, int tick, Map<String, Float> prev,
                                  Map<String, Float> params, Map<String, Float> persistentVars)
    {
        Result out = new Result();
        if (def == null || def.states.isEmpty())
        {
            return out;
        }

        StateMachineDef.State current = def.find(def.initialState);
        if (current == null) current = def.states.get(0);
        out.activeClipId = current.clipId;
        if (persistentVars != null) out.vars.putAll(persistentVars);

        /* 进入条件：不满足就跳到第一个满足的状态。 */
        if (!current.entryConditions.isBlank() && !bool(current.entryConditions, current, tick, prev, params, out.vars))
        {
            for (StateMachineDef.State s : def.states)
            {
                if (s == current) continue;
                if (s.entryConditions.isBlank() || bool(s.entryConditions, s, tick, prev, params, out.vars))
                {
                    runVoid(s.onEnter, s, tick, prev, params, out.vars);
                    current = s;
                    out.activeClipId = s.clipId;
                    break;
                }
            }
        }
        else
        {
            runVoid(current.onEnter, current, tick, prev, params, out.vars);
        }

        /* 退出条件 / 转出规则：选中第一个 when 为真的转换。 */
        boolean exit = current.exitConditions.isBlank() || bool(current.exitConditions, current, tick, prev, params, out.vars);
        if (exit)
        {
            for (StateMachineDef.Transition t : current.transitionOut)
            {
                if (t.when.isBlank() || bool(t.when, current, tick, prev, params, out.vars))
                {
                    StateMachineDef.State next = def.find(t.to);
                    if (next == null) continue;
                    runVoid(current.onExit, current, tick, prev, params, out.vars);
                    runVoid(next.onEnter, next, tick, prev, params, out.vars);
                    out.activeClipId = next.clipId;
                    out.blend = t.blend;
                    current = next;
                    break;
                }
            }
        }

        out.vars.putAll(current.vars);
        return out;
    }

    /** 执行返回布尔的脚本；异常回退 false 并写日志，不打断。 */
    private static boolean bool(String src, StateMachineDef.State state, int tick,
                                Map<String, Float> prev, Map<String, Float> params, Map<String, Float> vars)
    {
        Object r = run(src, state, tick, prev, params, vars);
        return r instanceof Boolean b ? b : (r instanceof Number n && n.doubleValue() != 0D);
    }

    /** 执行无返回值的脚本（onEnter/onExit，主要副作用是写 vars）。 */
    private static void runVoid(String src, StateMachineDef.State state, int tick,
                                Map<String, Float> prev, Map<String, Float> params, Map<String, Float> vars)
    {
        if (src != null && !src.isBlank()) run(src, state, tick, prev, params, vars);
    }

    private static Object run(String src, StateMachineDef.State state, int tick,
                              Map<String, Float> prev, Map<String, Float> params, Map<String, Float> vars)
    {
        if (src == null || src.isBlank()) return null;
        Context cx = Context.enter();
        try
        {
            cx.setOptimizationLevel(-1);
            cx.setLanguageVersion(Context.VERSION_ES6);
            Scriptable scope = new ImporterTopLevel(cx);
            scope.put("tick", scope, tick);
            scope.put("stateName", scope, state.name);

            Scriptable ctxObj = cx.newObject(scope);
            ctxObj.put("tick", ctxObj, tick);
            ctxObj.put("state", ctxObj, state.name);
            scope.put("ctx", scope, ctxObj);
            scope.put("params", scope, mapToScriptable(cx, scope, params));

            Scriptable prevObj = cx.newObject(scope);
            if (prev != null)
            {
                for (Map.Entry<String, Float> e : prev.entrySet()) prevObj.put(e.getKey(), prevObj, e.getValue());
            }
            scope.put("prevAction", scope, prevObj);
            scope.put("prev", scope, prevObj);

            /* vars 是引用：脚本写 vars.hp = 0.2 直接落进 out.vars。 */
            Scriptable varsObj = new org.mozilla.javascript.NativeObject();
            for (Map.Entry<String, Float> e : vars.entrySet()) varsObj.put(e.getKey(), varsObj, e.getValue());
            scope.put("vars", scope, varsObj);
            scope.put("action", scope, varsObj);

            Object result = cx.evaluateString(scope, src, "<state-machine:" + state.name + ">", 1, null);

            /* 把脚本对 vars/action 的写入读回 Java Map —— 否则 onEnter 写的变量下一帧读不到。 */
            for (Object key : varsObj.getIds())
            {
                String k = String.valueOf(key);
                Object v = varsObj.get(k, varsObj);
                if (v instanceof Number n && Double.isFinite(n.doubleValue()))
                {
                    vars.put(k, n.floatValue());
                }
            }
            return result;
        }
        catch (Exception e)
        {
            BBSMod.LOGGER.warn("[state-machine] {} script error: {}", state.name, e.getMessage());
            return null;
        }
        finally
        {
            Context.exit();
        }
    }

    private static Scriptable mapToScriptable(Context cx, Scriptable scope, Map<String, Float> map)
    {
        Scriptable o = cx.newObject(scope);
        if (map == null) return o;
        for (Map.Entry<String, Float> e : map.entrySet()) o.put(e.getKey(), o, e.getValue());
        return o;
    }
}
