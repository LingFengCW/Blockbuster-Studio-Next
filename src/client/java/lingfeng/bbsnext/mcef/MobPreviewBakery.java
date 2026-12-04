package lingfeng.bbsnext.mcef;

import com.google.gson.JsonArray;
import com.mojang.blaze3d.vertex.PoseStack;
import lingfeng.bbsnext.BBSMod;
import lingfeng.bbsnext.client.PipGeometry;
import lingfeng.bbsnext.forms.forms.MobForm;
import lingfeng.bbsnext.forms.renderers.MobFormRenderer;
import lingfeng.bbsnext.resources.Link;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.io.InputStream;
import java.lang.reflect.Field;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import java.util.WeakHashMap;

/**
 * MobForm（原版实体 / 玩家角色）→ GLR3 预览网格烘焙器。
 *
 * <p>背景：{@code EditorBridge.pushWebglModels} 原先只烘焙 {@code ModelForm}
 * （自定义/Blockbench 模型），玩家皮肤角色与原版生物在编辑器 3D 预览里是空的
 * （"模型不渲染"）。本类把 MobForm 走同一条 {@code visit} 几何管线烘成扁平 quad
 * 数组，产出的 entry 与 ModelForm 完全同构，页面侧零改动。</p>
 *
 * <p>全部使用 MC 26.2 公开 API（字节码实证，无私有字段依赖）：</p>
 * <ul>
 *   <li>实体创建复用 {@link MobFormRenderer#ensureEntity()} —— 与游戏内渲染同一条
 *       路径（morph 组 / EntityType.create / factory 兜底 / RemotePlayer 玩家兜底）；</li>
 *   <li>{@code EntityRenderDispatcher.getRenderer(entity)} → {@link LivingEntityRenderer}
 *       的 {@code getModel() / createRenderState() / extractRenderState() / setupAnim()}；</li>
 *   <li>纹理：{@code getTextureLocation(LivingEntityRenderState)}（26.2 签名收 render
 *       state，不收 entity）；玩家按 slim 回落默认皮肤 wide/steve、slim/alex；</li>
 *   <li>几何：{@code ModelPart.visit(PoseStack, Visitor)} 全树遍历，visit 内部
 *       pushPose → translateAndRotate，Visitor 收到当前 {@code PoseStack.Pose}
 *       （26.2 字节码实证）；顶点经 {@code worldX/Y/Z}（= 模型坐标 ×16，
 *       SCALE_FACTOR=16 实证）后由 pose 矩阵变换，与 vanilla GUI extents 同范式。</li>
 * </ul>
 *
 * <p>坐标系（与 {@code VanillaEntityModelExtractor} 同一套 26.2 实证约定）：</p>
 * <ul>
 *   <li>MC 实体模型空间：像素、y <b>向下</b>、脚底 y=24（渲染时整体下移 24px 落地）；</li>
 *   <li>BBS cubic：方块单位、y <b>向上</b>、脚底 0（{@code ModelQuad.generateQuads}
 *       的 origin/16 约定，GLR3 按 ms=WEBGL_HSCALE 统一缩放）；</li>
 *   <li>换算：{@code (x/16, (24-y)/16, z/16)}；y 镜像会翻转绕组，逐多边形反转顶点序抵消。</li>
 * </ul>
 *
 * <p>UV：顶点自带 {@code u()/v()}（26.2 已归一化 0..1，与 {@code ModelQuad} 的
 * {@code uv × 1/textureWidth} 同约定），直接透传。</p>
 */
public final class MobPreviewBakery
{
    /** MC 实体模型空间脚底高度（像素）。渲染时整体下移 24px 让 y=24 落地。 */
    private static final float GROUND_PX = 24F;

    /** 每个 MobForm 复用一个 MobFormRenderer（内部按 id/nbt/slim 缓存实体，避免每次推送都新建）。 */
    private static final Map<MobForm, MobFormRenderer> RENDERERS = new WeakHashMap<>();

