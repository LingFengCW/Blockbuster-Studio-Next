package lingfeng.bbsnext.utils.keyframes.factories;

import lingfeng.bbsnext.data.types.BaseType;
import lingfeng.bbsnext.data.types.IntType;
import lingfeng.bbsnext.utils.interps.IInterp;
import lingfeng.bbsnext.utils.interps.Interpolations;
import lingfeng.bbsnext.utils.keyframes.BezierUtils;
import lingfeng.bbsnext.utils.keyframes.Keyframe;

public class IntegerKeyframeFactory implements IKeyframeFactory<Integer>
{
    @Override
    public Integer fromData(BaseType data)
    {
        return data.isNumeric() ? data.asNumeric().intValue() : 0;
    }

    @Override
    public BaseType toData(Integer value)
    {
        return new IntType(value);
    }

    @Override
    public Integer createEmpty()
    {
        return 0;
    }

    @Override
    public Integer copy(Integer value)
    {
        return value;
    }

    @Override
    public Integer interpolate(Keyframe<Integer> preA, Keyframe<Integer> a, Keyframe<Integer> b, Keyframe<Integer> postB, IInterp interpolation, float x)
    {
        if (interpolation.has(Interpolations.BEZIER))
        {
            return (int) BezierUtils.get(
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
    public Integer interpolate(Integer preA, Integer a, Integer b, Integer postB, IInterp interpolation, float x)
    {
        return (int) interpolation.interpolate(IInterp.context.set(preA, a, b, postB, x));
    }

    @Override
    public double getY(Integer value)
    {
        return value;
    }

    @Override
    public Object yToValue(double y)
    {
        return (int) y;
    }
}