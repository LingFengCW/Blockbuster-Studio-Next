package lingfeng.bbsnext.particles.components.shape.directions;

import lingfeng.bbsnext.data.types.BaseType;
import lingfeng.bbsnext.particles.emitter.Particle;

public abstract class ShapeDirection
{
    public abstract void applyDirection(Particle particle, double x, double y, double z);

    public abstract BaseType toData();
}
