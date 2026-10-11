package lingfeng.bbsnext.actions.types.item;

import lingfeng.bbsnext.actions.types.ActionClip;
import lingfeng.bbsnext.settings.values.numeric.ValueBoolean;
import lingfeng.bbsnext.settings.values.mc.ValueItemStack;

public abstract class ItemActionClip extends ActionClip
{
    public final ValueItemStack itemStack = new ValueItemStack("stack");
    public final ValueBoolean hand = new ValueBoolean("hand", true);

    public ItemActionClip()
    {
        super();

        this.add(this.itemStack);
        this.add(this.hand);
    }
}