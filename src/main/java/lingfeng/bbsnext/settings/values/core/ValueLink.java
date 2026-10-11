package lingfeng.bbsnext.settings.values.core;

import lingfeng.bbsnext.resources.Link;
import lingfeng.bbsnext.settings.values.base.BaseKeyframeFactoryValue;
import lingfeng.bbsnext.utils.keyframes.factories.KeyframeFactories;

public class ValueLink extends BaseKeyframeFactoryValue<Link>
{
    public ValueLink(String id, Link defaultValue)
    {
        super(id, KeyframeFactories.LINK, defaultValue);
    }

    @Override
    public String toString()
    {
        return this.value == null ? "" : this.value.toString();
    }
}