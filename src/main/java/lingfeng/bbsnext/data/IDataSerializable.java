package lingfeng.bbsnext.data;

import lingfeng.bbsnext.data.types.BaseType;

public interface IDataSerializable <T extends BaseType>
{
    public T toData();

    public void fromData(T data);
}