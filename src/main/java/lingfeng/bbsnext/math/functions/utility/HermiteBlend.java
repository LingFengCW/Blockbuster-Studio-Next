package lingfeng.bbsnext.math.functions.utility;

import lingfeng.bbsnext.math.IExpression;
import lingfeng.bbsnext.math.MathBuilder;
import lingfeng.bbsnext.math.functions.NNFunction;

public class HermiteBlend extends NNFunction
{
    public HermiteBlend(MathBuilder builder, IExpression[] expressions, String name) throws Exception
    {
        super(builder, expressions, name);
    }

    @Override
    public int getRequiredArguments()
    {
        return 1;
    }

    @Override
    public double doubleValue()
    {
        double x = this.getArg(0).doubleValue();

        return 3 * x * x - 2 * x * x * x;
    }
}