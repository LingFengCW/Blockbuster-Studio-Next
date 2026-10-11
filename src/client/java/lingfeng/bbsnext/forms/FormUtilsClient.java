package lingfeng.bbsnext.forms;

import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import lingfeng.bbsnext.forms.forms.AnchorForm;
import lingfeng.bbsnext.forms.forms.BillboardForm;
import lingfeng.bbsnext.forms.forms.BlockForm;
import lingfeng.bbsnext.forms.forms.ExtrudedForm;
import lingfeng.bbsnext.forms.forms.Form;
import lingfeng.bbsnext.forms.forms.FramebufferForm;
import lingfeng.bbsnext.forms.forms.ItemForm;
import lingfeng.bbsnext.forms.forms.LabelForm;
import lingfeng.bbsnext.forms.forms.MobForm;
import lingfeng.bbsnext.forms.forms.ModelForm;
import lingfeng.bbsnext.forms.forms.ParticleForm;
import lingfeng.bbsnext.forms.forms.TrailForm;
import lingfeng.bbsnext.forms.forms.VanillaParticleForm;
import lingfeng.bbsnext.forms.renderers.AnchorFormRenderer;
import lingfeng.bbsnext.forms.renderers.BillboardFormRenderer;
import lingfeng.bbsnext.forms.renderers.BlockFormRenderer;
import lingfeng.bbsnext.forms.renderers.ExtrudedFormRenderer;
import lingfeng.bbsnext.forms.renderers.FormRenderer;
import lingfeng.bbsnext.forms.renderers.FormRenderingContext;
import lingfeng.bbsnext.forms.renderers.FramebufferFormRenderer;
import lingfeng.bbsnext.forms.renderers.ItemFormRenderer;
import lingfeng.bbsnext.forms.renderers.LabelFormRenderer;
import lingfeng.bbsnext.forms.renderers.MobFormRenderer;
import lingfeng.bbsnext.forms.renderers.ModelFormRenderer;
import lingfeng.bbsnext.forms.renderers.ParticleFormRenderer;
import lingfeng.bbsnext.forms.renderers.TrailFormRenderer;
import lingfeng.bbsnext.forms.renderers.VanillaParticleFormRenderer;
import lingfeng.bbsnext.ui.framework.UIContext;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Stack;

public class FormUtilsClient
{
    private static Map<Class, IFormRendererFactory> map = new HashMap<>();
    private static CustomVertexConsumer customVertexConsumer;
    private static Stack<Form> currentForm = new Stack<>();

    static
    {
        // [MC 26.2] Simplified: removed TexturedRenderTypess and old RenderTypes API
        // The entire render layer system changed - use a single fallback builder
        customVertexConsumer = new CustomVertexConsumer(new BufferBuilder(new ByteBufferBuilder(1536), PrimitiveTopology.TRIANGLES, DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP));

        register(BillboardForm.class, BillboardFormRenderer::new);
        register(ExtrudedForm.class, ExtrudedFormRenderer::new);
        register(LabelForm.class, LabelFormRenderer::new);
        register(ModelForm.class, ModelFormRenderer::new);
        register(ParticleForm.class, ParticleFormRenderer::new);
        register(BlockForm.class, BlockFormRenderer::new);
        register(ItemForm.class, ItemFormRenderer::new);
        register(AnchorForm.class, AnchorFormRenderer::new);
        register(MobForm.class, MobFormRenderer::new);
        register(VanillaParticleForm.class, VanillaParticleFormRenderer::new);
        register(TrailForm.class, TrailFormRenderer::new);
        register(FramebufferForm.class, FramebufferFormRenderer::new);
    }

    public static CustomVertexConsumer getProvider()
    {
        return customVertexConsumer;
    }

    public static <T extends Form> void register(Class<T> clazz, IFormRendererFactory<T> function)
    {
        map.put(clazz, function);
    }

    public static Form getCurrentForm()
    {
        return currentForm.isEmpty() ? null : currentForm.peek();
    }

    public static FormRenderer getRenderer(Form form)
    {
        if (form == null)
        {
            return null;
        }

        if (form.getRenderer() instanceof FormRenderer renderer)
        {
            return renderer;
        }

        IFormRendererFactory factory = map.get(form.getClass());

        if (factory != null)
        {
            FormRenderer formRenderer = factory.create(form);

            form.setRenderer(formRenderer);

            return formRenderer;
        }

        return null;
    }

    public static void renderUI(Form form, UIContext context, int x1, int y1, int x2, int y2)
    {
        FormRenderer renderer = getRenderer(form);

        if (renderer != null)
        {
            renderer.renderUI(context, x1, y1, x2, y2);
        }
    }

    public static void render(Form form, FormRenderingContext context)
    {
        FormRenderer renderer = getRenderer(form);

        if (renderer != null)
        {
            currentForm.push(form);

            try
            {
                renderer.render(context);
            }
            catch (Exception e)
            {
                e.printStackTrace();
            }

            currentForm.pop();
        }
    }

    public static List<String> getBones(Form form)
    {
        FormRenderer renderer = getRenderer(form);

        if (renderer != null)
        {
            return renderer.getBones();
        }

        return Collections.emptyList();
    }

    public static interface IFormRendererFactory <T extends Form>
    {
        public FormRenderer<T> create(T form);
    }
}


