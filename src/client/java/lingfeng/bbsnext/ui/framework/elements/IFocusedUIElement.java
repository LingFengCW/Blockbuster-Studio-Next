package lingfeng.bbsnext.ui.framework.elements;

import lingfeng.bbsnext.ui.framework.UIContext;

public interface IFocusedUIElement
{
    public boolean isFocused();

    public void focus(UIContext context);

    public void unfocus(UIContext context);

    public void selectAll(UIContext context);

    public void unselect(UIContext context);
}
