package lingfeng.bbsnext.mcef;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import lingfeng.bbsnext.BBSMod;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * 编辑器内建模工作台的磁盘服务。
 *
 * <p>模型放在 {@code assets/models/custom/<id>/}：
 * <ul>
 *   <li>{@code studio.json} — 工作台完整数据（组、父对象、方块、颜色、蒙版），
 *       始终保留原始几何，即使被蒙版遮住也不丢；</li>
 *   <li>{@code model.bbs.json} — 供 CubicModelBakery / WebGL 预览读取的编译产物，
 *       已经应用可见性与 3D 蒙版；</li>
 *   <li>{@code model.png} — 16×16 调色板，方块颜色写进 UV。</li>
 * </ul>
 * 这样「用新眼睛盖住旧眼睛」不会破坏原模型数据，随时能关掉蒙版还原。
 */
public final class ModelStudio
{
    private static final String ROOT = "models/custom/";
    private static final int PALETTE = 16;

    private static final int[] COLORS = {
        0xFFFFFFFF, 0xFFE85353, 0xFF57C95F, 0xFF5B8DEF,
        0xFFF2D05B, 0xFF20242B, 0xFF9AA3AF, 0xFFF08FBF,
        0xFFF29B4B, 0xFFAC77E8, 0xFF55D6D1, 0xFF8C6239,
        0xFFC7E356, 0xFFED6A3D, 0xFF6A86EF, 0xFF555555
    };

    private ModelStudio()
    {
    }

    private static JsonObject result(boolean ok, String message)
    {
        JsonObject out = new JsonObject();
        out.addProperty("ok", ok);
        out.addProperty("message", message == null ? "" : message);
        return out;
    }

    private static String safeId(String id)
    {
        if (id == null) return "";
        String s = id.trim().replace('\\', '/');
        int slash = s.lastIndexOf('/');
        if (slash >= 0) s = s.substring(slash + 1);
        return s.replaceAll("[^A-Za-z0-9_-]", "");
    }

    private static Path dir(String id)
    {
        return BBSMod.getAssetsPath(ROOT + safeId(id)).toPath();
    }

    private static JsonObject parse(Path file)
    {
        try
        {
            if (!Files.isRegularFile(file)) return null;
            String text = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
            if (text.trim().isEmpty()) return null;
            return JsonParser.parseString(text).getAsJsonObject();
        }
        catch (Throwable ignored)
        {
            return null;
        }
    }

    private static void writeAtomic(Path file, String text) throws IOException
    {
        Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
        Files.createDirectories(file.getParent());
        Files.write(tmp, text.getBytes(StandardCharsets.UTF_8));
        Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    }

    /** 列出所有可编辑模型；内置预设只读，列在Builtin里由前端单独处理。 */
    public static JsonObject list()
    {
        JsonArray models = new JsonArray();
        Path root = BBSMod.getAssetsPath(ROOT).toPath();

        if (Files.isDirectory(root))
        {
            try (java.util.stream.Stream<Path> stream = Files.list(root))
            {
                stream.filter(Files::isDirectory).sorted().forEach(p ->
                {
                    JsonObject item = new JsonObject();
                    String id = p.getFileName().toString();
                    item.addProperty("id", id);
                    item.addProperty("editable", Files.isRegularFile(p.resolve("studio.json")));
                    models.add(item);
                });
            }
            catch (Throwable ignored)
            {
            }
        }

        JsonObject out = result(true, "");
        out.add("models", models);
        return out;
    }

    /** 读取工作台数据；老模型没有 studio.json 时从编译文件导入。 */
    public static JsonObject read(String id)
    {
        String sid = safeId(id);
        if (sid.isEmpty()) return result(false, "模型名不合法");

        JsonObject studio = parse(dir(sid).resolve("studio.json"));
        if (studio == null)
        {
            JsonObject compiled = parse(dir(sid).resolve("model.bbs.json"));
            if (compiled == null) return result(false, "找不到模型 " + sid);
            studio = importCompiled(sid, compiled);
        }

        JsonObject out = result(true, "");
        out.add("model", studio);
        return out;
    }

