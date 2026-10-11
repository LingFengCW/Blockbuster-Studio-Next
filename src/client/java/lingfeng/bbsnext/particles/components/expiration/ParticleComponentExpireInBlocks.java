package lingfeng.bbsnext.particles.components.expiration;

import lingfeng.bbsnext.particles.components.IComponentParticleUpdate;
import lingfeng.bbsnext.particles.emitter.Particle;
import lingfeng.bbsnext.particles.emitter.ParticleEmitter;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.state.BlockState;

public class ParticleComponentExpireInBlocks extends ParticleComponentExpireBlocks implements IComponentParticleUpdate
{
    @Override
    public void update(ParticleEmitter emitter, Particle particle)
    {
        if (particle.isDead() || emitter.world == null)
        {
            return;
        }

        BlockState current = this.getBlock(emitter, particle);

        for (String block : this.blocks)
        {
            if (BuiltInRegistries.BLOCK.getKey(current.getBlock()).toString().equals(block))
            {
                particle.setDead();

                return;
            }
        }
    }
}
