package lingfeng.bbsnext.projects;

import java.util.ArrayList;
import java.util.List;

/**
 * A scene is a single stage within a {@link BBSProject}. One project owns
 * many scenes, and every scene carries its own {@link lingfeng.bbsnext.film.Film}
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

    /** 场景绑定的材质包（资源包）栈。**列表顺序 = 优先级**：靠前的先命中、
     *  后面的兜底；空列表表示只用 MC 当前全局启用的包。
     *  名字对应 {@code .minecraft/resourcepacks/<name>}（目录或 .zip）。 */
    public List<String> packs = new ArrayList<>();

    /** 场景默认光照（场景绑定，预览起手值；无任何关键帧时使用）。 */
    public LightSettings light = new LightSettings();

    /** 旧字段：第 0 条"场景属性"轨的关键帧（保留以兼容旧存档，读写与 propTracks[0] 同步）。 */
    public List<LightKeyframe> lightKeys = new ArrayList<>();

    /** 场景属性轨列表（泠沨：时间轴最上面那条"场景属性"轨，可有多条同样的轨）。每帧可带缓动曲线。 */
    public List<PropTrack> propTracks = new ArrayList<>();

    /** 逐帧材质包轨列表（泠沨：场景级"材质包"轨，播放头经过即切换该帧绑定的资源包栈）。
     *  每帧是一组包名（栈，顺序=优先级）；与 propTracks 平行但值类型不同（包栈 vs 光照快照）。 */
    public List<PackTrack> packTracks = new ArrayList<>();

    /** 角色属性轨列表（泠沨：检视面板 ◆ 关键帧进时间轴的目标）。
     *  每条轨绑定一个角色（replay index）+ 一个属性键（如 {@code module.&lt;id&gt;.glow} 或
     *  {@code posX}），关键帧落在该属性上。播放头经过即把值写回角色 config，效果/渲染实时读到。 */
    public List<ActorPropTrack> actorPropTracks = new ArrayList<>();

    /** 取第 index 条属性轨（越界时返回 null）。 */
    public PropTrack propTrack(int index)
    {
        if (this.propTracks == null || index < 0 || index >= this.propTracks.size())
        {
            return null;
        }

        return this.propTracks.get(index);
    }

    /** 取第 index 条材质包轨（越界时返回 null）。 */
    public PackTrack packTrack(int index)
    {
        if (this.packTracks == null || index < 0 || index >= this.packTracks.size())
        {
            return null;
        }

        return this.packTracks.get(index);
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

    /** 保证至少有一条"材质包"轨。 */
    public void ensurePackTracks()
    {
        if (this.packTracks == null)
        {
            this.packTracks = new ArrayList<>();
        }

        if (this.packTracks.isEmpty())
        {
            PackTrack t = new PackTrack();
            t.name = "材质包";
            t.keys = new ArrayList<>();
            this.packTracks.add(t);
        }

        for (PackTrack t : this.packTracks)
        {
            if (t.keys == null) t.keys = new ArrayList<>();
            if (t.name == null || t.name.isEmpty()) t.name = "材质包";
        }
    }

    /** 取播放头 tick 处的材质包栈：最近一个 tick<=播放头的关键帧；无关键帧回落场景默认 packs。 */
    public List<String> packsAt(int tick)
    {
        if (this.packTracks == null || this.packTracks.isEmpty())
        {
            return this.packs;
        }

        List<PackKeyframe> keys = this.packTracks.get(0).keys;

        if (keys == null || keys.isEmpty())
        {
            return this.packs;
        }

        PackKeyframe lo = null;

        for (PackKeyframe k : keys)
        {
            if (k.tick <= tick) lo = k;
        }

        return lo != null ? lo.packs : this.packs;
    }

    /** 保证 actorPropTracks 非 null（读盘兜底）。 */
    public void ensureActorPropTracks()
    {
        if (this.actorPropTracks == null)
        {
            this.actorPropTracks = new ArrayList<>();
        }
    }

    /**
     * 取某角色某属性在播放头 tick 处的值（最近一个 tick<=播放头的关键帧；无则返回 null）。
     * 返回 null 表示「此属性在该帧没有关键帧驱动」，调用方回落到角色静态值。
     */
    public ActorPropKeyframe propValueAt(int ri, String key, int tick)
    {
        if (this.actorPropTracks == null)
        {
            return null;
        }

        for (ActorPropTrack t : this.actorPropTracks)
        {
            if (t.ri != ri || !key.equals(t.key))
            {
                continue;
            }

            ActorPropKeyframe lo = null;

            for (ActorPropKeyframe k : t.keys)
            {
                if (k.tick <= tick) lo = k;
            }

            return lo;
        }

        return null;
    }

    /** 在角色属性轨上 upsert 一帧关键帧（同 tick 覆盖，否则插入并保持有序）。 */
    public void setActorPropKeyframe(int ri, String key, int tick, float value)
    {
        this.ensureActorPropTracks();

        ActorPropTrack track = null;

        for (ActorPropTrack t : this.actorPropTracks)
        {
            if (t.ri == ri && key.equals(t.key))
            {
                track = t;
                break;
            }
        }

        if (track == null)
        {
            track = new ActorPropTrack();
            track.ri = ri;
            track.key = key;
            this.actorPropTracks.add(track);
        }

        for (ActorPropKeyframe k : track.keys)
        {
            if (k.tick == tick)
            {
                k.value = value;
                return;
            }
        }

        ActorPropKeyframe k = new ActorPropKeyframe();
        k.tick = tick;
        k.value = value;
        track.keys.add(k);
        track.keys.sort((a, b) -> Integer.compare(a.tick, b.tick));
    }

    /**
     * 删除一个 Replay 后重映射角色属性轨：ri 是 replay 在 film.replays 里的下标，
     * 删除会让后续所有下标 -1。被删角色的轨直接丢弃，其余轨 ri-1。
     * 不调用本方法，删角色后别人的属性关键帧会静默错位到相邻角色身上。
     */
    public void onReplayRemoved(int removedIndex)
    {
        this.ensureActorPropTracks();

        for (java.util.Iterator<ActorPropTrack> it = this.actorPropTracks.iterator(); it.hasNext();)
        {
            ActorPropTrack t = it.next();

            if (t.ri == removedIndex)
            {
                it.remove();
            }
            else if (t.ri > removedIndex)
            {
                t.ri--;
            }
        }
    }

    /** 撤销删除 Replay 时的逆操作：ri >= 插入点的轨全部 +1。 */
    public void onReplayRestored(int insertedIndex)
    {
        this.ensureActorPropTracks();

        for (ActorPropTrack t : this.actorPropTracks)
        {
            if (t.ri >= insertedIndex)
            {
                t.ri++;
            }
        }
    }

    /** 移除角色属性轨上某 tick 的关键帧（◆ 中间态点击 = 取消该帧关键帧）。 */
    public void removeActorPropKeyframe(int ri, String key, int tick)
    {
        if (this.actorPropTracks == null)
        {
            return;
        }

        for (ActorPropTrack t : this.actorPropTracks)
        {
            if (t.ri == ri && key.equals(t.key))
            {
                t.keys.removeIf(k -> k.tick == tick);

                if (t.keys.isEmpty())
                {
                    this.actorPropTracks.remove(t);
                }

                return;
            }
        }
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
        public boolean tone = false;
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

    /** 一帧材质包关键帧：tick + 该帧的资源包栈（顺序=优先级，靠前覆盖靠后）。 */
    public static class PackKeyframe
    {
        public int tick = 0;
        public List<String> packs = new ArrayList<>();
    }

    /** 一条"材质包"轨：名字 + 关键帧列表（场景级逐帧换皮轨）。 */
    public static class PackTrack
    {
        public String name = "材质包";
        public List<PackKeyframe> keys = new ArrayList<>();
    }

    /** 一帧角色属性关键帧：tick + 数值（float；颜色/枚举以 0xRRGGBB 整数或字符串另行约定）。 */
    public static class ActorPropKeyframe
    {
        public int tick = 0;
        public float value = 0F;
    }

    /** 一条角色属性轨：绑定一个角色 replay index + 一个属性键，关键帧落在上面。 */
    public static class ActorPropTrack
    {
        public int ri = -1;
        public String key = "";
        public List<ActorPropKeyframe> keys = new ArrayList<>();
    }
}
