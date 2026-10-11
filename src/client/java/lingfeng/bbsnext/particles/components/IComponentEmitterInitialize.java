package lingfeng.bbsnext.particles.components;

import lingfeng.bbsnext.particles.emitter.ParticleEmitter;

public interface IComponentEmitterInitialize extends IComponentBase
{
    public void apply(ParticleEmitter emitter);
}
