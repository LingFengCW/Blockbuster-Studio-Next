package lingfeng.bbsnext.plugins;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 插件注册表：**页面** + **特效**（粒子 / 药水效果）。
 *
 * <p>「粒子特效、药水效果这些插件都可以编辑」的做法：mod 自带一份 MC 的粒子与药水效果
 * （开箱可用），插件（{@code bbsnplugin/xxx/main.js}）可以注册自己的，也可以用
 * {@code bbs.setConfig} 改参数 —— 插件本身就是磁盘上能改的脚本文件，改脚本 = 改特效。</p>
 *
 * <p>「插件也可以换页面」同理：{@code bbs.registerPage(id, title, body)} 注册一个页面，
 * 编辑器里就多一个能切过去的页签，内容由插件自己给（HTML / JS 片段，跑在页面沙箱里）。</p>
 *
 * <p>页面正文与粒子贴图都可能几十 KB，**不能进每 150ms 的 {@code bbsState} 推送** ——
 * 它们由 {@code EditorBridge.pushPlugins()} 单独推一次（内容变了才重推）。</p>
 */
public final class PluginRegistry
{
    private PluginRegistry() {}

    private static final List<JsonObject> PAGES = new CopyOnWriteArrayList<>();
    private static final List<JsonObject> EFFECTS = new CopyOnWriteArrayList<>();
    private static final List<JsonObject> IMAGES = new CopyOnWriteArrayList<>();
    private static final List<JsonObject> SUB_LANES = new CopyOnWriteArrayList<>();
    private static boolean builtinLoaded;

    /* ---------------- 子时间轴泳道 ---------------- */

    /** 注册/覆盖一条子时间轴泳道。items: [{tick,duration,label,color?}]，tick 会被 subLaneMove 改写。 */
    public static void registerSubLane(String id, String title, JsonArray items)
    {
        if (id == null || id.isEmpty())
        {
            return;
        }

        removeSubLane(id);

        JsonObject lane = new JsonObject();

        lane.addProperty("id", id);
        lane.addProperty("title", title == null || title.isEmpty() ? id : title);
        lane.add("items", items == null ? new JsonArray() : items);
        SUB_LANES.add(lane);
    }

    public static void removeSubLane(String id)
    {
        if (id != null)
        {
            SUB_LANES.removeIf(l -> id.equals(l.get("id").getAsString()));
        }
    }

    public static JsonArray subLanesJson()
    {
        JsonArray arr = new JsonArray();

        for (JsonObject l : SUB_LANES)
        {
            arr.add(l);
        }

        return arr;
    }

    /** 子时间轴拖动：改写泳道里第 index 项的起点 tick（直接写回注册数据，下一拍推送可见）。 */
    public static boolean moveSubLaneItem(String laneId, int index, int tick)
    {
        if (laneId == null)
        {
            return false;
        }

        for (JsonObject l : SUB_LANES)
        {
            if (!laneId.equals(l.get("id").getAsString()))
            {
                continue;
            }

            JsonArray items = l.getAsJsonArray("items");

            if (index < 0 || index >= items.size())
            {
                return false;
            }

            items.get(index).getAsJsonObject().addProperty("tick", Math.max(0, tick));
            return true;
        }

        return false;
    }

    /* ---------------- 页面 ---------------- */

    /** 注册/覆盖一个插件页面。{@code body} 是页面内容（HTML 或 JS 片段）。 */
    public static void registerPage(String id, String title, String body)
    {
        if (id == null || id.isEmpty())
        {
            return;
        }

        removePage(id);

        JsonObject page = new JsonObject();

        page.addProperty("id", id);
        page.addProperty("title", title == null || title.isEmpty() ? id : title);
        page.addProperty("body", body == null ? "" : body);
        PAGES.add(page);
    }

    public static void removePage(String id)
    {
        if (id != null)
        {
            PAGES.removeIf(p -> id.equals(p.get("id").getAsString()));
        }
    }

    public static JsonArray pagesJson()
    {
        JsonArray arr = new JsonArray();

        for (JsonObject p : PAGES)
        {
            arr.add(p);
        }

        return arr;
    }

    /* ---------------- 特效 ---------------- */

