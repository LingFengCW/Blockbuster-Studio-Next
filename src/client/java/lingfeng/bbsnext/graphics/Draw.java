package lingfeng.bbsnext.graphics;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import lingfeng.bbsnext.BBSSettings;
import lingfeng.bbsnext.camera.data.Angle;
import lingfeng.bbsnext.utils.Axis;
import lingfeng.bbsnext.utils.MathUtils;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import org.joml.Quaternionf;
import org.joml.Matrix4f;

import java.util.Optional;
import java.util.OptionalDouble;

public class Draw
{
    public static void drawBuffer(BufferBuilder builder)
    {
        drawBuffer(builder, RenderPipelines.DEBUG_FILLED_BOX);
    }

    /**
     * Draw with a texture bound to Sampler0. The texture must be a vanilla
     * registered texture (e.g. from PipGeometry.bridge(Link) or a
     * DynamicTexture). Without this, ENTITY_TRANSLUCENT pipelines sample an
     * unbound Sampler0 and BBS models render as plain white/solid quads.
     */
    public static void drawBuffer(BufferBuilder builder, RenderPipeline pipeline,
        com.mojang.blaze3d.textures.GpuTextureView textureView,
        com.mojang.blaze3d.textures.GpuSampler sampler)
    {
        /* GUI PiP phase: a render pass cannot be opened. Submit the geometry
         * through the active collector - the same legal channel ModelVAO and
         * the form renderers use - instead of dropping it. */
        net.minecraft.client.renderer.SubmitNodeCollector collector = lingfeng.bbsnext.client.PipGeometry.getCollector();

        if (collector != null)
        {
            submitToCollector(collector, builder);
            return;
        }

        MeshData mesh = builder.buildOrThrow();
        MeshData.DrawState drawState = mesh.drawState();
        Minecraft mc = Minecraft.getInstance();
        GpuDevice device = RenderSystem.getDevice();

        CommandEncoder encoder = device.createCommandEncoder();
        java.nio.ByteBuffer vertexData = mesh.vertexBuffer();
        GpuBuffer vertices = device.createBuffer(() -> "vertices", GpuBuffer.USAGE_VERTEX | GpuBuffer.USAGE_MAP_WRITE | GpuBuffer.USAGE_COPY_DST, vertexData.remaining());
        GpuBufferSlice vertSlice = new GpuBufferSlice(vertices, 0, vertexData.remaining());
        encoder.writeToBuffer(vertSlice, vertexData);

        java.nio.ByteBuffer indexData = mesh.indexBuffer();
        GpuBuffer indices;
        com.mojang.blaze3d.IndexType indexType;

        if (indexData != null)
        {
            indices = device.createBuffer(() -> "indices", GpuBuffer.USAGE_INDEX | GpuBuffer.USAGE_MAP_WRITE | GpuBuffer.USAGE_COPY_DST, indexData.remaining());
            encoder.writeToBuffer(new GpuBufferSlice(indices, 0, indexData.remaining()), indexData);
            indexType = drawState.indexType();
        }
        else
        {
            PrimitiveTopology topo = pipeline.getPrimitiveTopology();
            RenderSystem.AutoStorageIndexBuffer shapeIndexBuffer = RenderSystem.getSequentialBuffer(topo);
            indices = shapeIndexBuffer.getBuffer(drawState.indexCount());
            indexType = shapeIndexBuffer.type();
        }

        GpuBufferSlice transforms = RenderSystem.getDynamicUniforms().writeTransform(RenderSystem.getModelViewMatrixCopy());

        try (RenderPass pass = encoder.createRenderPass(
            () -> "draw",
            mc.gameRenderer.mainRenderTarget().getColorTextureView(),
            Optional.empty(),
            mc.gameRenderer.mainRenderTarget().getDepthTextureView(),
            OptionalDouble.empty()
        ))
        {
            pass.setPipeline(pipeline);
            RenderSystem.bindDefaultUniforms(pass);
            pass.setUniform("DynamicTransforms", transforms);

            if (textureView != null && sampler != null)
            {
                pass.bindTexture("Sampler0", textureView, sampler);
            }

            pass.setVertexBuffer(0, new GpuBufferSlice(vertices, 0, vertexData.remaining()));
            pass.setIndexBuffer(indices, indexType);
            pass.drawIndexed(0, 0, drawState.indexCount(), 1, 1);
        }

        mesh.close();
        encoder.submit();
    }

