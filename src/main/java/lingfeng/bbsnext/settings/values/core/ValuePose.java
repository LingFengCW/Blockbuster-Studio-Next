package lingfeng.bbsnext.settings.values.core;

import lingfeng.bbsnext.settings.values.base.BaseKeyframeFactoryValue;
import lingfeng.bbsnext.utils.keyframes.factories.KeyframeFactories;
import lingfeng.bbsnext.utils.pose.Pose;

public class ValuePose extends BaseKeyframeFactoryValue<Pose>
{
    public ValuePose(String id, Pose value)
    {
        super(id, KeyframeFactories.POSE, value);
    }
}