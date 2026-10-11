package lingfeng.bbsnext.particles.components;

import lingfeng.bbsnext.data.types.BaseType;
import lingfeng.bbsnext.data.types.MapType;
import lingfeng.bbsnext.math.molang.MolangException;
import lingfeng.bbsnext.math.molang.MolangParser;

public abstract class ParticleComponentBase
{
    public BaseType toData()
    {
        MapType data = new MapType();

        this.toData(data);

        return data;
    }

    protected void toData(MapType data)
    {}

    public ParticleComponentBase fromData(BaseType data, MolangParser parser) throws MolangException
    {
        return this;
    }

    public boolean canBeEmpty()
    {
        return false;
    }
}
