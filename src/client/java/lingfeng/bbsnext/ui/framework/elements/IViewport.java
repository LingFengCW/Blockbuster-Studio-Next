package lingfeng.bbsnext.ui.framework.elements;

import lingfeng.bbsnext.ui.framework.elements.utils.IViewportStack;

public interface IViewport
{
    public void apply(IViewportStack stack);

    public void unapply(IViewportStack stack);
}
