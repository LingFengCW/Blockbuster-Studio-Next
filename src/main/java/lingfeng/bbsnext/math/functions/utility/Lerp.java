package lingfeng.bbsnext.math.functions.utility;

import lingfeng.bbsnext.math.IExpression;
import lingfeng.bbsnext.math.MathBuilder;
import lingfeng.bbsnext.math.functions.NNFunction;
import lingfeng.bbsnext.utils.interps.Lerps;

public class Lerp extends NNFunction
{
    public Lerp(MathBuilder builder, IExpression[] expressions, String name) throws Exception
    {
        super(builder, expressions, name);
    }

    @Override
    public int getRequiredArguments()
    {
        return 3;
    }

    @Override
    public double doubleValue()
    {
        return Lerps.lerp(this.getArg(0).doubleValue(), this.getArg(1).doubleValue(), this.getArg(2).doubleValue());
    }
}