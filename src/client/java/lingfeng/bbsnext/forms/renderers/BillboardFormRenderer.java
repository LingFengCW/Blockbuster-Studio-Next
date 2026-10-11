package lingfeng.bbsnext.forms.renderers;

import com.mojang.blaze3d.systems.RenderSystem;
import lingfeng.bbsnext.BBSModClient;
import lingfeng.bbsnext.client.BBSRendering;
import lingfeng.bbsnext.client.BBSShaders;
import lingfeng.bbsnext.forms.forms.BillboardForm;
import lingfeng.bbsnext.graphics.Draw;
import lingfeng.bbsnext.graphics.texture.Texture;
import lingfeng.bbsnext.resources.Link;
import lingfeng.bbsnext.ui.framework.UIContext;
import lingfeng.bbsnext.utils.MathUtils;
import lingfeng.bbsnext.utils.PoseStackUtils;
import lingfeng.bbsnext.utils.Quad;
import lingfeng.bbsnext.utils.colors.Color;
import lingfeng.bbsnext.utils.colors.Colors;
import lingfeng.bbsnext.utils.joml.Vectors;
import net.minecraft.client.Minecraft;
import lingfeng.bbsnext.client.ShaderProgram;
import net.minecraft.client.renderer.RenderPipelines;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.function.Supplier;

public class BillboardFormRenderer extends FormRenderer<BillboardForm>
{
    private static final Quad quad = new Quad();
    private static final Quad uvQuad = new Quad();

    private static final Matrix4f matrix = new Matrix4f();

    public BillboardFormRenderer(BillboardForm form)
    {
        super(form);
    }

    @Override
    public void renderInUI(UIContext context, int x1, int y1, int x2, int y2)
    {
        // [MC 26.2] context.batcher.getContext().pose() returns Matrix3x2fStack, not PoseStack
        PoseStack stack = new PoseStack();

        stack.pushPose();

        Matrix4f uiMatrix = ModelFormRenderer.getUIMatrix(context, x1, y1, x2, y2);

        this.applyTransforms(uiMatrix, context.getTransition());
        PoseStackUtils.multiply(stack, uiMatrix);
        stack.translate(0F, 1F, 0F);
        stack.scale(1.5F, 1.5F, 1.5F);
        stack.scale(this.form.uiScale.get(), this.form.uiScale.get(), this.form.uiScale.get());

        // [MC 26.2] DefaultVertexFormat.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL removed
        VertexFormat format = DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP;

        this.renderModel(format, BBSShaders::getModel,
            stack,
            0, 15728880, Colors.WHITE,
            context.getTransition()
        );

        stack.popPose();
    }

    @Override
    public void render3D(FormRenderingContext context)
    {
        boolean shading = this.form.shading.get();

        if (BBSRendering.isIrisShadersEnabled())
        {
            shading = true;
        }

        // [MC 26.2] DefaultVertexFormat names changed, GameRenderer methods removed
        VertexFormat format = shading ? DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP : DefaultVertexFormat.POSITION_TEX_LIGHTMAP_COLOR;
        Supplier<ShaderProgram> shader = this.getShader(context,
            shading ? BBSShaders::getModel : BBSShaders::getModel,
            shading ? BBSShaders::getPickerBillboardProgram : BBSShaders::getPickerBillboardNoShadingProgram
        );

        this.renderModel(format, shader, context.stack, context.overlay, context.light, context.color, context.getTransition());
    }

