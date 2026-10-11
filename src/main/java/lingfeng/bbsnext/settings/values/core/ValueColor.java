package lingfeng.bbsnext.settings.values.core;

import lingfeng.bbsnext.settings.values.base.BaseKeyframeFactoryValue;
import lingfeng.bbsnext.utils.colors.Color;
import lingfeng.bbsnext.utils.keyframes.factories.KeyframeFactories;

public class ValueColor extends BaseKeyframeFactoryValue<Color>
{
    public ValueColor(String id, Color value)
    {
        super(id, KeyframeFactories.COLOR, value);
    }
}