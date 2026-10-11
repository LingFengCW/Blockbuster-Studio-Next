package lingfeng.bbsnext.forms.renderers;

import com.mojang.blaze3d.systems.RenderSystem;
import lingfeng.bbsnext.client.BBSRendering;
import lingfeng.bbsnext.client.BBSShaders;
import lingfeng.bbsnext.forms.CustomVertexConsumer;
import lingfeng.bbsnext.forms.FormUtilsClient;
import lingfeng.bbsnext.forms.forms.BlockForm;
import lingfeng.bbsnext.ui.framework.UIContext;
import lingfeng.bbsnext.utils.PoseStackUtils;
import lingfeng.bbsnext.utils.colors.Color;
import lingfeng.bbsnext.utils.joml.Vectors;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Matrix4f;

public class BlockFormRenderer extends FormRenderer<BlockForm>
{
    public static final Color color = new Color();

    public BlockFormRenderer(BlockForm form)
    {
        super(form);
    }

    @Override
    public void renderInUI(UIContext context, int x1, int y1, int x2, int y2)
    {
        // [MC 26.2] context.batcher.getContext().draw() removed
        CustomVertexConsumer consumers = FormUtilsClient.getProvider();
        PoseStack matrices = new PoseStack();

        Matrix4f uiMatrix = ModelFormRenderer.getUIMatrix(context, x1, y1, x2, y2);

        matrices.pushPose();
        PoseStackUtils.multiply(matrices, uiMatrix);
        matrices.scale(this.form.uiScale.get(), this.form.uiScale.get(), this.form.uiScale.get());
        matrices.translate(-0.5F, 0F, -0.5F);

        matrices.last().normal().getScale(Vectors.EMPTY_3F);
        matrices.last().normal().scale(1F / Vectors.EMPTY_3F.x, -1F / Vectors.EMPTY_3F.y, 1F / Vectors.EMPTY_3F.z);

        Color set = this.form.color.get();

        // [MC 26.2] consumers.setSubstitute/setUI/draw/getBlockRenderManager removed
        // Block rendering in UI is disabled until MC 26.2 API is adapted

        matrices.popPose();
    }

    @Override
    protected void render3D(FormRenderingContext context)
    {
        CustomVertexConsumer consumers = FormUtilsClient.getProvider();
        int light = context.light;

        context.stack.pushPose();
        context.stack.translate(-0.5F, 0F, -0.5F);

        if (context.isPicking())
        {
            // [MC 26.2] CustomVertexConsumer.hijackVertexFormat/RenderSystem.setShader removed
            this.setupTarget(context, BBSShaders.getPickerModelsProgram());
            light = 0;
        }
        else
        {
            // [MC 26.2] RenderSystem.enableBlend removed
        }

        Color set = this.form.color.get();

        color.set(context.color);
        color.mul(set);

        // [MC 26.2] consumers.setSubstitute/getBlockRenderManager/renderBlockAsEntity/consumers.draw/clearRunnables removed
        // Block 3D rendering is disabled until MC 26.2 API is adapted

        context.stack.popPose();

        // enableDepthTest removed;
    }
}
