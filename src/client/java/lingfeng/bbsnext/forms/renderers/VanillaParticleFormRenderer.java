package lingfeng.bbsnext.forms.renderers;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.brigadier.StringReader;
import lingfeng.bbsnext.forms.ITickable;
import lingfeng.bbsnext.forms.entities.IEntity;
import lingfeng.bbsnext.forms.forms.VanillaParticleForm;
import lingfeng.bbsnext.forms.forms.utils.ParticleSettings;
import lingfeng.bbsnext.graphics.texture.Texture;
import lingfeng.bbsnext.resources.Link;
import lingfeng.bbsnext.ui.framework.UIContext;
import lingfeng.bbsnext.utils.MathUtils;
import lingfeng.bbsnext.utils.joml.Matrices;
import lingfeng.bbsnext.utils.joml.Vectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Camera;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.Level;
import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3d;
import org.joml.Vector3f;

public class VanillaParticleFormRenderer extends FormRenderer<VanillaParticleForm> implements ITickable
{
    public static final Link PARTICLE_PREVIEW = new Link("minecraft", "textures/particle/flame.png");

    private Vector3d pos = new Vector3d();
    private Vector3f vel = new Vector3f();
    private Matrix3f rot = new Matrix3f();
    private int tick;

    public VanillaParticleFormRenderer(VanillaParticleForm form)
    {
        super(form);
    }

    @Override
    protected void renderInUI(UIContext context, int x1, int y1, int x2, int y2)
    {
        Texture texture = context.render.getTextures().getTexture(PARTICLE_PREVIEW);

        float min = Math.min(texture.width, texture.height);
        int ow = (x2 - x1) - 4;
        int oh = (y2 - y1) - 4;

        int w = (int) ((texture.width / min) * ow);
        int h = (int) ((texture.height / min) * ow);

        int x = x1 + (ow - w) / 2 + 2;
        int y = y1 + (oh - h) / 2 + 2;

        context.batcher.fullTexturedBox(texture, x, y, w, h);
    }

    @Override
    protected void render3D(FormRenderingContext context)
    {
        super.render3D(context);

        Camera camera = new Camera();
        camera.setLevel(Minecraft.getInstance().level);
        camera.setEntity(Minecraft.getInstance().getCameraEntity());
        camera.update(Minecraft.getInstance().getDeltaTracker());
        // Matrix4f matrix = new Matrix4f(RenderSystem.getInverseViewRotationMatrix()); // removed
        Matrix4f matrix = new Matrix4f();

        matrix.mul(context.stack.last().pose());

        Vector3d translation = new Vector3d(matrix.getTranslation(Vectors.TEMP_3F));

        translation.add(camera.position().x, camera.position().y, camera.position().z);
        context.stack.pushPose();
        // [MC 26.2] PoseStack.loadIdentity/multiplyPositionMatrix removed
        // context.stack.loadIdentity();
        context.stack = new PoseStack();
        // context.stack.multiplyPositionMatrix(new Matrix4f(RenderSystem.getInverseViewRotationMatrix()).invert());

        this.pos.set(translation);
        this.vel.set(0F, 0F, 1F);
        this.rot.set(matrix).transform(this.vel);

        context.stack.popPose();
    }

    @Override
    public void tick(IEntity entity)
    {
        Level world = entity.getWorld();
        boolean paused = this.form.paused.get();
        Vector3f temp3f = new Vector3f();

        if (world != null && !paused)
        {
            float velocity = this.form.velocity.get();
            int count = this.form.count.get();
            int frequency = this.form.frequency.get();

            if (this.tick <= 0)
            {
                Matrix3f m = Matrices.TEMP_3F;
                Vector3f v = Vectors.TEMP_3F;
                ParticleSettings settings = this.form.settings.get();
                ParticleType type = BuiltInRegistries.PARTICLE_TYPE.get(settings.particle).map(ref -> ref.value()).orElse(null);
                ParticleOptions effect = ParticleTypes.FLAME;

                try
                {
                    if (type != null)
                    {
                        String args = settings.arguments.isEmpty() ? "" : settings.arguments;
                        effect = BuiltInRegistries.PARTICLE_TYPE.get(settings.particle).map(ref -> {
                            ParticleOptions opt = ParticleTypes.FLAME;
                            return opt;
                        }).orElse(ParticleTypes.FLAME);
                    }
                }
                catch (Exception e)
                {}

                for (int i = 0; i < count; i++)
                {
                    float velocityX = this.vel.x * velocity;
                    float velocityY = this.vel.y * velocity;
                    float velocityZ = this.vel.z * velocity;
                    float sh = MathUtils.toRad(this.form.scatteringYaw.get()) * (float) (Math.random() - 0.5D);
                    float sv = MathUtils.toRad(this.form.scatteringPitch.get()) * (float) (Math.random() - 0.5D);

                    m.identity()
                        .rotateY(sh)
                        .rotateX(sv)
                        .transform(v.set(velocityX, velocityY, velocityZ));

                    temp3f.set(
                        (Math.random() * 2F - 1F) * this.form.offsetX.get(),
                        (Math.random() * 2F - 1F) * this.form.offsetY.get(),
                        (Math.random() * 2F - 1F) * this.form.offsetZ.get()
                    );

                    if (this.form.local.get())
                    {
                        this.rot.transform(temp3f);
                    }

                    double x = this.pos.x + temp3f.x;
                    double y = this.pos.y + temp3f.y;
                    double z = this.pos.z + temp3f.z;

                    world.addParticle(effect, true, true, x, y, z, (double) v.x, (double) v.y, (double) v.z);
                }

                this.tick = frequency;
            }

            this.tick -= 1;
        }
    }
}


