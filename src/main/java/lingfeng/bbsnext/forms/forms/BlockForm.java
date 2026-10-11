package lingfeng.bbsnext.forms.forms;

import lingfeng.bbsnext.settings.values.mc.ValueBlockState;
import lingfeng.bbsnext.settings.values.core.ValueColor;
import lingfeng.bbsnext.utils.colors.Color;
import net.minecraft.core.registries.BuiltInRegistries;

public class BlockForm extends Form
{
    public final ValueBlockState blockState = new ValueBlockState("block_state");
    public final ValueColor color = new ValueColor("color", Color.white());

    public BlockForm()
    {
        this.add(this.blockState);
        this.add(this.color);
    }

    @Override
    protected String getDefaultDisplayName()
    {
        return BuiltInRegistries.BLOCK.getKey(this.blockState.get().getBlock()).toString();
    }
}