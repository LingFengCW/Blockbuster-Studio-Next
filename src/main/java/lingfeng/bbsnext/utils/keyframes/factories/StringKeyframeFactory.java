package lingfeng.bbsnext.utils.keyframes.factories;

import lingfeng.bbsnext.data.types.BaseType;
import lingfeng.bbsnext.data.types.StringType;
import lingfeng.bbsnext.utils.interps.IInterp;

public class StringKeyframeFactory implements IKeyframeFactory<String>
{
    @Override
    public String fromData(BaseType data)
    {
        return data.isString() ? data.asString() : "";
    }

    @Override
    public BaseType toData(String value)
    {
        return new StringType(value);
    }

    @Override
    public String createEmpty()
    {
        return "";
    }

    @Override
    public String copy(String value)
    {
        return value;
    }

    @Override
    public String interpolate(String preA, String a, String b, String postB, IInterp interpolation, float x)
    {
        return a;
    }
}