package lingfeng.bbsnext.ui.supporters;

import lingfeng.bbsnext.BBSModClient;
import lingfeng.bbsnext.graphics.texture.Texture;
import lingfeng.bbsnext.l10n.keys.IKey;
import lingfeng.bbsnext.resources.Link;
import lingfeng.bbsnext.ui.framework.UIContext;
import lingfeng.bbsnext.ui.framework.elements.UIElement;
import lingfeng.bbsnext.ui.framework.elements.buttons.UIIcon;
import lingfeng.bbsnext.ui.utils.Area;
import lingfeng.bbsnext.ui.utils.UI;
import lingfeng.bbsnext.ui.utils.UIUtils;
import lingfeng.bbsnext.ui.utils.icons.Icon;
import lingfeng.bbsnext.ui.utils.icons.Icons;
import lingfeng.bbsnext.utils.colors.Colors;
import net.minecraft.resources.Identifier;

public class UISupporterBanner extends UIElement
{
    public static final String LINK_BILIBILI = "space.bilibili.com";
    public static final String LINK_TIKTOK = "douyin.com";
    public static final String LINK_TIKTOK2 = "tiktok.com";
    public static final String LINK_YOUTUBE = "youtube.com";
    public static final String LINK_TWITTER = "twitter.com";
    public static final String LINK_TWITTER2 = "x.com";
    public static final String LINK_TWITCH = "twitch.com";

    private UIElement placeholder;

    private Supporter supporter;
    private int randomColor;

    public static UIElement createLinkIcon(Supporter supporter)
    {
        return new UIIcon(getFromLink(supporter.link), (b) ->
        {
            if (!supporter.link.isEmpty() && !supporter.link.equals("..."))
            {
                UIUtils.openWebLink(supporter.link);
            }
        });
    }

    public static UIElement createLinkEntry(Supporter supporter)
    {
        return UI.row(
            UI.label(IKey.constant(supporter.name), 20).labelAnchor(0F, 0.5F),
            UISupporterBanner.createLinkIcon(supporter)
        );
    }

    public static Icon getFromLink(String link)
    {
        if (link.contains(LINK_BILIBILI))
        {
            return Icons.BILIBILI;
        }
        else if (link.contains(LINK_TIKTOK) || link.contains(LINK_TIKTOK2))
        {
            return Icons.TIKTOK;
        }
        else if (link.contains(LINK_YOUTUBE))
        {
            return Icons.YOUTUBE;
        }
        else if (link.contains(LINK_TWITTER) || link.contains(LINK_TWITTER2))
        {
            return Icons.TWITTER;
        }
        else if (link.contains(LINK_TWITCH))
        {
            return Icons.TWITCH;
        }
        else if (link.isEmpty() || link.equals("..."))
        {
            return Icons.NONE;
        }

        return Icons.LINK;
    }

    public UISupporterBanner(Supporter supporter)
    {
        super();

        this.supporter = supporter;

        this.column(0).vertical().stretch();

        UIElement row = createLinkEntry(supporter);

        this.placeholder = new UIElement();
        this.placeholder.relative(this).w(1F).h(70);
        this.randomColor = Colors.HSVtoRGB((float) Math.random(), 1F, 1F).getARGBColor();

        this.add(row, this.placeholder);
    }

    @Override
    public void render(UIContext context)
    {
        super.render(context);

        Area a = this.placeholder.area;
        int color1 = this.randomColor | Colors.A100;
        int color2 = Colors.mulRGB(color1, 0.75F);

        if (this.supporter.banner != null && !this.supporter.banner.path.equals("..."))
        {
            /* MC 26.2: bridge the banner texture through PipGeometry so it
             * can be rendered via the extractor's blit pipeline. */
            try
            {
                Identifier id = lingfeng.bbsnext.client.PipGeometry.bridge(this.supporter.banner);

                context.batcher.getContext().blit(id, a.x, a.y, a.ex(), a.ey(),
                    0F, 1F, 0F, 1F);
            }
            catch (Exception e)
            {
                context.batcher.box(a.x, a.y, a.ex(), a.ey(), color2, color1, color1, color2);
            }
        }
        else
        {
            context.batcher.box(a.x, a.y, a.ex(), a.ey(), color2, color1, color1, color2);
        }
    }
}
