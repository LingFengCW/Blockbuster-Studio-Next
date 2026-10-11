package lingfeng.bbsnext.ui.film.controller;

import lingfeng.bbsnext.film.replays.Replay;
import lingfeng.bbsnext.forms.FormUtilsClient;
import lingfeng.bbsnext.forms.forms.Form;
import lingfeng.bbsnext.l10n.keys.IKey;
import lingfeng.bbsnext.ui.framework.UIContext;
import lingfeng.bbsnext.ui.framework.elements.utils.FontRenderer;
import lingfeng.bbsnext.ui.utils.context.ContextAction;
import lingfeng.bbsnext.ui.utils.icons.Icons;
import lingfeng.bbsnext.utils.colors.Colors;

public class ReplayContextAction extends ContextAction
{
    private final Replay replay;
    private final int color;

    public ReplayContextAction(Replay replay, IKey label, Runnable runnable, int color)
    {
        super(Icons.NONE, label, runnable);
        this.replay = replay;
        this.color = color;
    }

    @Override
    protected void renderBackground(UIContext context, int x, int y, int w, int h, boolean hover, boolean selected)
    {
        super.renderBackground(context, x, y, w, h, hover, selected);

        if (this.color != 0)
        {
            context.batcher.box(x, y, x + 2, y + h, Colors.A100 | this.color);
            context.batcher.gradientHBox(x + 2, y, x + 24, y + h, Colors.A25 | this.color, this.color);
        }
    }

    @Override
    public void render(UIContext context, FontRenderer font, int x, int y, int w, int h, boolean hover, boolean selected)
    {
        this.renderBackground(context, x, y, w, h, hover, selected);

        Form form = this.replay.form.get();
        int offset = 22;

        if (form != null)
        {
            context.batcher.flush();

            int size = h - 4;
            int px = x + 2;
            int py = y + 2;

            FormUtilsClient.renderUI(form, context, px, py, px + size, py + size);

            offset = size + 6;
        }
        else
        {
            context.batcher.icon(Icons.FILM, x + 2, y + h / 2, 0, 0.5F);
        }

        context.batcher.text(this.label.get(), x + offset, y + (h - font.getHeight()) / 2 + 1, Colors.WHITE, false);
    }

    @Override
    public int getWidth(FontRenderer font)
    {
        return 34 + font.getWidth(this.label.get());
    }
}
