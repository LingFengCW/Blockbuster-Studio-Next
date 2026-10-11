package lingfeng.bbsnext.forms.values;

import lingfeng.bbsnext.data.types.BaseType;
import lingfeng.bbsnext.data.types.StringType;
import lingfeng.bbsnext.settings.values.base.BaseValueBasic;
import net.minecraft.world.item.ItemDisplayContext;

public class ValueModelTransformationMode extends BaseValueBasic<ItemDisplayContext>
{
    public ValueModelTransformationMode(String id, ItemDisplayContext value)
    {
        super(id, value);
    }

    @Override
    public BaseType toData()
    {
        return new StringType((this.value == null ? ItemDisplayContext.NONE : this.value).getSerializedName());
    }

    @Override
    public void fromData(BaseType data)
    {
        String string = data.isString() ? data.asString() : "";

        this.set(ItemDisplayContext.NONE);

        for (ItemDisplayContext value : ItemDisplayContext.values())
        {
            if (value.getSerializedName().equals(string))
            {
                this.set(value);

                break;
            }
        }
    }
}