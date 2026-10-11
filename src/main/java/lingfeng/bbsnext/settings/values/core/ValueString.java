package lingfeng.bbsnext.settings.values.core;

import lingfeng.bbsnext.settings.values.base.BaseKeyframeFactoryValue;
import lingfeng.bbsnext.utils.keyframes.factories.KeyframeFactories;

public class ValueString extends BaseKeyframeFactoryValue<String>
{
    public ValueString(String id, String defaultValue)
    {
        super(id, KeyframeFactories.STRING, defaultValue);
    }

    @Override
    public String toString()
    {
        return this.value;
    }
}