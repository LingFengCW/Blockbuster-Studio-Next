package lingfeng.bbsnext.forms.values;

import lingfeng.bbsnext.forms.forms.utils.Anchor;
import lingfeng.bbsnext.settings.values.base.BaseKeyframeFactoryValue;
import lingfeng.bbsnext.utils.keyframes.factories.KeyframeFactories;

public class ValueAnchor extends BaseKeyframeFactoryValue<Anchor>
{
    public ValueAnchor(String id, Anchor value)
    {
        super(id, KeyframeFactories.ANCHOR, value);
    }
}