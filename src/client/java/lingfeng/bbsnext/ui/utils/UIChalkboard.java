package lingfeng.bbsnext.ui.utils;

import lingfeng.bbsnext.BBSSettings;
import lingfeng.bbsnext.graphics.texture.Texture;
import lingfeng.bbsnext.ui.Keys;
import lingfeng.bbsnext.ui.UIKeys;
import lingfeng.bbsnext.ui.framework.UIContext;
import lingfeng.bbsnext.ui.framework.elements.UIElement;
import lingfeng.bbsnext.ui.framework.elements.input.UIColor;
import lingfeng.bbsnext.ui.utils.keys.KeyCombo;
import lingfeng.bbsnext.utils.Direction;
import lingfeng.bbsnext.utils.colors.Colors;
import lingfeng.bbsnext.utils.interps.Lerps;
import lingfeng.bbsnext.utils.resources.Pixels;
import org.joml.Vector2d;
import org.lwjgl.glfw.GLFW;

public class UIChalkboard extends UIElement
{
    private UIColor picker;

    private Pixels pixels;
    private Texture texture;

    private int color = Colors.setA(Colors.RED, 1F);
    private boolean drawing;

    private int lastX;
    private int lastY;
    private boolean isChalkEnabled;

    public UIChalkboard()
    {
        super();

        this.texture = new Texture();

        this.picker = new UIColor((c) -> this.color = c).withAlpha();
        this.picker.direction(Direction.TOP).withTarget(this).setColor(this.color);
        this.picker.relative(this).x(10).y(1F, -30).wh(60, 20);
        this.picker.setEnabled(false);

        this.add(this.picker);

        this.keys().register(Keys.DELETE, this::resize).active(() -> this.isChalkEnabled);
        this.keys().register(new KeyCombo("", UIKeys.PANELS_KEYS_TOGGLE_CHALKBOARD, GLFW.GLFW_KEY_F10), this::toggleChalk);
    }

    private void toggleChalk()
    {
        this.isChalkEnabled = !this.isChalkEnabled;
        this.picker.setEnabled(this.isChalkEnabled);
    }

    public boolean isChalkDisabled()
    {
        return !this.isChalkEnabled;
    }

    /* Input handling */

    @Override
    protected boolean subMouseClicked(UIContext context)
    {
        if (this.isChalkDisabled())
        {
            return false;
        }

        if (context.mouseButton == 0)
        {
            this.drawing = true;

            this.lastX = context.mouseX;
            this.lastY = context.mouseY;

            return true;
        }

        return super.subMouseClicked(context);
    }

    @Override
    protected boolean subMouseScrolled(UIContext context)
    {
        if (this.isChalkDisabled())
        {
            return false;
        }

        return super.subMouseScrolled(context);
    }

    @Override
    protected boolean subMouseReleased(UIContext context)
    {
        if (this.isChalkDisabled())
        {
            return false;
        }

        if (context.mouseButton == 0)
        {
            this.drawing = false;
        }

        return super.subMouseReleased(context);
    }

    @Override
    public void resize()
    {
        super.resize();

        if (this.pixels != null)
        {
            this.pixels.delete();
        }

        int scale = BBSSettings.userIntefaceScale.get();

        this.pixels = Pixels.fromSize(this.area.w * scale, this.area.h * scale);
        this.pixels.rewindBuffer();
        this.texture.bind();
        this.texture.updateTexture(this.pixels);
    }

    @Override
    public void render(UIContext context)
    {
        if (this.isChalkDisabled())
        {
            return;
        }

        int scale = BBSSettings.userIntefaceScale.get();
        int x = context.mouseX;
        int y = context.mouseY;

        if (this.pixels != null)
        {
            if (this.drawing)
            {
                double distance = new Vector2d(x, y).distance(this.lastX, this.lastY);

                for (int i = 0; i < distance; i++)
                {
                    int xx = (int) (Lerps.lerp(x * scale, this.lastX * scale, i / distance));
                    int yy = (int) (Lerps.lerp(y * scale, this.lastY * scale, i / distance));

                    this.pixels.drawRect(xx - 1, yy - 2, 2, 4, this.color);
                    this.pixels.drawRect(xx - 2, yy - 1, 1, 2, this.color);
                    this.pixels.drawRect(xx + 1, yy - 1, 1, 2, this.color);
                }

                this.pixels.rewindBuffer();
                this.texture.bind();
                this.texture.updateTexture(this.pixels);

                this.lastX = x;
                this.lastY = y;
            }

            context.batcher.fullTexturedBox(this.texture, this.area.x, this.area.y, this.area.w, this.area.h);
        }

        context.batcher.box(x - 1, y - 1, x + 1, y + 1, this.color);

        super.render(context);
    }
}