    /** 注册一个特效（粒子 / 药水效果）。必须带 {@code id}、{@code kind}、{@code label}。 */
    public static void registerEffect(JsonObject effect)
    {
        if (effect == null || !effect.has("id"))
        {
            return;
        }

        String id = effect.get("id").getAsString();

        EFFECTS.removeIf(e -> id.equals(e.get("id").getAsString()));

        if (!effect.has("plugin"))
        {
            effect.addProperty("plugin", "");
        }

        EFFECTS.add(effect);
    }

    public static JsonArray effectsJson()
    {
        ensureBuiltin();

        JsonArray arr = new JsonArray();

        for (JsonObject e : EFFECTS)
        {
            arr.add(e);
        }

        return arr;
    }

    /* ---------------- 图片 ---------------- */

    /**
     * 注册/覆盖一张插件图片。图片内容必须是 <b>data URL</b>
     * （{@code data:image/png;base64,...}）—— 和特效贴图最终推给编辑器的形态一致。
     * 必须带 {@code key}（编辑器按它取用）与 {@code data}。
     */
    public static void registerImage(JsonObject image)
    {
        if (image == null || !image.has("key") || !image.has("data"))
        {
            return;
        }

        String key = image.get("key").getAsString();

        if (key == null || key.isEmpty())
        {
            return;
        }

        IMAGES.removeIf(i -> key.equals(i.get("key").getAsString()));

        if (!image.has("plugin"))
        {
            image.addProperty("plugin", "");
        }

        IMAGES.add(image);
    }

    public static void removeImage(String key)
    {
        if (key != null)
        {
            IMAGES.removeIf(i -> key.equals(i.get("key").getAsString()));
        }
    }

    /** 所有图片（数组，每项含 key/label/data/plugin）。 */
    public static JsonArray imagesJson()
    {
        JsonArray arr = new JsonArray();

        for (JsonObject i : IMAGES)
        {
            arr.add(i);
        }

        return arr;
    }

    /**
     * 编辑器取用用的映射：{@code key -> dataUrl}。页面里
     * {@code <img src="window.bbsPlugins.images[key]">} 或当贴图名用。
     */
    public static JsonObject imagesMap()
    {
        JsonObject map = new JsonObject();

        for (JsonObject i : IMAGES)
        {
            if (!i.has("key") || !i.has("data"))
            {
                continue;
            }

            map.addProperty(i.get("key").getAsString(), i.get("data").getAsString());
        }

        return map;
    }

    /* ---------------- 内置特效 ---------------- */

    /* 粒子预设：id, 中文, English, 贴图候选（逗号分隔，第一个存在的赢）, 寿命(tick), 大小, 速度, 重力, 颜色 */
    private static final String[][] PARTICLES = {
        { "flame", "火焰", "Flame", "flame", "20", "0.10", "0.02", "0.00", "ffaa33" },
        { "soul_flame", "灵魂火", "Soul Flame", "soul_fire_flame", "20", "0.10", "0.02", "0.00", "57d7ff" },
        { "smoke", "烟", "Smoke", "generic_0,big_smoke_0", "40", "0.14", "0.02", "-0.01", "6e6e6e" },
        { "large_smoke", "大烟", "Large Smoke", "big_smoke_0,generic_0", "60", "0.28", "0.02", "-0.01", "4f4f4f" },
        { "crit", "暴击", "Crit", "crit", "12", "0.10", "0.06", "0.02", "ffd166" },
        { "enchanted_hit", "附魔命中", "Enchanted Hit", "enchanted_hit", "12", "0.10", "0.06", "0.02", "c58cff" },
        { "heart", "心", "Heart", "heart", "30", "0.14", "0.02", "-0.01", "ff4d6d" },
        { "note", "音符", "Note", "note", "30", "0.12", "0.02", "-0.01", "ffffff" },
        { "end_rod", "末地烛", "End Rod", "end_rod", "18", "0.10", "0.02", "0.00", "f2f2d8" },
        { "portal", "传送门", "Portal", "portal", "40", "0.14", "0.02", "0.00", "a04ecf" },
        { "lava", "岩浆", "Lava", "lava", "20", "0.12", "0.02", "-0.02", "ff7b00" },
        { "cloud", "云", "Cloud", "generic_0", "40", "0.20", "0.01", "-0.005", "eaeaea" },
        { "bubble", "泡泡", "Bubble", "bubble", "30", "0.10", "0.01", "-0.02", "9fd6ff" },
        { "splash", "水花", "Splash", "splash_0", "20", "0.10", "0.03", "0.06", "8fc6ff" },
        { "redstone_dust", "红石尘", "Redstone Dust", "redstone_dust_0,dust_0", "30", "0.12", "0.02", "0.00", "ff2200" },
        { "glow", "荧光", "Glow", "glow", "24", "0.12", "0.01", "0.00", "ffe680" },
        { "sculk_soul", "幽匿魂", "Sculk Soul", "sculk_soul_0", "30", "0.12", "0.01", "0.00", "1e6f6f" },
        { "snowflake", "雪花", "Snowflake", "snowflake", "30", "0.10", "0.01", "-0.01", "ffffff" },
        { "cherry", "樱花瓣", "Cherry Petal", "cherry_0", "30", "0.12", "0.01", "-0.01", "ffb7d5" },
        { "totem", "图腾", "Totem", "totem_of_undying_0,glitter_0", "40", "0.14", "0.02", "-0.01", "ffd900" },
    };