    public static void drawBuffer(BufferBuilder builder, RenderPipeline pipeline)
    {
        /* GUI PiP phase: a render pass cannot be opened. Submit the geometry
         * through the active collector - the same legal channel ModelVAO and
         * the form renderers use - instead of dropping it. */
        net.minecraft.client.renderer.SubmitNodeCollector collector = lingfeng.bbsnext.client.PipGeometry.getCollector();

        if (collector != null)
        {
            submitToCollector(collector, builder);
            return;
        }

        MeshData mesh = builder.buildOrThrow();
        MeshData.DrawState drawState = mesh.drawState();
        VertexFormat format = drawState.format();
        Minecraft mc = Minecraft.getInstance();
        GpuDevice device = RenderSystem.getDevice();

        CommandEncoder encoder = device.createCommandEncoder();
        java.nio.ByteBuffer vertexData = mesh.vertexBuffer();
        GpuBuffer vertices = device.createBuffer(() -> "vertices", GpuBuffer.USAGE_VERTEX | GpuBuffer.USAGE_MAP_WRITE | GpuBuffer.USAGE_COPY_DST, vertexData.remaining());
        GpuBufferSlice vertSlice = new GpuBufferSlice(vertices, 0, vertexData.remaining());
        encoder.writeToBuffer(vertSlice, vertexData);

        java.nio.ByteBuffer indexData = mesh.indexBuffer();
        GpuBuffer indices;
        com.mojang.blaze3d.IndexType indexType;

        if (indexData != null)
        {
            indices = device.createBuffer(() -> "indices", GpuBuffer.USAGE_INDEX | GpuBuffer.USAGE_MAP_WRITE | GpuBuffer.USAGE_COPY_DST, indexData.remaining());
            encoder.writeToBuffer(new GpuBufferSlice(indices, 0, indexData.remaining()), indexData);
            indexType = drawState.indexType();
        }
        else
        {
            /* For non-indexed meshes (e.g. TRIANGLES without explicit indices), use
               the auto-generated sequential index buffer from RenderSystem. */
            PrimitiveTopology topo = pipeline.getPrimitiveTopology();
            RenderSystem.AutoStorageIndexBuffer shapeIndexBuffer = RenderSystem.getSequentialBuffer(topo);
            indices = shapeIndexBuffer.getBuffer(drawState.indexCount());
            indexType = shapeIndexBuffer.type();
        }

        GpuBufferSlice transforms = RenderSystem.getDynamicUniforms().writeTransform(RenderSystem.getModelViewMatrixCopy());

        try (RenderPass pass = encoder.createRenderPass(
            () -> "draw",
            mc.gameRenderer.mainRenderTarget().getColorTextureView(),
            Optional.empty(),
            mc.gameRenderer.mainRenderTarget().getDepthTextureView(),
            OptionalDouble.empty()
        ))
        {
            pass.setPipeline(pipeline);
            RenderSystem.bindDefaultUniforms(pass);
            pass.setUniform("DynamicTransforms", transforms);
            pass.setVertexBuffer(0, new GpuBufferSlice(vertices, 0, vertexData.remaining()));
            pass.setIndexBuffer(indices, indexType);
            pass.drawIndexed(0, 0, drawState.indexCount(), 1, 1);
        }

        mesh.close();
        encoder.submit();
    }

