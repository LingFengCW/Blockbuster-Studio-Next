package lingfeng.bbsnext.forms.renderers;

import lingfeng.bbsnext.client.BBSRendering;
import lingfeng.bbsnext.forms.FormUtilsClient;
import lingfeng.bbsnext.forms.entities.IEntity;
import lingfeng.bbsnext.forms.forms.BodyPart;
import lingfeng.bbsnext.forms.forms.Form;
import lingfeng.bbsnext.forms.renderers.utils.MatrixCache;
import lingfeng.bbsnext.settings.values.core.ValueTransform;
import lingfeng.bbsnext.ui.framework.UIContext;
import lingfeng.bbsnext.ui.framework.elements.utils.FontRenderer;
import lingfeng.bbsnext.ui.utils.keys.KeyCodes;
import lingfeng.bbsnext.utils.MathUtils;
import lingfeng.bbsnext.utils.PoseStackUtils;
import lingfeng.bbsnext.utils.StringUtils;
import lingfeng.bbsnext.utils.colors.Colors;
import lingfeng.bbsnext.utils.interps.Lerps;
import lingfeng.bbsnext.utils.pose.Transform;
// [MC26.2] import net.minecraft.client.renderer.GlUniform;
import lingfeng.bbsnext.client.ShaderProgram;
import net.minecraft.client.player.AbstractClientPlayer;
// [MC 26.2 REMOVED] import net.minecraft.client.renderer.LightTexture;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.InteractionHand;
import org.joml.Matrix4f;

import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

public abstract class FormRenderer <T extends Form>
{
    protected T form;

    public FormRenderer(T form)
    {
        this.form = form;
    }

    public T getForm()
    {
        return this.form;
    }

    public List<String> getBones()
    {
        return Collections.emptyList();
    }

    public final void renderUI(UIContext context, int x1, int y1, int x2, int y2)
    {
        /* MC 26.2: GUI extraction phase must not open render passes. The
         * batcher context is non-null during extraction; 3D rendering here
         * triggers EMF IllegalStateException (thrown ~1.3M times/30s at 3FPS).
         *
         * The 3D thumbnail preview is deferred to the picture-in-picture draw
         * phase. When the batcher context is active (extraction), we skip only
         * the 3D renderInUI and always draw the 2D text labels through the
         * extractor's legal text pipeline. */
        if (context.batcher.getContext() == null)
        {
            this.renderInUI(context, x1, y1, x2, y2);
        }

        FontRenderer font = context.batcher.getFont();
        String name = this.form.name.get();

        if (!name.isEmpty())
        {
            name = font.limitToWidth(name, x2 - x1 - 3);

            int w = font.getWidth(name);

            context.batcher.textCard(name, (x2 + x1 - w) / 2, y1 + 6, Colors.WHITE, Colors.ACTIVE | Colors.A50);
        }

        int keybind = this.form.hotkey.get();

        if (keybind > 0)
        {
            name = KeyCodes.getName(keybind);
            name = font.limitToWidth(name, x2 - x1 - 3);

            int w = font.getWidth(name);

            context.batcher.textCard(name, (x2 + x1 - w) / 2, y2 - 6 - font.getHeight(), Colors.WHITE, Colors.A50);
        }
    }

    protected abstract void renderInUI(UIContext context, int x1, int y1, int x2, int y2);

    public boolean renderArm(PoseStack matrices, int light, AbstractClientPlayer player, InteractionHand hand)
    {
        return false;
    }

    public final void render(FormRenderingContext context)
    {
        if (!this.form.shaderShadow.get() && BBSRendering.isIrisShadowPass())
        {
            return;
        }

        /* Advance the keyframe animation playhead once per rendered frame. */
        lingfeng.bbsnext.animation.AnimationPlayer.update(net.minecraft.client.Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false));

        this.form.applyStates(context.transition);

        int light = context.light;
        boolean visible = this.form.visible.get();

        if (!visible)
        {
            return;
        }

        boolean isPicking = context.stencilMap != null;

        context.stack.pushPose();
        this.applyTransforms(context.stack, false, context.getTransition());

        float lf = 1F - MathUtils.clamp(this.form.lighting.get(), 0F, 1F);
        int u = context.light & '\uffff';
        int v = context.light >> 16 & '\uffff';