    private void renderModel(VertexFormat format, Supplier<ShaderProgram> shader, PoseStack matrices, int overlay, int light, int overlayColor, float transition)
    {
        Link t = this.form.texture.get();

        if (t == null)
        {
            return;
        }

        Texture texture = BBSModClient.getTextures().getTexture(t);

        float w = texture.width;
        float h = texture.height;
        float ow = w;
        float oh = h;

        /* TL = top left, BR = bottom right*/
        Vector4f crop = this.form.crop.get();
        float uvTLx = crop.x / w;
        float uvTLy = crop.y / h;
        float uvBRx = 1 - crop.z / w;
        float uvBRy = 1 - crop.w / h;

        uvQuad.p1.set(uvTLx, uvTLy, 0);
        uvQuad.p2.set(uvBRx, uvTLy, 0);
        uvQuad.p3.set(uvTLx, uvBRy, 0);
        uvQuad.p4.set(uvBRx, uvBRy, 0);

        float uvFinalTLx = uvTLx;
        float uvFinalTLy = uvTLy;
        float uvFinalBRx = uvBRx;
        float uvFinalBRy = uvBRy;

        if (this.form.resizeCrop.get())
        {
            uvFinalTLx = uvFinalTLy = 0F;
            uvFinalBRx = uvFinalBRy = 1F;

            w = w - crop.x - crop.z;
            h = h - crop.y - crop.w;
        }

        /* Calculate quad's size (vertices, not UV) */
        float ratioX = w > h ? h / w : 1F;
        float ratioY = h > w ? w / h : 1F;
        float TLx = (uvFinalTLx - 0.5F) * ratioY;
        float TLy = -(uvFinalTLy - 0.5F) * ratioX;
        float BRx = (uvFinalBRx - 0.5F) * ratioY;
        float BRy = -(uvFinalBRy - 0.5F) * ratioX;

        quad.p1.set(TLx, TLy, 0);
        quad.p2.set(BRx, TLy, 0);
        quad.p3.set(TLx, BRy, 0);
        quad.p4.set(BRx, BRy, 0);

        float offsetX = this.form.offsetX.get();
        float offsetY = this.form.offsetY.get();
        float rotation = this.form.rotation.get();

        if (offsetX != 0F || offsetY != 0F || rotation != 0F)
        {
            float centerX = (crop.x + (ow - crop.z)) / 2F / ow;
            float centerY = (crop.y + (oh - crop.w)) / 2F / ow;

            matrix.identity()
                .translate(centerX, centerY, 0)
                .rotateZ(MathUtils.toRad(rotation))
                .translate(offsetX / ow, offsetY / oh, 0)
                .translate(-centerX, -centerY, 0);

            uvQuad.transform(matrix);
        }

        this.renderQuad(format, texture, t, shader, matrices, overlay, light, overlayColor, transition);
    }

    private void renderQuad(VertexFormat format, Texture texture, Link textureLink, Supplier<ShaderProgram> shader, PoseStack matrices, int overlay, int light, int overlayColor, float transition)
    {
        // [MC 26.2] Tessellator removed, create BufferBuilder directly
        ByteBufferBuilder byteBuf = new ByteBufferBuilder(1536);
        BufferBuilder builder = new BufferBuilder(byteBuf, PrimitiveTopology.TRIANGLES, format);
        Color color = this.form.color.get().copy();
        Matrix4f matrix = matrices.last().pose();
        PoseStack.Pose pose = matrices.last();

        color.mul(overlayColor);

        if (this.form.billboard.get())
        {
            Matrix4f modelMatrix = matrices.last().pose();
            Vector3f scale = Vectors.TEMP_3F;

            modelMatrix.getScale(scale);

            modelMatrix.m00(1).m01(0).m02(0);
            modelMatrix.m10(0).m11(1).m12(0);
            modelMatrix.m20(0).m21(0).m22(1);

            modelMatrix.scale(scale);

            matrices.last().normal().identity();
        }

        // [MC 26.2] getLightmapTextureManager/getOverlayTexture/RenderSystem.setShader removed
        BBSModClient.getTextures().bindTexture(texture);

        texture.bind();
        texture.setFilterMipmap(this.form.linear.get(), this.form.mipmap.get());

        /* GUI PiP phase must not open a render pass. Submit the quad through
         * the active collector (its render type already carries the bridged
         * BBS texture) instead of drawing it manually. */
        net.minecraft.client.renderer.SubmitNodeCollector collector = lingfeng.bbsnext.client.PipGeometry.getCollector();

        if (collector != null)
        {
            /* Snapshot the final model matrix: the collector runs the geometry
             * callback later, possibly after the caller's stack is popped. */
            PoseStack snapshot = new PoseStack();
            snapshot.last().pose().set(matrices.last().pose());
            snapshot.last().normal().set(matrices.last().normal());

            collector.submitCustomGeometry(matrices, lingfeng.bbsnext.client.PipGeometry.getModelRenderType(textureLink), (cbPose, consumer) ->
            {
                this.fillQuad(format, consumer, snapshot.last().pose(), snapshot.last(), color, overlay, light);
            });

            return;
        }

        // [MC 26.2] RenderSystem.defaultBlendFunc/enableBlend/BufferRenderer removed
        texture.setFilterMipmap(false, false);

        this.fillQuad(format, builder, matrix, pose, color, overlay, light);

        /* Draw the filled quad through the 26.2 pipeline with the BBS
         * texture bound to Sampler0 (without this the quad never appears). */
        Draw.drawBuffer(builder, RenderPipelines.ENTITY_TRANSLUCENT,
            textureLink == null ? null : lingfeng.bbsnext.client.PipGeometry.bridgeView(textureLink),
            textureLink == null ? null : lingfeng.bbsnext.client.PipGeometry.bridgeSampler());
    }

