package lingfeng.bbsnext.settings.values.numeric;

import lingfeng.bbsnext.data.types.BaseType;
import lingfeng.bbsnext.data.types.DoubleType;
import lingfeng.bbsnext.settings.values.base.BaseValueNumber;
import lingfeng.bbsnext.utils.MathUtils;
import lingfeng.bbsnext.utils.keyframes.factories.KeyframeFactories;

public class ValueDouble extends BaseValueNumber<Double>
{
    public ValueDouble(String id, Double defaultValue)
    {
        this(id, defaultValue, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY);
    }

    public ValueDouble(String id, Double defaultValue, Double min, Double max)
    {
        super(id, KeyframeFactories.DOUBLE, defaultValue, min, max);
    }

    @Override
    protected Double clamp(Double value)
    {
        return MathUtils.clamp(value, this.min, this.max);
    }

    @Override
    public BaseType toData()
    {
        return new DoubleType(this.value);
    }

    @Override
    public void fromData(BaseType data)
    {
        if (data.isNumeric())
        {
            this.value = data.asNumeric().doubleValue();
        }
    }

    @Override
    public String toString()
    {
        return Double.toString(this.value);
    }
}