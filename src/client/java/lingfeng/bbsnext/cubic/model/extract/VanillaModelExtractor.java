package lingfeng.bbsnext.cubic.model.extract;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import lingfeng.bbsnext.cubic.data.model.Model;
import lingfeng.bbsnext.cubic.data.model.ModelCube;
import lingfeng.bbsnext.cubic.data.model.ModelGroup;
import lingfeng.bbsnext.cubic.data.model.ModelUV;
import lingfeng.bbsnext.math.molang.MolangParser;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;

import java.io.Reader;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 自动扒原版模型 —— 读 {@code assets/<ns>/models/<path>.json} 并跟随 parent 链。
 *
 * <p>走 MC 自己的资源管理器（{@code Minecraft.getResourceManager()}），所以**材质包栈天然生效**：
 * 命中的就是当前启用的材质包那版，跟游戏里看到的一致。不需要自己实现包优先级。</p>
 *
 * <p>产出 BBS 自己的 {@link Model}：每个 {@code elements} 元素 → 一个 {@link ModelCube}
 * （盒式定义：origin/size + 六面 UV），贴图引用一并解析出来（{@code #all} → {@code minecraft:block/stone}）。</p>
 */
public class VanillaModelExtractor
{
    /** MC 模型坐标空间是 1/16 方块，uv 是 0-16 —— 都直接沿用 BBS 的像素语义。 */
    private static final float UNIT = 16F;

    /** 扒一个模型。失败（没这个模型 / 资源读不出来）返回 null。 */
    public static Model extract(Identifier modelId)
    {
        JsonObject merged = loadChain(modelId);

        if (merged == null)
        {
            return null;
        }

        Model model = new Model(new MolangParser());

        model.textureWidth = 16;
        model.textureHeight = 16;

        JsonArray size = merged.has("texture_size") ? merged.getAsJsonArray("texture_size") : null;

        if (size != null && size.size() >= 2)
        {
            model.textureWidth = size.get(0).getAsInt();
            model.textureHeight = size.get(1).getAsInt();
        }

        Map<String, String> textures = collectTextures(merged);

        ModelGroup group = new ModelGroup("model");

        JsonArray elements = merged.has("elements") ? merged.getAsJsonArray("elements") : null;

        if (elements != null)
        {
            for (JsonElement element : elements)
            {
                if (!element.isJsonObject())
                {
                    continue;
                }

                ModelCube cube = cubeFromElement(element.getAsJsonObject());

                if (cube != null)
                {
                    group.cubes.add(cube);
                }
            }
        }

        if (!group.cubes.isEmpty())
        {
            model.topGroups.add(group);
        }

        return model;
    }

    /**
     * 解析后的贴图列表（展开后的完整路径，如 {@code minecraft:textures/block/stone.png}）。
     * 与 {@link Model} 一起交给调用方写进定义文件 / 建 VAO。
     */
    public static List<String> extractTextures(Identifier modelId)
    {
        JsonObject merged = loadChain(modelId);
        List<String> out = new ArrayList<>();

        if (merged == null)
        {
            return out;
        }

        for (String path : collectTextures(merged).values())
        {
            if (!out.contains(path))
            {
                out.add(path);
            }
        }

        return out;
    }

    /* -------- json 读取与 parent 链 -------- */

    /** 跟随 parent 一路合并（子覆盖父）。 */
    private static JsonObject loadChain(Identifier modelId)
    {
        List<JsonObject> chain = new ArrayList<>();
        Identifier current = modelId;
        int guard = 0;

        while (current != null && guard++ < 32)
        {
            JsonObject json = readModel(current);

            if (json == null)
            {
                break;
            }

            chain.add(json);
            current = json.has("parent") ? resolveParent(json.get("parent").getAsString(), current) : null;
        }

        if (chain.isEmpty())
        {
            return null;
        }

        JsonObject merged = new JsonObject();

        /* 从最根部（最后一个）往上合 —— 子覆盖父 */
        for (int i = chain.size() - 1; i >= 0; i--)
        {
            merge(merged, chain.get(i));
        }

        return merged;
    }

    /** {@code "minecraft:item/handheld"} / {@code "item/handheld"} / {@code "block/cube_all"} 都要能解。 */
    private static Identifier resolveParent(String parent, Identifier child)
    {
        try
        {
            if (parent.indexOf(':') >= 0)
            {
                return Identifier.parse(parent);
            }

            return Identifier.fromNamespaceAndPath(child.getNamespace(), parent);
        }
        catch (Throwable ignored)
        {
            return null;
        }
    }

    private static JsonObject readModel(Identifier id)
    {
        try
        {
            Identifier file = Identifier.fromNamespaceAndPath(id.getNamespace(), "models/" + id.getPath() + ".json");
            Resource resource = Minecraft.getInstance().getResourceManager().getResource(file).orElse(null);

            if (resource == null)
            {
                return null;
            }

            try (Reader reader = resource.openAsReader())
            {
                JsonElement parsed = JsonParser.parseReader(reader);

                return parsed != null && parsed.isJsonObject() ? parsed.getAsJsonObject() : null;
            }
        }
        catch (Throwable ignored)
        {
            return null;
        }
    }

    /** MC 的合并规则：{@code textures} 按键覆盖；{@code elements} 子有就整块用子的；其余键子覆盖父。 */
    private static void merge(JsonObject target, JsonObject source)
    {
        for (Map.Entry<String, JsonElement> entry : source.entrySet())
        {
            String key = entry.getKey();

            if ("textures".equals(key) && entry.getValue().isJsonObject())
            {
                JsonObject into = target.has("textures") && target.get("textures").isJsonObject()
                    ? target.getAsJsonObject("textures") : new JsonObject();

                for (Map.Entry<String, JsonElement> texture : entry.getValue().getAsJsonObject().entrySet())
                {
                    into.add(texture.getKey(), texture.getValue());
                }

                target.add("textures", into);
                continue;
            }

            if ("elements".equals(key) && target.has("elements"))
            {
                /* 子已经定义了 elements —— 不再继承父的 */
                continue;
            }

            if ("parent".equals(key))
            {
                continue;
            }

            target.add(key, entry.getValue());
        }
    }

    /** {@code {"all": "minecraft:block/stone"}} → {@code {"all": "minecraft:textures/block/stone.png"}}。 */
    private static Map<String, String> collectTextures(JsonObject merged)
    {
        Map<String, String> out = new LinkedHashMap<>();

        if (!merged.has("textures") || !merged.get("textures").isJsonObject())
        {
            return out;
        }

        for (Map.Entry<String, JsonElement> entry : merged.getAsJsonObject("textures").entrySet())
        {
            String value = entry.getValue().getAsString();

            if (value == null || value.isEmpty() || value.charAt(0) == '#')
            {
                continue;
            }

            out.put(entry.getKey(), toTexturePath(value));
        }

        return out;
    }

    /** {@code minecraft:block/stone} → {@code minecraft:textures/block/stone.png}。 */
    public static String toTexturePath(String reference)
    {
        String namespace = "minecraft";
        String path = reference;

        int index = reference.indexOf(':');

        if (index >= 0)
        {
            namespace = reference.substring(0, index);
            path = reference.substring(index + 1);
        }

        if (!path.startsWith("textures/"))
        {
            path = "textures/" + path;
        }

        if (!path.endsWith(".png"))
        {
            path = path + ".png";
        }

        return namespace + ":" + path;
    }

    /* -------- element → cube -------- */

    private static ModelCube cubeFromElement(JsonObject element)
    {
        if (!element.has("from") || !element.has("to"))
        {
            return null;
        }

        JsonArray from = element.getAsJsonArray("from");
        JsonArray to = element.getAsJsonArray("to");

        ModelCube cube = new ModelCube();

        cube.origin.set(component(from, 0), component(from, 1), component(from, 2));
        cube.size.set(
            component(to, 0) - component(from, 0),
            component(to, 1) - component(from, 1),
            component(to, 2) - component(from, 2));

        JsonObject faces = element.has("faces") ? element.getAsJsonObject("faces") : null;

        if (faces != null)
        {
            for (Map.Entry<String, JsonElement> entry : faces.entrySet())
            {
                if (!entry.getValue().isJsonObject())
                {
                    continue;
                }

                ModelUV uv = uvOf(entry.getValue().getAsJsonObject(), entry.getKey(), from, to);

                switch (entry.getKey())
                {
                    case "north" -> cube.front = uv;
                    case "south" -> cube.back = uv;
                    case "west" -> cube.left = uv;
                    case "east" -> cube.right = uv;
                    case "up" -> cube.top = uv;
                    case "down" -> cube.bottom = uv;
                    default -> { }
                }
            }
        }

        /* 缺的面补上默认 UV —— 渲染器遇到 null 面可能整个 cube 都不画 */
        if (cube.front == null) cube.front = ModelUV.fromXY(0, 0, cube.size.z, cube.size.y);
        if (cube.back == null) cube.back = ModelUV.fromXY(0, 0, cube.size.z, cube.size.y);
        if (cube.left == null) cube.left = ModelUV.fromXY(0, 0, cube.size.z, cube.size.y);
        if (cube.right == null) cube.right = ModelUV.fromXY(0, 0, cube.size.z, cube.size.y);
        if (cube.top == null) cube.top = ModelUV.fromXY(0, 0, cube.size.x, cube.size.z);
        if (cube.bottom == null) cube.bottom = ModelUV.fromXY(0, 0, cube.size.x, cube.size.z);

        return cube;
    }

    private static ModelUV uvOf(JsonObject face, String name, JsonArray from, JsonArray to)
    {
        if (!face.has("uv"))
        {
            return null;
        }

        JsonArray uv = face.getAsJsonArray("uv");

        if (uv == null || uv.size() < 4)
        {
            return null;
        }

        return ModelUV.fromXY(uv.get(0).getAsFloat(), uv.get(1).getAsFloat(),
            uv.get(2).getAsFloat(), uv.get(3).getAsFloat());
    }

    private static float component(JsonArray array, int index)
    {
        return array != null && array.size() > index ? array.get(index).getAsFloat() : 0F;
    }

    /** 1/16 方块 → 方块单位（BBS 的立方体与顶点都用方块单位）。 */
    public static float toBlocks(float pixels)
    {
        return pixels / UNIT;
    }
}
