package lingfeng.bbsnext.particles.components.motion;

import lingfeng.bbsnext.data.types.BaseType;
import lingfeng.bbsnext.math.molang.MolangException;
import lingfeng.bbsnext.math.molang.MolangParser;
import lingfeng.bbsnext.math.molang.expressions.MolangExpression;
import lingfeng.bbsnext.particles.ParticleUtils;
import lingfeng.bbsnext.particles.components.IComponentParticleInitialize;
import lingfeng.bbsnext.particles.components.ParticleComponentBase;
import lingfeng.bbsnext.particles.emitter.Particle;
import lingfeng.bbsnext.particles.emitter.ParticleEmitter;

public class ParticleComponentInitialSpeed extends ParticleComponentBase implements IComponentParticleInitialize
{
    public MolangExpression speed = MolangParser.ONE;
    public MolangExpression[] direction;

    @Override
    public BaseType toData()
    {
        if (this.direction != null)
        {
            return ParticleUtils.vectorToList(this.direction);
        }

        return this.speed.toData();
    }

    @Override
    public ParticleComponentBase fromData(BaseType data, MolangParser parser) throws MolangException
    {
        if (data.isList())
        {
            this.direction = new MolangExpression[] {MolangParser.ZERO, MolangParser.ZERO, MolangParser.ZERO};

            ParticleUtils.vectorFromList(data.asList(), this.direction, parser);
        }
        else if (BaseType.isPrimitive(data))
        {
            this.speed = parser.parseDataSilently(data, MolangParser.ONE);
        }

        return super.fromData(data, parser);
    }

    @Override
    public boolean canBeEmpty()
    {
        return true;
    }

    @Override
    public void apply(ParticleEmitter emitter, Particle particle)
    {
        if (this.direction != null)
        {
            particle.speed.set(
                (float) this.direction[0].get(),
                (float) this.direction[1].get(),
                (float) this.direction[2].get()
            );
        }
        else
        {
            float speed = (float) this.speed.get();

            particle.speed.mul(speed);
        }
    }

    @Override
    public int getSortingIndex()
    {
        return 5;
    }
}
