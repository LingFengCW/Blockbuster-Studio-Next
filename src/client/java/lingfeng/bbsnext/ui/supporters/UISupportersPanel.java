package lingfeng.bbsnext.ui.supporters;

import lingfeng.bbsnext.BBSSettings;
import lingfeng.bbsnext.l10n.keys.IKey;
import lingfeng.bbsnext.ui.UIKeys;
import lingfeng.bbsnext.ui.dashboard.UIDashboard;
import lingfeng.bbsnext.ui.dashboard.panels.UIDashboardPanel;
import lingfeng.bbsnext.ui.framework.elements.UIElement;
import lingfeng.bbsnext.ui.framework.elements.UIScrollView;
import lingfeng.bbsnext.ui.framework.elements.buttons.UIIcon;
import lingfeng.bbsnext.ui.framework.elements.utils.Batcher2D;
import lingfeng.bbsnext.ui.utils.UI;
import lingfeng.bbsnext.ui.utils.UIUtils;
import lingfeng.bbsnext.ui.utils.icons.Icons;
import lingfeng.bbsnext.utils.Direction;
import lingfeng.bbsnext.utils.colors.Colors;

import java.util.function.Supplier;

public class UISupportersPanel extends UIDashboardPanel
{
    public UIElement ccSupporters;
    public UIElement superSupporters;
    public UIElement bbsEarlyAccessSupporters;
    public UIElement developers;

    private Supporters supporters = new Supporters();

    public UISupportersPanel(UIDashboard dashboard)
    {
        super(dashboard);

        this.supporters.setup();

        this.ccSupporters = new UIElement();
        this.ccSupporters.grid(5).items(3);
        this.superSupporters = new UIElement();
        this.superSupporters.grid(5).items(3);
        this.bbsEarlyAccessSupporters = new UIElement();
        this.bbsEarlyAccessSupporters.grid(5).items(3);
        this.developers = new UIElement();
        this.developers.grid(5).items(3);

        UIScrollView scrollView = UI.scrollView(0, 0);
        UIElement column = UI.column(5, 10);

        scrollView.full(this);

        /* Resources */
        Supplier<Integer> color = () -> BBSSettings.primaryColor(Colors.A50);

        column.add(UI.label(UIKeys.SUPPORTERS_GRATITUDE));
        column.add(UI.label(UIKeys.SUPPORTERS_DEVELOPERS).background(color).marginTop(6).marginBottom(6));
        column.add(this.developers);
        column.add(UI.label(UIKeys.SUPPORTERS_CC).background(color).marginTop(12).marginBottom(6));
        column.add(this.ccSupporters);
        column.add(UI.label(UIKeys.SUPPORTERS_SUPER_SUPPORTERS).background(color).marginTop(12).marginBottom(6));
        column.add(this.superSupporters);
        column.add(UI.label(UIKeys.SUPPORTERS_EARLY_ACCESS).background(color).marginTop(12).marginBottom(6));
        column.add(this.bbsEarlyAccessSupporters.marginBottom(12));
        column.w(500);

        UIElement row = UI.row(0, 0, new UIElement(), column, new UIElement());

        /* Fill in */

        for (Supporter supporter : this.supporters.getDevelopers())
        {
            this.developers.add(this.createSupporter(supporter));
        }

        for (Supporter supporter : this.supporters.getCCSupporters())
        {
            this.ccSupporters.add(this.createSupporter(supporter));
        }

        for (Supporter supporter : this.supporters.getSuperSupporters())
        {
            this.superSupporters.add(this.createSupporter(supporter));
        }

        for (Supporter supporter : this.supporters.getBBSEarlyAccessSupporters())
        {
            this.bbsEarlyAccessSupporters.add(this.createSupporter(supporter));
        }

        scrollView.add(row);

        UIIcon tutorials = new UIIcon(Icons.HELP, (b) -> UIUtils.openWebLink(UIKeys.SUPPORTERS_TUTORIALS_LINK.get()));
        UIIcon community = new UIIcon(Icons.USER, (b) -> UIUtils.openWebLink(UIKeys.SUPPORTERS_COMMUNITY_LINK.get()));
        UIIcon wiki = new UIIcon(Icons.FILE, (b) -> UIUtils.openWebLink(UIKeys.SUPPORTERS_WIKI_LINK.get()));
        UIIcon donate = new UIIcon(Icons.HEART_ALT, (b) -> UIUtils.openWebLink(UIKeys.SUPPORTERS_DONATE_LINK.get()));
        UIElement icons = UI.column(0, tutorials, community, wiki, donate);

        tutorials.tooltip(UIKeys.SUPPORTERS_TUTORIALS, Direction.RIGHT);
        community.tooltip(UIKeys.SUPPORTERS_COMMUNITY, Direction.RIGHT);
        wiki.tooltip(UIKeys.SUPPORTERS_WIKI, Direction.RIGHT);
        donate.tooltip(UIKeys.SUPPORTERS_DONATE, Direction.RIGHT);
        icons.relative(this).w(20).column(0).vertical().stretch();

        this.add(scrollView, icons);
    }

    public UIElement createSupporter(Supporter supporter)
    {
        if (supporter.hasOnlyName())
        {
            return UI.label(IKey.constant(supporter.name), Batcher2D.getDefaultTextRenderer().getHeight() + 4).labelAnchor(0F, 0.5F);
        }
        else if (supporter.hasNoBanner())
        {
            return UISupporterBanner.createLinkEntry(supporter);
        }

        return new UISupporterBanner(supporter);
    }
}