    /**
     * Submit an already-built {@link BufferBuilder} through the GUI PiP
     * collector so debug overlays (axes, selection boxes, arcs) render during
     * the B-key menu and other GUI-extraction phases instead of being dropped.
     * Only {@link DefaultVertexFormat#POSITION_COLOR} overlays reach this path
     * today; their vertices are already in world space, so an identity pose is
     * submitted and the packed vertex color is preserved.
     */
    private static void submitToCollector(net.minecraft.client.renderer.SubmitNodeCollector collector, BufferBuilder builder)
    {
        MeshData mesh = builder.buildOrThrow();
        MeshData.DrawState drawState = mesh.drawState();
        VertexFormat format = drawState.format();
        int count = drawState.vertexCount();
        java.nio.ByteBuffer vb = mesh.vertexBuffer();

        if (vb == null || count <= 0)
        {
            mesh.close();
            return;
        }

        vb.order(java.nio.ByteOrder.LITTLE_ENDIAN);

        /* Solid debug render type: outputs the vertex color directly, no
         * texture sampling, so colored gizmos keep their intended color. */
        net.minecraft.client.renderer.rendertype.RenderType rt = net.minecraft.client.renderer.rendertype.RenderTypes.debugFilledBox();
        boolean colorOnly = format == DefaultVertexFormat.POSITION_COLOR;
        int stride = colorOnly ? 16 : 28;

        final org.joml.Matrix4f identity = new org.joml.Matrix4f();

        collector.submitCustomGeometry(new PoseStack(), rt, (pose, consumer) ->
        {
            for (int i = 0; i < count; i++)
            {
                int base = i * stride;
                float x = vb.getFloat(base);
                float y = vb.getFloat(base + 4);
                float z = vb.getFloat(base + 8);
                int packed = colorOnly ? vb.getInt(base + 12) : 0xFFFFFFFF;
                int a = (packed >> 24) & 0xFF;
                int b = (packed >> 16) & 0xFF;
                int g = (packed >> 8) & 0xFF;
                int r = packed & 0xFF;

                consumer.addVertex(identity, x, y, z)
                    .setColor(r / 255F, g / 255F, b / 255F, a / 255F)
                    .setNormal(0F, 1F, 0F);
            }
        });

        mesh.close();
    }

    public static void renderBox(PoseStack stack, double x, double y, double z, double w, double h, double d)
    {
        renderBox(stack, x, y, z, w, h, d, 1, 1, 1);
    }

    public static void renderBox(PoseStack stack, double x, double y, double z, double w, double h, double d, float r, float g, float b)
    {
        renderBox(stack, x, y, z, w, h, d, r, g, b, 1F);
    }

    public static void renderBox(PoseStack stack, double x, double y, double z, double w, double h, double d, float r, float g, float b, float a)
    {
        stack.pushPose();
        stack.translate(x, y, z);
        float fw = (float) w;
        float fh = (float) h;
        float fd = (float) d;
        float t = 1 / 96F + (float) (Math.sqrt(w * w + h + h + d + d) / 2000);

        BufferBuilder builder = new BufferBuilder(new ByteBufferBuilder(2048), PrimitiveTopology.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);

        fillBox(builder, stack, -t, -t, -t, t, t + fh, t, r, g, b, a);
        fillBox(builder, stack, -t + fw, -t, -t, t + fw, t + fh, t, r, g, b, a);
        fillBox(builder, stack, -t, -t, -t + fd, t, t + fh, t + fd, r, g, b, a);
        fillBox(builder, stack, -t + fw, -t, -t + fd, t + fw, t + fh, t + fd, r, g, b, a);

        fillBox(builder, stack, -t, -t + fh, -t, t + fw, t + fh, t, r, g, b, a);
        fillBox(builder, stack, -t, -t + fh, -t + fd, t + fw, t + fh, t + fd, r, g, b, a);
        fillBox(builder, stack, -t, -t + fh, -t, t, t + fh, t + fd, r, g, b, a);
        fillBox(builder, stack, -t + fw, -t + fh, -t, t + fw, t + fh, t + fd, r, g, b, a);

        fillBox(builder, stack, -t, -t, -t, t + fw, t, t, r, g, b, a);
        fillBox(builder, stack, -t, -t, -t + fd, t + fw, t, t + fd, r, g, b, a);
        fillBox(builder, stack, -t, -t, -t, t, t, t + fd, r, g, b, a);
        fillBox(builder, stack, -t + fw, -t, -t, t + fw, t, t + fd, r, g, b, a);

        drawBuffer(builder);
        stack.popPose();
    }

