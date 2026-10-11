package lingfeng.bbsnext.forms.forms;

import lingfeng.bbsnext.forms.states.AnimationState;

public interface IStateFoundCallback
{
    public void acceptState(Form form, AnimationState state);
}