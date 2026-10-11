package lingfeng.bbsnext.ui.utils.resizers;

import lingfeng.bbsnext.ui.utils.Area;

public interface IParentResizer
{
    public void apply(Area area, IResizer resizer, ChildResizer child);
}

