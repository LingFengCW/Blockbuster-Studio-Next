package lingfeng.bbsnext.particles.components;

import lingfeng.bbsnext.particles.emitter.Particle;
import lingfeng.bbsnext.particles.emitter.ParticleEmitter;

public interface IComponentParticleInitialize extends IComponentBase
{
    public void apply(ParticleEmitter emitter, Particle particle);
}
