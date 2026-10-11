package lingfeng.bbsnext.cubic.model;

import lingfeng.bbsnext.data.IDataSerializable;
import lingfeng.bbsnext.data.types.BaseType;
import lingfeng.bbsnext.data.types.MapType;
import lingfeng.bbsnext.utils.pose.Transform;

public class ArmorSlot implements IDataSerializable
{
    public String group = "";
    public final Transform transform = new Transform();

    @Override
    public BaseType toData()
    {
        /* Unnecessary yet */
        return new MapType();
    }

    @Override
    public void fromData(BaseType data)
    {
        if (data.isString())
        {
            this.transform.identity();
            this.group = data.asString();
        }
        else if (data.isMap())
        {
            MapType map = data.asMap();

            this.transform.fromData(map.getMap("transform"));
            this.transform.toRad();
            this.group = map.getString("group");
        }
    }
}

