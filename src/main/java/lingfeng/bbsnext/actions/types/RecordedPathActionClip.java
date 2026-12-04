package lingfeng.bbsnext.actions.types;

import lingfeng.bbsnext.actions.SuperFakePlayer;
import lingfeng.bbsnext.film.Film;
import lingfeng.bbsnext.film.replays.Replay;
import lingfeng.bbsnext.film.replays.ReplayKeyframes;
import lingfeng.bbsnext.utils.clips.Clip;
import lingfeng.bbsnext.utils.keyframes.Keyframe;
import lingfeng.bbsnext.utils.keyframes.KeyframeChannel;
import lingfeng.bbsnext.utils.keyframes.factories.KeyframeFactories;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;

/**
 * 录制路径动作：把世界里录下来的行走轨迹（x/y/z/yaw 关键帧）打包成一个
 * 可复用、可拖进时间轴的动作片段。播放时按 tick 采样轨迹并把演员移过去，
 * 实现"跟着录制的路走"。轨迹内嵌在 clip 里随作品存档，可跨作品复制。
 *
 * <p>数据来自 {@link ReplayKeyframes#record(int, lingfeng.bbsnext.forms.entities.IEntity, List)}
 * 已录进角色的关键帧；{@link #copyFrom} 把它们拷进本动作。这是"录制结果转编辑器动作"的载体。</p>
 */
public class RecordedPathActionClip extends ActionClip
{
    public final KeyframeChannel<Double> x = new KeyframeChannel<>("x", KeyframeFactories.DOUBLE);
    public final KeyframeChannel<Double> y = new KeyframeChannel<>("y", KeyframeFactories.DOUBLE);
    public final KeyframeChannel<Double> z = new KeyframeChannel<>("z", KeyframeFactories.DOUBLE);
    public final KeyframeChannel<Double> yaw = new KeyframeChannel<>("yaw", KeyframeFactories.DOUBLE);

    public RecordedPathActionClip()
    {
        this.add(this.x);
        this.add(this.y);
        this.add(this.z);
        this.add(this.yaw);
    }

    /** 从角色已录制的 keyframes 拷贝轨迹（录制坐标写回角色后调用）。 */
    public void copyFrom(ReplayKeyframes keyframes)
    {
        this.x.copyKeyframes(keyframes.x);
        this.y.copyKeyframes(keyframes.y);
        this.z.copyKeyframes(keyframes.z);
        this.yaw.copyKeyframes(keyframes.yaw);
    }

    /** 轨迹覆盖到的最大 tick（用作动作默认时长）。 */
    public int pathDuration()
    {
        int duration = 0;

        for (KeyframeChannel<Double> channel : new KeyframeChannel[]{ this.x, this.y, this.z, this.yaw })
        {
            List<Keyframe<Double>> keyframes = channel.getKeyframes();

            if (!keyframes.isEmpty())
            {
                duration = (int) Math.max(duration, Math.ceil(keyframes.get(keyframes.size() - 1).getTick()));
            }
        }

        return duration;
    }

    @Override
    public void applyAction(LivingEntity actor, SuperFakePlayer player, Film film, Replay replay, int tick)
    {
        if (this.x.isEmpty())
        {
            return;
        }

        /* 局部 tick（0 起）采样，配合片段落点。ActionClip.apply 传入的 tick 已按
         * loopCount/ease 重映射过，这里直接用即可。 */
        double px = this.x.sample(tick);
        double py = this.y.sample(tick);
        double pz = this.z.sample(tick);

        actor.setPos(px, py, pz);

        if (!this.yaw.isEmpty())
        {
            float yawDeg = this.yaw.sample(tick).floatValue();

            actor.setYRot(yawDeg);
            actor.setYHeadRot(yawDeg);
            actor.setYBodyRot(yawDeg);
        }
    }

    @Override
    protected Clip create()
    {
        return new RecordedPathActionClip();
    }
}
