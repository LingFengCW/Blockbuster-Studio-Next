package lingfeng.bbsnext.camera.clips.converters;

import lingfeng.bbsnext.camera.clips.overwrite.IdleClip;
import lingfeng.bbsnext.camera.clips.overwrite.PathClip;

public class IdleToPathConverter implements IClipConverter<IdleClip, PathClip>
{
    @Override
    public PathClip convert(IdleClip clip)
    {
        PathClip pathClip = new PathClip();

        pathClip.copy(clip);
        pathClip.points.reset();
        pathClip.points.add(clip.position.get().copy());

        return pathClip;
    }
}