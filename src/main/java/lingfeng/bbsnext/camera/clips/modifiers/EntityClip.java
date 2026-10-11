package lingfeng.bbsnext.camera.clips.modifiers;

import lingfeng.bbsnext.camera.clips.CameraClip;
import lingfeng.bbsnext.camera.clips.CameraClipContext;
import lingfeng.bbsnext.camera.data.Point;
import lingfeng.bbsnext.camera.data.Position;
import lingfeng.bbsnext.camera.values.ValuePoint;
import lingfeng.bbsnext.forms.entities.IEntity;
import lingfeng.bbsnext.settings.values.numeric.ValueInt;
import lingfeng.bbsnext.utils.clips.ClipContext;

import java.util.Collections;
import java.util.List;

/**
 * Abstract entity modifier
 * 
 * Abstract class for any new modifiers which are going to use entity 
 * selector to fetch an entity and apply some modifications to the path 
 * based on the entity.
 */
public abstract class EntityClip extends CameraClip
{
    /**
     * Position which may be used for calculation of relative
     * camera fixture animations
     */
    public Position position = new Position(0, 0, 0, 0, 0);

    public final ValueInt selector = new ValueInt("selector", -1);
    public final ValuePoint offset = new ValuePoint("offset", new Point(0, 0, 0));

    public EntityClip()
    {
        super();

        this.add(this.selector);
        this.add(this.offset);
    }

    public List<IEntity> getEntities(ClipContext context)
    {
        int index = this.selector.get();

        if (context instanceof CameraClipContext cameraClipContext && index >= 0)
        {
            if (cameraClipContext.entities.containsKey(index))
            {
                return Collections.singletonList(cameraClipContext.entities.get(index));
            }
        }

        return Collections.emptyList();
    }
}