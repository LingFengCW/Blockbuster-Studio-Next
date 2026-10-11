package lingfeng.bbsnext.math.functions.trig;

import lingfeng.bbsnext.math.IExpression;
import lingfeng.bbsnext.math.MathBuilder;
import lingfeng.bbsnext.math.functions.NNFunction;

public class Atan2 extends NNFunction
{
    public Atan2(MathBuilder builder, IExpression[] expressions, String name) throws Exception
    {
        super(builder, expressions, name);
    }

    @Override
    public int getRequiredArguments()
    {
        return 2;
    }

    @Override
    public double doubleValue()
    {
        return Math.atan2(this.getArg(0).doubleValue(), this.getArg(1).doubleValue());
    }
}
