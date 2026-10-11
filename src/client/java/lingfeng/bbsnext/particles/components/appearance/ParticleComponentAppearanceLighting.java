package lingfeng.bbsnext.particles.components.appearance;

import lingfeng.bbsnext.particles.components.IComponentEmitterInitialize;
import lingfeng.bbsnext.particles.components.ParticleComponentBase;
import lingfeng.bbsnext.particles.emitter.ParticleEmitter;

public class ParticleComponentAppearanceLighting extends ParticleComponentBase implements IComponentEmitterInitialize
{
    @Override
    public void apply(ParticleEmitter emitter)
    {
        emitter.lit = false;
    }

    @Override
    public boolean canBeEmpty()
    {
        return true;
    }
}
