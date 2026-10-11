package lingfeng.bbsnext.cubic;

import lingfeng.bbsnext.cubic.data.animation.Animations;
import lingfeng.bbsnext.utils.pose.Pose;

public interface IModelInstance
{
    public IModel getModel();

    public Pose getSneakingPose();

    public Animations getAnimations();
}