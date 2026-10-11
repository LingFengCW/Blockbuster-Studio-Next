package lingfeng.bbsnext.utils.keyframes.factories;

import lingfeng.bbsnext.data.DataStorageUtils;
import lingfeng.bbsnext.data.types.BaseType;
import lingfeng.bbsnext.utils.interps.IInterp;
import lingfeng.bbsnext.utils.interps.Interpolations;
import lingfeng.bbsnext.utils.keyframes.BezierUtils;
import lingfeng.bbsnext.utils.keyframes.Keyframe;
import org.joml.Vector4f;

public class Vector4fKeyframeFactory implements IKeyframeFactory<Vector4f>
{
    private Vector4f i = new Vector4f();

    @Override
    public Vector4f fromData(BaseType data)
    {
        return data.isList() ? DataStorageUtils.vector4fFromData(data.asList()) : new Vector4f();
    }

    @Override
    public BaseType toData(Vector4f value)
    {
        return DataStorageUtils.vector4fToData(value);
    }

    @Override
    public Vector4f createEmpty()
    {
        return new Vector4f();
    }

    @Override
    public Vector4f copy(Vector4f value)
    {
        return new Vector4f(value);
    }

    @Override
    public Vector4f interpolate(Keyframe<Vector4f> preA, Keyframe<Vector4f> a, Keyframe<Vector4f> b, Keyframe<Vector4f> postB, IInterp interpolation, float x)
    {
        if (interpolation.has(Interpolations.BEZIER))
        {
            this.i.x = (float) BezierUtils.get(a.getValue().x, b.getValue().x, a.getTick(), b.getTick(), a.rx, a.ry, b.lx, b.ly, x);
            this.i.y = (float) BezierUtils.get(a.getValue().y, b.getValue().y, a.getTick(), b.getTick(), a.rx, a.ry, b.lx, b.ly, x);
            this.i.z = (float) BezierUtils.get(a.getValue().z, b.getValue().z, a.getTick(), b.getTick(), a.rx, a.ry, b.lx, b.ly, x);
            this.i.w = (float) BezierUtils.get(a.getValue().w, b.getValue().w, a.getTick(), b.getTick(), a.rx, a.ry, b.lx, b.ly, x);

            return this.i;
        }

        return IKeyframeFactory.super.interpolate(preA, a, b, postB, interpolation, x);
    }

    @Override
    public Vector4f interpolate(Vector4f preA, Vector4f a, Vector4f b, Vector4f postB, IInterp interpolation, float x)
    {
        this.i.x = (float) interpolation.interpolate(IInterp.context.set(preA.x, a.x, b.x, postB.x, x));
        this.i.y = (float) interpolation.interpolate(IInterp.context.set(preA.y, a.y, b.y, postB.y, x));
        this.i.z = (float) interpolation.interpolate(IInterp.context.set(preA.z, a.z, b.z, postB.z, x));
        this.i.w = (float) interpolation.interpolate(IInterp.context.set(preA.w, a.w, b.w, postB.w, x));

        return this.i;
    }
}