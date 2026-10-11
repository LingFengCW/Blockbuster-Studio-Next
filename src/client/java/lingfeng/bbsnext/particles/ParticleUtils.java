package lingfeng.bbsnext.particles;

import lingfeng.bbsnext.data.types.ListType;
import lingfeng.bbsnext.math.molang.MolangException;
import lingfeng.bbsnext.math.molang.MolangParser;
import lingfeng.bbsnext.math.molang.expressions.MolangExpression;

public class ParticleUtils
{
    public static ListType vectorToList(MolangExpression[] expressions)
    {
        ListType list = new ListType();

        for (MolangExpression expression : expressions)
        {
            list.add(expression.toData());
        }

        return list;
    }

    public static void vectorFromList(ListType list, MolangExpression[] expressions, MolangParser parser) throws MolangException
    {
        if (list.size() >= expressions.length)
        {
            for (int i = 0; i < expressions.length; i++)
            {
                expressions[i] = parser.parseDataSilently(list.get(i));
            }
        }
    }
}
