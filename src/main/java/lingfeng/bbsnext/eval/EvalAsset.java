package lingfeng.bbsnext.eval;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lingfeng.bbsnext.BBSMod;
import lingfeng.bbsnext.data.FormatHeader;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * .eval —— 曲线/路径/函数/修饰器/组件共用的统一容器（任务书 §5）。
 *
 * <p>这是社区流通的最小资产单位。它同时存 graph（节点图）、code（源码）和
 * handles（可还原的手柄控制点）：轻度用户看手柄，高级用户看源码，社区传同一个文件。
 * 走 FormatHeader 校验 + 临时文件原子替换，与现有 .bsa/.bsi/.bsm/.bsac 同级。</p>
 */
public class EvalAsset
{
    public static final String FORMAT = "bbs-eval";
    public static final int VERSION = 1;

    public static final String KIND_CURVE = "curve";
    public static final String KIND_PATH = "path";
    public static final String KIND_FUNC = "func";
    public static final String KIND_MODIFIER = "modifier";
    public static final String KIND_COMPONENT = "component";

    private static final Gson GSON = new Gson();
    private static final String[] KINDS = {KIND_CURVE, KIND_PATH, KIND_FUNC, KIND_MODIFIER, KIND_COMPONENT};

    public String id = "";
    public String kind = KIND_CURVE;
    public String name = "";
    public String author = "";
    public String desc = "";
    public final List<String> tags = new ArrayList<>();
    public String license = "CC0";
    public String minVersion = "2.1.366";
    public final List<Param> params = new ArrayList<>();
    public String code = "";
    public JsonObject graph = new JsonObject();
    /** 可还原的手柄控制点：[{tick,value,lx,ly,rx,ry},...] */
    public JsonArray handles = new JsonArray();
    public JsonObject preview = new JsonObject();

    public static class Param
    {
        public String key = "";
        public String label = "";
        public String type = "float";
        public float def;
        public float min;
        public float max = 1F;
        public String options = "";
    }

    public void ensureId()
    {
        if (this.id == null || this.id.isBlank())
        {
            this.id = "eval_" + Long.toHexString(System.currentTimeMillis());
        }
    }

    public JsonObject toJson()
    {
        JsonObject o = new JsonObject();
        o.addProperty("format", FORMAT);
        o.addProperty("version", VERSION);
        o.addProperty("id", this.id);
        o.addProperty("kind", this.kind);
        o.addProperty("name", this.name);
        o.addProperty("author", this.author);
        o.addProperty("desc", this.desc);
        JsonArray tg = new JsonArray();
        for (String t : this.tags) tg.add(t);
        o.add("tags", tg);
        o.addProperty("license", this.license);
        o.addProperty("minVersion", this.minVersion);
        JsonArray ps = new JsonArray();
        for (Param p : this.params)
        {
            JsonObject po = new JsonObject();
            po.addProperty("key", p.key); po.addProperty("label", p.label);
            po.addProperty("type", p.type); po.addProperty("def", p.def);
            po.addProperty("min", p.min); po.addProperty("max", p.max);
            po.addProperty("options", p.options);
            ps.add(po);
        }
        o.add("params", ps);
        o.addProperty("code", this.code);
        o.add("graph", this.graph == null ? new JsonObject() : this.graph);
        o.add("handles", this.handles == null ? new JsonArray() : this.handles);
        o.add("preview", this.preview == null ? new JsonObject() : this.preview);
        return o;
    }

