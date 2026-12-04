package lingfeng.bbsnext.paths;

import lingfeng.bbsnext.BBSMod;
import org.mozilla.javascript.Context;
import org.mozilla.javascript.ImporterTopLevel;
import org.mozilla.javascript.Script;
import org.mozilla.javascript.Scriptable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 脚本缓动：把"进度曲线"交给脚本定义，不再局限于预设的 easeIn/easeOut。
 *
 * <p>脚本在解释模式下执行，注入：</p>
 * <ul>
 *   <li>{@code t} —— 线性进度 0..1</li>
 *   <li>{@code duration} —— 片段总帧数</li>
 *   <li>{@code clip} —— 当前动作片段（可读标题/周期等）</li>
 * </ul>
 * <p>约定脚本最后一个表达式是 0..1 的数字，作为重映射后的进度；也可返回带
 * {@code t} 属性的对象。脚本抛错时回退为线性，并把错误写进日志，不静默吞掉。</p>
 * <p>编译结果按脚本源码缓存，只有源码变了才重新编译——每帧执行不会反复编译。</p>
 */
public final class EaseScriptRuntime
{
    private static final Map<String, Script> COMPILED = new ConcurrentHashMap<>();

    private EaseScriptRuntime()
    {}

    public static float eval(String src, float t, int duration, Object clip)
    {
        if (src == null || src.isBlank())
        {
            return t;
        }

        Context cx = Context.enter();

        try
        {
            cx.setOptimizationLevel(-1);
            cx.setLanguageVersion(Context.VERSION_ES6);

            Script script = COMPILED.computeIfAbsent(src, s ->
                cx.compileString(s, "<ease-script>", 1, null));

            Scriptable scope = new ImporterTopLevel(cx);
            scope.put("t", scope, t);
            scope.put("duration", scope, duration);
            if (clip != null) scope.put("clip", scope, Context.javaToJS(clip, scope));

            Object result = script.exec(cx, scope);

            if (result instanceof Number n)
            {
                return clamp(n.floatValue());
            }

            if (result instanceof Scriptable obj)
            {
                Object inner = ScriptableObjectHelper.get(obj, "t");
                if (inner instanceof Number n)
                {
                    return clamp(n.floatValue());
                }
            }

            return t;
        }
        catch (Exception e)
        {
            BBSMod.LOGGER.error("[ease-script] error: {}", e.getMessage(), e);
            return t;
        }
        finally
        {
            Context.exit();
        }
    }

    private static float clamp(float v)
    {
        if (Float.isNaN(v)) return 0F;
        return Math.max(0F, Math.min(1F, v));
    }

    /** 避免依赖 ScriptableObject 的静态取属性细节；这里只做简单属性读取。 */
    private static final class ScriptableObjectHelper
    {
        static Object get(Scriptable obj, String key)
        {
            Object v = obj.get(key, obj);
            return v == Scriptable.NOT_FOUND ? null : v;
        }
    }
}
