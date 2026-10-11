package lingfeng.bbsnext.actions.types.chat;

import lingfeng.bbsnext.actions.SuperFakePlayer;
import lingfeng.bbsnext.actions.types.ActionClip;
import lingfeng.bbsnext.film.Film;
import lingfeng.bbsnext.film.replays.Replay;
import lingfeng.bbsnext.settings.values.core.ValueString;
import lingfeng.bbsnext.utils.clips.Clip;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.world.entity.LivingEntity;

public class CommandActionClip extends ActionClip
{
    public final ValueString command = new ValueString("command", "");

    public CommandActionClip()
    {
        this.add(this.command);
    }

    @Override
    public void applyAction(LivingEntity actor, SuperFakePlayer player, Film film, Replay replay, int tick)
    {
        this.applyPositionRotation(player, replay, tick);

        String command = this.command.get();
        CommandSourceStack source = actor == null
            ? player.createCommandSourceStack()
            : ((net.minecraft.server.level.ServerLevel)actor.level()).getServer().createCommandSourceStack();

        ((net.minecraft.server.level.ServerLevel)player.level()).getServer().getCommands().performPrefixedCommand(source, command);
    }

    @Override
    protected Clip create()
    {
        return new CommandActionClip();
    }
}