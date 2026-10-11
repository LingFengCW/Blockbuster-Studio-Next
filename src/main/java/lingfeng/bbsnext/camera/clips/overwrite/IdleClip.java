package lingfeng.bbsnext.camera.clips.overwrite;

import lingfeng.bbsnext.camera.Camera;
import lingfeng.bbsnext.camera.clips.CameraClip;
import lingfeng.bbsnext.camera.data.Position;
import lingfeng.bbsnext.camera.values.ValuePosition;
import lingfeng.bbsnext.utils.clips.Clip;
import lingfeng.bbsnext.utils.clips.ClipContext;

public class IdleClip extends CameraClip
{
    public final ValuePosition position = new ValuePosition("position");

    public IdleClip()
    {
        super();

        this.add(this.position);
    }

    @Override
    public void fromCamera(Camera camera)
    {
        this.position.get().set(camera);
    }

    @Override
    public void applyClip(ClipContext context, Position position)
    {
        position.copy(this.position.get());
    }

    @Override
    protected Clip create()
    {
        return new IdleClip();
    }
}