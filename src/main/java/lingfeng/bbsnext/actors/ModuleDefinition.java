package lingfeng.bbsnext.actors;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import lingfeng.bbsnext.data.FormatHeader;
import lingfeng.bbsnext.ids.AbsoluteId;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

/**
 * 模块定义（BBS Module，独立可分发的 {@code .bsm} 包）。
 *
 * <p>模块是挂在角色身上的「能力包」：自带类型化自定义值（values）、可选几何/脚本/贴图。
 * 与角色的 {@code ActorDefinition} 解耦存储——角色只持有模块的绝对 ID 列表
 * （{@link ActorDefinition#modules}），运行期由 {@link ModuleRegistry#resolveInto} 把模块值合并进角色 config。</p>
 *
 * <p>格式自包含（{@code .bsm} 即一个 zip，内部 {@code module.json} 自描述全部内容），
 * 不依赖也不耦合 bbs-fs 的旧格式——这是「不搞三分天下」红线（见规范 §1.4）。</p>
 */
public class ModuleDefinition
{
    public static final String FORMAT = "bbs-module";
    public static final int VERSION = 1;
    public static final String EXTENSION = ".bsm";

    /** 绝对 ID（{@code bbsn:module:<uuid32>}），跨工程跨机器引用用。 */
    public String id = "";
    public String name = "";
    public String author = "";

    /** 依赖的其它模块 ID（加载顺序保证依赖先就绪）。 */
    public final List<String> depends = new ArrayList<>();

    /** 适用声明：决定模块能挂到哪些角色 / 骨骼（复用 ActionBinding 三模式）。 */
    public AppliesTo appliesTo = new AppliesTo();

    /** 类型化自定义值（每项带 keyframeable 标，供属性注册表与主时间轴关键帧用）。 */
    public final List<ModuleValue> values = new ArrayList<>();

    /** 扩展点：parts / scripts / assets 等未来内容以原始 JSON 片段保存，不强行解析几何。 */
    public JsonObject extra = new JsonObject();

    public static class AppliesTo
    {
        /** ALL / WHITELIST / BLACKLIST（与 ActionBinding 同语义）。 */
        public String mode = "ALL";
        public final List<String> actorIds = new ArrayList<>();
        public final List<String> partIds = new ArrayList<>();
    }

    public static class ModuleValue
    {
        public String key = "";
        public String label = "";
        public String type = "float"; // float | int | color | bool | string | vec3 | enum
        public JsonElement def = null;
        public boolean keyframeable = false;
        public double min = 0;
        public double max = 1;
        /** 检视面板分组名（同一 group 的参数收在一起）。 */
        public String group = "";
        /** 面板上的一行说明，告诉玩家这个参数控制什么。 */
        public String description = "";
        /** enum 类型的选项列表：字符串或 {value,label} 对象。 */
        public final List<JsonElement> options = new ArrayList<>();
    }

    /** 保证持有一个绝对 ID：为空时按 module 类型生成（声明模块时调用）。 */
    public void ensureId()
    {
        if (this.id == null || this.id.isEmpty())
        {
            this.id = AbsoluteId.generate("module");
        }
    }

    public JsonObject toJson()
    {
        JsonObject root = new JsonObject();
        root.addProperty("format", FORMAT);
        root.addProperty("version", VERSION);
        root.addProperty("id", this.id);
        root.addProperty("name", this.name);
        root.addProperty("author", this.author);

        JsonArray dep = new JsonArray();
        for (String d : this.depends) dep.add(d);
        root.add("depends", dep);

        JsonObject ap = new JsonObject();
        ap.addProperty("mode", appliesTo.mode == null ? "ALL" : appliesTo.mode);
        JsonArray aids = new JsonArray();
        for (String a : appliesTo.actorIds) aids.add(a);
        ap.add("actorIds", aids);
        JsonArray pids = new JsonArray();
        for (String p : appliesTo.partIds) pids.add(p);
        ap.add("partIds", pids);
        root.add("appliesTo", ap);

        JsonArray vals = new JsonArray();
        for (ModuleValue v : this.values)
        {
            JsonObject vo = new JsonObject();
            vo.addProperty("key", v.key);
            vo.addProperty("label", v.label);
            vo.addProperty("type", v.type == null ? "float" : v.type);
            if (v.def != null) vo.add("default", v.def);
            vo.addProperty("keyframeable", v.keyframeable);
            vo.addProperty("min", v.min);
            vo.addProperty("max", v.max);
            if (v.group != null && !v.group.isEmpty()) vo.addProperty("group", v.group);
            if (v.description != null && !v.description.isEmpty()) vo.addProperty("description", v.description);
            if (!v.options.isEmpty())
            {
                JsonArray opts = new JsonArray();
                for (JsonElement o : v.options) opts.add(o);
                vo.add("options", opts);
            }
            vals.add(vo);
        }
        root.add("values", vals);

        root.add("extra", this.extra == null ? new JsonObject() : this.extra);
        return root;
    }

