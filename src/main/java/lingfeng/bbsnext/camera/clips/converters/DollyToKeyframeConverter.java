package lingfeng.bbsnext.camera.clips.converters;

import lingfeng.bbsnext.camera.clips.overwrite.DollyClip;
import lingfeng.bbsnext.camera.clips.overwrite.KeyframeClip;

public class DollyToKeyframeConverter implements IClipConverter<DollyClip, KeyframeClip>
{
    @Override
    public KeyframeClip convert(DollyClip clip)
    {
        return new PathToKeyframeConverter().convert(new DollyToPathConverter().convert(clip));
    }
}