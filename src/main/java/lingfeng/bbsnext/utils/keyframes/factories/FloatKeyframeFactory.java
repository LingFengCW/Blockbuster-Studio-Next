package lingfeng.bbsnext.utils.keyframes.factories;

import lingfeng.bbsnext.data.types.BaseType;
import lingfeng.bbsnext.data.types.FloatType;
import lingfeng.bbsnext.utils.interps.IInterp;
import lingfeng.bbsnext.utils.interps.Interpolations;
import lingfeng.bbsnext.utils.keyframes.BezierUtils;
import lingfeng.bbsnext.utils.keyframes.Keyframe;

public class FloatKeyframeFactory implements IKeyframeFactory<Float>
{
    @Override
    public Float fromData(BaseType data)
    {
        return data.isNumeric() ? data.asNumeric().floatValue() : 0F;
    }

    @Override
    public BaseType toData(Float value)
    {
        return new FloatType(value);
    }

    @Override
    public Float createEmpty()
    {
        return 0F;
    }

    @Override
    public Float copy(Float value)
    {
        return value;
    }

    @Override
    public Float interpolate(Keyframe<Float> preA, Keyframe<Float> a, Keyframe<Float> b, Keyframe<Float> postB, IInterp interpolation, float x)
    {
        if (interpolation.has(Interpolations.BEZIER))
        {
            return (float) BezierUtils.get(
                a.getValue(), b.getValue(),
                a.getTick(), b.getTick(),
                a.rx, a.ry,
                b.lx, b.ly,
                x
            );
        }

        return IKeyframeFactory.super.interpolate(preA, a, b, postB, interpolation, x);
    }

    @Override
    public Float interpolate(Float preA, Float a, Float b, Float postB, IInterp interpolation, float x)
    {
        return (float) interpolation.interpolate(IInterp.context.set(preA, a, b, postB, x));
    }

    @Override
    public double getY(Float value)
    {
        return value;
    }

    @Override
    public Object yToValue(double y)
    {
        return (float) y;
    }
}