package lingfeng.bbsnext.particles.components.motion;

import lingfeng.bbsnext.data.types.BaseType;
import lingfeng.bbsnext.data.types.MapType;
import lingfeng.bbsnext.math.molang.MolangException;
import lingfeng.bbsnext.math.molang.MolangParser;
import lingfeng.bbsnext.math.molang.expressions.MolangExpression;
import lingfeng.bbsnext.particles.components.IComponentParticleInitialize;
import lingfeng.bbsnext.particles.components.ParticleComponentBase;
import lingfeng.bbsnext.particles.emitter.Particle;
import lingfeng.bbsnext.particles.emitter.ParticleEmitter;

public class ParticleComponentInitialSpin extends ParticleComponentBase implements IComponentParticleInitialize
{
    public MolangExpression rotation = MolangParser.ZERO;
    public MolangExpression rate = MolangParser.ZERO;

    @Override
    protected void toData(MapType data)
    {
        if (!MolangExpression.isZero(this.rotation)) data.put("rotation", this.rotation.toData());
        if (!MolangExpression.isZero(this.rate)) data.put("rotation_rate", this.rate.toData());
    }

    @Override
    public ParticleComponentBase fromData(BaseType data, MolangParser parser) throws MolangException
    {
        if (!data.isMap())
        {
            return super.fromData(data, parser);
        }

        MapType map = data.asMap();

        if (map.has("rotation")) this.rotation = parser.parseDataSilently(map.get("rotation"));
        if (map.has("rotation_rate")) this.rate = parser.parseDataSilently(map.get("rotation_rate"));

        return super.fromData(map, parser);
    }

    @Override
    public void apply(ParticleEmitter emitter, Particle particle)
    {
        particle.initialRotation = (float) this.rotation.get();
        particle.rotationVelocity = (float) this.rate.get() / 20;
    }
}
