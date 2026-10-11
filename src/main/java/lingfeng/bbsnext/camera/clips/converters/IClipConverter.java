package lingfeng.bbsnext.camera.clips.converters;

import lingfeng.bbsnext.utils.clips.Clip;

public interface IClipConverter <A extends Clip, B extends Clip>
{
    public B convert(A clip);
}