    /**
     * Emit the billboard's front/back triangles into the given vertex
     * consumer. Shared by the world (BufferBuilder) and GUI PiP (collector
     * consumer) paths so the geometry is built identically in both.
     */
    private void fillQuad(VertexFormat format, VertexConsumer consumer, Matrix4f matrix, PoseStack.Pose pose, Color color, int overlay, int light)
    {
        /* Front */
        this.fill(format, consumer, matrix, quad.p3.x, quad.p3.y, color, uvQuad.p3.x, uvQuad.p3.y, overlay, light, pose, 1F);
        this.fill(format, consumer, matrix, quad.p2.x, quad.p2.y, color, uvQuad.p2.x, uvQuad.p2.y, overlay, light, pose, 1F);
        this.fill(format, consumer, matrix, quad.p1.x, quad.p1.y, color, uvQuad.p1.x, uvQuad.p1.y, overlay, light, pose, 1F);

        this.fill(format, consumer, matrix, quad.p3.x, quad.p3.y, color, uvQuad.p3.x, uvQuad.p3.y, overlay, light, pose, 1F);
        this.fill(format, consumer, matrix, quad.p4.x, quad.p4.y, color, uvQuad.p4.x, uvQuad.p4.y, overlay, light, pose, 1F);
        this.fill(format, consumer, matrix, quad.p2.x, quad.p2.y, color, uvQuad.p2.x, uvQuad.p2.y, overlay, light, pose, 1F);

        /* Back */
        this.fill(format, consumer, matrix, quad.p1.x, quad.p1.y, color, uvQuad.p1.x, uvQuad.p1.y, overlay, light, pose, -1F);
        this.fill(format, consumer, matrix, quad.p2.x, quad.p2.y, color, uvQuad.p2.x, uvQuad.p2.y, overlay, light, pose, -1F);
        this.fill(format, consumer, matrix, quad.p3.x, quad.p3.y, color, uvQuad.p3.x, uvQuad.p3.y, overlay, light, pose, -1F);

        this.fill(format, consumer, matrix, quad.p2.x, quad.p2.y, color, uvQuad.p2.x, uvQuad.p2.y, overlay, light, pose, -1F);
        this.fill(format, consumer, matrix, quad.p4.x, quad.p4.y, color, uvQuad.p4.x, uvQuad.p4.y, overlay, light, pose, -1F);
        this.fill(format, consumer, matrix, quad.p3.x, quad.p3.y, color, uvQuad.p3.x, uvQuad.p3.y, overlay, light, pose, -1F);
    }

    private VertexConsumer fill(VertexFormat format, VertexConsumer consumer, Matrix4f matrix, float x, float y, Color color, float u, float v, int overlay, int light, PoseStack.Pose pose, float nz)
    {
        if (format == DefaultVertexFormat.POSITION_TEX_LIGHTMAP_COLOR)
        {
            return consumer.addVertex(matrix, x, y, 0F).setUv(u, v).setUv2(light & 0xFFFF, light >> 16 & 0xFFFF).setColor(color.r, color.g, color.b, color.a);
        }

        return consumer.addVertex(matrix, x, y, 0F).setColor(color.r, color.g, color.b, color.a).setUv(u, v).setUv1(overlay & 0xFFFF, overlay >> 16 & 0xFFFF).setUv2(light & 0xFFFF, light >> 16 & 0xFFFF).setNormal(pose, 0F, 0F, nz);
    }
}