        u = (int) Lerps.lerp(u, 240, lf);
        context.light = u | v << 16;

        /* A failure in one renderer must never take down the whole entity
         * render (which would make a morphed player invisible or crash the
         * frame). */
        try
        {
            this.render3D(context);
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }

        if (isPicking)
        {
            this.updateStencilMap(context);
        }

        this.renderBodyParts(context);

        context.stack.popPose();

        context.light = light;

        this.form.unapplyStates();
    }

    protected void applyTransforms(PoseStack stack, boolean origin, float transition)
    {
        Transform transform = this.createTransform();

        if (origin)
        {
            stack.translate(transform.translate.x, transform.translate.y, transform.translate.z);
        }
        else
        {
            PoseStackUtils.applyTransform(stack, transform);
        }
    }

    protected void applyTransforms(Matrix4f matrix, float transition)
    {
        matrix.mul(this.createTransform().createMatrix());
    }

    protected Transform createTransform()
    {
        Transform transform = new Transform();

        transform.copy(this.form.transform.get());
        this.applyTransform(transform, this.form.transformOverlay.get());

        for (ValueTransform t : this.form.additionalTransforms)
        {
            this.applyTransform(transform, t.get());
        }

        return transform;
    }

    private void applyTransform(Transform transform, Transform overlay)
    {
        transform.translate.add(overlay.translate);
        transform.scale.add(overlay.scale).sub(1, 1, 1);
        transform.rotate.add(overlay.rotate);
        transform.rotate2.add(overlay.rotate2);
    }

    protected Supplier<ShaderProgram> getShader(FormRenderingContext context, Supplier<ShaderProgram> normal, Supplier<ShaderProgram> picking)
    {
        if (context.isPicking())
        {
            this.setupTarget(context, picking.get());

            return picking;
        }

        return normal;
    }

    protected void setupTarget(FormRenderingContext context, ShaderProgram program)
    {
        // [MC 26.2] GlUniform removed - getUniform/getUniformLocation no longer available
        int targetLoc = program.getUniformLocation("Target");

        if (targetLoc >= 0)
        {
            int pickingIndex = context.getPickingIndex();

            program.setUniform(targetLoc, pickingIndex, 0, 0, 0);
        }
    }

    protected void updateStencilMap(FormRenderingContext context)
    {
        context.stencilMap.addPicking(this.form);
    }

    protected void render3D(FormRenderingContext context)
    {}

    public void renderBodyParts(FormRenderingContext context)
    {
        for (BodyPart part : this.form.parts.getAllTyped())
        {
            this.renderBodyPart(part, context);
        }
    }

    protected void renderBodyPart(BodyPart part, FormRenderingContext context)
    {
        IEntity oldEntity = context.entity;

        context.entity = part.useTarget.get() ? oldEntity : part.getEntity();

        if (part.getForm() != null)
        {
            context.stack.pushPose();
            PoseStackUtils.applyTransform(context.stack, part.transform.get());

            FormUtilsClient.render(part.getForm(), context);

            context.stack.popPose();
        }

        context.entity = oldEntity;
    }

    public MatrixCache collectMatrices(IEntity entity, float transition)
    {
        MatrixCache map = new MatrixCache();
        PoseStack stack = new PoseStack();

        this.collectMatrices(entity, stack, map, "", transition);

        return map;
    }

    public void collectMatrices(IEntity entity, PoseStack stack, MatrixCache matrices, String prefix, float transition)
    {
        Matrix4f mm = new Matrix4f();
        Matrix4f oo = new Matrix4f();

        stack.pushPose();
        this.applyTransforms(stack, true, transition);
        oo.set(stack.last().pose());
        stack.popPose();

        stack.pushPose();
        this.applyTransforms(stack, false, transition);
        mm.set(stack.last().pose());

        matrices.put(prefix, mm, oo);

        int i = 0;

        for (BodyPart part : this.form.parts.getAllTyped())
        {
            Form form = part.getForm();

            if (form != null)
            {
                stack.pushPose();
                PoseStackUtils.applyTransform(stack, part.transform.get());

                FormUtilsClient.getRenderer(form).collectMatrices(entity, stack, matrices, StringUtils.combinePaths(prefix, String.valueOf(i)), transition);

                stack.popPose();
            }

            i += 1;
        }

        stack.popPose();
    }
}



