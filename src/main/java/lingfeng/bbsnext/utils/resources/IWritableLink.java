package lingfeng.bbsnext.utils.resources;

import lingfeng.bbsnext.data.IDataSerializable;
import lingfeng.bbsnext.data.types.BaseType;
import lingfeng.bbsnext.resources.Link;

public interface IWritableLink extends IDataSerializable<BaseType>
{
    public Link copy();
}