package lingfeng.bbsnext.ui.framework.elements.context;

import lingfeng.bbsnext.ui.framework.UIContext;
import lingfeng.bbsnext.ui.framework.elements.input.list.UIList;
import lingfeng.bbsnext.ui.utils.context.ContextAction;

import java.util.List;
import java.util.function.Consumer;

public class UIActionList extends UIList<ContextAction>
{
    public UIActionList(Consumer<List<ContextAction>> callback)
    {
        super(callback);
    }

    @Override
    public void renderListElement(UIContext context, ContextAction element, int i, int x, int y, boolean hover, boolean selected)
    {
        int h = this.scroll.scrollItemSize;

        element.render(context, context.batcher.getFont(), x, y, this.area.w, h, hover, selected);
    }
}
