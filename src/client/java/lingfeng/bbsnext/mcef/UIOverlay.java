package lingfeng.bbsnext.mcef;

import net.minecraft.client.Minecraft;
import lingfeng.bbsnext.ui.framework.UIContext;
import lingfeng.bbsnext.ui.framework.elements.UIElement;
import lingfeng.bbsnext.utils.colors.Colors;
import com.mojang.blaze3d.textures.GpuTextureView;

/**
 * Full-screen overlay that renders the MCEF browser texture onto the screen
 * while an HTML page (editor or dashboard) is open.
 *
 * The browser texture (GpuTextureView) is blitted straight into the GUI
 * render state; input events are forwarded from {@link UIScreen} through
 * {@link MCEFUI}, so this element only handles rendering and the lazy
 * browser creation for whichever {@link IHtmlBridge} it was given.
 */
public class UIOverlay extends UIElement
{
    private final IHtmlBridge bridge;
    private boolean created;
    private long lastPush;

    public UIOverlay(UIElement owner, IHtmlBridge bridge)
    {
        this.bridge = bridge;
        this.markContainer();
    }

    public IHtmlBridge getBridge()
    {
        return this.bridge;
    }

    /** (Re)create the browser after the first time, e.g. when re-opening. */
    @Override
    public void setVisible(boolean visible)
    {
        super.setVisible(visible);

        if (visible)
        {
            this.created = false;
            this.ensureBrowser();

            MCEFUI.setActiveOverlay(this);
        }
        else
        {
            /* 关键：隐藏编辑器叠层时【绝不销毁浏览器】。浏览器实例是跨屏切换
             * （进/出世界预览）必须存活的单例；把它绑死在 visibility 上会在
             * openWorld/clearClientLevel 顶掉 mchorse 屏时把编辑器浏览器
             * 一并销毁，表现为"窗口被顶掉"。true 关闭只由 MCEFUI.shutdown()
             * （MC 退出）触发。保活逻辑见 UIFilmPanel.keepBrowserAlive。 */
            MCEFUI.clearActiveOverlay(this);
        }
    }

    /** Create the browser at the **full screen** GUI size.
     *
     *  <p>Its texture is blitted over the whole screen and input is forwarded in
     *  the same whole-screen coordinates, so the three must agree - otherwise
     *  clicks land off target again. {@code UIElement.area} carries this panel's
     *  own offset/shrink (a top bar sits above the overlay) and must never be
     *  used as the browser size. */
    private boolean ensureBrowser()
    {
        Minecraft mc = Minecraft.getInstance();
        int gw = mc.getWindow().getGuiScaledWidth();
        int gh = mc.getWindow().getGuiScaledHeight();

        if (gw <= 0 || gh <= 0)
        {
            return false;
        }

        this.created = MCEFUI.createBrowser(gw, gh, this.bridge);

        return this.created;
    }

    /** Keep the browser viewport in sync with the actual game window size.
     *  MCEF's OSR texture is reallocated on resize(), so calling it whenever
     *  the window (or fullscreen state) changes is the correct way to keep
     *  the browser rendering across fullscreen toggles (no texture rebuild
     *  needed - MC 26.2 preserves the GL context on fullscreen). */
    private int lastGW = -1;
    private int lastGH = -1;
    private int lastGuiScale = -1;

    private void syncSize()
    {
        Minecraft mc = Minecraft.getInstance();
        int gw = mc.getWindow().getGuiScaledWidth();
        int gh = mc.getWindow().getGuiScaledHeight();
        int scale = mc.getWindow().getGuiScale();

        /* MCEF sizes its OSR texture from the value handed to resize(), in GUI
         * (scaled) units - the same space MC's Screen works in (see
         * MCEFUI.resizeBrowser). Track the window size and the guiScale so the
         * browser follows fullscreen toggles: the GUI-unit dimensions can stay
         * identical across a mode switch (1280x720 @ scale 2 and 1920x1080 @
         * scale 3 are both 640x360 GUI units), so comparing width/height alone
         * would miss it. */
        if (gw != this.lastGW || gh != this.lastGH || scale != this.lastGuiScale)
        {
            this.lastGW = gw;
            this.lastGH = gh;
            this.lastGuiScale = scale;

            if (this.created && gw > 0 && gh > 0)
            {
                MCEFUI.resizeBrowser(gw, gh);
            }
        }
    }

    @Override
    public void render(UIContext context)
    {
        if (!this.isVisible())
        {
            return;
        }

        /* Fallback creation if setVisible ran before the CEF engine was ready. */
        if (!this.created)
        {
            this.ensureBrowser();
        }

        this.syncSize();

        /* The browser frame is composited onto the screen by MCEFUI.renderBrowser,
         * called from UIScreen.extractRenderState (the only path that reaches the
         * screen on MC 26.2), fullscreen at (0,0) with the screen's GUI
         * width/height. Input needs no translation: MC's MouseButtonEvent is
         * already in GUI units, which is exactly the space MCEF sized itself to
         * (see MCEFUI.resizeBrowser), so events are forwarded verbatim. Here we
         * only draw a dark backdrop until the first frame is available, so the
         * overlay is visibly active while MCEF warms up. No direct blit() - it
         * would never draw. */
        GpuTextureView view = MCEFUI.getTextureView();

        if (view == null)
        {
            /* No browser frame yet (engine still warming up, or first paint
             * pending). Cover the ENTIRE screen with an opaque backdrop (not
             * just below the top bar) so the native dashboard top bar and native
             * project-selection page - which render underneath this overlay -
             * never poke through during warm-up. */
            Minecraft mc = Minecraft.getInstance();
            int gw = mc.getWindow().getGuiScaledWidth();
            int gh = mc.getWindow().getGuiScaledHeight();
            context.batcher.box(0, 0, gw, gh, 0xFF14181E);
        }

        /* Push page state into the page periodically (Java -> JS). */
        long now = System.currentTimeMillis();

        if (now - this.lastPush > 150)
        {
            this.lastPush = now;
            MCEFUI.pushState();
        }

        super.render(context);
    }
}
