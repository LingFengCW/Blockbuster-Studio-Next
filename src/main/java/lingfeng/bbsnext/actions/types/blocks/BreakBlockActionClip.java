package lingfeng.bbsnext.actions.types.blocks;

import lingfeng.bbsnext.actions.SuperFakePlayer;
import lingfeng.bbsnext.film.Film;
import lingfeng.bbsnext.film.replays.Replay;
import lingfeng.bbsnext.settings.values.numeric.ValueInt;
import lingfeng.bbsnext.utils.clips.Clip;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;

public class BreakBlockActionClip extends BlockActionClip
{
    public final ValueInt progress = new ValueInt("progress", 0);

    public BreakBlockActionClip()
    {
        super();

        this.add(this.progress);
    }

    @Override
    public void applyAction(LivingEntity actor, SuperFakePlayer player, Film film, Replay replay, int tick)
    {
        player.level().destroyBlockProgress(player.getId(), new BlockPos(this.x.get(), this.y.get(), this.z.get()), this.progress.get());
    }

    @Override
    protected Clip create()
    {
        return new BreakBlockActionClip();
    }
}