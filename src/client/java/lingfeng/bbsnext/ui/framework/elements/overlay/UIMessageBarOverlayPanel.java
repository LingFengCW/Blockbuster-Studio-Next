package lingfeng.bbsnext.ui.framework.elements.overlay;

import lingfeng.bbsnext.l10n.keys.IKey;
import lingfeng.bbsnext.ui.UIKeys;
import lingfeng.bbsnext.ui.framework.elements.UIElement;
import lingfeng.bbsnext.ui.framework.elements.buttons.UIButton;
import lingfeng.bbsnext.ui.utils.UI;

public abstract class UIMessageBarOverlayPanel extends UIMessageOverlayPanel
{
    public UIButton confirm;
    public UIElement bar;

    public UIMessageBarOverlayPanel(IKey title, IKey message)
    {
        super(title, message);

        this.confirm = new UIButton(UIKeys.GENERAL_OK, (b) -> this.confirm());
        this.bar = UI.row(this.confirm);

        this.confirm.w(80);
        this.bar.relative(this.content).x(6).y(1F, -6).w(1F, -12).anchor(0, 1F);

        this.content.add(this.bar);
    }

    @Override
    public void confirm()
    {
        this.close();
    }
}
