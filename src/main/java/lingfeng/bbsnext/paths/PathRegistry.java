package lingfeng.bbsnext.paths;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import lingfeng.bbsnext.BBSMod;
import lingfeng.bbsnext.actions.types.PathActionClip;
import net.minecraft.world.phys.Vec3;
import org.mozilla.javascript.Context;
import org.mozilla.javascript.ImporterTopLevel;
import org.mozilla.javascript.Script;
import org.mozilla.javascript.Scriptable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 轨迹类型注册表。内置直线 / 关键点（含录制）/ 脚本三种，贡献者可以
 * {@link #register(PathType)} 追加自己的类型，编辑器下拉会自动多出选项。
 */
public final class PathRegistry
{
    private static final Map<String, PathType> TYPES = new LinkedHashMap<>();

    static
    {
        register(new StraightType());
        register(new KeysType("keys", "关键点轨迹", "从小到大按帧插值，可由录制写入"));
        register(new KeysType("recorded", "录制轨迹", "录制结果写进关键点，和自定义轨迹共用编辑器"));
        register(new ScriptType());
    }

    private PathRegistry()
    {}

    /** 注册（或覆盖同 id）一个轨迹类型。重复 id 以最后注册的为准。 */
    public static synchronized void register(PathType type)
    {
        if (type == null || type.id() == null || type.id().isBlank())
        {
            return;
        }
        TYPES.put(type.id(), type);
    }

    public static synchronized PathType get(String id)
    {
        return TYPES.get(id);
    }

    public static synchronized List<PathType> all()
    {
        return Collections.unmodifiableList(new ArrayList<>(TYPES.values()));
    }

    /** 推给编辑器的轨迹类型清单。 */
    public static JsonArray toJson()
    {
        JsonArray out = new JsonArray();
        for (PathType type : all())
        {
            JsonObject o = new JsonObject();
            o.addProperty("id", type.id());
            o.addProperty("label", type.label());
            o.addProperty("description", type.description());
            out.add(o);
        }
        return out;
    }

    /** 创建求值器；未知 id 回退到直线，不抛错打断播放。 */
    public static PathEvaluator create(String id, PathActionClip clip)
    {
        PathType type = get(id);
        if (type == null)
        {
            type = get("straight");
        }
        return type == null ? (t -> new Vec3(0, 0, 0)) : type.create(clip);
    }

    /* ---------------- 内置类型 ---------------- */

    private static final class StraightType implements PathType
    {
        @Override public String id() { return "straight"; }
        @Override public String label() { return "起点到终点"; }
        @Override public String description() { return "给起点和终点，中间线性走过去"; }

        @Override
        public PathEvaluator create(PathActionClip clip)
        {
            Vec3 from = clip.fromVec();
            Vec3 to = clip.toVec();
            float yawFrom = clip.yawFrom.get();
            float yawTo = clip.yawTo.get();

            return new PathEvaluator()
            {
                @Override public Vec3 position(double t) { return from.lerp(to, (float) t); }
                @Override public float yaw(double t) { return yawFrom + (yawTo - yawFrom) * (float) t; }
            };
        }
    }

    /** 关键点轨迹：JSON 数组 [{tick,x,y,z,yaw}, ...]，tick 是片段局部帧。解析结果按源串缓存。 */
    private static final class KeysType implements PathType
    {
        private static final Map<String, List<Key>> CACHE = new ConcurrentHashMap<>();
        private final String id;
        private final String label;
        private final String desc;

        KeysType(String id, String label, String desc)
        {
            this.id = id;
            this.label = label;
            this.desc = desc;
        }

        @Override public String id() { return this.id; }
        @Override public String label() { return this.label; }
        @Override public String description() { return this.desc; }

        @Override
        public PathEvaluator create(PathActionClip clip)
        {
            String src = clip.keysJson.get() == null ? "" : clip.keysJson.get();
            List<Key> keys = CACHE.computeIfAbsent(src, KeysType::parse);

            return new PathEvaluator()
            {
                @Override
                public Vec3 position(double t)
                {
                    if (keys.isEmpty()) return clip.fromVec();
                    double tick = t * Math.max(1, clip.duration.get());
                    Key a = at(keys, tick);
                    Key b = next(keys, tick);

                    if (a == b) return new Vec3(a.x, a.y, a.z);
                    float f = (float) ((tick - a.tick) / Math.max(0.0001, b.tick - a.tick));
                    f = Math.max(0F, Math.min(1F, f));
                    return new Vec3(a.x + (b.x - a.x) * f, a.y + (b.y - a.y) * f, a.z + (b.z - a.z) * f);
                }

                @Override
                public float yaw(double t)
                {
                    if (keys.isEmpty()) return Float.NaN;
                    double tick = t * Math.max(1, clip.duration.get());
                    Key a = at(keys, tick);
                    Key b = next(keys, tick);
                    if (a == b) return a.yaw;
                    float f = (float) ((tick - a.tick) / Math.max(0.0001, b.tick - a.tick));
                    return a.yaw + (b.yaw - a.yaw) * Math.max(0F, Math.min(1F, f));
                }
            };
        }

        private static List<Key> parse(String src)
        {
            List<Key> out = new ArrayList<>();
            if (src.isBlank()) return out;

            try
            {
                JsonElement el = JsonParser.parseString(src);
                if (!el.isJsonArray()) return out;
                for (JsonElement e : el.getAsJsonArray())
                {
                    if (!e.isJsonObject()) continue;
                    JsonObject o = e.getAsJsonObject();
                    out.add(new Key(
                        o.has("tick") ? o.get("tick").getAsDouble() : 0,
                        o.has("x") ? o.get("x").getAsDouble() : 0,
                        o.has("y") ? o.get("y").getAsDouble() : 0,
                        o.has("z") ? o.get("z").getAsDouble() : 0,
                        o.has("yaw") ? o.get("yaw").getAsFloat() : 0));
                }
                out.sort((a, b) -> Double.compare(a.tick, b.tick));
            }
            catch (Exception e)
            {
                BBSMod.LOGGER.error("[path:keys] bad keyframe JSON: {}", e.getMessage());
            }
            return out;
        }

        private static Key at(List<Key> keys, double tick)
        {
            Key found = keys.get(0);
            for (Key k : keys)
            {
                if (k.tick <= tick) found = k; else break;
            }
            return found;
        }

        private static Key next(List<Key> keys, double tick)
        {
            for (Key k : keys)
            {
                if (k.tick > tick) return k;
            }
            return keys.get(keys.size() - 1);
        }
    }

    private static final class Key
    {
        final double tick, x, y, z;
        final float yaw;
        Key(double tick, double x, double y, double z, float yaw)
        {
            this.tick = tick; this.x = x; this.y = y; this.z = z; this.yaw = yaw;
        }
    }

    /** 脚本轨迹：注入 path 对象，脚本里 path.set(x,y,z,yaw) 或 path.pos(x,y,z)。 */
    private static final class ScriptType implements PathType
    {
        private static final Map<String, Script> COMPILED = new ConcurrentHashMap<>();

        @Override public String id() { return "script"; }
        @Override public String label() { return "脚本轨迹"; }
        @Override public String description() { return "用脚本按进度算位置，可Packages.*高级操作"; }

        @Override
        public PathEvaluator create(PathActionClip clip)
        {
            String src = clip.pathScript.get() == null ? "" : clip.pathScript.get();
            Vec3 from = clip.fromVec(), to = clip.toVec();

            return new PathEvaluator()
            {
                @Override
                public Vec3 position(double t)
                {
                    PathSink sink = new PathSink(from, to, t, clip.yawFrom.get(), clip.yawTo.get());
                    run(src, t, sink, clip);
                    return new Vec3(sink.x, sink.y, sink.z);
                }

                @Override
                public float yaw(double t)
                {
                    PathSink sink = new PathSink(from, to, t, clip.yawFrom.get(), clip.yawTo.get());
                    run(src, t, sink, clip);
                    return sink.yaw;
                }
            };
        }
    }

    /** Rhino 里可直接读写的轨迹输出对象。 */
    public static final class PathSink
    {
        public double x, y, z;
        public float yaw;

        public PathSink(Vec3 from, Vec3 to, double t, float yawFrom, float yawTo)
        {
            this.x = from.x + (to.x - from.x) * t;
            this.y = from.y + (to.y - from.y) * t;
            this.z = from.z + (to.z - from.z) * t;
            this.yaw = yawFrom + (yawTo - yawFrom) * (float) t;
        }

        public void set(double x, double y, double z, float yaw)
        {
            this.x = x; this.y = y; this.z = z; this.yaw = yaw;
        }

        public void pos(double x, double y, double z)
        {
            this.x = x; this.y = y; this.z = z;
        }
    }

    private static void run(String src, double t, PathSink sink, PathActionClip clip)
    {
        if (src == null || src.isBlank()) return;
        Context cx = Context.enter();
        try
        {
            cx.setOptimizationLevel(-1);
            cx.setLanguageVersion(Context.VERSION_ES6);
            Script script = ScriptType.COMPILED.computeIfAbsent(src, s -> cx.compileString(s, "<path-script>", 1, null));
            Scriptable scope = new ImporterTopLevel(cx);
            scope.put("t", scope, t);
            scope.put("progress", scope, t);
            scope.put("duration", scope, clip.duration.get());
            /* 起点/终点/锚点直接作为脚本变量，写轨迹时不用去 clip 里翻字段。 */
            scope.put("fromX", scope, clip.fromX.get());
            scope.put("fromY", scope, clip.fromY.get());
            scope.put("fromZ", scope, clip.fromZ.get());
            scope.put("toX", scope, clip.toX.get());
            scope.put("toY", scope, clip.toY.get());
            scope.put("toZ", scope, clip.toZ.get());
            scope.put("anchorX", scope, clip.anchorX.get());
            scope.put("anchorY", scope, clip.anchorY.get());
            scope.put("anchorZ", scope, clip.anchorZ.get());
            scope.put("path", scope, Context.javaToJS(sink, scope));
            scope.put("clip", scope, Context.javaToJS(clip, scope));
            script.exec(cx, scope);
        }
        catch (Exception e)
        {
            BBSMod.LOGGER.error("[path:script] error: {}", e.getMessage(), e);
        }
        finally
        {
            Context.exit();
        }
    }
}
