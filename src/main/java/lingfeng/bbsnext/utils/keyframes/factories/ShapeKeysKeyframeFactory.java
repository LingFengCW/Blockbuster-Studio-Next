package lingfeng.bbsnext.utils.keyframes.factories;

import lingfeng.bbsnext.data.types.BaseType;
import lingfeng.bbsnext.obj.shapes.ShapeKeys;
import lingfeng.bbsnext.utils.interps.IInterp;

import java.util.HashSet;
import java.util.Set;

public class ShapeKeysKeyframeFactory implements IKeyframeFactory<ShapeKeys>
{
    private static Set<String> keys = new HashSet<>();
    private ShapeKeys i = new ShapeKeys();

    @Override
    public ShapeKeys fromData(BaseType data)
    {
        ShapeKeys keys = new ShapeKeys();

        keys.fromData(data.asMap());

        return keys;
    }

    @Override
    public BaseType toData(ShapeKeys value)
    {
        return value.toData();
    }

    @Override
    public ShapeKeys createEmpty()
    {
        return new ShapeKeys();
    }

    @Override
    public ShapeKeys copy(ShapeKeys value)
    {
        return value.copy();
    }

    @Override
    public ShapeKeys interpolate(ShapeKeys preA, ShapeKeys a, ShapeKeys b, ShapeKeys postB, IInterp interpolation, float x)
    {
        this.i.shapeKeys.clear();

        keys.clear();

        if (preA != a && preA != null) keys.addAll(preA.shapeKeys.keySet());
        if (a != null) keys.addAll(a.shapeKeys.keySet());
        if (b != null) keys.addAll(b.shapeKeys.keySet());
        if (postB != b && postB != null) keys.addAll(postB.shapeKeys.keySet());

        for (String key : keys)
        {
            Float fpreA = preA == null ? null : preA.shapeKeys.get(key);
            Float fa = a == null ? null : a.shapeKeys.get(key);
            Float fb = b == null ? null : b.shapeKeys.get(key);
            Float fpostB = postB == null ? null : postB.shapeKeys.get(key);

            this.i.shapeKeys.put(key, (float) interpolation.interpolate(
                IInterp.context.set(
                    fpreA == null ? 0F : fpreA,
                    fa == null ? 0F : fa,
                    fb == null ? 0F : fb,
                    fpostB == null ? 0F : fpostB, x
                )
            ));
        }

        return this.i;
    }
}