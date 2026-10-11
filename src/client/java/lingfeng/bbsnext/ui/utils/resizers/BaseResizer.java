package lingfeng.bbsnext.ui.utils.resizers;

import lingfeng.bbsnext.ui.framework.elements.UIElement;
import lingfeng.bbsnext.ui.utils.Area;

public abstract class BaseResizer implements IResizer, IParentResizer
{
    @Override
    public void preApply(Area area)
    {}

    @Override
    public void apply(Area area)
    {}

    @Override
    public void apply(Area area, IResizer resizer, ChildResizer child)
    {}

    @Override
    public void postApply(Area area)
    {}

    @Override
    public void add(UIElement parent, UIElement child)
    {}

    @Override
    public void remove(UIElement parent, UIElement child)
    {}
}