    private static JsonObject importCompiled(String id, JsonObject compiled)
    {
        JsonObject model = new JsonObject();
        model.addProperty("id", id);
        model.addProperty("name", id);
        JsonArray tw = compiled.getAsJsonArray("texture");
        model.addProperty("tw", tw != null && tw.size() > 0 ? tw.get(0).getAsInt() : 16);
        model.addProperty("th", tw != null && tw.size() > 1 ? tw.get(1).getAsInt() : 16);

        JsonArray groups = new JsonArray();
        JsonObject gsrc = compiled.getAsJsonObject("groups");
        if (gsrc != null)
        {
            for (String key : gsrc.keySet())
            {
                JsonObject src = gsrc.getAsJsonObject(key);
                JsonObject group = new JsonObject();
                group.addProperty("id", key);
                group.addProperty("parent", hasString(src, "parent") ? src.get("parent").getAsString() : "");
                group.addProperty("visible", true);
                group.add("origin", vec(src.getAsJsonArray("origin")));
                group.add("rotate", vec(src.getAsJsonArray("rotate")));
                JsonArray cubes = new JsonArray();
                JsonArray csrc = src.getAsJsonArray("cubes");
                if (csrc != null)
                {
                    for (JsonElement e : csrc)
                    {
                        if (!e.isJsonObject()) continue;
                        JsonObject c = e.getAsJsonObject();
                        JsonObject cube = new JsonObject();
                        cube.add("from", vec(c.getAsJsonArray("from")));
                        cube.add("size", vec(c.getAsJsonArray("size")));
                        cube.add("origin", vec(c.getAsJsonArray("origin")));
                        cube.add("rotate", vec(c.getAsJsonArray("rotate")));
                        cube.addProperty("color", colorOf(c));
                        cubes.add(cube);
                    }
                }
                group.add("cubes", cubes);
                groups.add(group);
            }
        }
        model.add("groups", groups);
        model.add("mask3d", new JsonArray());
        model.addProperty("mask2d", "");
        return model;
    }

    private static boolean hasString(JsonObject o, String key)
    {
        return o != null && o.has(key) && o.get(key).isJsonPrimitive() && o.get(key).getAsJsonPrimitive().isString();
    }

    private static JsonArray vec(JsonArray src)
    {
        JsonArray out = new JsonArray();
        for (int i = 0; i < 3; i++)
        {
            out.add(src != null && src.size() > i ? src.get(i).getAsFloat() : 0F);
        }
        return out;
    }

    private static int colorOf(JsonObject cube)
    {
        JsonObject uvs = cube.getAsJsonObject("uvs");
        JsonObject face = uvs != null ? uvs.getAsJsonObject("front") : null;
        JsonArray uv = face != null ? face.getAsJsonArray("front") : null;
        if (uv == null || uv.size() < 2) return 0;
        int x = Math.max(0, Math.min(PALETTE - 1, (int) Math.floor(uv.get(0).getAsFloat())));
        int y = Math.max(0, Math.min(PALETTE - 1, (int) Math.floor(uv.get(1).getAsFloat())));
        return y * PALETTE + x;
    }

    /**
     * 保存工作台数据，并编译出引擎可直接加载的模型。
     * data 形如 read() 返回的 model 对象，由页面维护组/父对象/方块/颜色/蒙版。
     */
    public static JsonObject save(String id, JsonObject data)
    {
        String sid = safeId(id);
        if (sid.isEmpty() || data == null) return result(false, "模型名或数据不合法");

        try
        {
            JsonObject model = data.deepCopy();
            model.addProperty("id", sid);
            if (!model.has("name") || model.get("name").isJsonNull()) model.addProperty("name", sid);

            Path folder = dir(sid);
            Files.createDirectories(folder);
            writeAtomic(folder.resolve("studio.json"), model.toString());
            writeAtomic(folder.resolve("model.bbs.json"), compile(model).toString());
            writePalette(folder.resolve("model.png"));
            return result(true, "已保存 " + sid);
        }
        catch (Throwable e)
        {
            return result(false, "保存失败：" + e.getMessage());
        }
    }

