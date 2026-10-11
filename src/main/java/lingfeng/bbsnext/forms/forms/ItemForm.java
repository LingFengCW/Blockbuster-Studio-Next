package lingfeng.bbsnext.forms.forms;

import lingfeng.bbsnext.settings.values.core.ValueColor;
import lingfeng.bbsnext.forms.values.ValueModelTransformationMode;
import lingfeng.bbsnext.settings.values.mc.ValueItemStack;
import lingfeng.bbsnext.utils.colors.Color;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class ItemForm extends Form
{
    public final ValueItemStack stack = new ValueItemStack("item_stack");
    public final ValueModelTransformationMode modelTransform = new ValueModelTransformationMode("modelTransform", ItemDisplayContext.NONE);
    public final ValueColor color = new ValueColor("color", Color.white());

    public ItemForm()
    {
        this.add(this.stack);
        this.add(this.modelTransform);
        this.add(this.color);
    }

    @Override
    protected String getDefaultDisplayName()
    {
        ItemStack stack = this.stack.get();

        if (stack == null || stack.isEmpty())
        {
            return "item";
        }

        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }
}