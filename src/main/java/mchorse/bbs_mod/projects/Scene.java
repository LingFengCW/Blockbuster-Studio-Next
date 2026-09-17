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

    /** 场景默认光照（场景绑定，预览起手值）。 */
    public LightSettings light = new LightSettings();

    /** 光照关键帧（按 tick 升序）；播放头插值得到当前光照。 */
    public List<LightKeyframe> lightKeys = new ArrayList<>();

    public Scene(String id, String name, long createdAt)
    {
        this.id = id;
        this.name = name;
        this.createdAt = createdAt;
    }

    /** 取播放头 tick 处的光照：有关键帧则插值，否则用场景默认。 */
    public LightSettings lightAt(int tick)
    {
        if (this.lightKeys == null || this.lightKeys.isEmpty())
        {
            return this.light;
        }

        LightKeyframe lo = null;
        LightKeyframe hi = null;

        for (LightKeyframe k : this.lightKeys)
        {
            if (k.tick <= tick) lo = k;
            if (k.tick >= tick && hi == null) hi = k;
        }

        if (lo != null && hi != null)
        {
            if (lo.tick == hi.tick) return lo.light;

            float f = (tick - lo.tick) / (float) (hi.tick - lo.tick);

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

    /** 一帧光照关键帧：tick + 该帧完整光照快照。 */
    public static class LightKeyframe
    {
        public int tick = 0;
        public LightSettings light = new LightSettings();
    }
}
