package lingfeng.bbsnext.mcef;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lingfeng.bbsnext.BBSMod;
import net.fabricmc.loader.api.FabricLoader;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/**
 * Editor effect files ("shader presets") service.
 *
 * <p>Every {@code *.frag} file in {@code <gameDir>/bbs_editor/fx/} is one selectable
 * post-processing effect. The page lists them through the {@code bbsFxList} action,
 * enables one with {@code bbsFxSelect}, and can create/save files with {@code bbsFxSave}.
 * Only the selected file is injected into the preview, through
 * {@link EditorBridge#registerWebglPlugin(String, String)} and {@code BBS.setGlsl}.
 *
 * <p>An empty selected file (or "none") means "no effect": baseline shader in glr3.js.
 * Deleting a file removes it from the list; deleting the built-in copy reseeds it on
 * next launch. A missing fx directory is created and seeded on first run.
 */
public final class BuiltinFxLoader
{
    private static final String ID = "bbs_fx_preset";
    private static final String BUNDLED = "cinematic.frag";
    private static final String RESOURCE = "/assets/bbs/editor/fx/" + BUNDLED;
    private static final String DISK_REL = "bbs_editor/fx";
    private static final Gson GSON = new Gson();

    /** 特效脚本可声明的作用轨道类型（对应时间轴上的轨 kind）。 */
    private static final String[] TRACK_KINDS = {
        "global", "camera", "replay", "props", "packs", "actorProp"
    };

    /** 从脚本头部注释解析元数据：{@code // @name} / {@code // @appliesTo} / {@code // @kind}。 */
    private static JsonObject headerOf(String source)
    {
        JsonObject h = new JsonObject();
        h.addProperty("name", "");
        h.addProperty("kind", "post");

        JsonArray applies = new JsonArray();
        applies.add("global");
        h.add("appliesTo", applies);

        if (source == null) return h;

        String[] lines = source.split("\\r?\\n");

        for (String line : lines)
        {
            String t = line.trim();
            if (!t.startsWith("//")) continue;
            t = t.substring(2).trim();

            if (t.startsWith("@name"))
            {
                String v = t.substring(5).trim();
                if (!v.isEmpty()) h.addProperty("name", v);
            }
            else if (t.startsWith("@kind"))
            {
                String v = t.substring(5).trim();
                if (!v.isEmpty()) h.addProperty("kind", v);
            }
            else if (t.startsWith("@appliesTo"))
            {
                String v = t.substring(10).trim();
                JsonArray a = new JsonArray();

                for (String part : v.split("[,\\s]+"))
                {
                    String k = part.trim().toLowerCase();

                    if (k.equals("all") || k.equals("*"))
                    {
                        a = new JsonArray();
                        for (String valid : TRACK_KINDS) a.add(valid);
                        break;
                    }

                    for (String valid : TRACK_KINDS)
                    {
                        if (k.equals(valid))
                        {
                            a.add(valid);
                            break;
                        }
                    }
                }

                if (a.size() > 0) h.add("appliesTo", a);
            }
        }

        return h;
    }

    /** Currently enabled file name; "none" means baseline. Session-scoped. */
    private static String selected = BUNDLED;

    private BuiltinFxLoader()
    {
    }

    /** Game dir fx folder. */
    public static Path fxDir()
    {
        return FabricLoader.getInstance().getGameDir().resolve(DISK_REL);
    }

    /** Seed the folder with the bundled effect and install the selected one. */
    public static void install()
    {
        try
        {
            Path dir = fxDir();
            Files.createDirectories(dir);
            Path builtin = dir.resolve(BUNDLED);

            if (!Files.isRegularFile(builtin))
            {
                try (InputStream in = BuiltinFxLoader.class.getResourceAsStream(RESOURCE))
                {
                    if (in != null)
                    {
                        Files.write(builtin, in.readAllBytes());
                    }
                }
            }

            applySelected();
        }
        catch (Throwable t)
        {
            BBSMod.LOGGER.warn("[FxLoader] 初始化特效目录失败: {}", t.toString());
        }
    }

    /** Re-read the selected file and re-inject. Called on select/save/delete. */
    public static void applySelected()
    {
        try
        {
            String source = readSelected();
            JsonObject h = headerOf(source);
            String post = (source == null || source.trim().isEmpty()) ? "null" : GSON.toJson(source);
            /* 后处理是全屏的，appliesTo 是"这个脚本针对哪类轨道"的声明（UI 过滤/提示用），
             * 不是"只对某轨渲染"——后者在单 RT 全屏合成下做不到，不撒谎。 */
            String js = "if(window.BBS && window.BBS.setGlsl){"
                + "BBS.setGlsl({postFS:" + post + "});"
                + "if(window.BBS._fxMeta){BBS._fxMeta(" + h + ");}"
                + "}";

            EditorBridge.registerWebglPlugin(ID, js);
        }
        catch (Throwable t)
        {
            BBSMod.LOGGER.warn("[FxLoader] 特效加载失败，预览回退基线后处理: {}", t.toString());
        }
    }

