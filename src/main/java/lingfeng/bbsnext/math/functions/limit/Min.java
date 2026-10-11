package lingfeng.bbsnext.math.functions.limit;

import lingfeng.bbsnext.math.IExpression;
import lingfeng.bbsnext.math.MathBuilder;
import lingfeng.bbsnext.math.functions.NNFunction;

public class Min extends NNFunction
{
    public Min(MathBuilder builder, IExpression[] expressions, String name) throws Exception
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
        return Math.min(this.getArg(0).doubleValue(), this.getArg(1).doubleValue());
    }
}