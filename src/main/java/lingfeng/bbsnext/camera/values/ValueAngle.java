package lingfeng.bbsnext.camera.values;

import lingfeng.bbsnext.camera.data.Angle;
import lingfeng.bbsnext.data.types.BaseType;
import lingfeng.bbsnext.settings.values.base.BaseValueBasic;

public class ValueAngle extends BaseValueBasic<Angle>
{
    public ValueAngle(String id, Angle angle)
    {
        super(id, angle);
    }

    @Override
    public void set(Angle value, int flag)
    {
        this.preNotify();
        this.value.set(value);
        this.postNotify();
    }

    @Override
    public BaseType toData()
    {
        return this.value.toData();
    }

    @Override
    public void fromData(BaseType data)
    {
        this.value.fromData(data.asMap());
    }
}