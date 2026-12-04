package lingfeng.bbsnext.eval;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

/**
 * 动画控制台一次求值的结构化结果。
 *
 * <p>与 {@link EvalScriptRuntime#eval} 的区别：eval 出错只写日志并返回空补丁，
 * 控制台必须把错误和返回值显示给作者，所以这里保留 error / returnValue / printed。
 * 正常求值链路不受影响，这是纯新增类型。</p>
 */
public class ConsoleResult
{
    private static final Gson GSON = new Gson();

    public PartialState patch = new PartialState();
    /** 当前 tick 的完整帧状态（补丁合并后），供 stateInspect / 视口预览。 */
    public JsonObject frame = null;
    /** 脚本最后一条语句返回值的 JSON 文本；不可序列化时是带引号的字符串。 */
    public String returnValue = "null";
    /** stateInspect 打印的帧状态 JSON 文本，null 表示本次没调用。 */
    public String printed = null;
    /** null 表示求值成功；否则是异常类型 + 消息。 */
    public String error = null;

    public boolean ok()
    {
        return this.error == null;
    }

    public JsonObject toJson()
    {
        JsonObject o = new JsonObject();
        o.addProperty("ok", ok());
        o.addProperty("error", this.error == null ? "" : this.error);
        o.addProperty("returnValue", this.returnValue == null ? "null" : this.returnValue);
        if (this.printed != null) o.addProperty("printed", this.printed);
        if (this.frame != null) o.add("frame", this.frame);
        o.add("patch", this.patchOf());
        return o;
    }

    private JsonObject patchOf()
    {
        JsonObject o = new JsonObject();
        FrameState.ActorFrame a = this.patch.actor;
        putNum(o, "x", a.x); putNum(o, "y", a.y); putNum(o, "z", a.z);
        putNum(o, "yaw", a.yaw); putNum(o, "pitch", a.pitch); putNum(o, "scale", a.scale);
        putNum(o, "blendWeight", a.blendWeight);
        putNum(o, "fov", this.patch.camera.fov); putNum(o, "roll", this.patch.camera.roll);
        putNum(o, "light", this.patch.scene.light); putNum(o, "fog", this.patch.scene.fog);
        putNum(o, "amb", this.patch.scene.amb);
        if (this.patch.replayId != null) o.addProperty("replayId", this.patch.replayId);
        return o;
    }

    private static void putNum(JsonObject o, String key, Float v)
    {
        if (v != null && Float.isFinite(v)) o.addProperty(key, v);
    }

    static String stringify(Object value)
    {
        if (value == null) return "null";
        if (value instanceof String s) return GSON.toJson(s);
        if (value instanceof Number || value instanceof Boolean) return String.valueOf(value);
        try
        {
            return GSON.toJson(value);
        }
        catch (Throwable t)
        {
            return GSON.toJson(String.valueOf(value));
        }
    }
}
