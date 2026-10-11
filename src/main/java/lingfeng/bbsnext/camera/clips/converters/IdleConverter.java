package lingfeng.bbsnext.camera.clips.converters;

import lingfeng.bbsnext.camera.clips.CameraClip;
import lingfeng.bbsnext.camera.clips.CameraClipContext;
import lingfeng.bbsnext.camera.clips.overwrite.IdleClip;

public class IdleConverter
{
    public static final IClipConverter CONVERTER = (clip) ->
    {
        IdleClip idle = new IdleClip();

        idle.copy(clip);

        if (clip instanceof CameraClip)
        {
            ((CameraClip) clip).apply(new CameraClipContext().setup(clip.tick.get(), 0, 0), idle.position.get());
        }

        return idle;
    };
}