    /* 药水效果预设：id, 中文, English, 颜色(hex), 粒子贴图 */
    private static final String[][] POTIONS = {
        { "speed", "迅捷", "Speed", "7cafc6", "effect" },
        { "slowness", "缓慢", "Slowness", "5a6c81", "effect" },
        { "haste", "急迫", "Haste", "d9c043", "effect" },
        { "strength", "力量", "Strength", "932423", "effect" },
        { "jump_boost", "跳跃提升", "Jump Boost", "22ff4c", "effect" },
        { "regeneration", "生命恢复", "Regeneration", "cd5cab", "effect" },
        { "resistance", "抗性提升", "Resistance", "9146f0", "effect" },
        { "fire_resistance", "抗火", "Fire Resistance", "e49a3a", "flame" },
        { "water_breathing", "水下呼吸", "Water Breathing", "2e5299", "bubble" },
        { "invisibility", "隐身", "Invisibility", "7f8392", "effect" },
        { "night_vision", "夜视", "Night Vision", "1f1fa1", "effect" },
        { "poison", "中毒", "Poison", "4e9331", "effect" },
        { "wither", "凋零", "Wither", "352a27", "smoke" },
        { "glowing", "发光", "Glowing", "ffffff", "effect" },
        { "levitation", "飘浮", "Levitation", "ceffff", "effect" },
        { "slow_falling", "缓降", "Slow Falling", "f7f8ff", "effect" },
    };

    private static synchronized void ensureBuiltin()
    {
        if (builtinLoaded)
        {
            return;
        }

        builtinLoaded = true;

        for (String[] p : PARTICLES)
        {
            JsonObject e = new JsonObject();

            e.addProperty("id", p[0]);
            e.addProperty("kind", "particle");
            e.addProperty("label", p[1]);
            e.addProperty("labelEn", p[2]);
            e.addProperty("textureName", p[3]);
            e.addProperty("life", Integer.parseInt(p[4]));
            e.addProperty("size", Float.parseFloat(p[5]));
            e.addProperty("speed", Float.parseFloat(p[6]));
            e.addProperty("gravity", Float.parseFloat(p[7]));
            e.addProperty("color", p[8]);
            e.addProperty("count", 12);
            e.addProperty("spread", 0.35);
            e.addProperty("plugin", "");

            EFFECTS.add(e);
        }

        for (String[] p : POTIONS)
        {
            JsonObject e = new JsonObject();

            e.addProperty("id", p[0]);
            e.addProperty("kind", "potion");
            e.addProperty("label", p[1]);
            e.addProperty("labelEn", p[2]);
            e.addProperty("color", p[3]);
            e.addProperty("textureName", p[4]);
            e.addProperty("life", 40);
            e.addProperty("size", 0.12F);
            e.addProperty("speed", 0.01F);
            e.addProperty("gravity", 0F);
            e.addProperty("count", 6);
            e.addProperty("spread", 0.45);
            e.addProperty("plugin", "");

            EFFECTS.add(e);
        }
    }
}
