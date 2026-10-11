package lingfeng.bbsnext.ui.dashboard.panels;

import lingfeng.bbsnext.l10n.keys.IKey;
import lingfeng.bbsnext.ui.Keys;
import lingfeng.bbsnext.ui.dashboard.UIDashboard;
import lingfeng.bbsnext.ui.dashboard.panels.overlay.UICRUDOverlayPanel;
import lingfeng.bbsnext.ui.framework.elements.buttons.UIIcon;
import lingfeng.bbsnext.ui.framework.elements.overlay.UIOverlay;
import lingfeng.bbsnext.ui.utils.icons.Icons;

public abstract class UICRUDDashboardPanel extends UISidebarDashboardPanel
{
    public UIIcon openOverlay;

    public final UICRUDOverlayPanel overlay;

    public UICRUDDashboardPanel(UIDashboard dashboard)
    {
        super(dashboard);

        this.overlay = this.createOverlayPanel();
        this.openOverlay = new UIIcon(Icons.MORE, (b) ->
        {
            UIOverlay.addOverlay(this.getContext(), this.overlay, 200, 0.9F);
        });

        this.iconBar.prepend(this.openOverlay);

        this.keys().register(Keys.OPEN_DATA_MANAGER, this.openOverlay::clickItself);
    }

    protected abstract UICRUDOverlayPanel createOverlayPanel();

    protected abstract IKey getTitle();

    public abstract void pickData(String id);
}
