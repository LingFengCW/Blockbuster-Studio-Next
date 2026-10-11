package lingfeng.bbsnext.distribution;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import lingfeng.bbsnext.BBSMod;
import lingfeng.bbsnext.actors.ActorDefinition;
import lingfeng.bbsnext.actors.ActorLibrary;
import lingfeng.bbsnext.actors.ItemDefinition;
import lingfeng.bbsnext.actors.ItemLibrary;
import lingfeng.bbsnext.film.replays.ActionGroup;
import lingfeng.bbsnext.film.replays.ActionGroupLibrary;
import lingfeng.bbsnext.plugins.PluginRegistry;
import lingfeng.bbsnext.projects.BBSProject;
import lingfeng.bbsnext.projects.ProjectManager;
import lingfeng.bbsnext.projects.SceneManager;
import lingfeng.bbsnext.utils.clips.Clip;
import lingfeng.bbsnext.utils.clips.Clips;
import lingfeng.bbsnext.actions.types.ActionClip;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * 作品分发包（work package）。
 *
 * <p>把一组「资源定义文件」（角色 {@code .bsa} / 动作 {@code .bsac} / 物品 {@code .bsi}）
 * 连同插件图片，打成一个 zip：根目录一个 {@code manifest.json} + 子目录
 * {@code actors/}、{@code actions/}、{@code items/}、{@code images/}。
 * 因为所有引用都用<b>绝对 ID</b>（见 {@code lingfeng.bbsnext.ids.AbsoluteId}），
 * 导入方只要把文件写进自己的库目录就能复用，跨工程跨机器都不乱。</p>
 *
 * <p>本类只定下「格式 + 读写入口」，不做 UI：</p>
 * <ul>
 *   <li>{@link #export(Path, Spec)} —— 出包；</li>
 *   <li>{@link #validate(Path)} —— 校验清单（格式 / 版本 / 必填字段 / 条目齐全）；</li>
 *   <li>{@link #importInto(Path, ImportPolicy)} —— 解包并写回各资源库。</li>
 * </ul>
 */
public final class WorkPackage
{
    public static final String FORMAT = "bbs-workpackage";
    public static final int VERSION = 1;
    /** 能读懂的最高版本（向前兼容用：以后升 VERSION 时这里改成更大的值）。 */
    public static final int VERSION_SUPPORTED = 1;

    public static final String MANIFEST = "manifest.json";
    public static final String DIR_ACTORS = "actors/";
    public static final String DIR_ACTIONS = "actions/";
    public static final String DIR_ITEMS = "items/";
    public static final String DIR_IMAGES = "images/";
    /** 外部资产（模型 / 贴图 / 音频…），包内保留 {@code config/bbs/assets/} 里的相对路径，导入原样写回。 */
    public static final String DIR_ASSETS = "assets/";
    /** 项目场景文件（Film / 序列），按项目 scenes 目录里的文件名存放。 */
    public static final String DIR_SCENES = "scenes/";
    /** 项目元数据（name / world / createdAt），导入时按它重建项目。 */
    public static final String PROJECT_META = "project.json";

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private WorkPackage() {}

    /* ============================ 出包 ============================ */

    /** 出包请求：收集要打包的资源。 */
    public static final class Spec
    {
        public String name = "";
        public String author = "";
        public String modVersion = "";
        public final List<ActorDefinition> actors = new ArrayList<>();
        public final List<Clip> actions = new ArrayList<>();
        public final List<ItemDefinition> items = new ArrayList<>();
        /** 插件图片：key → data URL（{@code data:image/...;base64,...}）。 */
        public final List<ImageEntry> images = new ArrayList<>();
        /** 外部资产相对路径（相对 {@code config/bbs/assets/}，{@code /} 分隔），如 {@code models/char.bbmodel}。 */
        public final List<String> assets = new ArrayList<>();
        /** 项目场景文件：包内文件名 → 内容。 */
        public final List<SceneEntry> scenes = new ArrayList<>();
        /** 项目元数据 JSON（{@code project.json} 的内容，null = 素材包，不含项目）。 */
        public String projectMeta = null;

        public Spec asset(String path)
        {
            if (path != null && !path.isEmpty() && !this.assets.contains(path))
            {
                this.assets.add(path);
            }

            return this;
        }

        public Spec scene(String fileName, byte[] bytes)
        {
            if (fileName != null && !fileName.isEmpty() && bytes != null)
            {
                this.scenes.add(new SceneEntry(fileName, bytes));
            }

            return this;
        }

        public Spec projectMeta(String json)
        {
            this.projectMeta = json;

            return this;
        }

        public Spec name(String v)
        {
            this.name = v == null ? "" : v;

            return this;
        }

        public Spec author(String v)
        {
            this.author = v == null ? "" : v;

            return this;
        }

        public Spec modVersion(String v)
        {
            this.modVersion = v == null ? "" : v;

            return this;
        }

        public Spec actor(ActorDefinition def)
        {
            if (def != null)
            {
                this.actors.add(def);
            }

            return this;
        }

        public Spec action(Clip clip)
        {
            if (clip != null)
            {
                this.actions.add(clip);
            }

            return this;
        }

        public Spec item(ItemDefinition def)
        {
            if (def != null)
            {
                this.items.add(def);
            }

            return this;
        }

        public Spec image(String key, String dataUrl)
        {
            if (key != null && !key.isEmpty() && dataUrl != null && !dataUrl.isEmpty())
            {
                this.images.add(new ImageEntry(key, dataUrl));
            }

            return this;
        }
    }

    /** 一张插件图片：key + data URL。 */
    public static final class ImageEntry
    {
        public final String key;
        public final String dataUrl;

        public ImageEntry(String key, String dataUrl)
        {
            this.key = key;
            this.dataUrl = dataUrl;
        }
    }

    /** 一个项目场景文件：包内文件名 + 内容。 */
    public static final class SceneEntry
    {
        public final String fileName;
        public final byte[] bytes;

        public SceneEntry(String fileName, byte[] bytes)
        {
            this.fileName = fileName;
            this.bytes = bytes;
        }
    }

    /**
     * 把 spec 里的资源打成一个作品包。资源文件按「库目录里的实际文件」复制进包，
     * 因此包里内容与磁盘一致；清单记录每个资源的绝对 ID 与类型，供导入方校验。
     */
    public static void export(Path outputZip, Spec spec) throws IOException
    {
        Manifest m = new Manifest();

        m.name = spec.name;
        m.author = spec.author;
        m.modVersion = spec.modVersion;
        m.createdAt = System.currentTimeMillis();

        Files.createDirectories(outputZip.getParent() == null ? outputZip : outputZip.getParent());

        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(outputZip.toFile())))
        {
            /* 资源文件 */
            for (ActorDefinition def : spec.actors)
            {
                m.actors.add(def.id);
                copyLibraryFile(zos, DIR_ACTORS + ActorLibrary.fileNameFor(def), ActorLibrary.fileOf(def));
            }

            for (Clip clip : spec.actions)
            {
                if (!(clip instanceof ActionClip))
                {
                    continue;
                }

                ActionClip ac = (ActionClip) clip;

                m.actions.add(ac.id.get());
                copyLibraryFile(zos, DIR_ACTIONS + ActionGroupLibrary.fileNameFor(ac), ActionGroupLibrary.fileOf(ac));
            }

            for (ItemDefinition def : spec.items)
            {
                m.items.add(def.id);
                copyLibraryFile(zos, DIR_ITEMS + ItemLibrary.fileNameFor(def), ItemLibrary.fileOf(def));
            }

            /* 外部资产（模型 / 贴图…）：按 config/bbs/assets/ 里的相对路径原样复制进包 */
            File assetsRoot = BBSMod.getAssetsFolder();

            for (String path : spec.assets)
            {
                File file = new File(assetsRoot, path);

                if (!file.isFile())
                {
                    continue;
                }

                m.assets.add(path);
                putBytes(zos, DIR_ASSETS + path, Files.readAllBytes(file.toPath()));
            }

            /* 项目场景文件 + 项目元数据（素材包没有这两样，留空即可） */
            for (SceneEntry scene : spec.scenes)
            {
                m.scenes.add(scene.fileName);
                putBytes(zos, DIR_SCENES + scene.fileName, scene.bytes);
            }

            if (spec.projectMeta != null && !spec.projectMeta.isEmpty())
            {
                m.project = true;
                putBytes(zos, PROJECT_META, spec.projectMeta.getBytes(StandardCharsets.UTF_8));
            }

            /* 插件图片：data URL 解码成二进制写进 images/<key>.png（扩展名按 mime 推） */
            for (ImageEntry img : spec.images)
            {
                byte[] bytes = decodeDataUrl(img.dataUrl);

                if (bytes == null)
                {
                    continue;
                }

                m.images.add(img.key);
                putBytes(zos, DIR_IMAGES + safeName(img.key) + extOf(img.dataUrl), bytes);
            }

            /* 清单 */
            putBytes(zos, MANIFEST, GSON.toJson(m.toJson()).getBytes(StandardCharsets.UTF_8));
        }
    }

    /* ============================ 校验 ============================ */

    /**
     * 校验作品包：打开 zip 读 {@code manifest.json}，检查
     * 格式串、版本号、必填字段，并确认清单里列出的每个资源条目在包内都存在、可解析。
     *
     * @return 解析好的清单（校验通过）
     * @throws IOException 包打不开 / 清单缺失 / 格式或版本不符 / 条目不齐
     */
    public static Manifest validate(Path zip) throws IOException
    {
        if (!Files.isRegularFile(zip))
        {
            throw new IOException("作品包不存在: " + zip);
        }

        byte[] manifestBytes = null;
        final List<String> entries = new ArrayList<>();

        try (ZipInputStream zis = new ZipInputStream(new BufferedInputStream(new FileInputStream(zip.toFile()))))
        {
            ZipEntry entry;

            while ((entry = zis.getNextEntry()) != null)
            {
                String name = entry.getName();

                entries.add(name);

                if (MANIFEST.equals(name))
                {
                    manifestBytes = readAll(zis);
                }
            }
        }

        if (manifestBytes == null)
        {
            throw new IOException("作品包缺少 " + MANIFEST);
        }

        JsonObject root = JsonParser.parseString(new String(manifestBytes, StandardCharsets.UTF_8)).getAsJsonObject();

        String format = root.has("format") ? root.get("format").getAsString() : "";

        if (!FORMAT.equals(format))
        {
            throw new IOException("清单 format 不符，期望 " + FORMAT + " 实得 " + format);
        }

        int version = root.has("version") ? root.get("version").getAsInt() : 0;

        if (version <= 0 || version > VERSION_SUPPORTED)
        {
            throw new IOException("清单 version 不支持: " + version + "（本版最多 " + VERSION_SUPPORTED + "）");
        }

        if (!root.has("id") || root.get("id").getAsString().isEmpty())
        {
            throw new IOException("清单缺少 id");
        }

        Manifest m = Manifest.fromJson(root);

        /* 条目齐全：清单列的每个资源文件都得在包里 */
        for (String id : m.actors)
        {
            if (!hasEntry(entries, DIR_ACTORS, id))
            {
                throw new IOException("角色条目缺失: " + id);
            }
        }

        for (String id : m.actions)
        {
            if (!hasEntry(entries, DIR_ACTIONS, id))
            {
                throw new IOException("动作条目缺失: " + id);
            }
        }

        for (String id : m.items)
        {
            if (!hasEntry(entries, DIR_ITEMS, id))
            {
                throw new IOException("物品条目缺失: " + id);
            }
        }

        for (String path : m.assets)
        {
            if (!hasEntry(entries, DIR_ASSETS, path))
            {
                throw new IOException("资产条目缺失: " + path);
            }
        }

        for (String name : m.scenes)
        {
            if (!hasEntry(entries, DIR_SCENES, name))
            {
                throw new IOException("场景条目缺失: " + name);
            }
        }

        if (m.project && !entries.contains(PROJECT_META))
        {
            throw new IOException("作品包缺少 " + PROJECT_META);
        }

        return m;
    }

    /* ============================ 导入 ============================ */

    public enum ImportPolicy
    {
        /** 同绝对 ID 已存在则覆盖。 */
        OVERWRITE,
        /** 同绝对 ID 已存在则跳过（保留本地）。 */
        SKIP_IF_EXISTS
    }

    /**
     * 解包并把资源写回各自的库目录（角色 / 动作 / 物品），随后触发各库 reload。
     * 图片重新注册进 {@link PluginRegistry}，编辑器刷新后即按 key 取用。
     * 因为资源都用绝对 ID，导入后引用关系自动成立。
     */
    public static Manifest importInto(Path zip, ImportPolicy policy) throws IOException
    {
        Manifest m = validate(zip);

        try (ZipInputStream zis = new ZipInputStream(new BufferedInputStream(new FileInputStream(zip.toFile()))))
        {
            ZipEntry entry;

            while ((entry = zis.getNextEntry()) != null)
            {
                String name = entry.getName();

                if (name.equals(MANIFEST) || entry.isDirectory())
                {
                    continue;
                }

                if (name.startsWith(DIR_ACTORS))
                {
                    importFile(BBSMod.getActFolder(), name, zis, policy);
                }
                else if (name.startsWith(DIR_ACTIONS))
                {
                    importFile(BBSMod.getActionFolder(), name, zis, policy);
                }
                else if (name.startsWith(DIR_ITEMS))
                {
                    importFile(BBSMod.getActThingFolder(), name, zis, policy);
                }
                else if (name.startsWith(DIR_ASSETS))
                {
                    importAsset(name, zis, policy);
                }
                else if (name.startsWith(DIR_SCENES) || name.equals(PROJECT_META))
                {
                    m.importedProject.put(name, readAll(zis));
                }
                else if (name.startsWith(DIR_IMAGES) && policy != ImportPolicy.SKIP_IF_EXISTS)
                {
                    reregisterImage(name, zis);
                }
            }
        }

        ActorLibrary.reload();
        ActionGroupLibrary.loadAll();
        ItemLibrary.reload();

        /* 完整作品包：把项目落地成新项目（素材包没有 project.json，跳过） */
        importProject(m.importedProject);

        return m;
    }

    /* ----------------------- 内部：清单结构 ----------------------- */

    /** 作品包清单。 */
    public static final class Manifest
    {
        public String format = FORMAT;
        public int version = VERSION;
        public String id = java.util.UUID.randomUUID().toString().replace("-", "");
        public String name = "";
        public String author = "";
        public String modVersion = "";
        public long createdAt = 0L;
        public final List<String> actors = new ArrayList<>();
        public final List<String> actions = new ArrayList<>();
        public final List<String> items = new ArrayList<>();
        public final List<String> images = new ArrayList<>();
        public final List<String> assets = new ArrayList<>();
        public final List<String> scenes = new ArrayList<>();
        /** true = 包里带 project.json（完整作品），false = 纯素材包。 */
        public boolean project = false;
        /** 导入时的临时缓冲（scenes 文件 + project.json 的原始内容），不序列化。 */
        public final transient java.util.Map<String, byte[]> importedProject = new java.util.LinkedHashMap<>();

        public JsonObject toJson()
        {
            JsonObject root = new JsonObject();

            root.addProperty("format", this.format);
            root.addProperty("version", this.version);
            root.addProperty("id", this.id);
            root.addProperty("name", this.name);
            root.addProperty("author", this.author);
            root.addProperty("modVersion", this.modVersion);
            root.addProperty("createdAt", this.createdAt);
            root.add("actors", toArray(this.actors));
            root.add("actions", toArray(this.actions));
            root.add("items", toArray(this.items));
            root.add("images", toArray(this.images));
            root.add("assets", toArray(this.assets));
            root.add("scenes", toArray(this.scenes));
            root.addProperty("project", this.project);

            return root;
        }

        public static Manifest fromJson(JsonObject root)
        {
            Manifest m = new Manifest();

            m.format = root.has("format") ? root.get("format").getAsString() : FORMAT;
            m.version = root.has("version") ? root.get("version").getAsInt() : VERSION;
            m.id = root.has("id") ? root.get("id").getAsString() : m.id;
            m.name = root.has("name") ? root.get("name").getAsString() : "";
            m.author = root.has("author") ? root.get("author").getAsString() : "";
            m.modVersion = root.has("modVersion") ? root.get("modVersion").getAsString() : "";
            m.createdAt = root.has("createdAt") ? root.get("createdAt").getAsLong() : 0L;
            m.actors.addAll(fromArray(root.get("actors")));
            m.actions.addAll(fromArray(root.get("actions")));
            m.items.addAll(fromArray(root.get("items")));
            m.images.addAll(fromArray(root.get("images")));
            m.assets.addAll(fromArray(root.get("assets")));
            m.scenes.addAll(fromArray(root.get("scenes")));
            m.project = root.has("project") && root.get("project").getAsBoolean();

            return m;
        }

        private static JsonArray toArray(List<String> list)
        {
            JsonArray arr = new JsonArray();

            for (String s : list)
            {
                arr.add(s);
            }

            return arr;
        }

        private static List<String> fromArray(JsonElement el)
        {
            List<String> list = new ArrayList<>();

            if (el != null && el.isJsonArray())
            {
                for (JsonElement e : el.getAsJsonArray())
                {
                    if (e != null && !e.isJsonNull())
                    {
                        list.add(e.getAsString());
                    }
                }
            }

            return list;
        }
    }

    /* ----------------------- 内部：zip 读写小工具 ----------------------- */

    private static void copyLibraryFile(ZipOutputStream zos, String entryName, File src) throws IOException
    {
        if (src == null || !src.isFile())
        {
            return;
        }

        putBytes(zos, entryName, Files.readAllBytes(src.toPath()));
    }

    private static void putBytes(ZipOutputStream zos, String name, byte[] bytes) throws IOException
    {
        zos.putNextEntry(new ZipEntry(name));
        zos.write(bytes);
        zos.closeEntry();
    }

    private static byte[] readAll(InputStream in) throws IOException
    {
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();

        byte[] buf = new byte[8192];
        int n;

        while ((n = in.read(buf)) > 0)
        {
            out.write(buf, 0, n);
        }

        return out.toByteArray();
    }

    private static boolean hasEntry(List<String> entries, String dir, String id)
    {
        for (String e : entries)
        {
            if (e.startsWith(dir) && e.contains(id))
            {
                return true;
            }
        }

        return false;
    }

    private static void importFile(File libraryFolder, String entryName, InputStream zis, ImportPolicy policy) throws IOException
    {
        if (libraryFolder == null)
        {
            return;
        }

        String fileName = entryName.contains("/") ? entryName.substring(entryName.lastIndexOf('/') + 1) : entryName;
        File target = new File(libraryFolder, fileName);

        if (policy == ImportPolicy.SKIP_IF_EXISTS && target.isFile())
        {
            return;
        }

        libraryFolder.mkdirs();
        Files.write(target.toPath(), readAll(zis));
    }

    /**
     * 外部资产写回 {@code config/bbs/assets/}。包内路径就是资产相对路径，
     * 引用零转换；{@code ..} 与绝对路径直接拒（防 zip 路径遍历写出根目录）。
     */
    private static void importAsset(String entryName, InputStream zis, ImportPolicy policy) throws IOException
    {
        String path = entryName.substring(DIR_ASSETS.length());

        if (path.isEmpty() || path.contains("..") || path.startsWith("/") || path.startsWith("\\") || path.contains(":"))
        {
            return;
        }

        File target = new File(BBSMod.getAssetsFolder(), path.replace('/', File.separatorChar));

        if (policy == ImportPolicy.SKIP_IF_EXISTS && target.isFile())
        {
            return;
        }

        target.getParentFile().mkdirs();
        Files.write(target.toPath(), readAll(zis));
    }

    /**
     * 作品包里的项目（scenes 文件 + project.json）落地成一个新项目：
     * {@link ProjectManager#create} 生成新 id、按元数据填 name / world，
     * 然后把 scenes 文件原样写进项目的 scenes 目录（文件名与包内一致，
     * Film 之间的相互引用都在文件内部，跨项目复制不破）。
     *
     * @return 新建的项目；包里没有 project.json 时返回 null。
     */
    @SuppressWarnings("unchecked")
    public static BBSProject importProject(java.util.Map<String, byte[]> files) throws IOException
    {
        byte[] meta = files.get(PROJECT_META);

        if (meta == null)
        {
            return null;
        }

        JsonObject root = JsonParser.parseString(new String(meta, StandardCharsets.UTF_8)).getAsJsonObject();

        String name = root.has("name") ? root.get("name").getAsString() : "";
        String world = root.has("world") ? root.get("world").getAsString() : "";
        BBSProject project = ProjectManager.get().create(name, world);
        Path scenes = project.getDirectory().resolve(SceneManager.SCENES_DIR);

        Files.createDirectories(scenes);

        for (java.util.Map.Entry<String, byte[]> e : files.entrySet())
        {
            String entryName = e.getKey();

            if (!entryName.startsWith(DIR_SCENES) || entryName.equals(DIR_SCENES))
            {
                continue;
            }

            String fileName = entryName.substring(DIR_SCENES.length());

            if (fileName.isEmpty() || fileName.contains("..") || fileName.contains("/") || fileName.contains("\\"))
            {
                continue;
            }

            Files.write(scenes.resolve(fileName), e.getValue());
        }

        return project;
    }

    private static void reregisterImage(String entryName, InputStream zis) throws IOException
    {
        String fileName = entryName.contains("/") ? entryName.substring(entryName.lastIndexOf('/') + 1) : entryName;
        String key = fileName.contains(".") ? fileName.substring(0, fileName.lastIndexOf('.')) : fileName;
        byte[] bytes = readAll(zis);
        String mime = entryName.toLowerCase().endsWith(".png") ? "image/png"
            : entryName.toLowerCase().endsWith(".svg") ? "image/svg+xml"
            : entryName.toLowerCase().endsWith(".gif") ? "image/gif"
            : entryName.toLowerCase().endsWith(".webp") ? "image/webp"
            : "image/jpeg";
        String dataUrl = "data:" + mime + ";base64," + java.util.Base64.getEncoder().encodeToString(bytes);

        JsonObject image = new JsonObject();

        image.addProperty("key", key);
        image.addProperty("data", dataUrl);

        PluginRegistry.registerImage(image);
    }

    private static String safeName(String key)
    {
        String s = key.replaceAll("[^\\w\\-一-龥]", "_");

        return s.isEmpty() ? "image" : s;
    }

    private static String extOf(String dataUrl)
    {
        if (dataUrl.startsWith("data:image/png"))
        {
            return ".png";
        }

        if (dataUrl.startsWith("data:image/jpeg") || dataUrl.startsWith("data:image/jpg"))
        {
            return ".jpg";
        }

        if (dataUrl.startsWith("data:image/gif"))
        {
            return ".gif";
        }

        if (dataUrl.startsWith("data:image/webp"))
        {
            return ".webp";
        }

        if (dataUrl.startsWith("data:image/svg"))
        {
            return ".svg";
        }

        return ".png";
    }

    private static byte[] decodeDataUrl(String dataUrl)
    {
        if (dataUrl == null)
        {
            return null;
        }

        int comma = dataUrl.indexOf(',');

        if (comma < 0 || !dataUrl.regionMatches(true, 0, "data:", 0, 5))
        {
            return null;
        }

        String header = dataUrl.substring(0, comma);
        String payload = dataUrl.substring(comma + 1);

        try
        {
            if (header.contains("base64"))
            {
                return java.util.Base64.getDecoder().decode(payload);
            }

            return payload.getBytes(StandardCharsets.UTF_8);
        }
        catch (Throwable t)
        {
            return null;
        }
    }
}
