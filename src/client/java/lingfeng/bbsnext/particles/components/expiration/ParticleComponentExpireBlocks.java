package lingfeng.bbsnext.particles.components.expiration;

import lingfeng.bbsnext.data.DataStorageUtils;
import lingfeng.bbsnext.data.types.BaseType;
import lingfeng.bbsnext.math.molang.MolangException;
import lingfeng.bbsnext.math.molang.MolangParser;
import lingfeng.bbsnext.particles.components.ParticleComponentBase;
import lingfeng.bbsnext.particles.emitter.Particle;
import lingfeng.bbsnext.particles.emitter.ParticleEmitter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import org.joml.Vector3d;

import java.util.ArrayList;
import java.util.List;

public abstract class ParticleComponentExpireBlocks extends ParticleComponentBase
{
    public List<String> blocks = new ArrayList<>();

    @Override
    public BaseType toData()
    {
        return DataStorageUtils.stringListToData(this.blocks);
    }

    @Override
    public ParticleComponentBase fromData(BaseType data, MolangParser parser) throws MolangException
    {
        if (!data.isList())
        {
            return super.fromData(data, parser);
        }

        this.blocks = DataStorageUtils.stringListFromData(data);

        return super.fromData(data, parser);
    }

    public BlockState getBlock(ParticleEmitter emitter, Particle particle)
    {
        if (emitter.world == null)
        {
            return null;
        }

        Vector3d position = particle.getGlobalPosition(emitter);

        return emitter.world.getBlockState(new BlockPos((int) position.x, (int) position.y, (int) position.z));
    }
}