    public static void fillTexturedNormalQuad(BufferBuilder builder, PoseStack stack, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float x4, float y4, float z4, float u1, float v1, float u2, float v2, float r, float g, float b, float a, float nx, float ny, float nz)
    {
        Matrix4f matrix4f = stack.last().pose();

        builder.addVertex(matrix4f, x2, y2, z2).setUv(u1, v2).setColor(r, g, b, a).setNormal(nx, ny, nz);
        builder.addVertex(matrix4f, x1, y1, z1).setUv(u2, v2).setColor(r, g, b, a).setNormal(nx, ny, nz);
        builder.addVertex(matrix4f, x4, y4, z4).setUv(u2, v1).setColor(r, g, b, a).setNormal(nx, ny, nz);

        builder.addVertex(matrix4f, x2, y2, z2).setUv(u1, v2).setColor(r, g, b, a).setNormal(nx, ny, nz);
        builder.addVertex(matrix4f, x4, y4, z4).setUv(u2, v1).setColor(r, g, b, a).setNormal(nx, ny, nz);
        builder.addVertex(matrix4f, x3, y3, z3).setUv(u1, v1).setColor(r, g, b, a).setNormal(nx, ny, nz);
    }

    public static void fillQuad(BufferBuilder builder, PoseStack stack, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float x4, float y4, float z4, float r, float g, float b, float a)
    {
        Matrix4f matrix4f = stack.last().pose();

        builder.addVertex(matrix4f, x1, y1, z1).setColor(r, g, b, a);
        builder.addVertex(matrix4f, x2, y2, z2).setColor(r, g, b, a);
        builder.addVertex(matrix4f, x3, y3, z3).setColor(r, g, b, a);
        builder.addVertex(matrix4f, x1, y1, z1).setColor(r, g, b, a);
        builder.addVertex(matrix4f, x3, y3, z3).setColor(r, g, b, a);
        builder.addVertex(matrix4f, x4, y4, z4).setColor(r, g, b, a);
    }