    /** 纹理解析结果缓存（资源包栈内不变；封顶防泄漏）。 */
    private static final Map<Identifier, String> TEXTURE_URLS = new HashMap<>();

    private MobPreviewBakery() {}

    /** 烘焙结果：扁平 quad 数组（20 浮点/quad：x,y,z,u,v）+ 纹理 data URL。 */
    public static final class BakedMesh
    {
        public final JsonArray quads;
        public final String texture;

        public BakedMesh(JsonArray quads, String texture)
        {
            this.quads = quads;
            this.texture = texture;
        }
    }

    /**
     * 把一个 MobForm 烘成预览网格。
     *
     * @return 成功时返回网格；实体创建失败、渲染器不是 LivingEntityRenderer、
     *         模型遍历不出几何时返回 {@code null}（调用方跳过该角色，不炸不糊）
     */
    public static BakedMesh bake(MobForm form)
    {
        if (form == null)
        {
            return null;
        }

        try
        {
            net.minecraft.world.entity.Entity entity = entityFor(form);

            if (!(entity instanceof net.minecraft.world.entity.LivingEntity living))
            {
                return null;
            }

            LivingEntityRenderer renderer = rendererFor(entity);

            if (renderer == null)
            {
                return null;
            }

            EntityModel model = renderer.getModel();

            if (model == null)
            {
                return null;
            }

            /* raw 接收者下 createRenderState() 擦除为 EntityRenderer 的签名
             * （返回 EntityRenderState）；每个 LivingEntityRenderer 运行时创建的都是
             * LivingEntityRenderState 子类，向下转型安全（extractRenderState /
             * getTextureLocation 在 26.2 都收 LivingEntityRenderState）。 */
            LivingEntityRenderState state = (LivingEntityRenderState) renderer.createRenderState();

            renderer.extractRenderState(living, state, 0F);
            model.setupAnim(state);

            JsonArray quads = new JsonArray();

            collectQuads(model, quads);

            if (quads.isEmpty())
            {
                PipGeometry.debug("mobPreview", "no geometry collected for " + form.mobID.get());

                return null;
            }

            return new BakedMesh(quads, textureFor(form, renderer, state));
        }
        catch (Exception e)
        {
            PipGeometry.debug("mobPreview", "bake failed for " + form.mobID.get() + ": " + e.getMessage());

            return null;
        }
    }

    /** 复用 MobFormRenderer 的实体创建/缓存逻辑（morph 组首个、factory 兜底、玩家 RemotePlayer）。 */
    private static net.minecraft.world.entity.Entity entityFor(MobForm form)
    {
        if (Minecraft.getInstance().level == null)
        {
            return null;
        }

        MobFormRenderer renderer = RENDERERS.get(form);

        if (renderer == null)
        {
            renderer = new MobFormRenderer(form);

            RENDERERS.put(form, renderer);
        }

        renderer.ensureEntity();

        return renderer.getEntity();
    }

    private static LivingEntityRenderer rendererFor(net.minecraft.world.entity.Entity entity)
    {
        try
        {
            var candidate = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(entity);

            return candidate instanceof LivingEntityRenderer living ? living : null;
        }
        catch (Exception e)
        {
            PipGeometry.debug("mobPreview", "renderer lookup failed: " + e.getMessage());

            return null;
        }
    }

    /** 模型全树 → 扁平 quads。根部件用 ModelPart 字段反射拿（与 MobFormRenderer.getBones 同范式）。 */
    private static void collectQuads(EntityModel model, JsonArray quads)
    {
        Set<Field> fields = new HashSet<>();
        Class<?> aClass = model.getClass();

        while (aClass != Object.class)
        {
            Collections.addAll(fields, aClass.getDeclaredFields());

            aClass = aClass.getSuperclass();
        }

        Vector3f scratch = new Vector3f();

        for (Field field : fields)
        {
            if (field.getType() != ModelPart.class)
            {
                continue;
            }

            try
            {
                field.setAccessible(true);

                ModelPart part = (ModelPart) field.get(model);

                if (part != null)
                {
                    part.visit(new PoseStack(), (pose, path, index, cube) -> emitCube(cube, pose.pose(), scratch, quads));
                }
            }
            catch (Exception e)
            {
                PipGeometry.debug("mobPreview", "root part \"" + field.getName() + "\" unreadable: " + e.getMessage());
            }
        }
    }

