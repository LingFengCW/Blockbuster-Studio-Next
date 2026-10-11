package lingfeng.bbsnext.math.molang.functions;

import lingfeng.bbsnext.math.IExpression;
import lingfeng.bbsnext.math.MathBuilder;
import lingfeng.bbsnext.math.functions.trig.Atan2;

public class Atan2Degrees extends Atan2
{
    public Atan2Degrees(MathBuilder builder, IExpression[] expressions, String name) throws Exception
    {
        super(builder, expressions, name);
    }

    @Override
    public double doubleValue()
    {
        return super.doubleValue() / Math.PI * 180;
    }
}