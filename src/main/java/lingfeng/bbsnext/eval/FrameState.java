package lingfeng.bbsnext.eval;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 某一帧的完整求值结果 —— 时间轴求值系统的唯一输出类型。
 *
 * <p>这是"一切皆求值器"的落点：曲线、路径、缓动、循环、蒙版、动作、组件最终都产出
 * {@link PartialState}，由五步管线按优先级合并成 FrameState。它同时是社区分享和 AI
 * 接口的最小单位：序列化成 JSON 即可发给 AI 分析/重写，反序列化回图即可复现。</p>
 *
 * <p>设计约束：</p>
 * <ul>
 *   <li> actors 以 replayId 为键， cameras 以 cameraId 为键，均为字符串；</li>
 *   <li> 所有字段都有默认值，缺失字段表示"不改变"，绝不是"清零"；</li>
 *   <li> toJson/fromJson 只序列化本帧的实际值，不塞入全局状态。</li>
 * </ul>
 */
public class FrameState
{
    public int tick;
    public final Map<String, ActorFrame> actors = new LinkedHashMap<>();
    public final Map<String, CameraFrame> cameras = new LinkedHashMap<>();
    public final SceneFrame scene = new SceneFrame();

    public FrameState()
    {}

    public FrameState(int tick)
    {
        this.tick = tick;
    }

    /** 取（没有就建）一个角色的帧状态。 */
    public ActorFrame actor(String replayId)
    {
        return this.actors.computeIfAbsent(replayId, k -> new ActorFrame());
    }

    public CameraFrame camera(String cameraId)
    {
        return this.cameras.computeIfAbsent(cameraId, k -> new CameraFrame());
    }

    public FrameState copy()
    {
        FrameState out = new FrameState(this.tick);

        for (Map.Entry<String, ActorFrame> e : this.actors.entrySet())
        {
            out.actors.put(e.getKey(), e.getValue().copy());
        }

        for (Map.Entry<String, CameraFrame> e : this.cameras.entrySet())
        {
            out.cameras.put(e.getKey(), e.getValue().copy());
        }

        out.scene.copyFrom(this.scene);
        return out;
    }

    public JsonObject toJson()
    {
        JsonObject root = new JsonObject();
        root.addProperty("tick", this.tick);

        JsonObject acts = new JsonObject();
        for (Map.Entry<String, ActorFrame> e : this.actors.entrySet())
        {
            acts.add(e.getKey(), e.getValue().toJson());
        }
        root.add("actors", acts);

        JsonObject cams = new JsonObject();
        for (Map.Entry<String, CameraFrame> e : this.cameras.entrySet())
        {
            cams.add(e.getKey(), e.getValue().toJson());
        }
        root.add("cameras", cams);
        root.add("scene", this.scene.toJson());
        return root;
    }

    public static FrameState fromJson(JsonObject root)
    {
        FrameState out = new FrameState();

        if (root == null)
        {
            return out;
        }

        out.tick = root.has("tick") && root.get("tick").isJsonPrimitive() ? root.get("tick").getAsInt() : 0;

        if (root.has("actors") && root.get("actors").isJsonObject())
        {
            for (Map.Entry<String, com.google.gson.JsonElement> e : root.getAsJsonObject("actors").entrySet())
            {
                if (e.getValue().isJsonObject())
                {
                    out.actors.put(e.getKey(), ActorFrame.fromJson(e.getValue().getAsJsonObject()));
                }
            }
        }

        if (root.has("cameras") && root.get("cameras").isJsonObject())
        {
            for (Map.Entry<String, com.google.gson.JsonElement> e : root.getAsJsonObject("cameras").entrySet())
            {
                if (e.getValue().isJsonObject())
                {
                    out.cameras.put(e.getKey(), CameraFrame.fromJson(e.getValue().getAsJsonObject()));
                }
            }
        }

        if (root.has("scene") && root.get("scene").isJsonObject())
        {
            out.scene.copyFrom(SceneFrame.fromJson(root.getAsJsonObject("scene")));
        }

        return out;
    }

