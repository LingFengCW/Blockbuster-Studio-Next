package lingfeng.bbsnext.ui.film;

import com.mojang.blaze3d.systems.RenderSystem;
import lingfeng.bbsnext.BBSMod;
import lingfeng.bbsnext.BBSModClient;
import lingfeng.bbsnext.BBSSettings;
import lingfeng.bbsnext.actions.ActionState;
import lingfeng.bbsnext.camera.Camera;
import lingfeng.bbsnext.camera.clips.modifiers.TranslateClip;
import lingfeng.bbsnext.camera.clips.overwrite.IdleClip;
import lingfeng.bbsnext.camera.controller.CameraController;
import lingfeng.bbsnext.camera.controller.RunnerCameraController;
import lingfeng.bbsnext.camera.data.Position;
import lingfeng.bbsnext.client.BBSRendering;
import lingfeng.bbsnext.data.types.BaseType;
import lingfeng.bbsnext.data.types.MapType;
import lingfeng.bbsnext.film.Film;
import lingfeng.bbsnext.film.replays.Replay;
import lingfeng.bbsnext.forms.FormUtils;
import lingfeng.bbsnext.forms.forms.BlockForm;
import lingfeng.bbsnext.forms.forms.Form;
import lingfeng.bbsnext.forms.forms.ModelForm;
import lingfeng.bbsnext.forms.forms.MobForm;
import lingfeng.bbsnext.forms.forms.ParticleForm;
import lingfeng.bbsnext.graphics.texture.Texture;
import lingfeng.bbsnext.graphics.window.Window;
import lingfeng.bbsnext.l10n.L10n;
import lingfeng.bbsnext.l10n.keys.IKey;
import lingfeng.bbsnext.network.ClientNetwork;
import lingfeng.bbsnext.projects.ProjectManager;
import lingfeng.bbsnext.settings.values.base.BaseValue;
import lingfeng.bbsnext.settings.values.ui.ValueEditorLayout;
import lingfeng.bbsnext.ui.ContentType;
import lingfeng.bbsnext.ui.Keys;
import lingfeng.bbsnext.ui.UIKeys;
import lingfeng.bbsnext.ui.dashboard.UIDashboard;
import lingfeng.bbsnext.ui.dashboard.panels.IFlightSupported;
import lingfeng.bbsnext.ui.dashboard.panels.UIDashboardPanels;
import lingfeng.bbsnext.ui.dashboard.panels.UIDataDashboardPanel;
import lingfeng.bbsnext.ui.dashboard.panels.overlay.UICRUDOverlayPanel;
import lingfeng.bbsnext.ui.dashboard.utils.IUIOrbitKeysHandler;
import lingfeng.bbsnext.ui.film.controller.UIFilmController;
import lingfeng.bbsnext.ui.film.utils.UIFilmUndoHandler;
import lingfeng.bbsnext.ui.framework.UIContext;
import lingfeng.bbsnext.ui.framework.elements.UIElement;
import lingfeng.bbsnext.ui.framework.elements.buttons.UIButton;
import lingfeng.bbsnext.ui.framework.elements.context.UISimpleContextMenu;
import lingfeng.bbsnext.ui.framework.elements.overlay.UIMessageOverlayPanel;
import lingfeng.bbsnext.ui.framework.elements.overlay.UIOverlay;
import lingfeng.bbsnext.ui.framework.elements.overlay.UIPromptOverlayPanel;
import lingfeng.bbsnext.ui.framework.elements.utils.UIRenderable;
import lingfeng.bbsnext.ui.utils.Area;
import lingfeng.bbsnext.ui.utils.UIUtils;
import lingfeng.bbsnext.ui.utils.context.ContextMenuManager;
import lingfeng.bbsnext.ui.utils.icons.Icons;
import lingfeng.bbsnext.utils.Direction;
import lingfeng.bbsnext.utils.MathUtils;
import lingfeng.bbsnext.utils.PlayerUtils;
import lingfeng.bbsnext.utils.Timer;
import lingfeng.bbsnext.utils.clips.Clip;
import lingfeng.bbsnext.utils.colors.Colors;
import lingfeng.bbsnext.utils.joml.Vectors;
import lingfeng.bbsnext.utils.keyframes.Keyframe;
import lingfeng.bbsnext.utils.keyframes.KeyframeChannel;
import lingfeng.bbsnext.utils.keyframes.KeyframeSegment;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector2i;
import org.joml.Vector3d;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public class UIFilmPanel extends UIDataDashboardPanel<Film> implements IFlightSupported, IUIOrbitKeysHandler, ICursor
{
    private RunnerCameraController runner;
    private boolean lastRunning;
    private final Position position = new Position(0, 0, 0, 0, 0);
    private final Position lastPosition = new Position(0, 0, 0, 0, 0);

    /* 预览区矩形。原生预览面板（UIFilmPreview）已删，视口就是整个面板。 */
    public Area getViewport()
    {
        return this.area;
    }

    /* HTML (Ultralight) editor overlay. */
    public lingfeng.bbsnext.mcef.UIOverlay ultralightOverlay;

    /* Remembered visibility of the native (old) editor UI components, so we
     * can restore them exactly when the HTML editor closes. */
    private final java.util.Map<lingfeng.bbsnext.ui.framework.elements.UIElement, Boolean> nativeVisibility = new java.util.IdentityHashMap<>();
    private Film placeholderRef = null;

    /* Set by openProject() BEFORE dashboard.setPanel(this): opening a work
     * goes straight into the HTML editor and must never trigger the base
     * UIDataDashboardPanel<Film> auto "select film" popup. */
    private boolean openDirectToHtml = false;


    /* Current replay selection. The native replays editor that used to own
     * this state is gone - the HTML editor sets it through setReplay(). */
    private Replay currentReplay;

    private Camera camera = new Camera();
    private boolean entered;
    public boolean playerToCamera;

    /* Entity control */
    private UIFilmController controller = new UIFilmController(this);
    private UIFilmUndoHandler undoHandler;

    /* PR-style top bar (design doc 5 / 11): title bar + main menu bar. */
    private int savedUndoIndex = -1;

    public final Matrix4f lastView = new Matrix4f();
    public final Matrix4f lastProjection = new Matrix4f();

    private Timer flightEditTime = new Timer(100);


    private boolean newFilm;

    /**
     * Initialize the camera editor with a camera profile.
     */
    public UIFilmPanel(UIDashboard dashboard)
    {
        super(dashboard);

        this.runner = new RunnerCameraController(this, (playing) ->
        {
            this.notifyServer(playing ? ActionState.PLAY : ActionState.PAUSE);
        });
        this.runner.getContext().captureSnapshots();

        /* Keybinds that survive the rewrite: cursor stepping, undo/redo,
         * flight. Everything else used to drive native UI elements. */
        IKey editor = UIKeys.CAMERA_EDITOR_KEYS_EDITOR_TITLE;

        this.keys().register(Keys.NEXT, () -> this.setCursor(this.getCursor() + 1)).category(editor);
        this.keys().register(Keys.PREV, () -> this.setCursor(this.getCursor() - 1)).category(editor);
        this.keys().register(Keys.UNDO, this::undo).category(editor);
        this.keys().register(Keys.REDO, this::redo).category(editor);
        this.keys().register(Keys.FLIGHT, this::toggleFlight).active(() -> this.data != null);

        this.setUndoId("film_panel");

        /* The MCEF editor overlay is the only thing this panel renders now.
         * It covers the whole panel; the HTML page draws every control. */
        this.ultralightOverlay = new lingfeng.bbsnext.mcef.UIOverlay(this, new lingfeng.bbsnext.mcef.EditorBridge(this));
        this.ultralightOverlay.relative(this).x(0).y(0).w(1F).h(1F);
        this.ultralightOverlay.setVisible(false);
        this.add(this.ultralightOverlay);

        this.flightEditTime.mark();
    }

    /** Prepare the panel to open a work straight into the HTML editor.
     *  MUST be called before dashboard.setPanel(this): it suppresses the
     *  base class "select film" auto-popup (which fires on the very first
     *  resize() triggered synchronously by setPanel) by marking the panel
     *  as already opened and giving it a non-null placeholder film so the
     *  base render() never draws the "pick a film" arrow either. */
    public void prepareHtmlEditor()
    {
        this.openDirectToHtml = true;


        if (this.data == null)
        {
            this.placeholderRef = new Film();
            this.data = this.placeholderRef;
        }
    }

    /** 进世界保活标志：为 true 时 closeHtmlEditor 既不销毁浏览器也不挂起，
     *  直接 no-op，浏览器实例永远活着、isVisible 保持 true，reopen 时无缝续上。
     *  由 EditorBridge.enterSceneWorld 在 openWorld 前置位、reopenEditorUi 复位。 */
    private boolean keepBrowserAlive = false;

    public void setKeepBrowserAlive(boolean keep)
    {
        this.keepBrowserAlive = keep;
    }

    /** Show the HTML editor overlay and hide every native (old) editor UI
     *  component, so only the HTML page (作品 / 场景 / 序列) is visible.
     *  Idempotent: calling it while already open is a no-op, which avoids
     *  re-remembering visibility (that would corrupt the restore state). */
    public void openHtmlEditor()
    {
        if (this.ultralightOverlay == null)
        {
            return;
        }

        /* 若 overlay 已可见（含进世界保活期间一直保持可见），直接 no-op：
         * 浏览器实例从未被销毁，无需重建、不丢页面状态、秒恢复。 */
        if (this.ultralightOverlay.isVisible())
        {
            return;
        }

        this.ultralightOverlay.setVisible(true);

        /* HTML 编辑器模式：UIFilmPanel 底层仍是"影片(Film)"数据面板，构造时
         * fill(null)，基类会在首次 resize 自动弹出"选影片"面板、并在 data==null
         * 时画指向它的箭头。这里塞一个占位 Film 让 data 非空（仅抑制原生提示，
         * 不持久化），并彻底抑制自动选影片弹窗。 */
        if (this.data == null)
        {
            this.placeholderRef = new Film();
            this.data = this.placeholderRef;
        }


        for (var child : this.getChildren())
        {
            if (child instanceof lingfeng.bbsnext.ui.framework.elements.UIElement e && child != this.ultralightOverlay)
            {
                this.nativeVisibility.put(e, e.isVisible());
                e.setVisible(false);
            }
        }

        /* Exclusive (real) fullscreen on Windows owns the display and
         * hides/occludes other top-level windows, so the OS-level Swing
         * dialogs (scene/character/item) opened from the editor would be
         * invisible until the editor closes. Drop to windowed/borderless
         * so those native windows can float above the game. */
        var window = net.minecraft.client.Minecraft.getInstance().getWindow();

        if (window.isFullscreen())
        {
            window.toggleFullScreen();
        }
    }

    /** Restore the native editor UI that {@link #openHtmlEditor()} hid. */
    public void closeHtmlEditor()
    {
        if (this.ultralightOverlay == null)
        {
            return;
        }

        /* 进世界路径：浏览器实例永远保活——既不开 MCEFUI.close() 销毁，也不
         * suspend。直接 no-op 即可，isVisible 保持 true，reopen 时 overlay 无缝
         * 续上、页面状态(滚动/焦点/选区)完全不丢。只有真正关闭编辑器时才走
         * 下面的销毁逻辑。 */
        if (this.keepBrowserAlive)
        {
            return;
        }

        if (!this.ultralightOverlay.isVisible())
        {
            return;
        }

        for (var entry : this.nativeVisibility.entrySet())
        {
            entry.getKey().setVisible(entry.getValue());
        }

        this.nativeVisibility.clear();

        if (this.data == this.placeholderRef)
        {
            this.data = null;
        }

        this.placeholderRef = null;

        /* suppressFilmPicker() hid the base "select film" icon (it lives on
         * the overlay layer, outside nativeVisibility); restore it so the
         * native editor can still be used after closing the HTML editor. */
        if (this.openOverlay != null)
        {
            this.openOverlay.setVisible(true);
        }

        this.ultralightOverlay.setVisible(false);
    }


    @Override
    public void resize()
    {
        boolean suppress = (this.ultralightOverlay != null && this.ultralightOverlay.isVisible()) || this.openDirectToHtml;

        if (suppress)
        {
        }

        super.resize();

        if (suppress)
        {
        }
    }





    /** Whether the current film has unsaved edits since the last save/load. */
    public boolean isDirty()
    {
        return this.data != null && this.undoHandler != null
            && this.undoHandler.getUndoManager().getCurrentUndoIndex() != this.savedUndoIndex;
    }



    /** Height of the bottom timeline dock (design doc 5: bottom timeline). */
    private static final int TIMELINE_H = 240;




    public UIFilmController getController()
    {
        return this.controller;
    }

    public UIFilmUndoHandler getUndoHandler()
    {
        return this.undoHandler;
    }

    public RunnerCameraController getRunner()
    {
        return this.runner;
    }

    public Replay getReplay()
    {
        return this.currentReplay;
    }

    public void setReplay(Replay replay)
    {
        this.currentReplay = replay;
    }

    /** Index of the selected replay inside the film's replay list, -1 if none. */
    public int getReplayIndex()
    {
        if (this.currentReplay == null || this.data == null)
        {
            return -1;
        }

        return this.data.replays.getList().indexOf(this.currentReplay);
    }

    /** Key a replay's position at the current cursor (was UIReplaysEditor). */
    public void moveReplay(double x, double y, double z)
    {
        if (this.currentReplay != null)
        {
            int cursor = this.getCursor();

            this.currentReplay.keyframes.x.insert(cursor, x);
            this.currentReplay.keyframes.y.insert(cursor, y);
            this.currentReplay.keyframes.z.insert(cursor, z);
        }
    }

    /** Teleport the player onto the selected replay (was UIReplaysEditor). */
    public void teleportToReplay()
    {
        if (this.data == null || this.currentReplay == null)
        {
            return;
        }

        Replay replay = this.currentReplay;
        int tick = this.getCursor();
        double x = replay.keyframes.x.interpolate(tick);
        double y = replay.keyframes.y.interpolate(tick);
        double z = replay.keyframes.z.interpolate(tick);
        float yaw = replay.keyframes.yaw.interpolate(tick).floatValue();
        float headYaw = replay.keyframes.headYaw.interpolate(tick).floatValue();
        float bodyYaw = replay.keyframes.bodyYaw.interpolate(tick).floatValue();
        float pitch = replay.keyframes.pitch.interpolate(tick).floatValue();
        LocalPlayer player = Minecraft.getInstance().player;

        PlayerUtils.teleport(x, y, z, headYaw, pitch);

        if (player != null)
        {
            player.setYRot(yaw);
            player.setYHeadRot(headYaw);
            player.setYBodyRot(bodyYaw);
            player.setXRot(pitch);
        }
    }



    @Override
    public void open()
    {
        super.open();

        this.notifyServer(ActionState.RESTART);
    }

    @Override
    public void appear()
    {
        if (this.openDirectToHtml)
        {

            if (this.data == null)
            {
                this.placeholderRef = new Film();
                this.data = this.placeholderRef;
            }
        }

        super.appear();

        BBSRendering.setCustomSize(true);

        CameraController cameraController = this.getCameraController();

        this.setFlight(false);
        cameraController.add(this.runner);

    }

    @Override
    public void close()
    {
        super.close();

        BBSRendering.setCustomSize(false);

        CameraController cameraController = this.getCameraController();

        this.setFlight(false);
        cameraController.remove(this.runner);

        this.disableContext();

        this.notifyServer(ActionState.STOP);
    }

    @Override
    public void disappear()
    {
        super.disappear();

        BBSRendering.setCustomSize(false);

        this.setFlight(false);
        this.getCameraController().remove(this.runner);

        this.disableContext();

        /* Restore the native children before hiding the overlay - hiding it
         * without restoring would leave every native child invisible, so the
         * panel came back blank the next time it was opened. */
        this.closeHtmlEditor();

        this.openDirectToHtml = false;
    }

    private void disableContext()
    {
        this.runner.getContext().shutdown();
    }

    @Override
    public boolean needsBackground()
    {
        return false;
    }

    @Override
    public boolean canPause()
    {
        return false;
    }

    @Override
    public boolean canRefresh()
    {
        return false;
    }

    @Override
    public ContentType getType()
    {
        return ContentType.FILMS;
    }

    @Override
    public IKey getTitle()
    {
        return UIKeys.FILM_TITLE;
    }

    @Override
    public void fillDefaultData(Film data)
    {
        super.fillDefaultData(data);

        /* No default camera is added anymore — a scene starts with no camera,
         * and the user must create one from the asset bin (素材箱 › 新建相机)
         * before the film can be played (see checkShowNoCamera). */

        this.newFilm = true;
    }

    @Override
    public void fill(Film data)
    {
        this.notifyServer(ActionState.STOP);
        super.fill(data);
        this.notifyServer(ActionState.RESTART);

        /* The HTML editor (作品 / 场景 / 序列) replaces the native UI
         * whenever a work is open, so the user never sees the old "影片"
         * picker. (The overlay is created at the end of the constructor, so
         * it may be null while fill() runs during construction.) */
        if (this.ultralightOverlay != null)
        {
            if (data != null)
            {
                this.openHtmlEditor();
            }
            else
            {
                this.closeHtmlEditor();
            }
        }
    }

    @Override
    protected void fillData(Film data)
    {
        if (this.data != null)
        {
            this.disableContext();
        }

        if (data != null)
        {
            this.undoHandler = new UIFilmUndoHandler(this);

            data.preCallback(this.undoHandler::handlePreValues);
        }
        else
        {
            this.undoHandler = null;
        }

        /* Fresh load = clean state for the title-bar dirty marker. */
        this.savedUndoIndex = this.undoHandler == null ? -1 : this.undoHandler.getUndoManager().getCurrentUndoIndex();

        this.runner.setWork(data == null ? null : data.camera);

        this.controller.createEntities();

        this.entered = data != null;
        this.newFilm = false;
    }

    @Override
    public void save()
    {
        super.save();

        this.markClean();
    }

    @Override
    public void forceSave()
    {
        /* HTML 编辑器模式下的占位 Film 不持久化，避免污染作品存档。 */
        if (this.ultralightOverlay != null && this.ultralightOverlay.isVisible() && this.data == this.placeholderRef)
        {
            return;
        }

        super.forceSave();

        this.markClean();
    }

    /** Record the current undo index as the clean baseline (title-bar *). */
    private void markClean()
    {
        this.savedUndoIndex = this.undoHandler == null ? -1 : this.undoHandler.getUndoManager().getCurrentUndoIndex();
    }

    public void undo()
    {
        if (this.data != null && this.undoHandler.getUndoManager().undo(this.data)) UIUtils.playClick();
    }

    public void redo()
    {
        if (this.data != null && this.undoHandler.getUndoManager().redo(this.data)) UIUtils.playClick();
    }

    public boolean isFlying()
    {
        return this.dashboard.orbitUI.canControl();
    }

    public void toggleFlight()
    {
        this.setFlight(!this.isFlying());
    }

    /**
     * Set flight mode
     */
    public void setFlight(boolean flight)
    {
        if (!this.isRunning() || !flight)
        {
            this.runner.setManual(flight ? this.position : null);
            this.dashboard.orbitUI.setControl(flight);

            /* Marking the latest undo as unmergeable */
            if (this.undoHandler != null && !flight)
            {
                this.undoHandler.getUndoManager().markLastUndoNoMerging();
            }
            else
            {
                this.lastPosition.set(Position.ZERO);
            }
        }
    }

    public Vector2i getLoopingRange()
    {
        /* The native timeline and its loop markers are gone. */
        if (this.data == null)
        {
            return new Vector2i(-1, -1);
        }

        return new Vector2i(0, this.data.camera.calculateDuration());
    }

    @Override
    public void update()
    {
        this.controller.update();

        if (this.playerToCamera && this.data != null)
        {
            this.teleportToCamera();
        }

        super.update();
    }

    /* Rendering code */

    @Override
    public void renderPanelBackground(UIContext context)
    {
        super.renderPanelBackground(context);

        /* 网页 WebGL 渲染器接管后，面板背景（视频帧纹理）不再由 Java 绘制。 */
        if (!lingfeng.bbsnext.mcef.EditorBridge.isWebglPreviewActive())
        {
            Texture texture = BBSRendering.getTexture();

            if (texture != null)
            {
                context.batcher.box(0, 0, context.menu.width, context.menu.height, Colors.A100);

                int w = context.menu.width;
                int h = context.menu.height;
                Vector2i resize = Vectors.resize(texture.width / (float) texture.height, w, h);
                Area area = new Area();

                area.setSize(resize.x, resize.y);
                area.setPos((w - area.w) / 2, (h - area.h) / 2);

                context.batcher.texturedBox(texture.id, Colors.WHITE, area.x, area.y, area.w, area.h, 0, texture.height, texture.width, 0, texture.width, texture.height);
            }
        }

        this.updateLogic(context);
    }

    @Override
    protected void renderBackground(UIContext context)
    {
        super.renderBackground(context);

    }

    /**
     * Draw everything on the screen
     */
    @Override
    public void render(UIContext context)
    {
        if (this.controller.isControlling())
        {
            context.mouseX = context.mouseY = -1;
        }

        this.controller.orbit.update(context);

        if (this.undoHandler != null)
        {
            this.undoHandler.submitUndo();
        }

        this.updateLogic(context);

        /* 网页渲染器接管后，面板底色与预览区高亮不再由 Java 绘制。 */
        if (!lingfeng.bbsnext.mcef.EditorBridge.isWebglPreviewActive())
        {
            int color = BBSSettings.primaryColor.get();

            this.area.render(context.batcher, Colors.mulRGB(color | Colors.A100, 0.2F));

        }

        super.render(context);

        if (this.entered)
        {
            LocalPlayer player = Minecraft.getInstance().player;

            if (player != null)
            {
                Vec3 pos = player.position();
                Vector3d cameraPos = this.camera.position;
                double distance = cameraPos.distance(pos.x, pos.y, pos.z);
                int value = Minecraft.getInstance().options.renderDistance().get();

                if (distance > value * 12)
                {
                    this.getContext().notifyError(UIKeys.FILM_TELEPORT_DESCRIPTION);
                }
            }

            this.entered = false;
        }
    }

    /**
     * Update logic for such components as repeat fixture, minema recording,
     * sync mode, flight mode, etc.
     */
    private void updateLogic(UIContext context)
    {
        /* Loop fixture */
        if (BBSSettings.editorLoop.get() && this.isRunning())
        {
            Vector2i loop = this.getLoopingRange();
            int min = loop.x;
            int max = loop.y;
            int ticks = this.getCursor();

            if (!BBSModClient.getVideoRecorder().isRecording() && min >= 0 && max >= 0 && min < max && (ticks >= max - 1 || ticks < min))
            {
                this.setCursor(min);
            }
        }

        /* Animate flight mode */
        if (this.dashboard.orbitUI.canControl())
        {
            this.dashboard.orbit.apply(this.position);

            Position current = new Position(this.getCamera());
            boolean check = this.flightEditTime.check();

            if (check)
            {
                this.lastPosition.set(current);
            }
        }
        else
        {
            this.dashboard.orbit.setup(this.getCamera());
        }

        /* Rewind playback back to 0 */
        if (this.lastRunning && !this.isRunning())
        {
            this.lastRunning = this.runner.isRunning();

            if (BBSSettings.editorRewind.get())
            {
                this.setCursor(0);
                this.notifyServer(ActionState.RESTART);
            }
        }
    }



    @Override
    public void startRenderFrame(float tickDelta)
    {
        super.startRenderFrame(tickDelta);

        this.controller.startRenderFrame(tickDelta);
    }

    @Override
    public void renderInWorld(LevelRenderContext context)
    {
        super.renderInWorld(context);

        if (!BBSRendering.isIrisShadowPass())
        {
            this.lastProjection.set(new org.joml.Matrix4f());
            this.lastView.set(context.poseStack().last().pose());
        }

    }

    /* IUICameraWorkDelegate implementation */

    public void notifyServer(ActionState state)
    {
        if (this.data == null || !ClientNetwork.isIsBBSModOnServer())
        {
            return;
        }

        String id = this.data.getId();
        int tick = this.getCursor();

        ClientNetwork.sendActionState(id, state, tick);
    }

    public Camera getCamera()
    {
        return this.camera;
    }

    public Camera getWorldCamera()
    {
        return BBSModClient.getCameraController().camera;
    }

    public CameraController getCameraController()
    {
        return BBSModClient.getCameraController();
    }

    @Override
    public int getCursor()
    {
        return this.runner.ticks;
    }

    @Override
    public void setCursor(int value)
    {
        this.flightEditTime.mark();
        this.lastPosition.set(Position.ZERO);

        this.runner.ticks = Math.max(0, value);

        this.notifyServer(ActionState.SEEK);
    }

    public boolean isRunning()
    {
        return this.runner.isRunning();
    }

    /**
     * Playback guard: every replay marked as an actor must have at least
     * one configured action clip, otherwise playback is refused with a
     * warning toast.
     */
    public boolean checkReplaysReady()
    {
        lingfeng.bbsnext.film.Film film = this.getData();

        if (film == null)
        {
            return true;
        }

        for (lingfeng.bbsnext.film.replays.Replay replay : film.replays.getList())
        {
            if (replay.actor.get() && replay.actions.getClips(lingfeng.bbsnext.actions.types.ActionClip.class).isEmpty())
            {
                this.getContext().notifyError(UIKeys.REPLAYS_NEED_ACTIONS.format(replay.label.get()));
                this.setReplay(replay);

                return false;
            }
        }

        return true;
    }

    public void togglePlayback()
    {
        this.setFlight(false);

        this.runner.toggle(this.getCursor());
        this.lastRunning = this.runner.isRunning();

    }

    public boolean canUseKeybinds()
    {
        return !this.isFlying();
    }

    public void teleportToCamera()
    {
        Camera camera = this.getCamera();
        Vector3d cameraPos = camera.position;
        double x = cameraPos.x;
        double y = cameraPos.y;
        double z = cameraPos.z;

        PlayerUtils.teleport(x, y, z, MathUtils.toDeg(camera.rotation.y) - 180F, MathUtils.toDeg(camera.rotation.x));
    }

    public boolean checkShowNoCamera()
    {
        boolean noCamera = this.getData().camera.calculateDuration() <= 0;

        if (noCamera)
        {
            UIOverlay.addOverlay(this.getContext(), new UIMessageOverlayPanel(
                UIKeys.FILM_NO_CAMERA_TITLE,
                UIKeys.FILM_NO_CAMERA_DESCRIPTION
            ));
        }

        return noCamera;
    }

    public void updateActors(String filmId, Map<String, Integer> actors)
    {
        if (this.data != null && this.data.getId().equals(filmId))
        {
            this.controller.updateActors(actors);
        }
    }

    @Override
    public boolean handleKeyPressed(UIContext context)
    {
        return this.controller.orbit.keyPressed(context, this.getViewport());
    }

    @Override
    public void applyUndoData(MapType data)
    {
        super.applyUndoData(data);

        this.setCursor(data.getInt("tick"));
        this.controller.createEntities();
    }

    @Override
    public void collectUndoData(MapType data)
    {
        super.collectUndoData(data);

        data.putInt("tick", this.getCursor());
    }

    @Override
    protected boolean canSave(UIContext context)
    {
        return !BBSModClient.getVideoRecorder().isRecording();
    }

    /**
     * Create a brand new scene (name only — no background world) and open it
     * in the editor. Shared by the asset bin and the editor context menu.
     */
    public void newScene()
    {
        lingfeng.bbsnext.projects.SceneManager scenes = lingfeng.bbsnext.projects.SceneManager.get();

        if (scenes == null)
        {
            return;
        }

        lingfeng.bbsnext.mcef.NativeDialog.sceneDialog((name, world) ->
        {
            /* The NativeDialog callback fires on the Swing EDT; hop back to
             * the Minecraft main thread before touching BBS project data. */
            if (name == null)
            {
                return;
            }

            Minecraft.getInstance().execute(() ->
            {
                String sceneName = name.trim();

                if (sceneName.isEmpty())
                {
                    sceneName = UIKeys.SCENES_DEFAULT_NAME.format(scenes.getScenes().size() + 1).get();
                }

                lingfeng.bbsnext.projects.Scene scene = scenes.create(sceneName, world);
                this.openScene(scene);
            });
        });
    }

    /**
     * Create a new character (replay) in the currently open scene, with
     * the type/options dialog. Shared by the asset bin and the editor
     * context menu.
     */
    public void newCharacter()
    {
        lingfeng.bbsnext.film.Film film = this.getData();

        if (film == null)
        {
            this.getContext().notifyError(UIKeys.ASSETS_NEED_SCENE);

            return;
        }

        lingfeng.bbsnext.mcef.NativeDialog.characterDialog((result) ->
        {
            if (result == null)
            {
                return;
            }

            /* The NativeDialog callback fires on the Swing EDT; hop back to
             * the Minecraft main thread before touching BBS film data. */
            Minecraft.getInstance().execute(() ->
            {
                lingfeng.bbsnext.film.replays.Replay replay = film.replays.addReplay();

                replay.form.set(createForm(result.type));

                if (result.name != null && !result.name.isEmpty())
                {
                    replay.label.set(result.name);
                }

                replay.actor.set(result.actor);
                replay.shadow.set(result.shadow);
                replay.looping.set(result.looping ? 1 : 0);

                this.setReplay(replay);
            });
        });
    }

    /** Map the modern creation dialog's string type to a fresh empty form. */
    private static Form createForm(String type)
    {
        if ("MODEL".equals(type))
        {
            return new ModelForm();
        }
        else if ("PARTICLE".equals(type))
        {
            return new ParticleForm();
        }
        else if ("BLOCK".equals(type))
        {
            return new BlockForm();
        }

        return new MobForm();
    }


    /**
     * Open a scene in the editor: make it current, load its film payload
     * and switch to the camera editor so the user can start cutting.
     */
    public void openScene(lingfeng.bbsnext.projects.Scene scene)
    {
        lingfeng.bbsnext.projects.SceneManager scenes = lingfeng.bbsnext.projects.SceneManager.get();

        if (scenes == null || scene == null)
        {
            return;
        }

        scenes.setCurrent(scene);

        lingfeng.bbsnext.film.Film film = scenes.loadFilm(scene);

        film.setId(scene.id);
        this.fill(film);
    }

    /**
     * Linked-reference editing of a sequence: load the film of the first
     * scene the sequence references into this editor. Edits made here
     * propagate to every parent sequence that references it.
     */
    public void openSequence(lingfeng.bbsnext.projects.Sequence sequence)
    {
        if (sequence == null)
        {
            return;
        }

        lingfeng.bbsnext.projects.SceneManager scenes = lingfeng.bbsnext.projects.SceneManager.get();

        if (scenes == null)
        {
            return;
        }

        for (lingfeng.bbsnext.projects.Sequence.SequenceRef ref : sequence.refs)
        {
            if (lingfeng.bbsnext.projects.Sequence.SequenceRef.SCENE.equals(ref.type))
            {
                lingfeng.bbsnext.projects.Scene scene = scenes.getById(ref.id);

                if (scene != null)
                {
                    scenes.setCurrent(scene);

                    lingfeng.bbsnext.film.Film film = scenes.loadFilm(scene);

                    film.setId(scene.id);
                    this.fill(film);
                }

                return;
            }
        }

        this.getContext().notifyError(IKey.raw("Sequence has no scene reference yet"));
    }
}


