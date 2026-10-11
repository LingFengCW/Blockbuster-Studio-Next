package lingfeng.bbsnext.camera.clips.converters;

import lingfeng.bbsnext.camera.clips.CameraClipContext;
import lingfeng.bbsnext.camera.clips.overwrite.DollyClip;
import lingfeng.bbsnext.camera.clips.overwrite.PathClip;
import lingfeng.bbsnext.camera.data.Position;

public class DollyToPathConverter implements IClipConverter<DollyClip, PathClip>
{
    @Override
    public PathClip convert(DollyClip dolly)
    {
        PathClip path = new PathClip();
        Position position = new Position();

        dolly.applyLast(new CameraClipContext(), position);

        path.copy(dolly);
        path.points.reset();
        path.points.add(dolly.position.get().copy());
        path.points.add(position);
        path.interpolationPoint.copy(dolly.interp);
        path.interpolationAngle.copy(dolly.interp);

        return path;
    }
}