package lingfeng.bbsnext.cubic;

import lingfeng.bbsnext.bobj.BOBJBone;
import lingfeng.bbsnext.cubic.data.animation.Animation;
import lingfeng.bbsnext.cubic.data.model.ModelGroup;
import lingfeng.bbsnext.forms.entities.IEntity;
import lingfeng.bbsnext.utils.pose.Pose;

import java.util.Collection;
import java.util.Set;

public interface IModel
{
    public Pose createPose();

    public void resetPose();

    public void applyPose(Pose pose);

    public Set<String> getShapeKeys();

    public String getAnchor();

    public Collection<String> getAllGroupKeys();

    public Collection<String> getAllChildrenKeys(String key);

    public Collection<ModelGroup> getAllGroups();

    public Collection<BOBJBone> getAllBOBJBones();

    public Collection<String> getAdjacentGroups(String groupName);

    public Collection<String> getHierarchyGroups(String groupName);

    public void apply(IEntity target, Animation action, float tick, float blend, float transition, boolean skipInitial);

    public void postApply(IEntity target, Animation action, float tick, float transition);
}