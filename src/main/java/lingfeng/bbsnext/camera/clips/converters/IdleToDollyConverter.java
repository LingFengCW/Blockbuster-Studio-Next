package lingfeng.bbsnext.camera.clips.converters;

import lingfeng.bbsnext.camera.clips.overwrite.DollyClip;
import lingfeng.bbsnext.camera.clips.overwrite.IdleClip;
import lingfeng.bbsnext.camera.data.Position;

public class IdleToDollyConverter implements IClipConverter<IdleClip, DollyClip>
{
    @Override
    public DollyClip convert(IdleClip clip)
    {
        DollyClip dollyClip = new DollyClip();
        Position position = clip.position.get();

        dollyClip.copy(clip);
        dollyClip.position.get().copy(position);
        dollyClip.yaw.set(position.angle.yaw);
        dollyClip.pitch.set(position.angle.pitch);

        return dollyClip;
    }
}