package lingfeng.bbsnext.settings.values.core;

import lingfeng.bbsnext.settings.values.base.BaseKeyframeFactoryValue;
import lingfeng.bbsnext.utils.keyframes.factories.KeyframeFactories;
import lingfeng.bbsnext.utils.pose.Transform;

public class ValueTransform extends BaseKeyframeFactoryValue<Transform>
{
    public ValueTransform(String id, Transform transform)
    {
        super(id, KeyframeFactories.TRANSFORM, transform);
    }
}