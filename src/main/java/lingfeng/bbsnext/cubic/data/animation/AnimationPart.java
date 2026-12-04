package lingfeng.bbsnext.cubic.data.animation;

import lingfeng.bbsnext.data.IMapSerializable;
import lingfeng.bbsnext.data.types.BaseType;
import lingfeng.bbsnext.data.types.ListType;
import lingfeng.bbsnext.data.types.MapType;
import lingfeng.bbsnext.data.types.StringType;
import lingfeng.bbsnext.math.Constant;
import lingfeng.bbsnext.math.molang.MolangParser;
import lingfeng.bbsnext.math.molang.expressions.MolangExpression;
import lingfeng.bbsnext.math.molang.expressions.MolangValue;
import lingfeng.bbsnext.utils.interps.IInterp;
import lingfeng.bbsnext.utils.keyframes.Keyframe;
import lingfeng.bbsnext.utils.keyframes.KeyframeChannel;

import java.util.List;
import lingfeng.bbsnext.BBSMod;

public class AnimationPart implements IMapSerializable
{
    public final KeyframeChannel<MolangExpression> x = new KeyframeChannel<>("x", null);
    public final KeyframeChannel<MolangExpression> y = new KeyframeChannel<>("y", null);
    public final KeyframeChannel<MolangExpression> z = new KeyframeChannel<>("z", null);

    public final KeyframeChannel<MolangExpression> sx = new KeyframeChannel<>("sx", null);
    public final KeyframeChannel<MolangExpression> sy = new KeyframeChannel<>("sy", null);
    public final KeyframeChannel<MolangExpression> sz = new KeyframeChannel<>("sz", null);

    public final KeyframeChannel<MolangExpression> rx = new KeyframeChannel<>("rx", null);
    public final KeyframeChannel<MolangExpression> ry = new KeyframeChannel<>("ry", null);
    public final KeyframeChannel<MolangExpression> rz = new KeyframeChannel<>("rz", null);

    public final List<KeyframeChannel<MolangExpression>> channels = List.of(this.x, this.y, this.z, this.sx, this.sy, this.sz, this.rx, this.ry, this.rz);

    private MolangParser parser;

    public AnimationPart(MolangParser parser)
    {
        this.parser = parser;
    }

    @Override
    public void fromData(MapType data)
    {
        if (data.has("translate")) parseChannel(this.x, this.y, this.z, data.get("translate"), MolangParser.ZERO);
        if (data.has("scale")) parseChannel(this.sx, this.sy, this.sz, data.get("scale"), MolangParser.ONE);
        if (data.has("rotate")) parseChannel(this.rx, this.ry, this.rz, data.get("rotate"), MolangParser.ZERO);
    }

    private void parseChannel(KeyframeChannel<MolangExpression> x, KeyframeChannel<MolangExpression> y, KeyframeChannel<MolangExpression> z, BaseType data, MolangExpression defaultValue)
    {
        if (BaseType.isList(data))
        {
            for (BaseType keyframe : (ListType) data)
            {
                this.parseAnimationVector(x, y, z, keyframe, defaultValue);
            }
        }

        x.sort();
        y.sort();
        z.sort();
    }

    private void parseAnimationVector(KeyframeChannel<MolangExpression> x, KeyframeChannel<MolangExpression> y, KeyframeChannel<MolangExpression> z, BaseType data, MolangExpression defaultValue)
    {
        ListType values = (ListType) data;

        if (values.size() >= 5)
        {
            double time = values.getDouble(0) * 20F;
            IInterp interp = AnimationInterpolation.byName(values.getString(1));

            int xIndex = x.insert((float) time, this.parseValue(this.parser, values.get(2), defaultValue));
            int yIndex = y.insert((float) time, this.parseValue(this.parser, values.get(3), defaultValue));
            int zIndex = z.insert((float) time, this.parseValue(this.parser, values.get(4), defaultValue));

            x.get(xIndex).getInterpolation().setInterp(interp);
            y.get(yIndex).getInterpolation().setInterp(interp);
            z.get(zIndex).getInterpolation().setInterp(interp);
        }
    }

    private MolangExpression parseValue(MolangParser parser, BaseType element, MolangExpression defaultValue)
    {
        if (element.isNumeric())
        {
            return new MolangValue(parser, new Constant(element.asNumeric().doubleValue()));
        }

        try
        {
            return parser.parseExpression(((StringType) element).value);
        }
        catch (Exception e)
        {
            BBSMod.LOGGER.error("Exception", e);
        }

        return defaultValue;
    }

    @Override
    public void toData(MapType data)
    {
        data.put("translate", this.serializeChannel(this.x, this.y, this.z));
        data.put("scale", this.serializeChannel(this.sx, this.sy, this.sz));
        data.put("rotate", this.serializeChannel(this.rx, this.ry, this.rz));
    }

    private ListType serializeChannel(KeyframeChannel<MolangExpression> x, KeyframeChannel<MolangExpression> y, KeyframeChannel<MolangExpression> z)
    {
        ListType list = new ListType();
        int size = Math.max(x.getKeyframes().size(), Math.max(y.getKeyframes().size(), z.getKeyframes().size()));

        for (int i = 0; i < size; i++)
        {
            Keyframe<MolangExpression> kx = x.get(i);
            Keyframe<MolangExpression> ky = y.get(i);
            Keyframe<MolangExpression> kz = z.get(i);

            if (kx == null && ky == null && kz == null)
            {
                continue;
            }

            Keyframe<MolangExpression> first = kx != null ? kx : (ky != null ? ky : kz);
            ListType keyframeList = new ListType();

            /* fromData 侧时间 = 秒 * 20F，这里必须除回去，否则每次存读都把 time 放大 20 倍。 */
            keyframeList.addDouble(first.getTick() / 20F);

            String easing = AnimationInterpolation.toName(first.getInterpolation().getInterp());
            keyframeList.addString(easing == null ? "linear" : easing);

            keyframeList.add(this.serializeValue(kx));
            keyframeList.add(this.serializeValue(ky));
            keyframeList.add(this.serializeValue(kz));

            list.add(keyframeList);
        }

        return list;
    }

    private BaseType serializeValue(Keyframe<MolangExpression> keyframe)
    {
        if (keyframe == null || keyframe.getValue() == null)
        {
            return MolangParser.ZERO.toData();
        }

        return keyframe.getValue().toData();
    }
}
