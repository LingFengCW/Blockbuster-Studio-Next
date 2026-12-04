package lingfeng.bbsnext.cubic.model.extract;

import com.mojang.blaze3d.vertex.PoseStack;

import lingfeng.bbsnext.BBSMod;
import lingfeng.bbsnext.BBSModClient;
import lingfeng.bbsnext.cubic.data.model.Model;
import lingfeng.bbsnext.cubic.data.model.ModelCube;
import lingfeng.bbsnext.cubic.data.model.ModelGroup;
import lingfeng.bbsnext.data.DataToString;
import lingfeng.bbsnext.data.types.MapType;
import lingfeng.bbsnext.math.molang.MolangParser;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.LayerDefinitions;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;

import org.joml.Vector2f;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 原版<b>实体</b>模型 → BBS cubic 模型转换器（泠沨定稿：原版模型扒出来做预设）。
 *
 * <p>{@link VanillaModelExtractor} 只能扒方块/物品的 JSON 模型；实体模型是硬编码的
 * Java 类，这里走另一条路：{@link LayerDefinitions#createRoots()} 拿到 layer 的
 * {@link LayerDefinition}，双树并走 ——</p>
 * <ul>
 *   <li><b>builder 树</b>（{@link PartDefinition}）提供<b>部件名字与父子层次</b>
 *       （{@link PartDefinition#getChildren()}）；LayerDefinition 不暴露 mesh，
 *       借 {@code apply(MeshTransformer)} 的函数式参数把 builder 树带出来（纯读不改状态），
 *       免去为一个字段加 accessor mixin；</li>
 *   <li><b>baked 树</b>（{@link LayerDefinition#bakeRoot()} 的 {@link ModelPart}）提供
 *       <b>几何与姿势</b>：pose 是 public 字段；cubes 虽 private，但
 *       {@link ModelPart#visit(PoseStack, ModelPart.Visitor)} 按 {@code partPath}
 *       （{@code ""}/{@code "head"}/{@code "head/nose"}）把全树 cube 带出来。</li>
 * </ul>
 *
 * <p>坐标系（重要，改符号前先读这段）：</p>
 * <ul>
 *   <li>MC 实体模型空间：单位 1/16 方块（像素），y <b>向下</b>，y=24 是地面
 *       （EntityModel 渲染时整体下移 24px 让 y=24 落地）；</li>
 *   <li>BBS cubic：单位也是像素（{@code generateQuads} 内部 /16），但 y <b>向上</b>，
 *       脚底在 0；</li>
 *   <li>换算：{@code y_bbs = 24 - y_mc}；cube 翻转后 origin 取原来的 max-y 角；
 *       x/z 不翻（若游戏里看到镜像/朝向反，改这里的符号即可，数据管线不变）。</li>
 * </ul>
 *
 * <p>cube 字段语义（26.2 实证，改前再读 ModelPart.Cube 构造器）：</p>
 * <ul>
 *   <li>public {@code minX..maxZ} 是<b>原始几何（不含 grow）</b>，且 mirror 的 x 轴
 *       互换已烘焙进去（范围不变，无需再处理）；</li>
 *   <li>grow 只烘焙进 {@code polygons} 顶点 → 从顶点范围反推回
 *       {@link ModelCube#inflate}（实体模型的 CubeDeformation 三轴等值，取 max 无害）；</li>
 *   <li>texOffs 已除以贴图尺寸烘进顶点 UV（u,v ∈ [0,1]）→ 六面全可见时
 *       {@code texOffs = (round(min_u * texW), round(min_v * texH))}（mirror 只交换顶点
 *       顺序，不改变 UV 值集合）；部分可见面（vanilla 实体模型基本不用）时 min 会偏，
 *       第一版接受。</li>
 * </ul>
 *
 * <p>UV：直接喂 {@link ModelCube#setupBoxUV(Vector2f, boolean)}（与 MC 盒式 UV 同语义，
 * boxUV = Cube 的 texOffs）。mirror 第一版按 false —— 镜像部件表现为对称面贴图互换，
 * 对称材质无感，后续有需要再从顶点顺序检测。</p>
 *
 * <p>落盘：{@code assets/models/presets/<name>/model.bbs.json}（CubicLoader 格式，
 * Model.toData）+ {@code assets/models/presets/<name>/model.png}（从当前资源包栈的
 * {@code textures/entity/...} 读字节，材质包生效）。模型 id = {@code presets/<name>}，
 * ModelForm.model 直接填它。</p>
 */
public class VanillaEntityModelExtractor
{
    /** 预设表：名字 → layer + 实体贴图路径（entity 贴图布局）+ 贴图尺寸（与 layer create 一致）。 */
    private static final Map<String, Entry> PRESETS = new LinkedHashMap<>();

    static
    {
        PRESETS.put("zombie", new Entry(ModelLayers.ZOMBIE, "textures/entity/zombie/zombie.png", 64, 64));
        PRESETS.put("skeleton", new Entry(ModelLayers.SKELETON, "textures/entity/skeleton/skeleton.png", 64, 32));
        PRESETS.put("creeper", new Entry(ModelLayers.CREEPER, "textures/entity/creeper/creeper.png", 64, 32));
        PRESETS.put("pig", new Entry(ModelLayers.PIG, "textures/entity/pig/pig.png", 64, 32));
        PRESETS.put("cow", new Entry(ModelLayers.COW, "textures/entity/cow/cow.png", 64, 32));
        PRESETS.put("sheep", new Entry(ModelLayers.SHEEP, "textures/entity/sheep/sheep.png", 64, 32));
        PRESETS.put("chicken", new Entry(ModelLayers.CHICKEN, "textures/entity/chicken/chicken.png", 64, 32));
        PRESETS.put("villager", new Entry(ModelLayers.VILLAGER, "textures/entity/villager/villager.png", 64, 64));
        PRESETS.put("iron_golem", new Entry(ModelLayers.IRON_GOLEM, "textures/entity/iron_golem/iron_golem.png", 128, 128));
        PRESETS.put("enderman", new Entry(ModelLayers.ENDERMAN, "textures/entity/enderman/enderman.png", 64, 32));
    }

    public static List<String> presetNames()
    {
        return new ArrayList<>(PRESETS.keySet());
    }

    /**
     * 补齐缺失的预设（在首个 client tick、资源包栈就绪后调用）。
     *
     * <p><b>存在即跳过</b>：预设落在用户资产目录，可能被编辑过，绝不覆盖；
     * extract 内部已捕获异常，单个失败不影响其余。</p>
     */
    public static void ensurePresets()
    {
        for (String name : PRESETS.keySet())
        {
            File marker = new File(BBSMod.getAssetsPath("models"), "presets/" + name + "/model.bbs.json");

            if (marker.isFile())
            {
                continue;
            }

            if (extract(name))
            {
                BBSModClient.LOGGER.info("Extracted vanilla model preset: " + name);
                ensureActorDefinition(name);
            }
        }
    }

    /**
     * 把扒出来的模型注册成角色定义（.bsa），让素材箱里直接出现「僵尸/铁傀儡…」预设。
     *
     * <p>模型文件已经在 {@code assets/models/presets/<name>}，这里只补一份
     * {@code <game>/bbs-n/act/<name>.bsa}：kind=plugin，model={@code presets/<name>}。
     * 存在即跳过——用户改名/调过挂点的角色定义绝不被覆盖。命名用中文可读名，
     * 但 id 是稳定绝对 id，改显示名不破坏引用。</p>
     */
    private static void ensureActorDefinition(String name)
    {
        try
        {
            File actDir = BBSMod.getActFolder();
            /* 文件名规则与 ActorLibrary.fileNameFor 一致：显示名里的空格→下划线。 */
            File marker = new File(actDir, ("原版-" + name.replace('_', ' ')).replaceAll("[^\\w\\-一-龥]", "_") + ".bsa");

            if (marker.isFile())
            {
                return;
            }
            if (!actDir.isDirectory() && !actDir.mkdirs())
            {
                return;
            }

            lingfeng.bbsnext.actors.ActorDefinition def = new lingfeng.bbsnext.actors.ActorDefinition();
            def.name = "原版-" + name.replace('_', ' ');
            def.kind = lingfeng.bbsnext.actors.ActorDefinition.KIND_PLUGIN;
            def.model = "presets/" + name;
            def.author = "BBS NEXT 内置提取";
            def.appearanceType = lingfeng.bbsnext.actors.ActorDefinition.APPEARANCE_TEXTURED;
            def.ensureId();

            /* 默认主手挂点：模型有右臂骨骼时物品才会跟手。无骨骼的模型也能用（忽略这条）。 */
            lingfeng.bbsnext.data.types.MapType slot = new lingfeng.bbsnext.data.types.MapType();
            slot.put("group", new lingfeng.bbsnext.data.types.StringType("rightArm"));
            lingfeng.bbsnext.data.types.MapType transform = new lingfeng.bbsnext.data.types.MapType();
            transform.put("t", lingfeng.bbsnext.data.DataStorageUtils.vector3fToData(
                new org.joml.Vector3f(0F, 0F, 0F)));
            transform.put("r", lingfeng.bbsnext.data.DataStorageUtils.vector3fToData(
                new org.joml.Vector3f(0F, 0F, 0F)));
            transform.put("s", lingfeng.bbsnext.data.DataStorageUtils.vector3fToData(
                new org.joml.Vector3f(1F, 1F, 1F)));
            slot.put("transform", transform);
            lingfeng.bbsnext.data.types.ListType slots = new lingfeng.bbsnext.data.types.ListType();
            slots.add(slot);
            def.config.put("items_main", slots);

            lingfeng.bbsnext.actors.ActorLibrary.save(def);
            BBSModClient.LOGGER.info("Registered vanilla actor preset: " + def.name);
        }
        catch (Throwable t)
        {
            BBSModClient.LOGGER.warn("Failed to register actor preset for " + name, t);
        }
    }

    /**
     * 扒一个预设并落盘。
     *
     * @return true = 落盘成功（bbs.json + png 任一写出即算，png 缺失只告警）
     */
    public static boolean extract(String name)
    {
        Entry entry = PRESETS.get(name);

        if (entry == null)
        {
            return false;
        }

        LayerDefinition layer = LayerDefinitions.createRoots().get(entry.layer);

        if (layer == null)
        {
            BBSModClient.LOGGER.warn("Preset \"" + name + "\" layer is not registered: " + entry.layer);

            return false;
        }

        return extract(layer, name, entry);
    }

    /** 核心转换：拿 builder 树 + 烤 baked 树 → 翻译 → 写 presets/<name>/ 目录。 */
    public static boolean extract(LayerDefinition layer, String name, Entry entry)
    {
        Model model;

        try
        {
            model = convert(layer, entry.textureWidth, entry.textureHeight);
        }
        catch (Exception e)
        {
            BBSModClient.LOGGER.warn("Failed to convert vanilla model layer for preset \"" + name + "\": " + e);

            return false;
        }

        File dir = new File(BBSMod.getAssetsPath("models"), "presets/" + name);

        try
        {
            /* model.bbs.json：CubicLoader 期待的 { "model": Model.toData() } 结构 */
            MapType root = new MapType();

            root.put("model", model.toData());

            dir.mkdirs();
            Files.write(new File(dir, "model.bbs.json").toPath(),
                DataToString.toString(root).getBytes(StandardCharsets.UTF_8));
        }
        catch (Exception e)
        {
            BBSModClient.LOGGER.warn("Failed to write preset model \"" + name + "\": " + e);

            return false;
        }

        /* 贴图：从资源包栈抠原版实体贴图字节，落到同目录 model.png（CubicModelBakery 约定名） */
        try
        {
            Identifier textureId = Identifier.parse("minecraft:" + entry.texturePath);
            Resource resource = Minecraft.getInstance().getResourceManager().getResource(textureId).orElse(null);

            if (resource != null)
            {
                Files.write(new File(dir, "model.png").toPath(), resource.open().readAllBytes());
            }
            else
            {
                BBSModClient.LOGGER.warn("Preset \"" + name + "\" texture not found: " + textureId);
            }
        }
        catch (Exception e)
        {
            BBSModClient.LOGGER.warn("Failed to write preset texture \"" + name + "\": " + e);
        }

        return true;
    }

    /* ----------------------- 双树 → Model ----------------------- */

    /** MC 实体模型空间 y=24 是地面（见类注释），翻转基准。 */
    private static final float GROUND_Y = 24F;

    private static Model convert(LayerDefinition layer, int texW, int texH)
    {
        /* LayerDefinition 不暴露 mesh：借 apply(MeshTransformer) 的函数式参数把
           builder 树带出来（IDENTITY 语义，纯读），见类注释 */
        final MeshDefinition[] caught = new MeshDefinition[1];

        layer.apply(mesh ->
        {
            caught[0] = mesh;

            return mesh;
        });

        ModelPart rootPart = layer.bakeRoot();

        /* 一次 visit 收集全树 cubes：path "" = 根，"head" = 子，"head/nose" = 孙 */
        Map<String, List<ModelPart.Cube>> cubesByPath = new LinkedHashMap<>();

        rootPart.visit(new PoseStack(), (pose, path, index, cube) ->
            cubesByPath.computeIfAbsent(path, k -> new ArrayList<>()).add(cube));

        Model model = new Model(new MolangParser());

        model.textureWidth = texW;
        model.textureHeight = texH;

        convertPart(caught[0].getRoot(), rootPart, "model", "", model, model.topGroups, cubesByPath, texW, texH);

        model.initialize();

        return model;
    }

    /** builder 树给层次与名字，baked 树给 pose（public 字段，bakeRoot 已 loadPose）。 */
    private static void convertPart(PartDefinition def, ModelPart part, String name, String path, Model model, List<ModelGroup> sink, Map<String, List<ModelPart.Cube>> cubesByPath, int texW, int texH)
    {
        ModelGroup group = new ModelGroup(name);

        group.owner = model;

        /* pivot：y 翻转（24 - y），x/z 原样 */
        group.initial.translate.set(part.x, GROUND_Y - part.y, part.z);

        /* 默认姿势的旋转：MC 弧度原样带过去（朝向若有出入，游戏里看一眼再定符号） */
        group.initial.rotate.set(part.xRot, part.yRot, part.zRot);

        for (ModelPart.Cube cube : cubesByPath.getOrDefault(path, List.of()))
        {
            group.cubes.add(convertCube(cube, texW, texH));
        }

        sink.add(group);

        /* builder 树与 baked 树同源（bakeRoot 就烤这棵树），名字必能命中 */
        for (Map.Entry<String, PartDefinition> e : def.getChildren())
        {
            String childName = e.getKey();
            String childPath = path.isEmpty() ? childName : path + "/" + childName;

            convertPart(e.getValue(), part.getChild(childName), childName, childPath, model, group.children, cubesByPath, texW, texH);
        }
    }

    private static ModelCube convertCube(ModelPart.Cube cube, int texW, int texH)
    {
        float x0 = cube.minX;
        float y0 = cube.minY;
        float z0 = cube.minZ;
        float w = cube.maxX - cube.minX;
        float h = cube.maxY - cube.minY;
        float d = cube.maxZ - cube.minZ;

        ModelCube bc = new ModelCube();

        /* MC cube origin 是 min 角（x, y, z，y 向下）；翻转 y 后 min 角 = 24 - (y0 + h)。
           minX..maxX 不含 grow、mirror 的 x 互换已烘焙（见类注释），直接用 */
        bc.origin.set(x0, GROUND_Y - (y0 + h), z0);
        bc.size.set(w, h, d);
        bc.pivot.set(0F, 0F, 0F);

        /* grow 只烘进 polygons 顶点 → 顶点范围比 min/max 大出的部分就是 grow（三轴取 max） */
        float minU = Float.MAX_VALUE;
        float minV = Float.MAX_VALUE;
        float minX = Float.MAX_VALUE;
        float minY = Float.MAX_VALUE;
        float minZ = Float.MAX_VALUE;

        for (ModelPart.Polygon polygon : cube.polygons)
        {
            for (ModelPart.Vertex vertex : polygon.vertices())
            {
                minU = Math.min(minU, vertex.u());
                minV = Math.min(minV, vertex.v());
                minX = Math.min(minX, vertex.x());
                minY = Math.min(minY, vertex.y());
                minZ = Math.min(minZ, vertex.z());
            }
        }

        if (cube.polygons.length > 0)
        {
            bc.inflate = Math.max(0F, Math.max(cube.minX - minX, Math.max(cube.minY - minY, cube.minZ - minZ)));
        }

        /* texOffs 反推：MC 把 texOffs 除以贴图尺寸烘进顶点 UV（六面全可见时 min_u/min_v
           即 texOffs 原点，见类注释）；mirror 第一版固定 false */
        bc.setupBoxUV(new Vector2f(Math.round(minU * texW), Math.round(minV * texH)), false);
        bc.generateQuads(texW, texH);

        return bc;
    }

    /** 一个预设条目：layer + 贴图路径 + 贴图尺寸。 */
    public static final class Entry
    {
        public final ModelLayerLocation layer;
        public final String texturePath;
        public final int textureWidth;
        public final int textureHeight;

        public Entry(ModelLayerLocation layer, String texturePath, int textureWidth, int textureHeight)
        {
            this.layer = layer;
            this.texturePath = texturePath;
            this.textureWidth = textureWidth;
            this.textureHeight = textureHeight;
        }
    }
}