    public static ModuleDefinition fromJson(JsonObject root)
    {
        FormatHeader.validate(root, FORMAT, VERSION);

        ModuleDefinition def = new ModuleDefinition();
        def.id = string(root, "id", "");
        def.name = string(root, "name", "");
        def.author = string(root, "author", "");

        JsonElement dep = root.get("depends");
        if (dep != null && dep.isJsonArray())
        {
            for (JsonElement e : dep.getAsJsonArray()) def.depends.add(e.getAsString());
        }

        JsonElement ap = root.get("appliesTo");
        if (ap != null && ap.isJsonObject())
        {
            JsonObject ao = ap.getAsJsonObject();
            def.appliesTo.mode = string(ao, "mode", "ALL");
            if (ao.has("actorIds") && ao.get("actorIds").isJsonArray())
                for (JsonElement e : ao.getAsJsonArray("actorIds")) def.appliesTo.actorIds.add(e.getAsString());
            if (ao.has("partIds") && ao.get("partIds").isJsonArray())
                for (JsonElement e : ao.getAsJsonArray("partIds")) def.appliesTo.partIds.add(e.getAsString());
        }

        JsonElement vals = root.get("values");
        if (vals != null && vals.isJsonArray())
        {
            for (JsonElement e : vals.getAsJsonArray())
            {
                if (!e.isJsonObject()) continue;
                JsonObject vo = e.getAsJsonObject();
                ModuleValue v = new ModuleValue();
                v.key = string(vo, "key", "");
                v.label = string(vo, "label", v.key);
                v.type = string(vo, "type", "float");
                if (vo.has("default")) v.def = vo.get("default");
                v.keyframeable = vo.has("keyframeable") && vo.get("keyframeable").getAsBoolean();
                v.min = vo.has("min") ? vo.get("min").getAsDouble() : 0;
                v.max = vo.has("max") ? vo.get("max").getAsDouble() : 1;
                v.group = string(vo, "group", "");
                v.description = string(vo, "description", "");
                if (vo.has("options") && vo.get("options").isJsonArray())
                {
                    for (JsonElement o : vo.getAsJsonArray("options")) v.options.add(o);
                }
                def.values.add(v);
            }
        }

        JsonElement ex = root.get("extra");
        if (ex != null && ex.isJsonObject()) def.extra = ex.getAsJsonObject();
        return def;
    }

    /* ===== .bsm 物理格式：zip 内 module.json 自描述全部内容 ===== */

    public void writeToZip(File file) throws IOException
    {
        byte[] data = this.toJson().toString().getBytes(StandardCharsets.UTF_8);
        try (FileOutputStream fos = new FileOutputStream(file);
             ZipOutputStream zos = new ZipOutputStream(fos))
        {
            ZipEntry entry = new ZipEntry("module.json");
            zos.putNextEntry(entry);
            zos.write(data);
            zos.closeEntry();
        }
    }

    public static ModuleDefinition readFromZip(File file) throws IOException
    {
        try (ZipFile zf = new ZipFile(file))
        {
            ZipEntry entry = zf.getEntry("module.json");
            if (entry == null) throw new IOException("module.json 缺失: " + file.getName());
            try (java.io.InputStream in = zf.getInputStream(entry))
            {
                JsonObject root = JsonParser.parseString(new String(readAll(in), StandardCharsets.UTF_8)).getAsJsonObject();
                return fromJson(root);
            }
        }
    }

    /**
     * 统一读取入口：优先按 zip 读；历史版本曾把 .bsm 直接写成纯 JSON，
     * 这类文件用 zip 打不开，回退按纯 JSON 读以 salvaging 存量（保存时会被重写成正确 zip）。
     */
    public static ModuleDefinition read(File file) throws IOException
    {
        try
        {
            return readFromZip(file);
        }
        catch (IOException zipError)
        {
            JsonObject root = JsonParser.parseString(new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8)).getAsJsonObject();
            return fromJson(root);
        }
    }

    private static byte[] readAll(java.io.InputStream in) throws IOException
    {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;

        while ((n = in.read(buf)) > 0)
        {
            bos.write(buf, 0, n);
        }

        return bos.toByteArray();
    }

    private static String string(JsonObject root, String key, String fallback)
    {
        JsonElement element = root.get(key);
        return element == null || element.isJsonNull() ? fallback : element.getAsString();
    }
}
