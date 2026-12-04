package lingfeng.bbsnext.actors;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import lingfeng.bbsnext.data.FormatHeader;
import lingfeng.bbsnext.ids.AbsoluteId;

/**
 * 自定义物品定义 —— 一个物品一个独立文件 {@code <game>/bbs-n/actthing/<名字>.bsi}。
 *
 * <p>和「角色定义」（{@code .bsa}）是**两个互不相干的格式**：这里只描述「这件东西长什么样」——
 * 它的 3D 模型从哪来（自动扒原版 / 外部模型文件 / 内嵌）。</p>
 *
 * <p>「它绑在哪条手上」**不在这里** —— 那是项目的配置，写在这里就没法复用了。
 * 挂点表（哪条手在哪、什么角度）属于模型/角色那一侧。</p>
 */
public class ItemDefinition
{
    public static final String FORMAT = "bbs-item";
    public static final int VERSION = 1;
    public static final String EXTENSION = ".bsi";

    /** 模型来源三态。 */
    public static final String SOURCE_VANILLA = "vanilla";
    public static final String SOURCE_FILE = "file";
    public static final String SOURCE_INLINE = "inline";

    /** 绝对 ID（{@code bbsn:item:<uuid32>}），跨工程跨机器引用用；不是显示名。 */
    public String id = "";
    public String name = "";

    /** vanilla = 自动从原版扒（含材质包栈）；file = 指向外部模型 json；inline = 数据直接写在下面。 */
    public String modelSource = SOURCE_VANILLA;

    /** 原版物品/方块 id，或外部模型文件的路径。 */
    public String modelRef = "";

    /** 贴图引用（自动扒时会一并解析出来，也可以手填覆盖）。 */
    public String texture = "";

    /** inline 模式下的模型数据（JSON 文本），其余模式为空。 */
    public String inlineModel = "";

    /**
     * 保证持有一个绝对 ID：为空时按类型生成（创建物品时调用）。已有则不动，
     * 因此重命名 {@link #name} 不会影响引用。
     */
    public void ensureId()
    {
        if (this.id == null || this.id.isEmpty())
        {
            this.id = AbsoluteId.generate("item");
        }
    }

    public JsonObject toJson()
    {
        JsonObject root = new JsonObject();

        root.addProperty("format", FORMAT);
        root.addProperty("version", VERSION);
        root.addProperty("id", this.id);
        root.addProperty("name", this.name);

        JsonObject model = new JsonObject();

        model.addProperty("source", this.modelSource);
        model.addProperty("ref", this.modelRef);
        model.addProperty("texture", this.texture);

        if (this.inlineModel != null && !this.inlineModel.isEmpty())
        {
            model.addProperty("inline", this.inlineModel);
        }

        root.add("model", model);

        return root;
    }

    public static ItemDefinition fromJson(JsonObject root)
    {
        FormatHeader.validate(root, FORMAT, VERSION);

        ItemDefinition def = new ItemDefinition();

        def.id = string(root, "id", "");
        def.name = string(root, "name", "");

        JsonElement model = root.get("model");

        if (model != null && model.isJsonObject())
        {
            JsonObject object = model.getAsJsonObject();

            def.modelSource = string(object, "source", SOURCE_VANILLA);
            def.modelRef = string(object, "ref", "");
            def.texture = string(object, "texture", "");
            def.inlineModel = string(object, "inline", "");
        }

        if (def.id.isEmpty())
        {
            /* 老文件没有 id 字段时，回退到显示名作为兼容。新建物品走 ensureId()
             * 已拿到真正的绝对 ID，不会走到这里。 */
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
