package lingfeng.bbsnext.forms.renderers;

import com.mojang.blaze3d.systems.RenderSystem;
import lingfeng.bbsnext.forms.entities.IEntity;
import lingfeng.bbsnext.forms.entities.StubEntity;
import lingfeng.bbsnext.forms.forms.AnchorForm;
import lingfeng.bbsnext.graphics.texture.Texture;
import lingfeng.bbsnext.resources.Link;
import lingfeng.bbsnext.ui.framework.UIContext;
import lingfeng.bbsnext.utils.PoseStackUtils;
import lingfeng.bbsnext.utils.joml.Vectors;
import com.mojang.math.Axis;
import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Quaternionf;
import org.joml.Matrix4f;

public class AnchorFormRenderer extends FormRenderer<AnchorForm>
{
    public static final Link ANCHOR_PREVIEW = Link.assets("textures/anchor.png");

    private IEntity entity = new StubEntity();

    public AnchorFormRenderer(AnchorForm form)
    {
        super(form);
    }

    @Override
    protected void renderInUI(UIContext context, int x1, int y1, int x2, int y2)
    {
        if (this.form.parts.getAll().isEmpty())
        {
            Texture texture = context.render.getTextures().getTexture(ANCHOR_PREVIEW);

            int w = texture.width;
            int h = texture.height;
            int x = (x1 + x2) / 2;
            int y = (y1 + y2) / 2;

            context.batcher.fullTexturedBox(texture, x - w / 2, y - h / 2, w, h);
        }
        else
        {
            // [MC 26.2] context.batcher.getContext().pose() returns Matrix3x2fStack
            PoseStack stack = new PoseStack();
            Matrix4f uiMatrix = ModelFormRenderer.getUIMatrix(context, x1, y1, x2, y2);

            // [MC 26.2] RenderSystem.depthFunc removed
            stack.pushPose();

            this.applyTransforms(uiMatrix, context.getTransition());
            PoseStackUtils.multiply(stack, uiMatrix);
            /* Why? I don't know, because fuck you */
            stack.mulPose(Axis.YN.rotationDegrees(180F));
            stack.last().normal().getScale(Vectors.EMPTY_3F);
            stack.last().normal().scale(1F / Vectors.EMPTY_3F.x, -1F / Vectors.EMPTY_3F.y, 1F / Vectors.EMPTY_3F.z);

            this.renderBodyParts(new FormRenderingContext()
                .set(FormRenderType.ENTITY, this.entity, stack, 15728880, 0, context.getTransition())
                .inUI());

            stack.popPose();
            // [MC 26.2] RenderSystem.depthFunc removed
        }
    }
}


