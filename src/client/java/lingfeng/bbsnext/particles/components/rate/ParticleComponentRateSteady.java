package lingfeng.bbsnext.particles.components.rate;

import lingfeng.bbsnext.data.types.BaseType;
import lingfeng.bbsnext.data.types.MapType;
import lingfeng.bbsnext.math.Constant;
import lingfeng.bbsnext.math.molang.MolangException;
import lingfeng.bbsnext.math.molang.MolangParser;
import lingfeng.bbsnext.math.molang.expressions.MolangExpression;
import lingfeng.bbsnext.math.molang.expressions.MolangValue;
import lingfeng.bbsnext.particles.components.IComponentEmitterUpdate;
import lingfeng.bbsnext.particles.components.ParticleComponentBase;
import lingfeng.bbsnext.particles.emitter.ParticleEmitter;

public class ParticleComponentRateSteady extends ParticleComponentRate implements IComponentEmitterUpdate
{
    public static final MolangExpression DEFAULT_PARTICLES = new MolangValue(null, new Constant(50));

    public MolangExpression spawnRate = MolangParser.ONE;

    public ParticleComponentRateSteady()
    {
        this.particles = DEFAULT_PARTICLES;
    }

    @Override
    protected void toData(MapType data)
    {
        if (!MolangExpression.isOne(this.spawnRate)) data.put("spawn_rate", this.spawnRate.toData());
        if (!MolangExpression.isConstant(this.particles, 50)) data.put("max_particles", this.particles.toData());
    }

    public ParticleComponentBase fromData(BaseType data, MolangParser parser) throws MolangException
    {
        if (!data.isMap())
        {
            return super.fromData(data, parser);
        }

        MapType map = data.asMap();

        if (map.has("spawn_rate")) this.spawnRate = parser.parseDataSilently(map.get("spawn_rate"), MolangParser.ONE);
        if (map.has("max_particles")) this.particles = parser.parseDataSilently(map.get("max_particles"), MolangParser.ONE);

        return super.fromData(map, parser);
    }

    @Override
    public void update(ParticleEmitter emitter)
    {
        if (emitter.playing && !emitter.paused)
        {
            float spawnRate = (float) (this.spawnRate.get() / 20D);
            int max = (int) this.particles.get();
            int particles = (int) Math.floor(spawnRate);

            while (emitter.spawnRemainder >= 1F)
            {
                emitter.spawnRemainder -= 1;
                particles += 1;
            }

            for (int i = 0; i < particles; i++)
            {
                if (emitter.particles.size() >= max)
                {
                    break;
                }

                emitter.setEmitterVariables(i / (float) particles);
                emitter.spawnParticle(i / (float) particles);
            }

            emitter.spawnRemainder += spawnRate % 1F;
        }
    }
}