    /** 把工作台数据编译成 CubicLoader 格式；3D 蒙版在这里真正生效。 */
    private static JsonObject compile(JsonObject model)
    {
        JsonObject out = new JsonObject();
        JsonArray tw = new JsonArray();
        tw.add(PALETTE);
        tw.add(PALETTE);
        out.add("texture", tw);

        JsonObject groups = new JsonObject();
        JsonArray srcGroups = model.getAsJsonArray("groups");

        // 3D 蒙版：[{source:组ID, target:组ID}] —— target 的几何从编译产物里摘掉，
        // source 的几何顶上来。studio.json 里两边都还在，关掉蒙版即还原。
        List<String> hidden = new ArrayList<>();
        JsonArray masks = model.getAsJsonArray("mask3d");
        if (masks != null)
        {
            for (JsonElement e : masks)
            {
                if (!e.isJsonObject()) continue;
                JsonObject m = e.getAsJsonObject();
                if (hasString(m, "target")) hidden.add(m.get("target").getAsString());
            }
        }

        if (srcGroups != null)
        {
            for (JsonElement e : srcGroups)
            {
                if (!e.isJsonObject()) continue;
                JsonObject g = e.getAsJsonObject();
                String gid = hasString(g, "id") ? g.get("id").getAsString() : "";
                if (gid.isEmpty()) continue;

                JsonObject compiled = new JsonObject();
                compiled.add("origin", vec(g.getAsJsonArray("origin")));
                compiled.add("rotate", vec(g.getAsJsonArray("rotate")));
                if (hasString(g, "parent") && !g.get("parent").getAsString().isEmpty())
                {
                    compiled.addProperty("parent", g.get("parent").getAsString());
                }

                boolean visible = !g.has("visible") || g.get("visible").getAsBoolean();
                JsonArray cubes = new JsonArray();
                if (visible && !hidden.contains(gid))
                {
                    JsonArray srcCubes = g.getAsJsonArray("cubes");
                    if (srcCubes != null)
                    {
                        for (JsonElement ce : srcCubes)
                        {
                            if (ce.isJsonObject()) cubes.add(compileCube(ce.getAsJsonObject()));
                        }
                    }
                }
                if (cubes.size() > 0) compiled.add("cubes", cubes);
                groups.add(gid, compiled);
            }
        }

        out.add("groups", groups);
        return out;
    }

    private static JsonObject compileCube(JsonObject c)
    {
        JsonObject cube = new JsonObject();
        cube.add("from", vec(c.getAsJsonArray("from")));
        cube.add("size", vec(c.getAsJsonArray("size")));
        cube.add("origin", vec(c.getAsJsonArray("origin")));
        JsonArray rot = vec(c.getAsJsonArray("rotate"));
        if (rot.get(0).getAsFloat() != 0 || rot.get(1).getAsFloat() != 0 || rot.get(2).getAsFloat() != 0)
        {
            cube.add("rotate", rot);
        }

        int color = 0;
        if (c.has("color") && c.get("color").isJsonPrimitive())
        {
            color = Math.max(0, Math.min(PALETTE * PALETTE - 1, c.get("color").getAsInt()));
        }
        int x = color % PALETTE;
        int y = color / PALETTE;
        JsonArray uv = new JsonArray();
        uv.add(x);
        uv.add(y);
        uv.add(x + 0.98F);
        uv.add(y + 0.98F);

        JsonObject uvs = new JsonObject();
        String[] faces = {"front", "back", "right", "left", "top", "bottom"};
        for (String face : faces)
        {
            JsonObject side = new JsonObject();
            side.add(face, uv.deepCopy());
            uvs.add(face, side);
        }
        cube.add("uvs", uvs);
        return cube;
    }

    private static void writePalette(Path file) throws IOException
    {
        BufferedImage img = new BufferedImage(PALETTE, PALETTE, BufferedImage.TYPE_INT_ARGB);
        for (int i = 0; i < COLORS.length; i++) img.setRGB(i % PALETTE, i / PALETTE, COLORS[i]);
        Files.createDirectories(file.getParent());
        ImageIO.write(img, "png", file.toFile());
    }

    public static JsonObject remove(String id)
    {
        String sid = safeId(id);
        if (sid.isEmpty()) return result(false, "模型名不合法");
        Path folder = dir(sid);
        try
        {
            if (Files.isDirectory(folder))
            {
                try (java.util.stream.Stream<Path> files = Files.list(folder))
                {
                    for (Path p : (Iterable<Path>) files::iterator) Files.deleteIfExists(p);
                }
                Files.deleteIfExists(folder);
            }
            return result(true, "已删除 " + sid);
        }
        catch (Throwable e)
        {
            return result(false, "删除失败：" + e.getMessage());
        }
    }
}
