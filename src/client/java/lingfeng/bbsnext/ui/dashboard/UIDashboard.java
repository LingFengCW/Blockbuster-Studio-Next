package lingfeng.bbsnext.ui.dashboard;

import lingfeng.bbsnext.BBSMod;
import lingfeng.bbsnext.BBSModClient;
import lingfeng.bbsnext.BBSSettings;
import lingfeng.bbsnext.camera.Camera;
import lingfeng.bbsnext.camera.OrbitCamera;
import lingfeng.bbsnext.camera.controller.OrbitCameraController;
import lingfeng.bbsnext.client.BBSRendering;
import lingfeng.bbsnext.events.register.RegisterDashboardPanelsEvent;
import lingfeng.bbsnext.graphics.window.Window;
import lingfeng.bbsnext.l10n.keys.IKey;
import lingfeng.bbsnext.resources.Link;
import lingfeng.bbsnext.ui.Keys;
import lingfeng.bbsnext.ui.UIKeys;
import lingfeng.bbsnext.ui.dashboard.panels.IFlightSupported;
import lingfeng.bbsnext.ui.dashboard.panels.UIDashboardPanel;
import lingfeng.bbsnext.ui.dashboard.panels.UIDashboardPanels;
import lingfeng.bbsnext.ui.dashboard.panels.UIProjectsPanel;
import lingfeng.bbsnext.ui.dashboard.utils.UIOrbitCamera;
import lingfeng.bbsnext.ui.dashboard.utils.UIOrbitCameraKeys;
import lingfeng.bbsnext.ui.film.UIFilmPanel;
import lingfeng.bbsnext.ui.framework.UIBaseMenu;
import lingfeng.bbsnext.ui.framework.UIRenderingContext;
import lingfeng.bbsnext.ui.framework.elements.buttons.UIIcon;
import lingfeng.bbsnext.ui.framework.elements.overlay.UIMessageOverlayPanel;
import lingfeng.bbsnext.ui.framework.elements.overlay.UIOverlay;
import lingfeng.bbsnext.ui.supporters.UISupportersPanel;
import lingfeng.bbsnext.ui.utils.UIChalkboard;
import lingfeng.bbsnext.ui.utils.UIUtils;
import lingfeng.bbsnext.ui.utils.icons.Icons;
import lingfeng.bbsnext.utils.Direction;
import lingfeng.bbsnext.utils.MathUtils;
import lingfeng.bbsnext.utils.colors.Colors;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.CameraType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class UIDashboard extends UIBaseMenu
{
    private UIDashboardPanels panels;

    public UIIcon settings;

    /* Camera data */
    public final UIOrbitCamera orbitUI = new UIOrbitCamera();
    public final UIOrbitCameraKeys orbitKeysUI = new UIOrbitCameraKeys(this);
    public final OrbitCamera orbit = this.orbitUI.orbit;
    public final OrbitCameraController camera = new OrbitCameraController(this.orbit, 5);

    private CameraType lastCameraType = CameraType.FIRST_PERSON;

    private UIChalkboard chalkboard;

    public UIDashboard()
    {
        super();

        this.orbitUI.setControl(true);

        /* Setup panels */
        this.panels = new UIDashboardPanels();
        this.panels.getEvents().register(UIDashboardPanels.PanelEvent.class, (e) ->
        {
            this.orbitUI.setControl(this.panels.isFlightSupported());

            if (this.panels.panel instanceof IFlightSupported panel)
            {
                this.orbit.setFovRoll(panel.supportsRollFOVControl());
            }

            this.copyCurrentEntityCamera();
        });
        /* Panels fill the whole viewport (vanilla behaviour). The previous
         * flex shorthand (x(0,0).y(0,0).w(1,0).h(1,0)) set no explicit
         * relative parent, so the flex resolver left the area at 0x0 and the
         * dashboard rendered nothing. full() anchors to the viewport. */
        this.panels.relative(this.viewport).x(0, 0).y(0, 0).w(1F, 0).h(1F, 0);
        this.registerPanels();

        BBSMod.events.post(new RegisterDashboardPanelsEvent(this));

        this.main.add(this.panels);

        this.chalkboard = new UIChalkboard();
        this.chalkboard.full(this.getRoot());

        this.getRoot().prepend(this.orbitUI);
        this.getRoot().add(this.orbitKeysUI);
        this.getRoot().add(this.chalkboard);

        /* Register keys */
        IKey category = UIKeys.DASHBOARD_CATEGORY;

        this.main.keys().register(Keys.CYCLE_PANELS, this::cyclePanels).category(category);
        this.overlay.keys().register(Keys.TOGGLE_VISIBILITY, () ->
        {
            if (this.panels.panel.canToggleVisibility())
            {
                this.main.toggleVisible();
            }
        }).category(category);
        this.showAnnoyingPopups();
    }

    private void showAnnoyingPopups()
    {
        if (BBSRendering.isOptifinePresent())
        {
            UIOverlay.addOverlay(this.context, new UIMessageOverlayPanel(
                UIKeys.DASHBOARD_OPTIFINE_EW_TITLE,
                UIKeys.DASHBOARD_OPTIFINE_EW_DESCRIPTION
            ));
        }
    }

    public void copyCurrentEntityCamera()
    {
        Entity cameraEntity = Minecraft.getInstance().getCameraEntity();

        /* The dashboard can be opened from the main menu (via the 【项目】
         * entry) where there is no camera entity yet - fall back to a neutral
         * origin instead of crashing. */
        if (cameraEntity == null)
        {
            Camera fallback = new Camera();

            fallback.position.set(0, 64, 0);
            fallback.rotation.set(0, 0, 0);
            fallback.fov = MathUtils.toRad(Minecraft.getInstance().options.fov().get().floatValue());

            this.orbit.setup(fallback);
            this.camera.setup(BBSModClient.getCameraController().camera, 0F);

            return;
        }

        Vec3 eyePos = cameraEntity.getEyePosition();
        Camera camera = new Camera();

        camera.position.set(eyePos.x(), eyePos.y(), eyePos.z());
        camera.rotation.set(MathUtils.toRad(cameraEntity.getXRot()), MathUtils.toRad(cameraEntity.getYHeadRot() - 180), 0);
        camera.fov = MathUtils.toRad(Minecraft.getInstance().options.fov().get().floatValue());

        this.orbit.setup(camera);
        this.camera.setup(BBSModClient.getCameraController().camera, 0F);
    }

    public void cyclePanels()
    {
        List<UIDashboardPanel> panels = this.panels.panels;

        int direction = Window.isShiftPressed() ? -1 : 1;
        int index = panels.indexOf(this.panels.panel);
        int newIndex = MathUtils.cycler(index + direction, panels);

        this.setPanel(panels.get(newIndex));
        UIUtils.playClick();
    }

    public UIDashboardPanels getPanels()
    {
        return this.panels;
    }

    @Override
    public boolean canPause()
    {
        return this.panels.panel != null && this.panels.panel.canPause();
    }

    @Override
    public boolean canRefresh()
    {
        return this.panels.panel != null && this.panels.panel.canRefresh();
    }

    /* 重开编辑器时恢复影片面板而非默认项目面板（修复进/出世界预览后编辑器
     * 被重置成 ProjectsPanel 而不回来的 bug）。由 EditorBridge 在 enterSceneWorld
     * / reopenEditorUi / exitPreviewWorld 时置位，closeEditor 时清除。 */
    private boolean returnToEditor = false;

    public void setReturnToEditor(boolean value)
    {
        this.returnToEditor = value;
    }

    @Override
    public void onOpen(UIBaseMenu oldMenu)
    {
        super.onOpen(oldMenu);

        this.lastCameraType = Minecraft.getInstance().options.getCameraType();

        Minecraft.getInstance().options.setCameraType(CameraType.FIRST_PERSON);

        if (oldMenu != this)
        {
            this.panels.open();

            UIFilmPanel film = this.getPanel(UIFilmPanel.class);

            if (this.returnToEditor && film != null)
            {
                this.setPanel(film);
            }
            else
            {
                this.setPanel(this.panels.panel);
            }
        }

        BBSModClient.getCameraController().add(this.camera);
    }

    @Override
    public void onClose(UIBaseMenu nextMenu)
    {
        super.onClose(nextMenu);

        if (nextMenu != this)
        {
            this.panels.close();
        }

        this.orbit.reset();
        BBSModClient.getCameraController().remove(this.camera);

        Minecraft.getInstance().options.setCameraType(this.lastCameraType);
    }

    @Override
    protected void closeMenu()
    {
        super.closeMenu();

        if (!this.main.isVisible())
        {
            this.main.setVisible(true);
        }
    }

    protected void registerPanels()
    {
        /* Minimal dashboard: pick a work, browse supporters info, open the
         * editor. The film editor has no task-bar icon - it is entered by
         * picking a work from the library (an icon would just duplicate
         * that flow). Settings/selectors are pinned icons, not panels. */
        this.panels.registerPanel(new UIProjectsPanel(this), UIKeys.PROJECTS_LIBRARY, Icons.FOLDER);
        this.panels.registerPanel(new UIFilmPanel(this), UIKeys.FILM_TITLE, Icons.FILM, true);
        this.panels.registerPanel(new UISupportersPanel(this), UIKeys.SUPPORTERS_TITLE, Icons.USER);

        /* Default to the work picker. The film editor is a 3D panel that
         * activates the orbit camera - opening it as the default panel
         * blanks the whole dashboard and swallows clicks, so it is only
         * entered by picking a work. */
        this.setPanel(this.getPanel(UIProjectsPanel.class));
    }

    public <T> T getPanel(Class<T> clazz)
    {
        return this.panels.getPanel(clazz);
    }

    public void setPanel(UIDashboardPanel panel)
    {
        this.panels.setPanel(panel);
    }

    @Override
    public void update()
    {
        super.update();

        if (this.panels.panel != null)
        {
            this.panels.panel.update();
        }
    }

    @Override
    protected void preRenderMenu(UIRenderingContext context)
    {
        if (!this.main.isVisible())
        {
            if (this.panels.panel != null)
            {
                this.panels.panel.renderPanelBackground(this.context);
            }

            return;
        }

        if (this.panels.panel != null && this.panels.panel.needsBackground())
        {
            this.background(context);
        }
        else
        {
            context.batcher.gradientVBox(0, 0, this.width, this.height / 8, Colors.A25, 0);
            context.batcher.gradientVBox(0, this.height - this.height / 8, this.width, this.height, 0, Colors.A25);
        }
    }

    private void background(UIRenderingContext context)
    {
        Link background = BBSSettings.backgroundImage.get();
        int color = BBSSettings.backgroundColor.get();


        if (background == null)
        {
            context.batcher.box(0, 0, this.width, this.height, color);
        }
        else
        {
            context.batcher.texturedBox(context.getTextures().getTexture(background).id, color, 0, 0, this.width, this.height, 0, 0, this.width, this.height, this.width, this.height);
        }
    }

    @Override
    public void startRenderFrame(float tickDelta)
    {
        super.startRenderFrame(tickDelta);

        if (this.panels.panel != null)
        {
            this.panels.panel.startRenderFrame(tickDelta);
        }
    }

    public void renderInWorld(LevelRenderContext context)
    {
        super.renderInWorld(context);

        if (this.panels.panel != null)
        {
            this.panels.panel.renderInWorld(context);
        }
    }
}



