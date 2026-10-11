package lingfeng.bbsnext.camera.clips.modifiers;

import lingfeng.bbsnext.camera.data.Point;
import lingfeng.bbsnext.camera.data.Position;
import lingfeng.bbsnext.camera.values.ValuePoint;
import lingfeng.bbsnext.settings.values.numeric.ValueBoolean;
import lingfeng.bbsnext.settings.values.numeric.ValueFloat;
import lingfeng.bbsnext.settings.values.numeric.ValueInt;
import lingfeng.bbsnext.settings.values.core.ValueString;
import lingfeng.bbsnext.utils.clips.Clip;
import lingfeng.bbsnext.utils.clips.ClipContext;

public class TrackerClip extends EntityClip
{
    public final ValuePoint angle = new ValuePoint("angle", new Point(0, 0, 0));
    public final ValueFloat fov = new ValueFloat("fov", 70F);
    public final ValueString group = new ValueString("group", "");
    public final ValueBoolean lookAt = new ValueBoolean("look_at", false);
    public final ValueBoolean relative = new ValueBoolean("relative");
    public final ValueInt active = new ValueInt("active", 0b1111111, 0, 0b1111111);

    public TrackerClip()
    {
        super();

        this.add(this.angle);
        this.add(this.fov);
        this.add(this.group);
        this.add(this.lookAt);
        this.add(this.relative);
        this.add(this.active);
    }

    @Override
    protected void applyClip(ClipContext context, Position position)
    {}

    @Override
    protected Clip create()
    {
        return new TrackerClip();
    }
}
