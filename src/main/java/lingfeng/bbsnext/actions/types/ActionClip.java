package lingfeng.bbsnext.actions.types;

import lingfeng.bbsnext.actions.SuperFakePlayer;
import lingfeng.bbsnext.film.Film;
import lingfeng.bbsnext.film.replays.Replay;
import lingfeng.bbsnext.film.replays.ReplayKeyframes;
import lingfeng.bbsnext.forms.entities.IEntity;
import lingfeng.bbsnext.settings.values.numeric.ValueFloat;
import lingfeng.bbsnext.settings.values.numeric.ValueInt;
import lingfeng.bbsnext.settings.values.core.ValueString;
import lingfeng.bbsnext.utils.clips.Clip;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public abstract class ActionClip extends Clip
{
    public final ValueInt frequency = new ValueInt("frequency", 0, 0, 1000);

    /** 片段内局部循环：0=不循环（按 duration 走一次），>0 = 在 duration 内重复这么多次，
     *  -1 = 在 duration 内无限重复（每到频率点触发）。循环只改"片段局部进度"，不改变片段在时间轴上的落点。 */
    public final ValueInt loopCount = new ValueInt("loopCount", 0, -1, 1000);

    /** 位置绑定：把动作片段的进度锚定到某个位置源。
     *  none = 用角色关键帧自身位置；replay = 跟随另一条角色轨；bone = 跟随本角色某骨骼。
     *  具体目标写在 {@link #bindTarget}，偏移在 {@link #bindOffsetX/Y/Z}。 */
    public final ValueString bindMode = new ValueString("bindMode", "none");
    public final ValueString bindTarget = new ValueString("bindTarget", "");
    public final ValueFloat bindOffsetX = new ValueFloat("bindOffsetX", 0F, -10000F, 10000F);
    public final ValueFloat bindOffsetY = new ValueFloat("bindOffsetY", 0F, -10000F, 10000F);
    public final ValueFloat bindOffsetZ = new ValueFloat("bindOffsetZ", 0F, -10000F, 10000F);

    /** 曲线缓动：作用于片段局部进度的重映射（linear/easeIn/easeOut/easeInOut/bounce）。 */
    public final ValueString ease = new ValueString("ease", "linear");

    /** 脚本缓动：非空时覆盖上面的预设曲线，脚本拿到 t/duration/clip，返回 0..1 的进度。
     *  这样"这个地方怎么缓动"可以由开发者写脚本定义，不局限于内置曲线。 */
    public final ValueString easeScript = new ValueString("easeScript", "");

    public ActionClip()
    {
        this.add(this.frequency);
        this.add(this.loopCount);
        this.add(this.bindMode);
        this.add(this.bindTarget);
        this.add(this.bindOffsetX);
        this.add(this.bindOffsetY);
        this.add(this.bindOffsetZ);
        this.add(this.ease);
        this.add(this.easeScript);
    }

    public boolean isClient()
    {
        return false;
    }

    /** 把片段局部 tick（0..duration）按 loopCount 重复、按 ease 曲线重映射后返回。
     *  返回 -1 表示该 tick 不触发任何动作（超出循环窗口）。 */
    public int localTick(int tick)
    {
        int relaive = tick - this.tick.get();
        int duration = Math.max(1, this.duration.get());

        if (relaive < 0 || relaive >= duration)
        {
            /* frequency 是非循环的周期重触发，允许越过 duration 边界持续触发。 */
            int frequency = this.frequency.get();
            if (frequency > 0 && relaive >= 0 && relaive % frequency == 0)
            {
                return relaive;
            }
            return -1;
        }

        int loops = this.loopCount.get();
        int local = relaive;

        /* 片段内重复：把整段压成一个循环周期，再映射回 0..duration 的局部进度。
         * -1 = 无限循环（周期 = 一个 frequency 或 duration/8，至少 1 帧）；>0 = 重复 N 次。 */
        if (loops != 0)
        {
            int period = loops > 0 ? Math.max(1, duration / loops) : Math.max(1, this.frequency.get() > 0 ? this.frequency.get() : Math.max(1, duration / 8));
            local = relaive % period;
        }

        /* 曲线缓动：脚本优先（脚本定义"这里怎么缓动"），否则用预设曲线。
         * 重映射后的进度乘回帧长，让动作快慢真的随曲线变化，而不只是存了个字段。 */
        float t = Math.max(0F, Math.min(1F, (float) local / Math.max(1, duration - 1)));
        String script = this.easeScript.get();
        float curved;

        if (script != null && !script.isBlank())
        {
            curved = lingfeng.bbsnext.paths.EaseScriptRuntime.eval(script, t, duration, this);
        }
        else
        {
            String e = this.ease.get();
            curved = (e == null || e.isEmpty() || "linear".equals(e)) ? t : ease(t, e);
        }

        local = Math.round(curved * Math.max(1, duration - 1));
        return local;
    }

    private static float ease(float t, String kind)
    {
        switch (kind)
        {
            case "easeIn":    return t * t;
            case "easeOut":   return 1F - (1F - t) * (1F - t);
            case "easeInOut": return t < 0.5F ? 2F * t * t : 1F - (float) Math.pow(-2F * t + 2F, 2) / 2F;
            case "bounce":    return bounce(t);
            default:          return t;
        }
    }

    private static float bounce(float t)
    {
        float n = 7.5625F, d = 2.75F;
        if (t < 1F / d) return n * t * t;
        if (t < 2F / d) { t -= 1.5F / d; return n * t * t + 0.75F; }
        if (t < 2.5F / d) { t -= 2.25F / d; return n * t * t + 0.9375F; }
        t -= 2.625F / d; return n * t * t + 0.984375F;
    }

    public final void applyClient(IEntity entity, Film film, Replay replay, int tick)
    {
        if (!this.enabled.get())
        {
            return;
        }

        int local = localTick(tick);
        if (local >= 0)
        {
            /* 把循环/缓动后的局部进度换算回绝对 tick 再交给子类，字段才真正生效。
             * 无循环无缓动时 local == tick - this.tick，effective == tick，行为与旧版一致。 */
            int effective = this.tick.get() + local;
            this.applyClientAction(entity, film, replay, effective);
        }
    }

    protected void applyClientAction(IEntity entity, Film film, Replay replay, int tick)
    {}

    public final void apply(LivingEntity actor, SuperFakePlayer player, Film film, Replay replay, int tick)
    {
        if (!this.enabled.get())
        {
            return;
        }

        int local = localTick(tick);
        if (local >= 0)
        {
            int effective = this.tick.get() + local;
            this.applyAction(actor, player, film, replay, effective);
        }
    }

    /** 位置绑定：把角色的世界坐标从"源"重算出来；无绑定时返回 null 表示沿用角色关键帧。
     *  供需要位置绑定的动作子类调用（如 locomotion），避免各自解析 bindMode。 */
    protected net.minecraft.world.phys.Vec3 resolveBindPosition(Film film, Replay replay, int tick)
    {
        String mode = this.bindMode.get();

        if (mode == null || mode.isEmpty() || "none".equals(mode))
        {
            return null;
        }

        Replay source = replay;
        if ("replay".equals(mode) && film != null)
        {
            String target = this.bindTarget.get();
            for (Replay r : film.replays.getList())
            {
                if (r.getName().equals(target)) { source = r; break; }
            }
        }

        double x = source.keyframes.x.interpolate(tick);
        double y = source.keyframes.y.interpolate(tick);
        double z = source.keyframes.z.interpolate(tick);

        return new net.minecraft.world.phys.Vec3(
            x + this.bindOffsetX.get(), y + this.bindOffsetY.get(), z + this.bindOffsetZ.get());
    }

    public void applyAction(LivingEntity actor, SuperFakePlayer player, Film film, Replay replay, int tick)
    {}

    protected void applyPositionRotation(SuperFakePlayer player, Replay replay, int tick)
    {
        ReplayKeyframes keyframes = replay.keyframes;

        player.setPos(keyframes.x.interpolate(tick), keyframes.y.interpolate(tick), keyframes.z.interpolate(tick));
        player.setYRot(keyframes.yaw.interpolate(tick).floatValue());
        player.setYHeadRot(keyframes.headYaw.interpolate(tick).floatValue());
        player.setYBodyRot(keyframes.bodyYaw.interpolate(tick).floatValue());
        player.setXRot(keyframes.pitch.interpolate(tick).floatValue());
        player.setItemInHand(InteractionHand.MAIN_HAND, keyframes.mainHand.interpolate(tick, ItemStack.EMPTY).copy());
        player.setItemInHand(InteractionHand.OFF_HAND, keyframes.offHand.interpolate(tick, ItemStack.EMPTY).copy());
    }
}