    public static EvalAsset fromJson(JsonObject o) throws Exception
    {
        FormatHeader.validate(o, FORMAT, VERSION);

        EvalAsset a = new EvalAsset();
        a.id = str(o, "id");
        a.kind = normalizeKind(str(o, "kind"));
        a.name = str(o, "name");
        a.author = str(o, "author");
        a.desc = str(o, "desc");
        a.license = o.has("license") ? str(o, "license") : "CC0";
        a.minVersion = o.has("minVersion") ? str(o, "minVersion") : "2.1.366";
        if (o.has("tags") && o.get("tags").isJsonArray())
        {
            for (com.google.gson.JsonElement e : o.getAsJsonArray("tags"))
            {
                if (e.isJsonPrimitive()) a.tags.add(e.getAsString());
            }
        }
        if (o.has("params") && o.get("params").isJsonArray())
        {
            for (com.google.gson.JsonElement e : o.getAsJsonArray("params"))
            {
                if (!e.isJsonObject()) continue;
                JsonObject po = e.getAsJsonObject();
                Param p = new Param();
                p.key = str(po, "key"); p.label = str(po, "label");
                p.type = str(po, "type");
                p.def = num(po, "def"); p.min = num(po, "min"); p.max = po.has("max") ? num(po, "max") : 1F;
                p.options = str(po, "options");
                a.params.add(p);
            }
        }
        a.code = str(o, "code");
        if (o.has("graph") && o.get("graph").isJsonObject()) a.graph = o.getAsJsonObject("graph").deepCopy();
        if (o.has("handles") && o.get("handles").isJsonArray()) a.handles = o.getAsJsonArray("handles").deepCopy();
        if (o.has("preview") && o.get("preview").isJsonObject()) a.preview = o.getAsJsonObject("preview").deepCopy();
        a.ensureId();
        return a;
    }

    private static String normalizeKind(String k)
    {
        if (k == null) return KIND_CURVE;
        for (String kind : KINDS)
        {
            if (kind.equals(k)) return kind;
        }
        return KIND_CURVE;
    }

    private static String str(JsonObject o, String k)
    {
        return o.has(k) && o.get(k).isJsonPrimitive() ? o.get(k).getAsString() : "";
    }

    private static float num(JsonObject o, String k)
    {
        if (!o.has(k) || !o.get(k).isJsonPrimitive()) return 0F;
        try { return o.get(k).getAsFloat(); }
        catch (RuntimeException e) { return 0F; }
    }

    /* ===== 落盘 ===== */

    public static File folder(String kind)
    {
        String k = normalizeKind(kind);
        return BBSMod.getGamePath("bbs-n/eval/" + k);
    }

    public static File fileOf(EvalAsset a)
    {
        String safe = (a.id == null ? "eval" : a.id).replaceAll("[^A-Za-z0-9_\\-]", "_");
        return new File(folder(a.kind), safe + ".eval");
    }

    public static void save(EvalAsset a)
    {
        if (a == null) return;
        a.ensureId();
        try
        {
            File dir = folder(a.kind);
            if (!dir.isDirectory() && !dir.mkdirs()) throw new IllegalStateException("无法创建目录: " + dir);
            File target = fileOf(a);
            Path tmp = target.toPath().resolveSibling(target.getName() + ".tmp");
            Files.write(tmp, GSON.toJson(a.toJson()).getBytes(StandardCharsets.UTF_8));
            Files.move(tmp, target.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        }
        catch (Throwable t)
        {
            BBSMod.LOGGER.error("[EvalAsset] 保存失败", t);
        }
    }

    public static EvalAsset read(File f)
    {
        try
        {
            String raw = new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
            return fromJson(GSON.fromJson(raw, JsonObject.class));
        }
        catch (Throwable t)
        {
            BBSMod.LOGGER.warn("[EvalAsset] 跳过损坏文件 {}", f.getName(), t);
            return null;
        }
    }

    public static List<EvalAsset> list(String kind)
    {
        List<EvalAsset> out = new ArrayList<>();
        String[] scan = (kind == null || kind.isEmpty()) ? KINDS : new String[]{normalizeKind(kind)};

        for (String k : scan)
        {
            File dir = folder(k);
            File[] files = dir.listFiles();
            if (files == null) continue;
            for (File f : files)
            {
                if (!f.isFile() || !f.getName().endsWith(".eval")) continue;
                EvalAsset a = read(f);
                if (a != null) out.add(a);
            }
        }

        out.sort(Comparator.comparing(a -> a.name == null ? "" : a.name));
        return out;
    }

    public static EvalAsset find(String id)
    {
        if (id == null || id.isEmpty()) return null;
        for (EvalAsset a : list(null))
        {
            if (id.equals(a.id)) return a;
        }
        return null;
    }

    public static boolean delete(String id)
    {
        EvalAsset a = find(id);
        if (a == null) return false;
        return fileOf(a).delete();
    }
}
