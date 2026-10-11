package lingfeng.bbsnext.actions.types.chat;

import lingfeng.bbsnext.actions.SuperFakePlayer;
import lingfeng.bbsnext.actions.types.ActionClip;
import lingfeng.bbsnext.film.Film;
import lingfeng.bbsnext.film.replays.Replay;
import lingfeng.bbsnext.settings.values.core.ValueString;
import lingfeng.bbsnext.utils.StringUtils;
import lingfeng.bbsnext.utils.clips.Clip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class ChatActionClip extends ActionClip
{
    public final ValueString message = new ValueString("message", "");

    public ChatActionClip()
    {
        this.add(this.message);
    }

    @Override
    public void applyAction(LivingEntity actor, SuperFakePlayer player, Film film, Replay replay, int tick)
    {
        for (Player entity : player.level().players())
        {
            entity.sendSystemMessage(Component.literal(StringUtils.processColoredText(this.message.get())));
        }
    }

    @Override
    protected Clip create()
    {
        return new ChatActionClip();
    }
}