    /**
     * 一个 cube 的全部多边形 → quads。
     *
     * <p>顶点序逐多边形反转：{@code (24-y)/16} 的 y 镜像（det=-1）会翻转绕组，
     * 反转后外法线仍朝外，GLR3 逐面重算法线不受影响。</p>
     */
    private static void emitCube(ModelPart.Cube cube, Matrix4f matrix, Vector3f scratch, JsonArray quads)
    {
        for (ModelPart.Polygon polygon : cube.polygons)
        {
            ModelPart.Vertex[] vertices = polygon.vertices();

            for (int i = vertices.length - 1; i >= 0; i--)
            {
                ModelPart.Vertex vertex = vertices[i];

                scratch.set(vertex.worldX(), vertex.worldY(), vertex.worldZ());
                matrix.transformPosition(scratch);

                quads.add(scratch.x / 16F);
                quads.add((GROUND_PX - scratch.y) / 16F);
                quads.add(scratch.z / 16F);
                quads.add(vertex.u());
                quads.add(vertex.v());
            }
        }
    }

    /**
     * 纹理解析：角色自带贴图 Link 优先；否则玩家按 slim 取默认皮肤，生物取
     * {@code getTextureLocation(state)}。都拿不到就返回空串（页面显示无贴图白模）。
     */
    private static String textureFor(MobForm form, LivingEntityRenderer renderer, LivingEntityRenderState state)
    {
        Link link = form.texture.get();

        if (link != null)
        {
            String url = linkDataUrl(link);

            if (!url.isEmpty())
            {
                return url;
            }
        }

        Identifier id = null;

        if (form.isPlayer())
        {
            id = Identifier.parse("minecraft:textures/entity/player/" + (form.slim.get() ? "slim/alex.png" : "wide/steve.png"));
        }
        else
        {
            try
            {
                id = renderer.getTextureLocation(state);
            }
            catch (Exception e)
            {
                PipGeometry.debug("mobPreview", "texture location failed for " + form.mobID.get() + ": " + e.getMessage());
            }
        }

        return id == null ? "" : resourceDataUrl(id);
    }

    private static String linkDataUrl(Link link)
    {
        if (link == null)
        {
            return "";
        }

        try (InputStream in = BBSMod.getProvider().getAsset(link))
        {
            if (in == null)
            {
                return "";
            }

            return "data:image/png;base64," + Base64.getEncoder().encodeToString(in.readAllBytes());
        }
        catch (Exception e)
        {
            return "";
        }
    }

    private static String resourceDataUrl(Identifier id)
    {
        String cached = TEXTURE_URLS.get(id);

        if (cached != null)
        {
            return cached;
        }

        String url = "";

        try
        {
            Resource resource = Minecraft.getInstance().getResourceManager().getResource(id).orElse(null);

            if (resource != null)
            {
                url = "data:image/png;base64," + Base64.getEncoder().encodeToString(resource.open().readAllBytes());
            }
            else
            {
                PipGeometry.debug("mobPreview", "texture resource missing: " + id);
            }
        }
        catch (Exception e)
        {
            PipGeometry.debug("mobPreview", "texture read failed: " + id + " (" + e.getMessage() + ")");
        }

        if (TEXTURE_URLS.size() > 64)
        {
            TEXTURE_URLS.clear();
        }

        TEXTURE_URLS.put(id, url);

        return url;
    }
}