    /** 角色在某一帧的状态。所有数值默认值代表"未设置"，合并不覆盖下游。 */
    public static class ActorFrame
    {
        public Float x, y, z, yaw, pitch, scale;
        public Boolean visible, masked;
        public Integer actionFrame;
        public String actionName;
        public Float blendWeight;
        public final List<String> materials = new ArrayList<>();
        public final Map<String, Float> props = new LinkedHashMap<>();
        public final Map<String, Float> modules = new LinkedHashMap<>();

        public ActorFrame copy()
        {
            ActorFrame o = new ActorFrame();
            o.x = this.x; o.y = this.y; o.z = this.z;
            o.yaw = this.yaw; o.pitch = this.pitch; o.scale = this.scale;
            o.visible = this.visible; o.masked = this.masked;
            o.actionFrame = this.actionFrame; o.actionName = this.actionName;
            o.blendWeight = this.blendWeight;
            o.materials.addAll(this.materials);
            o.props.putAll(this.props);
            o.modules.putAll(this.modules);
            return o;
        }

        public JsonObject toJson()
        {
            JsonObject o = new JsonObject();
            putNum(o, "x", this.x); putNum(o, "y", this.y); putNum(o, "z", this.z);
            putNum(o, "yaw", this.yaw); putNum(o, "pitch", this.pitch); putNum(o, "scale", this.scale);
            if (this.visible != null) o.addProperty("visible", this.visible);
            if (this.masked != null) o.addProperty("masked", this.masked);
            if (this.actionFrame != null) o.addProperty("actionFrame", this.actionFrame);
            if (this.actionName != null) o.addProperty("actionName", this.actionName);
            putNum(o, "blendWeight", this.blendWeight);
            JsonArray mats = new JsonArray();
            for (String m : this.materials) mats.add(m);
            o.add("materials", mats);
            JsonObject p = new JsonObject();
            for (Map.Entry<String, Float> e : this.props.entrySet()) p.addProperty(e.getKey(), e.getValue());
            o.add("props", p);
            JsonObject md = new JsonObject();
            for (Map.Entry<String, Float> e : this.modules.entrySet()) md.addProperty(e.getKey(), e.getValue());
            o.add("modules", md);
            return o;
        }

        public static ActorFrame fromJson(JsonObject o)
        {
            ActorFrame f = new ActorFrame();
            f.x = getNum(o, "x"); f.y = getNum(o, "y"); f.z = getNum(o, "z");
            f.yaw = getNum(o, "yaw"); f.pitch = getNum(o, "pitch"); f.scale = getNum(o, "scale");
            if (o.has("visible") && o.get("visible").isJsonPrimitive()) f.visible = o.get("visible").getAsBoolean();
            if (o.has("masked") && o.get("masked").isJsonPrimitive()) f.masked = o.get("masked").getAsBoolean();
            if (o.has("actionFrame") && o.get("actionFrame").isJsonPrimitive()) f.actionFrame = o.get("actionFrame").getAsInt();
            if (o.has("actionName") && o.get("actionName").isJsonPrimitive()) f.actionName = o.get("actionName").getAsString();
            f.blendWeight = getNum(o, "blendWeight");
            if (o.has("materials") && o.get("materials").isJsonArray())
            {
                for (com.google.gson.JsonElement e : o.getAsJsonArray("materials"))
                {
                    if (e.isJsonPrimitive()) f.materials.add(e.getAsString());
                }
            }
            readNumMap(o, "props", f.props);
            readNumMap(o, "modules", f.modules);
            return f;
        }
    }

    /** 相机在某一帧的状态。 */
    public static class CameraFrame
    {
        public Float x, y, z, lookX, lookY, lookZ, fov, roll;

        public CameraFrame copy()
        {
            CameraFrame o = new CameraFrame();
            o.x = this.x; o.y = this.y; o.z = this.z;
            o.lookX = this.lookX; o.lookY = this.lookY; o.lookZ = this.lookZ;
            o.fov = this.fov; o.roll = this.roll;
            return o;
        }

