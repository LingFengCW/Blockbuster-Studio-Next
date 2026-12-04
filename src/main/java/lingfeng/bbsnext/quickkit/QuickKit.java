package lingfeng.bbsnext.quickkit;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import lingfeng.bbsnext.BBSMod;
import lingfeng.bbsnext.data.FormatHeader;
import lingfeng.bbsnext.ids.AbsoluteId;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 快速创作包：泠瀑区别于 BBS FS 的差异化核心。
 *
 * <p>BBS FS 走「专业动画师工具」路线（逐肢体/IK/物理/纹理编辑器）。这里走相反方向：
 * 把一次创作拆成可复用、可分发的组件——<b>模板</b>（整套场景骨架）、<b>流程组</b>
 * （一串定时动作）、<b>代码控制组件</b>（用短脚本批量生成属性关键帧），让新手三步出片。</p>
 *
 * <p>一类文件一个 JSON，统一头 {@link FormatHeader}，落 {@code <game>/bbs-n/quick/<kind>/*.json}。
 * 文件名是安全的 ascii id，不信任用户给的显示名；写盘用临时文件 + ATOMIC_MOVE。</p>
 */
public class QuickKit
{
    public static final String FORMAT = "bbs-quickkit";
    public static final int VERSION = 1;
    public static final String KIND_TEMPLATE = "template";
    public static final String KIND_FLOW = "flow";
    public static final String KIND_CTRL = "ctrl";
    /** 通用环境调节组件：一组光照/雾/后处理快照，套用即写成场景属性轨关键帧。 */
    public static final String KIND_ENV = "env";
    /** 动作序列：与 flow 同结构，但语义是"生成的序列"而非"录制的流程"。 */
    public static final String KIND_SEQ = "seq";

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    public String id = "";
    public String kind = KIND_FLOW;
    public String name = "";
    public String desc = "";
    public String author = "";

    /** 模板总时长（tick）。 */
    public int duration = 200;

    /** 有序步骤：role=actor/action/camera；id 是库里的绝对 id；tick 是落位。 */
    public final List<Step> steps = new ArrayList<>();

    /** 代码控制组件：页面执行的 JS 正文 + 参数声明。 */
    public String code = "";
    public final List<Param> params = new ArrayList<>();

    /** 环境调节组件：完整光照快照（字段名与 Scene.LightSettings 一致）。 */
    public Env env = new Env();

    public static class Env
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
    }

    public static class Step
    {
        public String type = "action"; // actor | action | camera
        public String id = "";
        public int tick = 0;
        /** 第几个角色槽（模板/流程组里的角色序号）。 */
        public int slot = 0;
    }

    public static class Param
    {
        public String key = "";
        public String label = "";
        public String type = "float"; // float | int | bool
        public String def = "1";
        public double min = 0;
        public double max = 1;
    }

    public void ensureId()
    {
        if (id == null || id.isEmpty())
        {
            id = AbsoluteId.generate("kit");
        }
        if (kind == null || kind.isEmpty())
        {
            kind = KIND_FLOW;
        }
    }

    public JsonObject toJson()
    {
        JsonObject root = new JsonObject();
        root.addProperty("format", FORMAT);
        root.addProperty("version", VERSION);
        root.addProperty("id", id);
        root.addProperty("kind", kind);
        root.addProperty("name", name);
        root.addProperty("desc", desc);
        root.addProperty("author", author);
        root.addProperty("duration", duration);
        root.add("steps", GSON.toJsonTree(steps));
        root.addProperty("code", code == null ? "" : code);
        root.add("params", GSON.toJsonTree(params));
        root.add("env", GSON.toJsonTree(env == null ? new Env() : env));
        return root;
    }

    public static QuickKit fromJson(JsonObject root)
    {
        FormatHeader.validate(root, FORMAT, VERSION);
        QuickKit kit = GSON.fromJson(root, QuickKit.class);

        if (kit.steps == null)
        {
            kit.steps.clear();
        }
        if (kit.params == null)
        {
            kit.params.clear();
        }
        if (kit.env == null)
        {
            kit.env = new Env();
        }
        return kit;
    }

    /* ===== 注册表 ===== */

    public static File folder(String kind)
    {
        String k = KIND_TEMPLATE.equals(kind) ? KIND_TEMPLATE
            : KIND_CTRL.equals(kind) ? KIND_CTRL
            : KIND_ENV.equals(kind) ? KIND_ENV
            : KIND_SEQ.equals(kind) ? KIND_SEQ : KIND_FLOW;
        return BBSMod.getGamePath("bbs-n/quick/" + k);
    }

    public static List<QuickKit> list(String kind)
    {
        List<QuickKit> out = new ArrayList<>();
        File dir = folder(kind);
        if (!dir.isDirectory() && !dir.mkdirs())
        {
            return out;
        }
        File[] files = dir.listFiles();
        if (files == null)
        {
            return out;
        }
        for (File f : files)
        {
            if (!f.isFile() || !f.getName().endsWith(".json"))
            {
                continue;
            }
            try
            {
                QuickKit kit = read(f);
                if (kit != null && (kind == null || kind.equals(kit.kind)))
                {
                    out.add(kit);
                }
            }
            catch (Throwable t)
            {
                BBSMod.LOGGER.warn("[QuickKit] 跳过损坏文件 {}", f.getName(), t);
            }
        }
        out.sort(Comparator.comparing(k -> k.name == null ? "" : k.name));
        return out;
    }

    public static QuickKit find(String id)
    {
        if (id == null || id.isEmpty())
        {
            return null;
        }
        for (String kind : new String[]{KIND_TEMPLATE, KIND_FLOW, KIND_CTRL, KIND_ENV, KIND_SEQ})
        {
            for (QuickKit kit : list(kind))
            {
                if (id.equals(kit.id))
                {
                    return kit;
                }
            }
        }
        return null;
    }

    public static QuickKit read(File file) throws Exception
    {
        String raw = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
        return fromJson(GSON.fromJson(raw, JsonObject.class));
    }

    public static File fileOf(QuickKit kit)
    {
        String safe = (kit.id == null ? "kit" : kit.id).replaceAll("[^A-Za-z0-9_\\-]", "_");
        return new File(folder(kit.kind), safe + ".json");
    }

    public static void save(QuickKit kit)
    {
        if (kit == null)
        {
            return;
        }
        kit.ensureId();
        try
        {
            File dir = folder(kit.kind);
            if (!dir.isDirectory() && !dir.mkdirs())
            {
                throw new IllegalStateException("无法创建目录: " + dir);
            }
            File target = fileOf(kit);
            Path tmp = target.toPath().resolveSibling(target.getName() + ".tmp");
            Files.write(tmp, GSON.toJson(kit.toJson()).getBytes(StandardCharsets.UTF_8));
            Files.move(tmp, target.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        }
        catch (Throwable t)
        {
            BBSMod.LOGGER.error("[QuickKit] 保存失败", t);
        }
    }

    public static boolean delete(String id)
    {
        QuickKit kit = find(id);
        if (kit == null)
        {
            return false;
        }
        File f = fileOf(kit);
        return f.isFile() && f.delete();
    }
}
