package lingfeng.bbsnext.camera.clips.modifiers;

import lingfeng.bbsnext.BBSSettings;
import lingfeng.bbsnext.camera.clips.CameraClip;
import lingfeng.bbsnext.camera.data.Position;
import lingfeng.bbsnext.utils.MathUtils;
import lingfeng.bbsnext.utils.clips.Clip;
import lingfeng.bbsnext.utils.clips.ClipContext;
import lingfeng.bbsnext.utils.keyframes.KeyframeChannel;
import lingfeng.bbsnext.utils.keyframes.factories.KeyframeFactories;

public class RemapperClip extends CameraClip
{
    public final KeyframeChannel<Double> channel = new KeyframeChannel<>("channel", KeyframeFactories.DOUBLE);

    public RemapperClip()
    {
        super();

        this.add(this.channel);

        this.channel.insert(0, 0D);
        this.channel.insert(BBSSettings.getDefaultDuration(), 1D);
    }

    @Override
    public void applyClip(ClipContext context, Position position)
    {
        double factor = this.channel.interpolate(context.relativeTick + context.transition);
        int duration = this.duration.get();

        factor *= duration;
        factor = MathUtils.clamp(factor, 0, duration - 0.0001F);

        context.applyUnderneath(this.tick.get() + (int) factor, (float) (factor % 1), position);
    }

    @Override
    public Clip create()
    {
        return new RemapperClip();
    }

    @Override
    protected void breakDownClip(Clip original, int offset)
    {
        super.breakDownClip(original, offset);

        this.channel.moveX(-offset);
    }
}