package lingfeng.bbsnext.math.molang.expressions;

import lingfeng.bbsnext.data.types.BaseType;
import lingfeng.bbsnext.data.types.DoubleType;
import lingfeng.bbsnext.math.Constant;
import lingfeng.bbsnext.math.IExpression;
import lingfeng.bbsnext.math.molang.MolangParser;

public class MolangValue extends MolangExpression
{
    public IExpression expression;
    public boolean returns;

    public MolangValue(MolangParser context, IExpression expression)
    {
        super(context);

        this.expression = expression;
    }

    public MolangExpression addReturn()
    {
        this.returns = true;

        return this;
    }

    @Override
    public double get()
    {
        return this.expression.get().doubleValue();
    }

    @Override
    public String toString()
    {
        return (this.returns ? MolangParser.RETURN : "") + this.expression.toString();
    }

    @Override
    public BaseType toData()
    {
        if (this.expression instanceof Constant)
        {
            return new DoubleType(this.expression.get().doubleValue());
        }

        return super.toData();
    }
}