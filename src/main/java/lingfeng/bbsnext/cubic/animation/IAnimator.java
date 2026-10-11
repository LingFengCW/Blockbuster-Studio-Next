package lingfeng.bbsnext.cubic.animation;

import lingfeng.bbsnext.cubic.IModelInstance;
import lingfeng.bbsnext.forms.entities.IEntity;

import java.util.List;

public interface IAnimator
{
    public List<String> getActions();

    public void setup(IModelInstance model, ActionsConfig actionsConfig, boolean fade);

    public void applyActions(IEntity entity, IModelInstance cubicModel, float transition);

    public void playAnimation(String name);

    public void update(IEntity entity);
}