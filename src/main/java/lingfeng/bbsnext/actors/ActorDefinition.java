package lingfeng.bbsnext.actors;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import lingfeng.bbsnext.data.FormatHeader;
import lingfeng.bbsnext.data.JsonStorage;
import lingfeng.bbsnext.data.types.BaseType;
import lingfeng.bbsnext.data.types.MapType;
import lingfeng.bbsnext.ids.AbsoluteId;

import java.util.ArrayList;
import java.util.List;

/**
 * 角色定义 —— 一个角色一个独立文件 {@code <game>/bbs-n/act/<名字>.bsa}。
 *
 * <p>文件里 {@code config} 那一块**原样就是 {@code ModelInstance.applyConfig(MapType)} 吃的东西**：
 * 贴图 / 缩放 / 姿势组 / 以及挂点表（{@code items_main}、{@code items_off}、{@code armor_slots}、
 * {@code fp_main}、{@code fp_offhand}）。挂点每一条 = 骨骼名 + 位置 + 角度（{@code transform}），
 * {@code items_main} 是**数组**，所以「主手 / 副手 / 第三手 / 更多」只是往里加一条 —— 一套模型复用多个槽位。</p>
 *
 * <p>刻意不引用任何 client 类（{@code ModelInstance} 在 client 侧），只持有 {@link MapType} 数据，
 * 这样服务端也能读同一份定义。</p>
 *
 * <p>「哪个物品绑在哪条手」**不在这里** —— 那是项目的配置（为了复用），本文件只声明"我有哪些槽位、在哪、什么角度"。</p>
 */
public class ActorDefinition
{
    public static final String FORMAT = "bbs-actor";
    public static final int VERSION = 1;
    public static final String EXTENSION = ".bsa";

    /** 三类角色之一：原版实体 / 本模组的 .bsa 角色 / 由插件声明创建。 */
    public static final String KIND_VANILLA = "vanilla";
    public static final String KIND_BBSACTOR = "bbsactor";
    public static final String KIND_PLUGIN = "plugin";

    /** 绝对 ID（{@code bbsn:actor:<uuid32>}），跨工程跨机器引用用；不是显示名。 */
    public String id = "";
    public String name = "";
    public String kind = KIND_BBSACTOR;

    /** 模型来源：原版实体 id、模型文件引用，或插件自己声明的标识。 */
    public String model = "";

    /** 作者（谁声明的这个角色）。 */
    public String author = "";

    /** 外观类型：纯框架（只有骨架、无贴图）或 框架 + 可更换贴图。默认带贴图。 */
    public static final String APPEARANCE_FRAME = "frame";
    public static final String APPEARANCE_TEXTURED = "textured";
    public String appearanceType = APPEARANCE_TEXTURED;

    /** 原样喂给 ModelInstance.applyConfig —— 含全部挂点。 */
    public final MapType config = new MapType();

    /**
     * 挂载的能力包（模块）绝对 ID 列表（{@code bbsn:module:uuid32}）。
     * 运行期由 {@link ModuleRegistry#resolveInto} 把各模块的值合并进 {@link #config}
     * 的 {@code module.<id>.<key>} 命名空间。角色自身只持有 ID 引用，不内嵌模块内容
     * （规范 §4.5：覆盖式引用，不膨胀、可跨角色复用）。
     */
    public final List<String> modules = new ArrayList<>();

    /**
     * 保证持有一个绝对 ID：为空时按类型生成（创建角色时调用）。已有则不动，
     * 因此重命名 {@link #name} 不会影响引用。
     */
    public void ensureId()
    {
        if (this.id == null || this.id.isEmpty())
        {
            this.id = AbsoluteId.generate("actor");
        }
    }

    public JsonObject toJson()
    {
        JsonObject root = new JsonObject();

        root.addProperty("format", FORMAT);
        root.addProperty("version", VERSION);
        root.addProperty("id", this.id);
        root.addProperty("name", this.name);
        root.addProperty("kind", this.kind);
        root.addProperty("model", this.model);
        root.addProperty("author", this.author);
        root.addProperty("appearanceType", this.appearanceType);
        root.add("config", JsonStorage.toJson(this.config));

        com.google.gson.JsonArray mods = new com.google.gson.JsonArray();
        for (String m : this.modules)
        {
            mods.add(m);
        }
        root.add("modules", mods);

        return root;
    }

    public static ActorDefinition fromJson(JsonObject root)
    {
        FormatHeader.validate(root, FORMAT, VERSION);

        ActorDefinition def = new ActorDefinition();

        def.id = string(root, "id", "");
        def.name = string(root, "name", "");
        def.kind = string(root, "kind", KIND_BBSACTOR);
        def.model = string(root, "model", "");
        def.author = string(root, "author", "");
        def.appearanceType = string(root, "appearanceType", APPEARANCE_TEXTURED);

        JsonElement config = root.get("config");

        if (config != null)
        {
            BaseType data = JsonStorage.fromJson(config);

            if (data != null && data.isMap())
            {
                def.config.combine(data.asMap());
            }
        }

        JsonElement mods = root.get("modules");

        if (mods != null && mods.isJsonArray())
        {
            for (JsonElement e : mods.getAsJsonArray())
            {
                if (e.isJsonPrimitive() && e.getAsJsonPrimitive().isString())
                {
                    def.modules.add(e.getAsString());
                }
            }
        }

        if (def.id.isEmpty())
        {
            /* 老文件没有 id 字段时，回退到显示名作为兼容（stable 于同名重载）。
             * 新建角色走 ensureId() 已拿到真正的绝对 ID，不会走到这里。 */
            def.id = def.name;
        }

        return def;
    }

    private static String string(JsonObject root, String key, String fallback)
    {
        JsonElement element = root.get(key);

        return element == null || element.isJsonNull() ? fallback : element.getAsString();
    }
}
