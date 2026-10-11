package lingfeng.bbsnext.forms.values;

import lingfeng.bbsnext.obj.shapes.ShapeKeys;
import lingfeng.bbsnext.settings.values.base.BaseKeyframeFactoryValue;
import lingfeng.bbsnext.utils.keyframes.factories.KeyframeFactories;

public class ValueShapeKeys extends BaseKeyframeFactoryValue<ShapeKeys>
{
    public ValueShapeKeys(String id, ShapeKeys value)
    {
        super(id, KeyframeFactories.SHAPE_KEYS, value);
    }
}