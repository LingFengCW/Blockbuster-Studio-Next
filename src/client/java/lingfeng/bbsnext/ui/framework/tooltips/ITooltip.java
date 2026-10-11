package lingfeng.bbsnext.ui.framework.tooltips;

import lingfeng.bbsnext.l10n.keys.IKey;
import lingfeng.bbsnext.ui.framework.UIContext;

public interface ITooltip
{
    public IKey getLabel();

    public void renderTooltip(UIContext context);
}

