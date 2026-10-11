package lingfeng.bbsnext.forms.renderers;

import com.mojang.blaze3d.systems.RenderSystem;
import lingfeng.bbsnext.BBSModClient;
import lingfeng.bbsnext.client.BBSRendering;
import lingfeng.bbsnext.client.BBSShaders;
import lingfeng.bbsnext.forms.ITickable;
import lingfeng.bbsnext.forms.entities.IEntity;
import lingfeng.bbsnext.forms.forms.ParticleForm;
import lingfeng.bbsnext.particles.ParticleScheme;
import lingfeng.bbsnext.particles.emitter.ParticleEmitter;
import lingfeng.bbsnext.ui.framework.UIContext;
import lingfeng.bbsnext.utils.PoseStackUtils;
import lingfeng.bbsnext.utils.joml.Vectors;
import net.minecraft.client.Minecraft;
import lingfeng.bbsnext.client.ShaderProgram;
import net.minecraft.client.renderer.GameRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.level.Level;
import org.joml.Matrix4f;
import org.joml.Vector3d;
import org.joml.Vector3f;

import java.util.function.Supplier;

public class ParticleFormRenderer extends FormRenderer<ParticleForm> implements ITickable
{
    public static long lastUpdate = 0L;

    private ParticleEmitter emitter;
    private boolean checked;
    private boolean restart;
    private long lastParticleUpdate = lastUpdate;

    public ParticleFormRenderer(ParticleForm form)
    {
        super(form);
    }

    public ParticleEmitter getEmitter()
    {
        return this.emitter;
    }

    public void ensureEmitter(Level world, float transition)
    {
        if (this.lastParticleUpdate < lastUpdate)
        {
            this.lastParticleUpdate = lastUpdate;
            this.checked = false;
        }

        if (!this.checked)
        {
            ParticleScheme scheme = BBSModClient.getParticles().load(this.form.effect.get());

            if (scheme != null)
            {
                this.emitter = new ParticleEmitter();
                this.emitter.setScheme(scheme);
                this.emitter.setLevel(world);
            }

            this.checked = true;
        }

        if (this.emitter != null && !BBSRendering.isIrisShadowPass())
        {
            boolean lastPaused = this.emitter.paused;

            this.emitter.paused = this.form.paused.get();

            if (lastPaused != this.emitter.paused && !this.emitter.paused && this.emitter.age > 0 && !this.restart)
            {
                this.restart = true;
            }
        }
    }

    @Override
    public void renderInUI(UIContext context, int x1, int y1, int x2, int y2)
    {
        this.ensureEmitter(Minecraft.getInstance().level, context.getTransition());

        ParticleEmitter emitter = this.emitter;

        if (emitter != null)
        {
            PoseStack stack = new PoseStack();
            int scale = (y2 - y1) / 2;

            stack.pushPose();
            stack.translate((x2 + x1) / 2, (y2 + y1) / 2, 40);
            PoseStackUtils.scaleStack(stack, scale, scale, scale);

            this.updateTexture(context.getTransition());
            emitter.lastGlobal.set(new Vector3f(0, 0, 0));
            emitter.rotation.identity();
            emitter.renderUI(stack, context.getTransition());

            stack.popPose();
        }
    }

    @Override
    public void render3D(FormRenderingContext context)
    {
        this.ensureEmitter(Minecraft.getInstance().level, context.getTransition());

        ParticleEmitter emitter = this.emitter;

        if (emitter != null)
        {
            emitter.setUserVariables(
                this.form.user1.get(),
                this.form.user2.get(),
                this.form.user3.get(),
                this.form.user4.get(),
                this.form.user5.get(),
                this.form.user6.get()
            );

            this.updateTexture(context.getTransition());

// [MC 26.2] RenderSystem.getInverseViewRotationMatrix/getModelViewMatrix removed
            // Matrix4f matrix = new Matrix4f(RenderSystem.getInverseViewRotationMatrix());
            Matrix4f matrix = new Matrix4f();

            matrix.mul(context.stack.last().pose());

            Vector3d translation = new Vector3d(matrix.getTranslation(Vectors.TEMP_3F));
            translation.add(context.camera.position.x, context.camera.position.y, context.camera.position.z);

            GameRenderer gameRenderer = Minecraft.getInstance().gameRenderer;

            // gameRenderer.getLightmapTextureManager().enable(); // removed in MC 26.2
            // gameRenderer.getOverlayTexture().setupOverlayColor(); // removed in MC 26.2

            context.stack.pushPose();
            // [MC 26.2] PoseStack.loadIdentity/setIdentity/multiplyPositionMatrix removed
            // Recreate stack with identity by using a new PoseStack
            context.stack = new PoseStack();

            emitter.lastGlobal.set(translation);
            emitter.rotation.set(matrix);

            if (!BBSRendering.isIrisShadowPass())
            {
                emitter.setupCameraProperties(context.camera);
                emitter.render(null, null, context.stack, context.overlay, context.getTransition());
            }

            context.stack.popPose();

            // gameRenderer.getLightmapTextureManager().disable(); // removed in MC 26.2
            // gameRenderer.getOverlayTexture().teardownOverlayColor(); // removed in MC 26.2
        }
    }

    private void updateTexture(float transition)
    {
        if (this.emitter != null)
        {
            this.emitter.texture = this.form.texture.get();
        }
    }

    @Override
    public void tick(IEntity entity)
    {
        this.ensureEmitter(entity.getWorld(), 0F);

        if (this.emitter != null)
        {
            /* Rewind the emitter if it was paused and resumed in order to make
             * particle effects with once emitter */
            if (this.restart)
            {
                this.emitter.stop();
                this.emitter.start();

                this.restart = false;
            }

            this.emitter.update();
        }
    }
}