    /** JSON array available to the page: [{name,size,selected}]. */
    public static JsonArray listJson()
    {
        JsonArray out = new JsonArray();
        try
        {
            Path dir = fxDir();

            if (!Files.isDirectory(dir)) return out;

            try (Stream<Path> s = Files.list(dir))
            {
                List<Path> files = s.filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().toLowerCase().endsWith(".frag"))
                    .sorted(Comparator.comparing(p -> p.getFileName().toString()))
                    .toList();

                for (Path f : files)
                {
                    String name = f.getFileName().toString();
                    JsonObject o = new JsonObject();
                    o.addProperty("name", name);
                    o.addProperty("size", Files.size(f));
                    o.addProperty("selected", name.equals(selected));

                    String src = new String(Files.readAllBytes(f), StandardCharsets.UTF_8);
                    JsonObject h = headerOf(src);
                    o.addProperty("title", h.get("name").getAsString());
                    o.addProperty("kind", h.get("kind").getAsString());
                    o.add("appliesTo", h.getAsJsonArray("appliesTo"));
                    out.add(o);
                }
            }
        }
        catch (Throwable t)
        {
            BBSMod.LOGGER.warn("[FxLoader] 列举特效失败: {}", t.toString());
        }
        return out;
    }

    /** Handle a page request. op = list | select | read | save | delete. */
    public static JsonObject action(String op, JsonObject req)
    {
        JsonObject res = new JsonObject();

        try
        {
            switch (op)
            {
                case "list":
                    res.add("list", listJson());
                    break;
                case "select":
                {
                    String name = req.has("name") ? req.get("name").getAsString() : "none";
                    selected = ("none".equals(name) || name.isEmpty()) ? "none" : safeName(name);
                    applySelected();
                    res.add("list", listJson());
                    res.addProperty("selected", selected);
                    break;
                }
                case "read":
                {
                    String src = readSelected();
                    res.addProperty("source", src == null ? "" : src);
                    res.addProperty("name", selected);
                    JsonObject h = headerOf(src);
                    res.addProperty("title", h.get("name").getAsString());
                    res.addProperty("kind", h.get("kind").getAsString());
                    res.add("appliesTo", h.getAsJsonArray("appliesTo"));
                    break;
                }
                case "save":
                {
                    String name = safeName(req.has("name") ? req.get("name").getAsString() : selected);

                    if ("none".equals(name) || name.isEmpty()) throw new IllegalArgumentException("无效文件名");

                    String source = req.has("source") ? req.get("source").getAsString() : "";
                    Path target = fxDir().resolve(name);
                    Files.write(target, source.getBytes(StandardCharsets.UTF_8));
                    selected = name;
                    applySelected();
                    res.add("list", listJson());
                    res.addProperty("selected", selected);
                    break;
                }
                case "delete":
                {
                    String name = safeName(req.has("name") ? req.get("name").getAsString() : "");
                    Path target = fxDir().resolve(name);

                    if (Files.isRegularFile(target)) Files.delete(target);
                    if (name.equals(selected)) selected = "none";

                    applySelected();
                    res.add("list", listJson());
                    res.addProperty("selected", selected);
                    break;
                }
                default:
                    res.addProperty("error", "unknown fx op: " + op);
                    return res;
            }

            res.addProperty("ok", true);
        }
        catch (Throwable t)
        {
            res.addProperty("ok", false);
            res.addProperty("error", t.toString());
            BBSMod.LOGGER.warn("[FxLoader] 操作 {} 失败: {}", op, t.toString());
        }
        return res;
    }

    private static String readSelected() throws Exception
    {
        if ("none".equals(selected)) return null;
        Path file = fxDir().resolve(safeName(selected));

        if (!Files.isRegularFile(file)) return null;
        return new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
    }

    /** Strip path separators - names are flat files inside fx/. */
    private static String safeName(String name)
    {
        if (name == null) return BUNDLED;
        String n = name.replace('\\', '/');
        int slash = n.lastIndexOf('/');

        if (slash >= 0) n = n.substring(slash + 1);
        return n.replace("..", "_").trim();
    }
}
