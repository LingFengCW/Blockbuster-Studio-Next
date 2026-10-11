package lingfeng.bbsnext.particles.components.rate;

import lingfeng.bbsnext.data.types.BaseType;
import lingfeng.bbsnext.data.types.MapType;
import lingfeng.bbsnext.math.Constant;
import lingfeng.bbsnext.math.Operation;
import lingfeng.bbsnext.math.molang.MolangException;
import lingfeng.bbsnext.math.molang.MolangParser;
import lingfeng.bbsnext.math.molang.expressions.MolangExpression;
import lingfeng.bbsnext.math.molang.expressions.MolangValue;
import lingfeng.bbsnext.particles.components.IComponentEmitterUpdate;
import lingfeng.bbsnext.particles.components.ParticleComponentBase;
import lingfeng.bbsnext.particles.emitter.ParticleEmitter;

public class ParticleComponentRateInstant extends ParticleComponentRate implements IComponentEmitterUpdate
{
    public static final MolangExpression DEFAULT_PARTICLES = new MolangValue(null, new Constant(10));

    public ParticleComponentRateInstant()
    {
        this.particles = DEFAULT_PARTICLES;
    }

    @Override
    protected void toData(MapType data)
    {
        if (!MolangExpression.isConstant(this.particles, 10))
        {
            data.put("num_particles", this.particles.toData());
        }
    }

    public ParticleComponentBase fromData(BaseType elem, MolangParser parser) throws MolangException
    {
        if (!elem.isMap())
        {
            return super.fromData(elem, parser);
        }

        MapType map = elem.asMap();

        if (map.has("num_particles"))
        {
            this.particles = parser.parseDataSilently(map.get("num_particles"), MolangParser.ONE);
        }

        return super.fromData(map, parser);
    }

    @Override
    public void update(ParticleEmitter emitter)
    {
        double age = emitter.getAge();

        if (emitter.playing && !emitter.paused && Operation.equals(age, 0))
        {
            emitter.setEmitterVariables(0);

            int particles = (int) this.particles.get();

            for (int i = 0, c = particles; i < c; i ++)
            {
                emitter.spawnParticle(0F);
            }
        }
    }
}