        public JsonObject toJson()
        {
            JsonObject o = new JsonObject();
            putNum(o, "x", this.x); putNum(o, "y", this.y); putNum(o, "z", this.z);
            putNum(o, "lookX", this.lookX); putNum(o, "lookY", this.lookY); putNum(o, "lookZ", this.lookZ);
            putNum(o, "fov", this.fov); putNum(o, "roll", this.roll);
            return o;
        }

        public static CameraFrame fromJson(JsonObject o)
        {
            CameraFrame f = new CameraFrame();
            f.x = getNum(o, "x"); f.y = getNum(o, "y"); f.z = getNum(o, "z");
            f.lookX = getNum(o, "lookX"); f.lookY = getNum(o, "lookY"); f.lookZ = getNum(o, "lookZ");
            f.fov = getNum(o, "fov"); f.roll = getNum(o, "roll");
            return f;
        }
    }

    /** 场景级状态：光照/雾/环境/自定义属性。 */
    public static class SceneFrame
    {
        public Float light, fog, amb, time;
        public Boolean fogOn, shadow, tone, bloom;
        public final Map<String, Float> props = new LinkedHashMap<>();

        public void copyFrom(SceneFrame s)
        {
            this.light = s.light; this.fog = s.fog; this.amb = s.amb; this.time = s.time;
            this.fogOn = s.fogOn; this.shadow = s.shadow; this.tone = s.tone; this.bloom = s.bloom;
            this.props.clear(); this.props.putAll(s.props);
        }

        public JsonObject toJson()
        {
            JsonObject o = new JsonObject();
            putNum(o, "light", this.light); putNum(o, "fog", this.fog);
            putNum(o, "amb", this.amb); putNum(o, "time", this.time);
            if (this.fogOn != null) o.addProperty("fogOn", this.fogOn);
            if (this.shadow != null) o.addProperty("shadow", this.shadow);
            if (this.tone != null) o.addProperty("tone", this.tone);
            if (this.bloom != null) o.addProperty("bloom", this.bloom);
            JsonObject p = new JsonObject();
            for (Map.Entry<String, Float> e : this.props.entrySet()) p.addProperty(e.getKey(), e.getValue());
            o.add("props", p);
            return o;
        }

        public static SceneFrame fromJson(JsonObject o)
        {
            SceneFrame f = new SceneFrame();
            f.light = getNum(o, "light"); f.fog = getNum(o, "fog");
            f.amb = getNum(o, "amb"); f.time = getNum(o, "time");
            if (o.has("fogOn") && o.get("fogOn").isJsonPrimitive()) f.fogOn = o.get("fogOn").getAsBoolean();
            if (o.has("shadow") && o.get("shadow").isJsonPrimitive()) f.shadow = o.get("shadow").getAsBoolean();
            if (o.has("tone") && o.get("tone").isJsonPrimitive()) f.tone = o.get("tone").getAsBoolean();
            if (o.has("bloom") && o.get("bloom").isJsonPrimitive()) f.bloom = o.get("bloom").getAsBoolean();
            readNumMap(o, "props", f.props);
            return f;
        }
    }

    private static void putNum(JsonObject o, String key, Float v)
    {
        if (v != null && Float.isFinite(v)) o.addProperty(key, v);
    }

    private static Float getNum(JsonObject o, String key)
    {
        if (!o.has(key) || !o.get(key).isJsonPrimitive()) return null;
        try { return o.get(key).getAsFloat(); }
        catch (RuntimeException e) { return null; }
    }

    private static void readNumMap(JsonObject o, String key, Map<String, Float> out)
    {
        if (!o.has(key) || !o.get(key).isJsonObject()) return;
        for (Map.Entry<String, com.google.gson.JsonElement> e : o.getAsJsonObject(key).entrySet())
        {
            if (!e.getValue().isJsonPrimitive()) continue;
            try { out.put(e.getKey(), e.getValue().getAsFloat()); }
            catch (RuntimeException ignored) { /* 非法值跳过，不让一张坏图炸掉整帧 */ }
        }
    }
}
