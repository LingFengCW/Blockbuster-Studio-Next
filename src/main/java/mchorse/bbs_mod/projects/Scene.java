package mchorse.bbs_mod.projects;

import java.util.ArrayList;
import java.util.List;

/**
 * A scene is a single stage within a {@link BBSProject}. One project owns
 * many scenes, and every scene carries its own {@link mchorse.bbs_mod.film.Film}
 * payload (camera clips, actors and inventory state) which is stored inside
 * the owning project's directory.
 *
 * The class itself is intentionally a lightweight descriptor: the heavy Film
 * payload is loaded lazily through {@link SceneManager#loadFilm(Scene)} so
 * that listing scenes never has to decompress every stage on disk.
 */
public class Scene
{
    public final String id;
    public String name;
    public final long createdAt;

    /** Background world (singleplayer save folder name, "" = blank). 已不再用于进世界。 */
    public String background = "";

    /** 场景默认光照（场景绑定，预览起手值；无任何关键帧时使用）。 */
    public LightSettings light = new LightSettings();

    /** 旧字段：第 0 条"场景属性"轨的关键帧（保留以兼容旧存档，读写与 propTracks[0] 同步）。 */
    public List<LightKeyframe> lightKeys = new ArrayList<>();

    /** 场景属性轨列表（泠沨：时间轴最上面那条"场景属性"轨，可有多条同样的轨）。每帧可带缓动曲线。 */
    public List<PropTrack> propTracks = new ArrayList<>();

    /** 取第 index 条属性轨（越界时返回 null）。 */
    public PropTrack propTrack(int index)
    {
        if (this.propTracks == null || index < 0 || index >= this.propTracks.size())
        {
            return null;
        }

        return this.propTracks.get(index);
    }

    /** 保证至少有一条"场景属性"轨；把旧的 lightKeys 迁移进来。 */
    public void ensurePropTracks()
    {
        if (this.propTracks == null)
        {
            this.propTracks = new ArrayList<>();
        }

        if (this.propTracks.isEmpty())
        {
            PropTrack t = new PropTrack();
            t.name = "场景属性";
            t.keys = this.lightKeys == null ? new ArrayList<>() : this.lightKeys;
            this.propTracks.add(t);
        }

        for (PropTrack t : this.propTracks)
        {
            if (t.keys == null) t.keys = new ArrayList<>();
            if (t.name == null || t.name.isEmpty()) t.name = "场景属性";
        }

        this.lightKeys = this.propTracks.get(0).keys;
    }

    public Scene(String id, String name, long createdAt)
    {
        this.id = id;
        this.name = name;
        this.createdAt = createdAt;
    }

    /** 取播放头 tick 处的场景光照：第 0 条属性轨若有键帧则按缓动插值，否则用场景默认。 */
    public LightSettings lightAt(int tick)
    {
        List<LightKeyframe> keys = (this.propTracks != null && !this.propTracks.isEmpty())
            ? this.propTracks.get(0).keys
            : this.lightKeys;

        if (keys == null || keys.isEmpty())
        {
            return this.light;
        }

        LightKeyframe lo = null;
        LightKeyframe hi = null;

        for (LightKeyframe k : keys)
        {
            if (k.tick <= tick) lo = k;
            if (k.tick >= tick && hi == null) hi = k;
        }

        if (lo != null && hi != null)
        {
            if (lo.tick == hi.tick) return lo.light;

            float f = (tick - lo.tick) / (float) (hi.tick - lo.tick);

            /* 缓动曲线作用于段内归一化时间（曲线来自该段起始键帧）。 */
            f = LightKeyframe.ease(lo.easing, f);

            return LightSettings.lerp(lo.light, hi.light, f);
        }

        return lo != null ? lo.light : (hi != null ? hi.light : this.light);
    }

    @Override
    public String toString()
    {
        return "Scene{" + this.id + ", " + this.name + "}";
    }

    /** 单帧光照快照（字段与网页 GLR.env / #lightPop 一一对应）。 */
    public static class LightSettings
    {
        public float time = 0.5F;
        public float sun = 1.0F;
        public float amb = 1.0F;
        public float fog = 0.02F;
        public boolean fogOn = true;
        public boolean shadow = true;
        public boolean vign = true;
        public boolean tone = true;
        public boolean bloom = false;
        public String pack = "vanilla";

        /** 线性插值：数值 lerp，布尔/光影包取最近一帧。 */
        public static LightSettings lerp(LightSettings a, LightSettings b, float f)
        {
            LightSettings r = new LightSettings();

            r.time = a.time + (b.time - a.time) * f;
            r.sun = a.sun + (b.sun - a.sun) * f;
            r.amb = a.amb + (b.amb - a.amb) * f;
            r.fog = a.fog + (b.fog - a.fog) * f;
            r.fogOn = f < 0.5F ? a.fogOn : b.fogOn;
            r.shadow = f < 0.5F ? a.shadow : b.shadow;
            r.vign = f < 0.5F ? a.vign : b.vign;
            r.tone = f < 0.5F ? a.tone : b.tone;
            r.bloom = f < 0.5F ? a.bloom : b.bloom;
            r.pack = f < 0.5F ? a.pack : b.pack;

            return r;
        }
    }

    /** 一帧场景属性关键帧：tick + 该帧完整光照快照 + 到下一帧的缓动曲线。 */
    public static class LightKeyframe
    {
        public int tick = 0;
        public LightSettings light = new LightSettings();

        /** 缓动曲线（作用于本帧→下一帧这一段）：linear / easeIn / easeOut / easeInOut。 */
        public String easing = "linear";

        /** 把段内归一化时间 f∈[0,1] 按缓动曲线重映射。 */
        public static float ease(String easing, float f)
        {
            if (f < 0F) f = 0F;
            if (f > 1F) f = 1F;

            if (easing == null) return f;

            switch (easing)
            {
                case "easeIn": return f * f;
                case "easeOut": return 1F - (1F - f) * (1F - f);
                case "easeInOut": return f < 0.5F ? (2F * f * f) : (1F - 2F * (1F - f) * (1F - f));
                default: return f;
            }
        }
    }

    /** 一条"场景属性"轨：名字 + 关键帧列表（可以有多条同样的轨）。 */
    public static class PropTrack
    {
        public String name = "场景属性";
        public List<LightKeyframe> keys = new ArrayList<>();
    }
}