    public static void fillBoxTo(BufferBuilder builder, PoseStack stack, float x1, float y1, float z1, float x2, float y2, float z2, float thickness, float r, float g, float b, float a)
    {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float dz = z2 - z1;
        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
        Angle angle = Angle.angle(dx, dy, dz);

        stack.pushPose();
        stack.translate(x1, y1, z1);
        stack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(angle.yaw));
        stack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(angle.pitch));

        fillBox(builder, stack, -thickness / 2, -thickness / 2, 0, thickness / 2, thickness / 2, (float) distance, r, g, b, a);
        stack.popPose();
    }

    public static void fillBox(BufferBuilder builder, PoseStack stack, float x1, float y1, float z1, float x2, float y2, float z2, float r, float g, float b)
    {
        fillBox(builder, stack, x1, y1, z1, x2, y2, z2, r, g, b, 1F);
    }

    public static void fillBox(BufferBuilder builder, PoseStack stack, float x1, float y1, float z1, float x2, float y2, float z2, float r, float g, float b, float a)
    {
        fillQuad(builder, stack, x1, y1, z2, x1, y2, z2, x1, y2, z1, x1, y1, z1, r, g, b, a);
        fillQuad(builder, stack, x2, y1, z1, x2, y2, z1, x2, y2, z2, x2, y1, z2, r, g, b, a);
        fillQuad(builder, stack, x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2, r, g, b, a);
        fillQuad(builder, stack, x2, y2, z1, x1, y2, z1, x1, y2, z2, x2, y2, z2, r, g, b, a);
        fillQuad(builder, stack, x2, y1, z1, x1, y1, z1, x1, y2, z1, x2, y2, z1, r, g, b, a);
        fillQuad(builder, stack, x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2, r, g, b, a);
    }

    public static void coolerAxes(PoseStack stack, float axisSize, float axisOffset, float outlineSize, float outlineOffset)
    {
        float scale = BBSSettings.axesScale.get();

        axisSize *= scale;
        axisOffset *= scale;
        outlineSize *= scale;
        outlineOffset *= scale;

        BufferBuilder builder = new BufferBuilder(new ByteBufferBuilder(4096), PrimitiveTopology.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);

        fillBox(builder, stack, 0, -outlineOffset, -outlineOffset, outlineSize, outlineOffset, outlineOffset, 0, 0, 0);
        fillBox(builder, stack, -outlineOffset, 0, -outlineOffset, outlineOffset, outlineSize, outlineOffset, 0, 0, 0);
        fillBox(builder, stack, -outlineOffset, -outlineOffset, 0, outlineOffset, outlineOffset, outlineSize, 0, 0, 0);
        fillBox(builder, stack, -outlineOffset, -outlineOffset, -outlineOffset, outlineOffset, outlineOffset, outlineOffset, 0, 0, 0);

        fillBox(builder, stack, 0, -axisOffset, -axisOffset, axisSize, axisOffset, axisOffset, 1, 0, 0);
        fillBox(builder, stack, -axisOffset, 0, -axisOffset, axisOffset, axisSize, axisOffset, 0, 1, 0);
        fillBox(builder, stack, -axisOffset, -axisOffset, 0, axisOffset, axisOffset, axisSize, 0, 0, 1);
        fillBox(builder, stack, -axisOffset, -axisOffset, -axisOffset, axisOffset, axisOffset, axisOffset, 1, 1, 1);

        drawBuffer(builder);
    }

    public static void arc3D(BufferBuilder builder, PoseStack stack, Axis axis, float radius, float thickness, float r, float g, float b)
    {
        arc3D(builder, stack, axis, radius, thickness, r, g, b, 0F, 360F);
    }

    public static void arc3D(BufferBuilder builder, PoseStack stack, Axis axis, float radius, float thickness, float r, float g, float b, float startDeg, float sweepDeg)
    {
        int segU = 96;
        int segV = 24;
        double u0 = Math.toRadians(startDeg);
        double uStep = Math.toRadians(sweepDeg / (double) segU);
        double vStep = Math.PI * 2D / (double) segV;

        stack.pushPose();

        if (axis == Axis.X) stack.mulPose(com.mojang.math.Axis.ZP.rotation(MathUtils.PI / 2F));
        if (axis == Axis.Z) stack.mulPose(com.mojang.math.Axis.XP.rotation(MathUtils.PI / 2F));

        float tubeR = thickness * 0.5F;
        Matrix4f mat = stack.last().pose();

        for (int iu = 0; iu < segU; iu++)
        {
            double u1 = u0 + uStep * iu;
            double u2 = u0 + uStep * (iu + 1);

            for (int iv = 0; iv < segV; iv++)
            {
                double v1 = vStep * iv;
                double v2 = vStep * (iv + 1);
                double cos1 = radius + tubeR * Math.cos(v1);
                double cos2 = radius + tubeR * Math.cos(v2);

                float x11 = (float) (cos1 * Math.cos(u1));
                float z11 = (float) (cos1 * Math.sin(u1));
                float y11 = (float) (tubeR * Math.sin(v1));

                float x12 = (float) (cos2 * Math.cos(u1));
                float z12 = (float) (cos2 * Math.sin(u1));
                float y12 = (float) (tubeR * Math.sin(v2));

                float x21 = (float) (cos1 * Math.cos(u2));
                float z21 = (float) (cos1 * Math.sin(u2));
                float y21 = (float) (tubeR * Math.sin(v1));

                float x22 = (float) (cos2 * Math.cos(u2));
                float z22 = (float) (cos2 * Math.sin(u2));
                float y22 = (float) (tubeR * Math.sin(v2));

                int ri = (int)(r * 255);
                int gi = (int)(g * 255);
                int bi = (int)(b * 255);

                builder.addVertex(mat, x11, y11, z11).setColor(ri, gi, bi, 255);
                builder.addVertex(mat, x12, y12, z12).setColor(ri, gi, bi, 255);
                builder.addVertex(mat, x22, y22, z22).setColor(ri, gi, bi, 255);

                builder.addVertex(mat, x11, y11, z11).setColor(ri, gi, bi, 255);
                builder.addVertex(mat, x22, y22, z22).setColor(ri, gi, bi, 255);
                builder.addVertex(mat, x21, y21, z21).setColor(ri, gi, bi, 255);
            }
        }

        stack.popPose();
    }
}
