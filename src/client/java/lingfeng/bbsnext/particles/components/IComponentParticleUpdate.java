package lingfeng.bbsnext.particles.components;

import lingfeng.bbsnext.particles.emitter.Particle;
import lingfeng.bbsnext.particles.emitter.ParticleEmitter;

public interface IComponentParticleUpdate extends IComponentBase
{
    public void update(ParticleEmitter emitter, Particle particle);
}
