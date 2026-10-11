package lingfeng.bbsnext.forms.values;

import lingfeng.bbsnext.cubic.animation.ActionsConfig;
import lingfeng.bbsnext.settings.values.base.BaseKeyframeFactoryValue;
import lingfeng.bbsnext.utils.keyframes.factories.KeyframeFactories;

public class ValueActionsConfig extends BaseKeyframeFactoryValue<ActionsConfig>
{
    public ValueActionsConfig(String id, ActionsConfig value)
    {
        super(id, KeyframeFactories.ACTIONS_CONFIG, value);
    }
}