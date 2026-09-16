package lingfeng.bbsnext.mcef;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.film.Films;
import mchorse.bbs_mod.film.CameraGroup;
import mchorse.bbs_mod.film.CameraGroups;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.projects.Backpack;
import mchorse.bbs_mod.projects.BackpackService;
import mchorse.bbs_mod.projects.BBSProject;
import mchorse.bbs_mod.projects.ProjectManager;
import mchorse.bbs_mod.projects.Scene;
import mchorse.bbs_mod.projects.SceneManager;
import mchorse.bbs_mod.projects.Sequence;
import mchorse.bbs_mod.projects.SequenceManager;
import mchorse.bbs_mod.forms.forms.BlockForm;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.forms.ItemForm;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.forms.forms.MobForm;
import mchorse.bbs_mod.forms.forms.ParticleForm;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.forms.FormUtilsClient;
import mchorse.bbs_mod.forms.renderers.FormRenderer;
import mchorse.bbs_mod.forms.renderers.utils.MatrixCache;
import mchorse.bbs_mod.forms.renderers.utils.MatrixCacheEntry;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.cubic.ModelInstance;
import mchorse.bbs_mod.cubic.data.model.Model;
import mchorse.bbs_mod.cubic.data.model.ModelCube;
import mchorse.bbs_mod.cubic.data.model.ModelGroup;
import mchorse.bbs_mod.cubic.data.model.ModelQuad;
import mchorse.bbs_mod.cubic.data.model.ModelVertex;
import mchorse.bbs_mod.entity.ActorEntity;
import mchorse.bbs_mod.settings.values.base.BaseValue;
import mchorse.bbs_mod.settings.values.core.ValueGroup;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.utils.undo.IUndo;
import mchorse.bbs_mod.ui.dashboard.UIDashboard;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.framework.UIBaseMenu;
import mchorse.bbs_mod.ui.framework.UIScreen;
import lingfeng.bbsnext.update.UpdateChecker;
import lingfeng.bbsnext.update.UpdateConfig;
import lingfeng.bbsnext.update.LiveUi;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.actions.types.RecordedPathActionClip;
import mchorse.bbs_mod.ui.utils.Label;
import mchorse.bbs_mod.camera.clips.overwrite.IdleClip;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.data.types.ListType;
import mchorse.bbs_mod.data.types.StringType;
import mchorse.bbs_mod.data.DataStorageUtils;
import mchorse.bbs_mod.camera.clips.overwrite.PathClip;
import mchorse.bbs_mod.camera.Camera;
import mchorse.bbs_mod.camera.clips.CameraClip;
import mchorse.bbs_mod.camera.clips.CameraClipContext;
import mchorse.bbs_mod.camera.clips.misc.AudioClip;
import mchorse.bbs_mod.camera.data.Position;
import mchorse.bbs_mod.camera.OrbitCamera;
import mchorse.bbs_mod.camera.controller.OrbitCameraController;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.actions.types.ActionClip;
import mchorse.bbs_mod.actions.types.LocomotionActionClip;
import mchorse.bbs_mod.actions.types.ScriptActionClip;
import mchorse.bbs_mod.actions.types.blocks.BlockActionClip;
import mchorse.bbs_mod.actions.types.blocks.BreakBlockActionClip;
import mchorse.bbs_mod.actions.types.blocks.PlaceBlockActionClip;
import mchorse.bbs_mod.actions.types.item.ItemActionClip;
import mchorse.bbs_mod.actions.SuperFakePlayer;
import mchorse.bbs_mod.forms.entities.MCEntity;
import net.minecraft.world.entity.LivingEntity;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.settings.values.numeric.ValueFloat;
import mchorse.bbs_mod.settings.values.numeric.ValueInt;
import mchorse.bbs_mod.utils.clips.Clip;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import lingfeng.bbsnext.camera.CameraPathRecorder;
import lingfeng.bbsnext.client.GlTextureBridge;
import lingfeng.bbsnext.film.replays.MaterialClip;
import lingfeng.bbsnext.film.replays.PotionClip;
import lingfeng.bbsnext.film.replays.PotionClips;
import lingfeng.bbsnext.film.replays.ActionGroup;
import lingfeng.bbsnext.film.replays.ActionGroupLibrary;
import lingfeng.bbsnext.film.replays.TrackPropStore;
import lingfeng.bbsnext.film.replays.TrackProp;
import lingfeng.bbsnext.film.replays.TrackOrderStore;
import lingfeng.bbsnext.film.replays.CameraTrackStore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Display.BlockDisplay;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.item.Items;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.storage.LevelStorageSource;
import lingfeng.bbsnext.film.replays.LeashStore;
import lingfeng.bbsnext.film.replays.LeashBoneStore;
import lingfeng.bbsnext.film.replays.LeashUndo;
// MC Camera referenced inline as net.minecraft.client.Camera to avoid single-type-name clash with mchorse.bbs_mod.camera.Camera
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.level.Level;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Matrix3f;
import org.joml.Vector3d;

import com.mojang.blaze3d.vertex.PoseStack;

import mchorse.bbs_mod.client.PipGeometry;
import mchorse.bbs_mod.forms.entities.StubEntity;
import mchorse.bbs_mod.forms.renderers.FormRenderingContext;
import mchorse.bbs_mod.forms.renderers.FormRenderType;
import mchorse.bbs_mod.ui.framework.elements.utils.UIModelPipRenderState;
import mchorse.bbs_mod.utils.PoseStackUtils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.SubmitNodeCollector;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.BasicFileAttributes;

import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

/**
 * Java <-> JavaScript bridge for the HTML editor.
 *
 * The page reads its state from `window.bbsState` (pushed by
 * {@link MCEFUI#pushState()}, which calls {@link #getStateJson(EditorBridge)})
 * and sends actions back through the CEF JSQuery channel
 * ({@link #handle(String, EditorBridge)}).
 *
 * Action request format (JSON string): {"a":"openScene","id":"..."}
 */
public class EditorBridge implements IHtmlBridge
{
    private final UIFilmPanel panel;
    /** ID of the sequence that click-to-add drops assets into. Set when the
     *  user selects a sequence in the asset tree (enterSequence). */
    private static String activeSequenceId = null;
    /** World folder names reserved by BBS for preview use. They must never
     *  surface in the scene world-picker, singleplayer, or new-world creation.
     *  Extend by adding more names to the equality chain below. */
    private static boolean isReservedWorld(String name)
    {
        return name != null && "bbs_preview".equals(name);
    }
    /** Index of the timeline clip the user last selected (via clipOp select or
     *  by clicking a clip/track block). Used as the fallback target for
     *  clipOp delete/split when the request carries no explicit index — e.g.
     *  the "轨道 > 删除选中剪辑" menu item and the clip right-click split/delete
     *  items, which all send index -1. Without this the selection is never
     *  tracked on the Java side and those operations silently no-op. */
    private static int selectedClipIndex = -1;
    /** Index of the character (Replay) whose action editor is currently open in
     *  the HTML page (-1 = closed). The editor is rendered as an in-page modal
     *  so it stays visible in exclusive fullscreen (a Swing JDialog would be
     *  buried by the OS). */
    private static int actionEditorReplay = -1;
    /** Left-list mode for an action character: "action" (list ActionClips) or
     *  "path" (list the x/y/z/yaw walking-path keyframe channels). */
    private static String actionEditorLeftMode = "action";
    /** Index of the ActionClip selected in the right editor (-1 = none). */
    private static int actionEditorSelected = -1;
    /** Id of the keyframe channel selected in the right editor (null = none). */
    private static String actionEditorSelectedChannel = null;
    /** Index of the material clip selected in the material timeline (-1 = none). */
    private static int actionEditorSelectedMaterial = -1;
    /** Index of the potion clip selected in the potion timeline (-1 = none). */
    private static int actionEditorSelectedPotion = -1;
    /** Per-replay lane-visibility flags for the action-editor count control
     *  (material / action / potion). Keyed by stable replay id. */
    private static final Map<String, Map<String, Boolean>> actionEditorLaneVisible = new HashMap<>();
    /** Index of the character (Replay) currently focused in the asset-detail
     *  panel (-1 = none). The panel shares the action editor's state, so both
     *  the panel and the modal read from the same focused/open replay. */
    private static int focusedCharacterIndex = -1;
    /** Stable replay id of the currently focused character (D1: index-free focus
     *  tracking so deleting a replay cannot shift the focused target). */
    private static String focusedCharacterId = null;
    /* 动作编辑器「预览动作」状态：聚焦角色（Replay）的客户端实时动作预览。
     * 无世界、无实体：直接用 StubEntity 承载 morph，由 PiP 独立画布（PictureInPicture）
     * 每帧把形态渲染进编辑器视口（#mainViewport）矩形之上，浏览器整页不透明也无妨，
     * 因为 PiP 由引擎合成在浏览器 blit 之后、盖在视口区域。applyClientActions（换形 /
     * 材质切片）+ keyframes.apply（姿态关键帧）与 BaseFilmController 生产路径一致，
     * daemon 线程只负责推进 tick 并把播放头推给 HTML，渲染在 draw 阶段回调里完成。 */
    private static int aePreviewTick = 0;
    private static int aePreviewDuration = 0;
    private static boolean aePreviewPlaying = false;
    private static Thread aePreviewThread = null;
    private static UIFilmPanel aePreviewPanel = null;
    private static Film aePreviewFilm = null;
    private static Replay aePreviewReplayRef = null;
    private static int aePreviewEntityId = -1;
    /** 无世界 / 无实体预览载体：承载 Replay 的基础 morph 与其动作切片结果，供 PiP 画布直接渲染。 */
    private static StubEntity aePreviewStub = null;
    /** 预览时拖动 3D 视口（#mainViewport）所用的轨道相机控制器；仅预览播放且指针落在
     *  视口矩形内时接管 MC 相机，停止预览即移除，绝不破坏编辑器常态输入。 */
    private static OrbitCamera aePreviewOrbit = null;
    private static OrbitCameraController aePreviewOrbitCtrl = null;
    /** #mainViewport 在浏览器（全屏）坐标系下的矩形，由 HTML 端布局变化时上报。 */
    private static int vpX = 0, vpY = 0, vpW = 0, vpH = 0;
    private static boolean vpValid = false;

    /**
     * The editor's preview rectangle in GUI coordinates as {@code {x, y, w, h}},
     * or null when the page has not reported a usable one yet. Used to composite
     * the live world straight into the viewport (and to place the action-editor
     * PiP canvas), so the viewport shows the current frame natively instead of a
     * PNG written to disk and reloaded by the page.
     */
    public static int[] getPreviewRect()
    {
        return vpValid && vpW > 0 && vpH > 0 ? new int[]{vpX, vpY, vpW, vpH} : null;
    }

    /** True when the preview viewport is currently on screen and usable. */
    public static boolean hasPreviewRect()
    {
        return vpValid && vpW > 0 && vpH > 0;
    }
    /** Stable replay id backing {@code actionEditorReplay} so undo/redo and
     *  deletions keep the action editor pinned to the right replay. */
    private static String actionEditorReplayId = null;
    /** Index of the character (Replay) whose equipment editor is currently open
     *  in the HTML page (-1 = closed). The editor is rendered as an in-page
     *  modal so it stays visible in exclusive fullscreen (a Swing JDialog would
     *  be buried by the OS and the button would appear dead). */
    private static int equipReplay = -1;
    private static JsonObject renameReq = null; /* {kind:"camera"|"cameragroup", target, current} -> HTML rename modal */
    /** Per-dialog result callbacks keyed by dialog id. Java callers register a
     *  Consumer here (via {@link #registerDialogCallback}) before invoking
     *  {@link #showDialog(JsonObject)}; when the HTML page sends back a
     *  "dialogResult" action the matching callback is removed and invoked with
     *  the raw result request. Keyed by id so each dialog gets its own handler. */
    private static final java.util.Map<String, java.util.function.Consumer<com.google.gson.JsonObject>> dialogCallbacks = new java.util.concurrent.ConcurrentHashMap<>();
    private static final Gson GSON = new Gson();

    /* ---- WebGL 预览插件注册表（给模组的"大接口"）----
     * 模组调用 registerWebglPlugin(id, js) 注入一段 JS，该 JS 通过
     * window.BBS.register({...}) 提供 sun/lighting/finalize/preDraw/postDraw/glsl
     * 钩子，从而改写预览渲染的任意环节（实现"光影"靠模组，基线只给原版）。 */
    private static final java.util.Map<String, String> WEBGL_PLUGINS = new java.util.LinkedHashMap<>();
    /** 页面回传的最后一帧环境（时间/雾/光影包/生物转发偏好），用于重进预览时还原用户设置。 */
    private static JsonObject WEBGL_LAST_ENV = new JsonObject();

    public static void registerWebglPlugin(String id, String jsSource)
    {
        if (id != null && jsSource != null) WEBGL_PLUGINS.put(id, jsSource);
    }

    public static String getWebglPluginJS()
    {
        StringBuilder sb = new StringBuilder();

        for (String js : WEBGL_PLUGINS.values())
        {
            sb.append(js).append("\n");
        }

        return sb.toString();
    }

    private static JsonObject webglPack(String id, String name)
    {
        JsonObject o = new JsonObject();
        o.addProperty("id", id);
        o.addProperty("name", name);
        return o;
    }

    /**
     * B1: coalescing flag for editor refreshes. Every {@link #refreshHtml()}
     * (and {@link #scheduleRefresh()}) now only sets this flag and returns;
     * the real {@code pushState()} is consumed at most once per client tick by
     * the {@link ClientTickEvents#END_CLIENT_TICK} hook below. This bounds the
     * number of full HTML rebuilds to one per frame no matter how many UI
     * interactions fire in that frame (previously each call rebuilt the whole
     * editor synchronously, which made the editor feel extremely sluggish).
     */
    private static boolean pendingRefresh = false;
    private static boolean tickHookRegistered = false;
    private static EditorBridge instance;
    /** Whether the editor has opened a preview/world (true after a successful
     *  openWorld; cleared on exitPreviewWorld / closeEditor). Drives the
     *  inWorld flag the HTML page reads to toggle the preview-world buttons. */
    private static boolean inWorld = false;
    /** True only while this editor owns the live world the user entered from
     *  the editor (a scene's bound singleplayer world via enterSceneWorld).
     *  Drives the "owningPreviewWorld" flag the HTML page reads to decide
     *  whether the exit-world button is shown. False the moment the
     *  world is torn down so the button can never outlive the world. */
    private static boolean owningPreviewWorld = false;
    /** Task #19: 工具栏模式。开启后编辑器隐藏素材箱/时间轴/顶栏等面板，仅保留一条
     *  悬浮工具栏，中央区域透明、露出背后实时渲染的游玩世界（blitPreviewWorld 同步暂停）。 */
    private static boolean toolbarMode = false;
    /** Task #19/HUD: HUD 强移游玩区。工具栏模式下把整层 vanilla HUD（hotbar/health/
     *  crosshair/chat/boss/title/vignette 等）通过 GuiGraphicsExtractor.pose() 变换
     *  + scissor 限定进编辑器中央游玩区，而非铺满整窗。仅 toolbarMode 时启用。 */
    private static boolean hudRelocation = false;
    /** 游玩区矩形（占窗口比例 0..1）：{left, top, width, height}。工具栏模式开启时
     *  取一个轻微内缩矩形，使 HUD 明显"嵌"在游玩视口内。 */
    private static float[] hudRect = {0.03f, 0.03f, 0.94f, 0.94f};
    public static boolean isHudRelocationActive() { return hudRelocation; }
    public static float[] getHudRect() { return hudRect; }
    /** Folder name of the singleplayer world the editor most recently opened
     *  through enterSceneWorld, or null when no editor-owned world is loaded.
     *  The editor overlay sits on top of a still-running world, so mc.level is
     *  a useless "am I in the target world" probe; this is the only reliable
     *  one and lets a scene switch decide between no-op and full reload. */
    private static volatile String loadedPreviewWorldName = null;
    /** The scene-bound world that the fixed preview world (bbs_preview) was last
     *  copied from. Lets a scene re-entry detect "already previewing this exact
     *  scene's world" and skip the copy/reload. */
    private static volatile String previewSourceWorld = null;
    /** Reserved fixed preview world name. The editor always copies the active
     *  scene's bound world into this world and opens IT, instead of opening the
     *  user's actual scene save. Matches the user's explicit instruction:
     *  copy the bound world, rename it to this, delete the old one first. */
    private static final String PREVIEW_WORLD = "bbs_preview";

    /** Why the last preview-world entry failed, or empty when it succeeded (or
     *  was never attempted). The page shows this instead of a confident
     *  "预览世界: X" label, so a failed or half-working entry can never be
     *  presented as a working one. */
    private static volatile String previewError = "";

    /** Set the preview error state (empty string clears it). */
    private static void setPreviewError(String message)
    {
        previewError = message == null ? "" : message;
    }

    /** Known mods that conflict with BBS-Next (MCEF browser overlay + Sodium/Iris
     *  Vulkan renderer). Surfaced as a one-time startup warning (warnKnownConflicts)
     *  and documented here so the conflict list is reviewable in code rather than
     *  buried in chat. */
    private static final java.util.List<String[]> KNOWN_CONFLICTING_MODS = java.util.List.of(
        new String[]{"optifine", "OptiFine 与 Sodium/Vulkan 后端不兼容，会导致崩溃/黑屏；请改用 Iris + Sodium。"},
        new String[]{"mcef", "独立的 MCEF/CEF 模组会与本模组自带的 CEF 实例重复初始化，造成浏览器崩溃。"},
        new String[]{"webdisplays", "WebDisplays 同样基于 CEF，会与本模组的浏览器层冲突。"},
        new String[]{"vivecraft", "Vivecraft(VR) 走完全不同的渲染路径，与预览世界渲染冲突。"},
        new String[]{"fancymenu", "FancyMenu 等主菜单/加载屏接管模组可能遮挡或移除本模组的编辑器入口按钮。"},
        new String[]{"custommainmenu", "CustomMainMenu 接管主菜单，可能移除本模组的编辑器入口按钮。"},
        new String[]{"embeddium", "Embeddium 与本项目锁定的 Sodium 0.9.0 渲染后端冲突。"}
    );
    private static boolean conflictsWarned = false;
    /** Deadline guarding a scene-to-scene world switch. openWorld is
     *  asynchronous and its completion callback is never invoked when the
     *  target folder is missing (vanilla shows its own error screen instead),
     *  so the guard is time-bounded rather than a plain boolean and thus can
     *  never wedge the editor permanently. */
    private static volatile long worldSwitchUntil = 0L;
    private static final long WORLD_SWITCH_TIMEOUT_MS = 60000L;
    /** Re-entrancy guard for exitPreviewWorld: a double fire (e.g. button
     *  + shortcut, or rapid toggles) must not re-enter the teardown path. */
    private static boolean exitingPreviewWorld = false;

    /* Leash (D1) editing state. Anchors are picked via screen raycast and hold the
     * authoritative screen coords (Java projects the world point) plus the picked
     * replay id / bone, so the HTML overlay can draw the rope preview without
     * recomputing projection (which is only an fov=60 approximation in JS). */
    private static boolean leashToolOn = false;
    private static LeashAnchor leashAnchorA = new LeashAnchor();
    private static LeashAnchor leashAnchorB = new LeashAnchor();

    /* v3 timeline-clip pending state (replaces the old dual-anchor model). */
    private static String leashMode = "idle";        // idle | pickHolder | pickTarget | pickBone
    private static String leashClipRange = "idle";   // idle | awaitingStart | awaitingEnd
    private static String leashTargetReplayId = "";  // PICK_TARGET chosen replay
    private static int leashPendingStart = -1;       // CLIP_RANGE start tick
    private static int leashPendingEnd = -1;         // CLIP_RANGE end tick
    private static String leashPendingBone = "";     // PICK_BONE chosen marker ("" = whole body)

    /* Runtime-only BlockDisplay endpoints for proxy (empty-world-point) holders.
       Keyed by "filmId/leashedReplayId" to match LeashStore. The BlockDisplay
       entity is never serialised; only its world position is persisted (F5). */
    private static final Map<String, Integer> leashProxies = new HashMap<>();

    private static String leashKey(String filmId, String leashedReplayId)
    {
        return filmId + "/" + leashedReplayId;
    }

    /* Spawn a vanilla BlockDisplay as a visible proxy endpoint. Runs on the
       ServerLevel so the integrated server syncs it to the client for rendering. */
    private static void spawnProxy(ServerLevel level, String key, double x, double y, double z)
    {
        if (level == null || key == null) return;
        Integer existing = leashProxies.get(key);
        if (existing != null && level.getEntity(existing) != null) return;
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(Identifier.parse("minecraft:block_display")).orElseThrow().value();
        BlockDisplay b = new BlockDisplay((EntityType<? extends BlockDisplay>) type, level);
        b.setPos(x, y, z);
        BlockState marker = Blocks.GLASS.defaultBlockState();
        b.setBlockState(marker);
        level.addFreshEntity(b);
        leashProxies.put(key, b.getId());
    }

    private static void clearProxy(String key, Level level)
    {
        if (key == null) return;
        Integer id = leashProxies.remove(key);
        if (id != null && level != null)
        {
            Entity e = level.getEntity(id);
            if (e != null) e.discard();
        }
    }

    /* Resolve the holder Entity for a link. Proxy holders materialise (or reuse)
       a BlockDisplay at the persisted world position; replay holders resolve to
       the preview actor. Returns null if neither is available yet. */
    public static Entity resolveHolder(String filmId, LeashStore.LeashLink link, Level level, Map<String, Integer> map)
    {
        if (link == null || level == null) return null;
        if (link.isProxy())
        {
            String key = leashKey(filmId, link.leashedReplayId);
            Integer id = leashProxies.get(key);
            Entity e = id != null ? level.getEntity(id) : null;
            if (e != null) return e;
            if (level instanceof ServerLevel sl)
            {
                spawnProxy(sl, key, link.holderX, link.holderY, link.holderZ);
                Integer nid = leashProxies.get(key);
                return nid != null ? level.getEntity(nid) : null;
            }
            return null;
        }
        if (map == null) return null;
        Integer hid = map.get(link.holderReplayId);
        return hid != null ? level.getEntity(hid) : null;
    }

    private static class LeashAnchor
    {
        public boolean valid;
        public boolean proxy;
        public String replayId = "";
        public String bone = "";
        public double sx;
        public double sy;
        public double wx;
        public double wy;
        public double wz;

        public void clear()
        {
            this.valid = false;
            this.proxy = false;
            this.replayId = "";
            this.bone = "";
            this.sx = this.sy = this.wx = this.wy = this.wz = 0D;
        }
    }

    private static class LeashPickResult
    {
        public boolean valid;
        public String replayId = "";
        public String bone = "";
        public double wx;
        public double wy;
        public double wz;
    }

    public EditorBridge(UIFilmPanel panel)
    {
        this.panel = panel;
        instance = this;
    }

    /* -------- IHtmlBridge -------- */

    @Override
    public String getStateJson()
    {
        return getStateJson(this);
    }

    @Override
    public String handle(String request)
    {
        return handle(request, this);
    }

    @Override
    public String pageUrl()
    {
        return MCEFUI.pageFileUrl("editor_ui.html");
    }

    /* -------- state (JSON) -------- */

    /** Full editor state as a JSON string, pushed to the page as window.bbsState. */
    public static String getStateJson(EditorBridge bridge)
    {
        JsonObject root = new JsonObject();

        /* State-injected i18n: tell the page which language is active and hand
         * it the full editor string dictionary (EditorStrings.TABLE) so every
         * visible label can switch without a page reload. */
        String currentLang = mchorse.bbs_mod.BBSModClient.getLanguageKey();
        if (currentLang == null || currentLang.isEmpty())
        {
            currentLang = "zh_cn";
        }
        root.addProperty("lang", currentLang);
        root.add("strings", EditorStrings.stringsFor(currentLang));

        /* Editor-language picker: hand the page the full list of supported
         * languages (display label + code) so it can render an in-editor
         * switcher instead of forcing the user into the native settings. */
        JsonArray langs = new JsonArray();
        for (Label<String> label : BBSModClient.getL10n().getSupportedLanguageLabels())
        {
            JsonObject lo = new JsonObject();
            lo.addProperty("code", label.value);
            lo.addProperty("label", label.title.get());
            langs.add(lo);
        }
        root.add("languages", langs);

        UIFilmPanel panel = bridge.panel;

        if (Minecraft.getInstance().level != null && !isSwitchingWorld())
        {
            clearEnteringWorld();
        }

        BBSProject project = ProjectManager.get() == null ? null : ProjectManager.get().getCurrent();
        SceneManager scenes = SceneManager.get();
        Film film = panel.getData();

        root.addProperty("project", project == null ? "" : project.name);
        root.addProperty("film", film == null ? "" : film.getId());

        Scene current = scenes == null ? null : scenes.getCurrent();
        root.addProperty("scene", current == null ? "" : current.name);
        root.addProperty("sceneWorld", current == null || current.background == null ? "" : current.background);
        /* B5: stable id of the open scene. The page needs it to highlight the
         * active row in the scene tree; scene (display name) is not unique
         * enough and is localised, so it can never be used for identity. */
        root.addProperty("activeScene", current == null ? "" : current.id);
        root.addProperty("inWorld", inWorld || Minecraft.getInstance().level != null);
        root.addProperty("owningPreviewWorld", owningPreviewWorld);
        root.addProperty("toolbarMode", toolbarMode);
        root.addProperty("worldLoading", isEnteringWorld());
        /* The world the editor actually opened (empty when none) and the reason
         * the last attempt failed. The page reports these instead of the
         * scene's configured background, so a broken entry cannot look like a
         * working one. */
        root.addProperty("previewWorldLoaded", loadedPreviewWorldName == null ? "" : loadedPreviewWorldName);
        root.addProperty("previewError", previewError);

        root.addProperty("cursor", panel.getCursor());
        /* 主预览 = 本地无世界渲染；播放状态由本地播放循环驱动（非 runner）。 */
        root.addProperty("localPreview", true);
        root.addProperty("running", previewPlaying || panel.isRunning());
        root.addProperty("dirty", panel.isDirty());

        /* Off-world 3D preview (canvas-rendered in the page; no world needed) */
        JsonObject preview3d = new JsonObject();
        int cursorTick = panel.getCursor();
        preview3d.addProperty("cursor", cursorTick);

        JsonArray previewCamArr = new JsonArray();

        if (film != null)
        {
            for (Clip c : film.camera.get())
            {
                if (c == null || !c.enabled.get())
                {
                    continue;
                }

                JsonObject co = new JsonObject();
                co.addProperty("title", c.title.get());
                co.addProperty("tick", c.tick.get());
                co.addProperty("duration", c.duration.get());
                JsonArray path = new JsonArray();

                if (c instanceof PathClip)
                {
                    PathClip pc = (PathClip) c;

                    for (int i = 0; i < pc.size(); i++)
                    {
                        Position p = pc.getPoint(i);
                        JsonObject po = new JsonObject();
                        po.addProperty("x", p.point.x);
                        po.addProperty("y", p.point.y);
                        po.addProperty("z", p.point.z);
                        path.add(po);
                    }
                }

                co.add("path", path);
                previewCamArr.add(co);
            }
        }

        preview3d.add("cameras", previewCamArr);

        /* Camera pose at the playhead: interpolate the active PathClip, else a
         * default elevated look-at pose so the grid is visible. */
        JsonObject pose = new JsonObject();
        pose.addProperty("x", 0.0D);
        pose.addProperty("y", 60.0D);
        pose.addProperty("z", 0.0D);
        pose.addProperty("yaw", 0.0D);
        pose.addProperty("pitch", -35.0D);

        if (film != null)
        {
            for (Clip c : film.camera.get())
            {
                if (c == null || !c.enabled.get() || !(c instanceof PathClip))
                {
                    continue;
                }

                PathClip pc = (PathClip) c;
                int t0 = c.tick.get();
                int t1 = t0 + c.duration.get();

                if (cursorTick >= t0 && cursorTick < t1 && pc.size() > 0)
                {
                    CameraClipContext ctx = new CameraClipContext();
                    ctx.setup(cursorTick, 0);
                    Position pos = new Position();
                    ctx.apply(pc, pos);
                    pose.addProperty("x", (double) pos.point.x);
                    pose.addProperty("y", (double) pos.point.y);
                    pose.addProperty("z", (double) pos.point.z);
                    pose.addProperty("yaw", (double) pos.angle.yaw);
                    pose.addProperty("pitch", (double) pos.angle.pitch);
                    break;
                }
            }
        }

        preview3d.add("pose", pose);

        /* Actor ground positions at the playhead. */
        JsonArray actArr = new JsonArray();

        if (film != null)
        {
            for (Replay r : film.replays.getList())
            {
                if (!r.enabled.get())
                {
                    continue;
                }

                JsonObject ao = new JsonObject();
                ao.addProperty("x", r.keyframes.x.interpolate(cursorTick, 0.0D));
                ao.addProperty("y", r.keyframes.y.interpolate(cursorTick, 0.0D));
                ao.addProperty("z", r.keyframes.z.interpolate(cursorTick, 0.0D));
                ao.addProperty("masked", r.masked.get());
                actArr.add(ao);
            }
        }

        preview3d.add("actors", actArr);

        root.add("preview3d", preview3d);

        /* Scenes */
        JsonArray sceneArr = new JsonArray();

        if (scenes != null)
        {
            for (Scene scene : scenes.getScenes())
            {
                JsonObject obj = new JsonObject();
                obj.addProperty("id", scene.id);
                obj.addProperty("name", scene.name);
                obj.addProperty("background", scene.background == null ? "" : scene.background);
                sceneArr.add(obj);
            }
        }

        root.add("scenes", sceneArr);

        /* Available background worlds for scene creation: blank world first,
         * then every local singleplayer save Minecraft knows about.
         * Primary path uses Minecraft's own LevelStorageSource API, which is
         * launcher-agnostic (PCL2 version isolation, custom game directories,
         * symlinks) and reads the real save registry instead of guessing.
         * Only if that API is unavailable do we fall back to a manual
         * filesystem walk (findSavesDir). */
        JsonArray worldArr = new JsonArray();
        worldArr.add("");

        try
        {
            LevelStorageSource source = Minecraft.getInstance().getLevelSource();
            LevelStorageSource.LevelCandidates candidates = source.findLevelCandidates();

            for (LevelStorageSource.LevelDirectory dir : candidates)
            {
                Path p = dir.path();
                String name = p.getFileName() == null ? p.toString() : p.getFileName().toString();

                if (!name.isEmpty() && !isReservedWorld(name))
                {
                    worldArr.add(name);
                }
            }
        }
        catch (Throwable t)
        {
            /* Fallback: manual scan of the saves directory. */
            File saves = findSavesDir(Minecraft.getInstance().gameDirectory);

            if (saves != null && saves.isDirectory())
            {
                File[] dirs = saves.listFiles(File::isDirectory);

                if (dirs != null)
                {
                    for (File dir : dirs)
                    {
                        if (new File(dir, "level.dat").exists() && !isReservedWorld(dir.getName()))
                        {
                            worldArr.add(dir.getName());
                        }
                    }
                }
            }
        }

        root.add("worlds", worldArr);

        /* Registered entity types the user can pick as a character model in
         * the new-character dialog. Player is offered as a special skin model. */
        JsonArray modelArr = new JsonArray();
        JsonObject playerModel = new JsonObject();
        playerModel.addProperty("id", "minecraft:player");
        playerModel.addProperty("name", "玩家（皮肤）");
        modelArr.add(playerModel);

        for (EntityType<?> et : BuiltInRegistries.ENTITY_TYPE)
        {
            Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(et);

            if (id == null)
            {
                continue;
            }

            JsonObject o = new JsonObject();
            o.addProperty("id", id.toString());
            o.addProperty("name", id.getPath());
            modelArr.add(o);
        }

        root.add("models", modelArr);

        /* Sequences (containers that reference scenes, not characters) */
        JsonArray seqArr = new JsonArray();

        if (scenes != null)
        {
            for (Sequence seq : SequenceManager.get().getSequences())
            {
                JsonObject obj = new JsonObject();
                obj.addProperty("id", seq.id);
                obj.addProperty("name", seq.name);

                JsonArray refs = new JsonArray();

                for (Sequence.SequenceRef ref : seq.refs)
                {
                    JsonObject r = new JsonObject();
                    r.addProperty("type", ref.type);
                    r.addProperty("id", ref.id);
                    refs.add(r);
                }

                obj.add("refs", refs);
                seqArr.add(obj);
            }
        }

        root.add("sequences", seqArr);

        /* Backpack (global cross-work asset library) */
        JsonArray bpArr = new JsonArray();

        for (Backpack.Entry entry : Backpack.getEntries())
        {
            JsonObject o = new JsonObject();

            o.addProperty("name", entry.name);
            o.addProperty("type", entry.type);
            o.addProperty("label", entry.label);
            bpArr.add(o);
        }

        root.add("backpack", bpArr);

        /* Replays (characters) */
        JsonArray replayArr = new JsonArray();

        if (film != null)
        {
            int i = 0;

            for (Replay replay : film.replays.getList())
            {
                JsonObject obj = new JsonObject();
                obj.addProperty("index", i++);
                obj.addProperty("id", replay.getId());
                obj.addProperty("label", replay.getName());
                obj.addProperty("actor", replay.actor.get());
                obj.addProperty("fp", replay.fp.get());
                obj.addProperty("enabled", replay.enabled.get());
                obj.addProperty("masked", replay.masked.get());
                obj.addProperty("shadow", replay.shadow.get());
                obj.add("props", TrackPropStore.get(film.getId(), replay.getId()).toJson());
                replayArr.add(obj);
            }
        }

        root.add("replays", replayArr);

        /* Assets classified by form type for the asset box tree. Replays all
         * live in film.replays but map to character/entity/particle/item. */
        JsonArray charsArr = new JsonArray();
        JsonArray entsArr = new JsonArray();
        JsonArray partsArr = new JsonArray();
        JsonArray itemsArr = new JsonArray();

        if (film != null)
        {
            String filmId = film.getId();
            List<String> placed = TrackOrderStore.get(filmId);

            int libIdx = 0;

            for (Replay replay : film.replays.getList())
            {
                JsonObject obj = new JsonObject();
                /* F0: stable list index (into film.replays) is carried alongside
                 * the id so index-based subsystems (action editor, focus) can
                 * resolve without guessing; the id remains the source of truth. */
                obj.addProperty("index", libIdx);
                obj.addProperty("id", replay.getId());
                obj.addProperty("label", replay.label.get());
                /* B1: a replay stays in the asset box even after it owns a
                 * timeline track, so the same character can be dragged out
                 * again. placed only marks the entry so the page can show it
                 * as already-on-timeline; it never filters the library. */
                obj.addProperty("placed", placed.contains(replay.getId()));
                obj.add("props", TrackPropStore.get(filmId, replay.getId()).toJson());
                LeashBoneStore.LeashBone lb = LeashBoneStore.get(filmId, replay.getId());
                obj.addProperty("leashBone", lb == null ? "" : lb.bone);

                Form f = replay.form.get();
                String cat = "entity";

                if (f instanceof MobForm || f instanceof ModelForm)
                {
                    cat = "character";
                }
                else if (f instanceof ParticleForm)
                {
                    cat = "particle";
                }
                else if (f instanceof ItemForm)
                {
                    cat = "item";
                }
                else if (f instanceof BlockForm)
                {
                    cat = "entity";
                }

                obj.addProperty("cat", cat);

                JsonArray bucket = entsArr;

                if ("character".equals(cat))
                {
                    bucket = charsArr;
                }
                else if ("particle".equals(cat))
                {
                    bucket = partsArr;
                }
                else if ("item".equals(cat))
                {
                    bucket = itemsArr;
                }

                bucket.add(obj);
                libIdx++;
            }
        }

        root.add("characters", charsArr);
        root.add("entities", entsArr);
        root.add("particles", partsArr);
        root.add("items", itemsArr);

        /* Action characters' actions surfaced into the asset box so the user
         * can drag them onto the path. */
        JsonArray actionAssets = new JsonArray();
        if (film != null)
        {
            int ci = 0;
            for (Replay r : film.replays.getList())
            {
                if ("action".equals(r.characterType.get()))
                {
                    int ai = 0;
                    for (Clip c : r.actions.get())
                    {
                        JsonObject a = new JsonObject();
                        a.addProperty("charIndex", ci);
                        a.addProperty("charLabel", r.getName());
                        a.addProperty("actionIndex", ai);
                        a.addProperty("title", c.title.get().isEmpty() ? "(未命名动作)" : c.title.get());
                        actionAssets.add(a);
                        ai++;
                    }
                }
                ci++;
            }
        }
        root.add("actionAssets", actionAssets);

        root.addProperty("activeSequence", activeSequenceId == null ? "" : activeSequenceId);

        /* Timeline clips: active sequence's resolved refs, or the camera timeline. */
        JsonArray clipArr = new JsonArray();

        if (film != null)
        {
            if (activeSequenceId != null && !activeSequenceId.isEmpty())
            {
                SequenceManager seqMgr = SequenceManager.get();
                Sequence activeSeq = seqMgr == null ? null : seqMgr.getById(activeSequenceId);
                clipArr = buildSequenceClips(activeSeq, film, scenes);
            }
            else
            {
                for (Clip clip : film.camera.get())
                {
                    JsonObject obj = new JsonObject();
                    obj.addProperty("id", clip.id.get());
                    obj.addProperty("title", clip.title.get());
                    obj.addProperty("tick", clip.tick.get());
                    obj.addProperty("layer", clip.layer.get());
                    obj.addProperty("duration", clip.duration.get());
                    obj.addProperty("enabled", clip.enabled.get());
                    clipArr.add(obj);
                }
            }
        }

        root.add("clips", clipArr);

        /* Multi-track timeline: one row per track (camera track + one action
         * track per replay). Only built in camera mode (no active sequence);
         * sequence mode keeps showing resolved refs via clipArr. */
        JsonArray tracksArr = new JsonArray();

        if (film != null && (activeSequenceId == null || activeSequenceId.isEmpty()))
        {
            String filmId = film.getId();

            /* Legacy films have no explicit track order yet: seed it with every
             * replay in list order so they all appear on the timeline (matches
             * the old "every replay is a track" behaviour). Characters created
             * afterwards are NOT seeded, so they stay in the library until
             * dragged onto the timeline. */
            if (!TrackOrderStore.has(filmId))
            {
                List<String> all = new ArrayList<>();

                for (Replay r : film.replays.getList())
                {
                    all.add(r.getId());
                }

                TrackOrderStore.set(filmId, all);
            }

            /* Same legacy-seed for cameras: existing films show all their
             * cameras on the track until the user re-arranges them. New films
             * are seeded on first render; cameras created afterwards stay in
             * the library (film.camera) until dragged onto the track. */
            if (!CameraTrackStore.has(filmId))
            {
                List<String> allCam = new ArrayList<>();

                for (Clip c : film.camera.get())
                {
                    allCam.add(c.id.get());
                }

                CameraTrackStore.set(filmId, allCam);
            }

            Map<String, Replay> byId = new HashMap<>();

            for (Replay r : film.replays.getList())
            {
                byId.put(r.getId(), r);
            }

            List<String> order = TrackOrderStore.get(filmId);

            JsonObject camTrack = new JsonObject();
            camTrack.addProperty("kind", "camera");
            camTrack.addProperty("id", "camera");
            camTrack.addProperty("label", "相机");
            JsonArray camClips = new JsonArray();
            for (String cid : CameraTrackStore.get(filmId))
            {
                Clip clip = findCameraClip(film, cid);

                if (clip == null)
                {
                    continue;
                }

                JsonObject o = new JsonObject();
                o.addProperty("id", clip.id.get());
                o.addProperty("title", clip.title.get());
                o.addProperty("tick", clip.tick.get());
                o.addProperty("layer", clip.layer.get());
                o.addProperty("duration", clip.duration.get());
                o.addProperty("enabled", clip.enabled.get());
                camClips.add(o);
            }
            camTrack.add("clips", camClips);
            tracksArr.add(camTrack);

            int ri = 0;
            for (String replayId : order)
            {
                Replay replay = byId.get(replayId);

                if (replay == null)
                {
                    continue;
                }

                JsonObject rt = new JsonObject();
                rt.addProperty("kind", "replay");
                rt.addProperty("id", replay.getId());
                rt.addProperty("index", ri);
                rt.addProperty("label", replay.getName());
                rt.addProperty("enabled", replay.enabled.get());
                rt.addProperty("locked", replay.locked.get());
                JsonArray aClips = new JsonArray();
                for (Clip clip : replay.actions.get())
                {
                    JsonObject o = new JsonObject();
                    o.addProperty("id", clip.id.get());
                    o.addProperty("title", clip.title.get());
                    o.addProperty("tick", clip.tick.get());
                    o.addProperty("layer", clip.layer.get());
                    o.addProperty("duration", clip.duration.get());
                    o.addProperty("enabled", clip.enabled.get());
                    aClips.add(o);
                }
                rt.add("clips", aClips);
                rt.add("props", TrackPropStore.get(filmId, replay.getId()).toJson());
                tracksArr.add(rt);
                ri++;
            }
        }

        root.add("tracks", tracksArr);

        /* Newly created track highlight: push the id once, then clear so the
         * flash fires a single time and never re-triggers on later refreshes. */
        if (!lastPlacedReplayId.isEmpty())
        {
            root.addProperty("flashTrackId", lastPlacedReplayId);
            lastPlacedReplayId = "";
        }

        /* Camera material timeline (film-level): expose to HTML so the camera
         * materials editor can list/edit clips. */
        JsonArray camMatArr = new JsonArray();

        if (film != null)
        {
            int idx = 0;

            for (MaterialClip mc : film.cameraMaterials.getAllTyped())
            {
                JsonObject o = new JsonObject();
                o.addProperty("mi", idx);
                o.addProperty("type", mc.type.get());
                o.addProperty("target", mc.target.get());
                o.addProperty("slot", mc.slot.get());
                o.addProperty("item", mc.item.get());
                o.addProperty("tick", mc.tick.get());
                o.addProperty("duration", mc.duration.get());
                o.addProperty("enabled", mc.enabled.get());
                o.addProperty("expression", mc.expression.get());
                camMatArr.add(o);
                idx++;
            }
        }

        root.add("cameraMaterials", camMatArr);

        /* Camera list (for the asset-bin "相机" group). */
        JsonArray camArr = new JsonArray();

        if (film != null)
        {
            int ci = 0;

            for (Clip clip : film.camera.get())
            {
                JsonObject obj = new JsonObject();

                obj.addProperty("index", ci);
                obj.addProperty("id", clip.id.get());
                obj.addProperty("title", clip.title.get().isEmpty() ? clip.getClass().getSimpleName() : clip.title.get());
                obj.addProperty("base", isBaseCameraType(clip));
                obj.addProperty("type", clip.getClass().getSimpleName());
                obj.addProperty("recording", CameraPathRecorder.isActive() && CameraPathRecorder.isRecording(clip instanceof PathClip ? (PathClip) clip : null));
                camArr.add(obj);
                ci++;
            }
        }

        root.add("cameras", camArr);

        /* Camera groups (for the asset-bin "相机组" group). */
        JsonArray grpArr = new JsonArray();

        if (film != null)
        {
            int gi = 0;

            for (CameraGroup g : film.cameraGroups.getList())
            {
                JsonObject obj = new JsonObject();

                obj.addProperty("index", gi);
                obj.addProperty("id", g.id.get());
                obj.addProperty("name", g.name.get().isEmpty() ? ("相机组 " + (gi + 1)) : g.name.get());
                obj.addProperty("count", g.cameraIds().size());

                JsonArray rs = new JsonArray();

                for (String cid : g.cameraIds())
                {
                    rs.add(cid);
                }

                obj.add("refs", rs);
                grpArr.add(obj);
                gi++;
            }
        }

        root.add("cameraGroups", grpArr);

        long timelineDuration = film == null ? 0 : film.camera.calculateDuration();

        if (activeSequenceId != null && !activeSequenceId.isEmpty())
        {
            long seqEnd = 0;

            for (int ci = 0; ci < clipArr.size(); ci++)
            {
                JsonObject co = clipArr.get(ci).getAsJsonObject();
                long end = 0;

                if (co.has("tick") && co.has("duration"))
                {
                    end = co.get("tick").getAsLong() + co.get("duration").getAsLong();
                }
                else if (co.has("duration"))
                {
                    end = co.get("duration").getAsLong();
                }

                if (end > seqEnd)
                {
                    seqEnd = end;
                }
            }

            timelineDuration = seqEnd;
        }
        else if (film != null)
        {
            for (Replay r : film.replays.getList())
            {
                timelineDuration = Math.max(timelineDuration, r.actions.calculateDuration());
            }
        }

        root.addProperty("duration", timelineDuration);

        /* Camera period status: lost / overlap detection across the timeline. */
        if (film != null)
        {
            root.add("cameraStatus", computeCameraStatus(film, panel.getCursor()));
        }

        /* Surface an available update in the editor too (bottom-left notice). */
        UpdateChecker.UpdateInfo info = UpdateChecker.current;
        UpdateConfig cfg = UpdateConfig.get();

        if (info != null && (cfg.updatePush || cfg.autoUpdate))
        {
            JsonObject update = new JsonObject();

            update.addProperty("version", info.version);
            update.addProperty("releaseName", info.releaseName);
            update.addProperty("size", info.size);
            update.addProperty("staged", info.stagedJar != null && Files.exists(info.stagedJar));
            root.add("update", update);
        }

        /* Throttled background check for the sandboxed live-UI script. */
        LiveUi.ensureChecked();

        JsonObject actionEditor = buildActionEditorState(bridge);
        if (actionEditor != null)
        {
            root.add("actionEditor", actionEditor);
        }

        root.addProperty("actionEditorOpen", actionEditorReplay >= 0);

        JsonObject focused = buildFocusedCharacterSlice(bridge.panel);
        if (focused != null)
        {
            root.add("focusedCharacter", focused);
        }

        JsonObject equip = buildEquipState(bridge);
        if (equip != null)
        {
            root.add("equip", equip);
        }

        if (renameReq != null)
        {
            root.add("rename", renameReq);
        }

        root.add("leash", buildLeashState(panel));

        /* Persistent timeline markers (drop on the ruler; survive reload). */
        JsonArray markerArr = new JsonArray();

        if (film != null)
        {
            for (ValueInt m : film.markers.getList())
            {
                markerArr.add(m.get());
            }
        }

        root.add("markers", markerArr);

        return GSON.toJson(root);
    }

    /**
     * A1: Locate the real "saves" directory for the current Minecraft instance.
     *
     * <p>Standard (non-isolated) launchers keep saves at
     * {@code gameDirectory/saves}, but version-isolated launchers (e.g. PCL2)
     * set {@code gameDirectory} to something like {@code .../versions/luzhi},
     * while the actual {@code .minecraft/saves} lives higher up the tree. We
     * therefore probe, starting at {@code start}, each ancestor's "saves"
     * directory and return the first one that both exists and contains at
     * least one world folder (a sub-directory with a {@code level.dat}). If no
     * such directory is found we return the closest existing "saves" dir as a
     * fallback (or null).</p>
     */
    private static File findSavesDir(File start)
    {
        File dir = start;
        File fallback = null;

        while (dir != null)
        {
            File candidate = new File(dir, "saves");

            if (candidate.isDirectory())
            {
                if (fallback == null)
                {
                    fallback = candidate;
                }

                File[] subs = candidate.listFiles(File::isDirectory);

                if (subs != null)
                {
                    for (File sub : subs)
                    {
                        if (new File(sub, "level.dat").exists())
                        {
                            return candidate;
                        }
                    }
                }
            }

            dir = dir.getParentFile();
        }

        return fallback;
    }

    private static JsonArray buildSequenceClips(Sequence seq, Film film, SceneManager scenes)
    {
        JsonArray arr = new JsonArray();

        if (seq == null || film == null)
        {
            return arr;
        }

        if (seq.refs == null || seq.refs.isEmpty())
        {
            JsonObject empty = new JsonObject();
            empty.addProperty("id", "ref:" + seq.id + ":empty");
            empty.addProperty("title", "空序列");
            empty.addProperty("type", "empty");
            empty.addProperty("tick", 0);
            empty.addProperty("layer", 0);
            empty.addProperty("duration", 1);
            empty.addProperty("enabled", true);
            empty.addProperty("unresolved", false);
            arr.add(empty);
            return arr;
        }

        long cursor = 0;
        int i = 0;

        for (Sequence.SequenceRef ref : seq.refs)
        {
            if (ref == null)
            {
                i++;
                continue;
            }

            long in = ref.in;
            long out = ref.out;
            long tick;
            long duration;

            if (in >= 0 && out > in)
            {
                tick = in;
                duration = out - in;
            }
            else
            {
                tick = cursor;
                duration = defaultRefDuration(ref);
            }

            if (duration < 1)
            {
                duration = 1;
            }

            JsonObject blk = new JsonObject();
            blk.addProperty("id", "ref:" + seq.id + ":" + i);
            blk.addProperty("type", ref.type == null ? "" : ref.type);
            blk.addProperty("tick", tick);
            blk.addProperty("layer", 0);
            blk.addProperty("duration", duration);

            String name = resolveRefName(ref, film, scenes);
            boolean unresolved = name == null;

            if (unresolved)
            {
                name = (ref.type == null ? "" : ref.type) + ":" + (ref.id == null ? "" : ref.id);
            }

            blk.addProperty("title", name);
            blk.addProperty("enabled", true);
            blk.addProperty("unresolved", unresolved);

            arr.add(blk);
            cursor = tick + duration;
            i++;
        }

        return arr;
    }

    private static long defaultRefDuration(Sequence.SequenceRef ref)
    {
        if (Sequence.SequenceRef.SEQUENCE.equals(ref.type) && ref.id != null)
        {
            try
            {
                SequenceManager sm = SequenceManager.get();
                Sequence child = sm == null ? null : sm.getById(ref.id);

                if (child != null && child.refs != null && !child.refs.isEmpty())
                {
                    long end = 0;
                    long c = 0;

                    for (Sequence.SequenceRef cr : child.refs)
                    {
                        long d = (cr.in >= 0 && cr.out > cr.in) ? (cr.out - cr.in) : 1;
                        end = Math.max(end, c + d);
                        c += d;
                    }

                    return Math.max(1, end);
                }
            }
            catch (Exception e)
            {
            }
        }

        return 1;
    }

    private static String resolveRefName(Sequence.SequenceRef ref, Film film, SceneManager scenes)
    {
        if (ref == null || ref.type == null || film == null)
        {
            return null;
        }

        try
        {
            if (Sequence.SequenceRef.SCENE.equals(ref.type))
            {
                Scene sc = scenes == null ? null : scenes.getById(ref.id);
                return sc == null ? null : sc.name;
            }

            if (Sequence.SequenceRef.SEQUENCE.equals(ref.type))
            {
                SequenceManager sm = SequenceManager.get();
                Sequence s = sm == null ? null : sm.getById(ref.id);
                return s == null ? null : s.name;
            }

            if (Sequence.SequenceRef.MCPR.equals(ref.type))
            {
                Replay r = findReplay(film, ref.id);
                return r == null ? null : r.getName();
            }

            if (Sequence.SequenceRef.CAMERA.equals(ref.type))
            {
                Clip c = findClip(film, ref.id, false);
                return c == null ? null : c.title.get();
            }

            if (Sequence.SequenceRef.CAMERAGROUP.equals(ref.type))
            {
                if (ref.id != null)
                {
                    for (CameraGroup g : film.cameraGroups.getList())
                    {
                        if (ref.id.equals(g.id.get()))
                        {
                            return g.name.get();
                        }
                    }
                }

                return null;
            }

            if (Sequence.SequenceRef.AUDIO.equals(ref.type))
            {
                Clip c = findClip(film, ref.id, true);
                return c == null ? null : c.title.get();
            }
        }
        catch (Exception e)
        {
        }

        return null;
    }

    private static Replay findReplay(Film film, String id)
    {
        List<Replay> list = film.replays.getList();
        Integer idx = parseIntSafe(id);

        if (idx != null && idx >= 0 && idx < list.size())
        {
            return list.get(idx);
        }

        if (id != null)
        {
            for (Replay r : list)
            {
                if (id.equals(r.getName()))
                {
                    return r;
                }
            }
        }

        return null;
    }

    private static Clip findClip(Film film, String id, boolean requireAudio)
    {
        List<? extends Clip> list = film.camera.get();
        Integer idx = parseIntSafe(id);

        if (idx != null && idx >= 0 && idx < list.size())
        {
            Clip c = list.get(idx);

            if (!requireAudio || c instanceof AudioClip)
            {
                return c;
            }
        }

        if (id != null)
        {
            for (Clip c : list)
            {
                boolean ok = requireAudio ? (c instanceof AudioClip) : true;

                if (ok && id.equals(c.id.get()))
                {
                    return c;
                }
            }
        }

        return null;
    }

    private static Integer parseIntSafe(String s)
    {
        if (s == null)
        {
            return null;
        }

        try
        {
            return Integer.parseInt(s.trim());
        }
        catch (Exception e)
        {
            return null;
        }
    }

    /** A "base camera" sets an absolute camera position (overwrite package). */
    private static boolean isBaseCameraType(Clip clip)
    {
        return clip.getClass().getName().startsWith("mchorse.bbs_mod.camera.clips.overwrite.");
    }

    /**
     * Computes camera-period status across the timeline: which spans have no
     * base camera ("相机丢失") and which are covered by two or more base cameras
     * ("重叠"). Also reports the status at the current cursor tick.
     */
    private static JsonObject computeCameraStatus(Film film, int cursor)
    {
        JsonObject status = new JsonObject();
        int duration = film.camera.calculateDuration();

        status.addProperty("duration", duration);

        List<Clip> base = new ArrayList<>();

        for (Clip c : film.camera.get())
        {
            if (c.enabled.get() && isBaseCameraType(c))
            {
                base.add(c);
            }
        }

        status.addProperty("baseCount", base.size());

        /* No base camera clips configured yet: this is the normal starting state
         * of a new film, NOT an error. Don't raise lost/overlap warnings (the user
         * simply hasn't placed a camera). Real gaps/overlaps between existing
         * cameras are still reported below. Fixes the false "相机丢失" alarm that
         * popped even when no camera had been placed. */
        if (base.isEmpty())
        {
            status.addProperty("lost", false);
            status.addProperty("overlap", false);
            status.addProperty("currentLost", false);
            status.addProperty("currentOverlap", false);
            status.add("lostRanges", new JsonArray());
            status.add("overlapRanges", new JsonArray());
            return status;
        }

        boolean lost = false;
        boolean overlap = false;
        boolean currentLost = false;
        boolean currentOverlap = false;

        JsonArray lostRanges = new JsonArray();
        JsonArray overlapRanges = new JsonArray();

        if (duration <= 0)
        {
            lost = true;
            currentLost = true;
            addRange(lostRanges, 0, 0);
        }
        else
        {
            int runKind = 0; /* 0 none, 1 lost, 2 overlap */
            int lastStart = -1;

            for (int t = 0; t <= duration; t++)
            {
                int count = 0;

                for (Clip c : base)
                {
                    if (c.isInside(t))
                    {
                        count++;
                    }
                }

                int kind = count == 0 ? 1 : (count >= 2 ? 2 : 0);

                if (t == cursor)
                {
                    currentLost = kind == 1;
                    currentOverlap = kind == 2;
                }

                if (kind != runKind)
                {
                    if (runKind == 1)
                    {
                        lost = true;
                        addRange(lostRanges, lastStart, t - 1);
                    }
                    else if (runKind == 2)
                    {
                        overlap = true;
                        addRange(overlapRanges, lastStart, t - 1);
                    }

                    runKind = kind;
                    lastStart = t;
                }
            }

            if (runKind == 1)
            {
                lost = true;
                addRange(lostRanges, lastStart, duration);
            }
            else if (runKind == 2)
            {
                overlap = true;
                addRange(overlapRanges, lastStart, duration);
            }
        }

        status.addProperty("lost", lost);
        status.addProperty("overlap", overlap);
        status.addProperty("currentLost", currentLost);
        status.addProperty("currentOverlap", currentOverlap);
        status.add("lostRanges", lostRanges);
        status.add("overlapRanges", overlapRanges);

        return status;
    }

    private static void addRange(JsonArray arr, int s, int e)
    {
        JsonArray r = new JsonArray();

        r.add(s);
        r.add(e);
        arr.add(r);
    }

    /* -------- action dispatch (JSQuery) -------- */

    /**
     * Dispatch an action request from the page. Returns a JSON result string
     * ("ok" on success, or an error message).
     */
    public static String handle(String request, EditorBridge bridge)
    {
        JsonObject req;

        try
        {
            req = GSON.fromJson(request, JsonObject.class);
        }
        catch (Throwable t)
        {
            return "{\"ok\":false,\"error\":\"bad request\"}";
        }

        if (bridge == null)
        {
            return "{\"ok\":false,\"error\":\"no bridge\"}";
        }

        UIFilmPanel panel = bridge.panel;
        String action = req.has("a") ? req.get("a").getAsString() : "";

        switch (action)
        {
            case "openScene":
                openScene(panel, req.has("id") ? req.get("id").getAsString() : null);
                break;
            case "togglePlay":
                /* 主预览 = 本地无世界渲染：播放只推进面板 cursor，不启动
                 * 依赖 Level/ActorEntity 的原生 runner（那需要进世界）。 */
                previewTogglePlay(panel);
                break;
            case "setCursor":
                panel.setCursor(req.has("tick") ? req.get("tick").getAsInt() : panel.getCursor());
                break;
            case "save":
                panel.save();
                break;
            case "undo":
                panel.undo();
                break;
            case "redo":
                panel.redo();
                break;
            case "closeEditor":
                closeEditor(panel);
                break;
            case "createScene":
                createScene(panel, req.has("name") ? req.get("name").getAsString() : "", req.has("world") ? req.get("world").getAsString() : "");
                break;
            case "createCamera":
                createCamera(panel, req.has("name") ? req.get("name").getAsString() : "");
                break;
            case "createSequence":
                createSequence(panel, req.has("name") ? req.get("name").getAsString() : null);
                break;
            case "createEntity":
                createEntity(panel, req.has("name") ? req.get("name").getAsString() : null);
                break;
            case "createParticle":
                createParticle(panel, req.has("name") ? req.get("name").getAsString() : null);
                break;
            case "createItem":
                createItem(panel, req.has("id") ? req.get("id").getAsString() : "");
                break;
            case "createCharacter":
                createCharacter(panel, req);
                break;
            case "openNativeCreate":
                openNativeCreate(panel, req.has("type") ? req.get("type").getAsString() : null);
                break;
            case "dropCamera":
                dropCamera(panel,
                    req.has("cameraId") ? req.get("cameraId").getAsString() : "",
                    (req.has("tick") && !req.get("tick").isJsonNull()) ? req.get("tick").getAsInt() : -1);
                break;
            case "viewportMetrics":
                MCEFUI.setViewportMetrics(
                    req.has("topFrac") ? req.get("topFrac").getAsFloat() : 0.08f,
                    req.has("leftFrac") ? req.get("leftFrac").getAsFloat() : 0.14f,
                    req.has("bottomFrac") ? req.get("bottomFrac").getAsFloat() : 0.22f);
                break;
            case "newScene":
                createScene(panel, "", "");
                break;
            case "newSequence":
                createSequence(panel, null);
                break;
            case "newCharacter":
                createCharacter(panel, req);
                break;
            case "newAction":
                newAction(panel, req.has("index") ? req.get("index").getAsInt() : -1);
                break;
            case "openActionEditor":
                openActionEditor(panel,
                    req.has("index") ? req.get("index").getAsInt() : -1,
                    req.has("action") ? req.get("action").getAsInt() : -1);
                break;
            case "aeClose":
                actionEditorReplay = -1;
                actionEditorReplayId = null;
                actionEditorSelected = -1;
                actionEditorSelectedChannel = null;
                MCEFUI.injectScript("window.bbsState.actionEditorOpen=false;renderActionEditor(window.bbsState);renderAssetDetail(window.bbsState);");
                break;
            case "focusCharacter":
            {
                String fcId = req.has("id") ? req.get("id").getAsString() : null;
                int fcIdx = req.has("index") ? req.get("index").getAsInt() : -1;
                Film f = panel.getData();

                if (fcId != null && !fcId.isEmpty())
                {
                    int found = replayIndexById(f, fcId);
                    focusedCharacterId = found >= 0 ? fcId : null;
                    focusedCharacterIndex = found;
                }
                else
                {
                    focusedCharacterId = null;
                    focusedCharacterIndex = fcIdx;
                }

                if (focusedCharacterIndex >= 0)
                {
                    actionEditorLeftMode = "action";
                    actionEditorSelected = -1;
                    actionEditorSelectedChannel = null;
                }
                pushFocusedCharacterSlice(bridge.panel);
                break;
            }
            case "aeSetCharName":
            {
                int ri = editorReplayIndex();
                Film film = panel.getData();
                if (film != null && ri >= 0 && ri < film.replays.getList().size())
                {
                    String name = req.has("value") ? req.get("value").getAsString() : "";
                    BaseValue.edit(film, f -> f.replays.getList().get(ri).label.set(name));
                    panel.save();
                    refreshHtml();
                }
                break;
            }
            case "aeToggleCharEnabled":
                toggleCharField(panel, r -> r.enabled.set(!r.enabled.get()));
                break;
            case "aeToggleCharFp":
                toggleCharField(panel, r -> r.fp.set(!r.fp.get()));
                break;
            case "aeToggleCharShadow":
                toggleCharField(panel, r -> r.shadow.set(!r.shadow.get()));
                break;
            case "aeSetLayer":
                aeSetClipField(panel, req, c -> c.layer.set(req.get("value").getAsInt()));
                break;
            case "aeSetEnabled":
                aeSetClipField(panel, req, c -> c.enabled.set(req.get("value").getAsBoolean()));
                break;
            case "aeSetBlendIn":
                aeSetClipField(panel, req, c -> c.envelope.fadeIn.set((float) req.get("value").getAsDouble()));
                break;
            case "aeSetBlendOut":
                aeSetClipField(panel, req, c -> c.envelope.fadeOut.set((float) req.get("value").getAsDouble()));
                break;
            case "aeSetActionProp":
                aeSetActionProp(panel, req);
                break;
            case "webglRequestModels":
                pushWebglModels(panel);
                break;
            case "webglRequestEnv":
                pushWebglEnv(panel);
                break;
            case "webglSetEnv":
                WEBGL_LAST_ENV = req.deepCopy();
                break;
            case "webglRequestCreature":
                pushWebglCreature(panel, req.has("index") ? req.get("index").getAsInt() : -1);
                break;
            case "webglRequestWorld":
                pushWebglWorld(panel);
                break;
            case "setWebglActive":
                webglPreviewActive = req.has("on") && req.get("on").getAsBoolean();
                break;
            case "screenshot":
                screenshot(panel);
                break;
            case "aeSelectChar":
                actionEditorReplay = req.has("index") ? req.get("index").getAsInt() : actionEditorReplay;
                actionEditorLeftMode = "action";
                actionEditorSelected = -1;
                actionEditorSelectedChannel = null;
                pushActionEditorSlice(bridge);
                break;
            case "aeSetCharType":
                aeSetCharType(panel, req.has("type") ? req.get("type").getAsString() : "keyframe");
                break;
            case "aeSetLeftMode":
                actionEditorLeftMode = req.has("mode") ? req.get("mode").getAsString() : "action";
                MCEFUI.injectScript("window.bbsState.actionEditor.leftMode=" + GSON.toJson(actionEditorLeftMode)
                    + ";renderActionEditor(window.bbsState);renderAssetDetail(window.bbsState);");
                break;
            case "aeSelectAction":
                actionEditorSelected = req.has("ai") ? req.get("ai").getAsInt() : -1;
                actionEditorSelectedChannel = null;
                MCEFUI.injectScript("window.bbsState.actionEditor.selectedIndex=" + actionEditorSelected
                    + ";window.bbsState.actionEditor.selectedChannel=null;renderActionEditor(window.bbsState);renderAssetDetail(window.bbsState);");
                break;
            case "aeSelectChannel":
                actionEditorSelectedChannel = req.has("channel") ? req.get("channel").getAsString() : null;
                actionEditorSelected = -1;
                MCEFUI.injectScript("window.bbsState.actionEditor.selectedChannel=" + GSON.toJson(actionEditorSelectedChannel)
                    + ";window.bbsState.actionEditor.selectedIndex=-1;renderActionEditor(window.bbsState);renderAssetDetail(window.bbsState);");
                break;
            case "composeActionGroup":
                composeActionGroup(panel, req);
                break;
            case "addActionGroup":
                addActionGroup(panel, req);
                break;
            case "setActionGroupMeta":
                setActionGroupMeta(panel, req);
                break;
            case "setLanguage":
                setLanguage(panel, req);
                break;
            case "aeCreateAction":
                aeCreateAction(panel, req.has("preset") ? req.get("preset").getAsInt() : -1);
                break;
            case "aeDeleteAction":
                aeDeleteAction(panel, req.has("ai") ? req.get("ai").getAsInt() : -1);
                break;
            case "aePreviewPlay":
                aePreviewStart(panel);
                break;
            case "aePreviewStop":
                aePreviewStop(panel);
                break;
            case "aePreviewToStart":
                aePreviewToStart(panel);
                break;
            case "aePreviewScrub":
                aePreviewScrub(panel, req.has("tick") ? req.get("tick").getAsInt() : 0);
                break;
            case "aeViewport":
                if (req.has("x") && req.has("y") && req.has("w") && req.has("h"))
                {
                    vpX = req.get("x").getAsInt();
                    vpY = req.get("y").getAsInt();
                    vpW = req.get("w").getAsInt();
                    vpH = req.get("h").getAsInt();
                    vpValid = vpW > 0 && vpH > 0;
                }
                break;
            case "aeAddMaterial":
                aeAddMaterial(panel, req.has("type") ? req.get("type").getAsString() : null);
                break;
            case "aeDeleteMaterial":
                aeDeleteMaterial(panel, req.has("mi") ? req.get("mi").getAsInt() : -1);
                break;
            case "aeSelectMaterial":
                aeSelectMaterial(panel, req.has("mi") ? req.get("mi").getAsInt() : -1);
                break;
            case "aeSetMaterialType":
                aeSetMaterialField(panel, req, c -> c.type.set(req.get("value").getAsString()));
                break;
            case "aeSetMaterialTarget":
                aeSetMaterialField(panel, req, c -> c.target.set(req.get("value").getAsString()));
                break;
            case "aeSetMaterialSlot":
                aeSetMaterialField(panel, req, c -> c.slot.set(req.get("value").getAsString()));
                break;
            case "aeSetMaterialItem":
                aeSetMaterialField(panel, req, c -> c.item.set(req.get("value").getAsString()));
                break;
            case "aeSetMaterialTick":
                aeSetMaterialField(panel, req, c -> c.tick.set(req.get("value").getAsInt()));
                break;
            case "aeSetMaterialDuration":
                aeSetMaterialField(panel, req, c -> c.duration.set(req.get("value").getAsInt()));
                break;
            case "aeToggleMaterialEnabled":
                aeSetMaterialField(panel, req, c -> c.enabled.set(!c.enabled.get()));
                break;
            case "aeSetMaterialExpression":
                aeSetMaterialField(panel, req, c -> c.expression.set(req.get("value").getAsString()));
                break;
            case "camAddMaterial":
                camAddMaterial(panel, req.has("type") ? req.get("type").getAsString() : null);
                break;
            case "camDeleteMaterial":
                camDeleteMaterial(panel, req.has("mi") ? req.get("mi").getAsInt() : -1);
                break;
            case "camSetMaterialType":
                camSetMaterialField(panel, req, c -> c.type.set(req.get("value").getAsString()));
                break;
            case "camSetMaterialTarget":
                camSetMaterialField(panel, req, c -> c.target.set(req.get("value").getAsString()));
                break;
            case "camSetMaterialSlot":
                camSetMaterialField(panel, req, c -> c.slot.set(req.get("value").getAsString()));
                break;
            case "camSetMaterialItem":
                camSetMaterialField(panel, req, c -> c.item.set(req.get("value").getAsString()));
                break;
            case "camSetMaterialTick":
                camSetMaterialField(panel, req, c -> c.tick.set(req.get("value").getAsInt()));
                break;
            case "camSetMaterialDuration":
                camSetMaterialField(panel, req, c -> c.duration.set(req.get("value").getAsInt()));
                break;
            case "camToggleMaterialEnabled":
                camSetMaterialField(panel, req, c -> c.enabled.set(!c.enabled.get()));
                break;
            case "camSetMaterialExpression":
                camSetMaterialField(panel, req, c -> c.expression.set(req.get("value").getAsString()));
                break;
            case "aeAddPotion":
                aeAddPotion(panel, req);
                break;
            case "aeDeletePotion":
                aeDeletePotion(panel, req.has("pi") ? req.get("pi").getAsInt() : -1);
                break;
            case "aeSelectPotion":
                aeSelectPotion(panel, req.has("pi") ? req.get("pi").getAsInt() : -1);
                break;
            case "aeSetPotionType":
                aeSetPotionField(panel, req, c -> c.type.set(req.get("value").getAsString()));
                break;
            case "aeSetPotionEffect":
                aeSetPotionField(panel, req, c -> c.effect.set(req.get("value").getAsString()));
                break;
            case "aeSetPotionName":
                aeSetPotionField(panel, req, c -> c.name.set(req.get("value").getAsString()));
                break;
            case "aeSetPotionTick":
                aeSetPotionField(panel, req, c -> c.tick.set(req.get("value").getAsInt()));
                break;
            case "aeSetPotionDuration":
                aeSetPotionField(panel, req, c -> c.duration.set(req.get("value").getAsInt()));
                break;
            case "aeTogglePotionEnabled":
                aeSetPotionField(panel, req, c -> c.enabled.set(!c.enabled.get()));
                break;
            case "aeSetTrackCount":
                aeSetTrackCount(panel, req.has("track") ? req.get("track").getAsString() : "",
                    req.has("count") ? req.get("count").getAsInt() : 0);
                break;
            case "aeSetTrackVisible":
                aeSetTrackVisible(panel, req.has("track") ? req.get("track").getAsString() : "", req.has("visible") ? req.get("visible").getAsBoolean() : true);
                break;
            case "aeSetTitle":
                aeSetActionField(panel, req, c -> c.title.set(req.get("value").getAsString()));
                break;
            case "aeSetDuration":
                aeSetActionField(panel, req, c -> c.duration.set(req.get("value").getAsInt()));
                break;
            case "aeSetFrequency":
                aeSetActionField(panel, req, c -> c.frequency.set(req.get("value").getAsInt()));
                break;
            case "aeSetTick":
                aeSetActionField(panel, req, c -> c.tick.set(req.get("value").getAsInt()));
                break;
            case "aeSetMode":
                aeSetActionField(panel, req, c ->
                {
                    if (c instanceof LocomotionActionClip loc) loc.mode.set(req.get("value").getAsString());
                });
                break;
            case "aeSetStep":
                aeSetActionField(panel, req, c ->
                {
                    if (c instanceof LocomotionActionClip loc) loc.step.set((float) req.get("value").getAsDouble());
                });
                break;
            case "aeSaveScript":
                aeSetActionField(panel, req, c ->
                {
                    if (c instanceof ScriptActionClip sac) sac.script.set(req.get("value").getAsString());
                });
                break;
            case "aeAddParam":
                aeMutateSelectedScript(panel, req, sac -> sac.params.add(new ValueFloat(String.valueOf(sac.params.getAllTyped().size()), 0F)));
                break;
            case "aeSetParam":
                aeMutateSelectedScript(panel, req, sac ->
                {
                    int pi = req.has("pi") ? req.get("pi").getAsInt() : -1;
                    if (pi >= 0 && pi < sac.params.getAllTyped().size()) sac.params.getAllTyped().get(pi).set((float) req.get("value").getAsDouble());
                });
                break;
            case "aeDelParam":
                aeMutateSelectedScript(panel, req, sac ->
                {
                    int pi = req.has("pi") ? req.get("pi").getAsInt() : -1;
                    if (pi >= 0 && pi < sac.params.getAllTyped().size()) sac.params.getAllTyped().remove(pi);
                });
                break;
            case "aeExportScript":
                aeMutateSelectedScript(panel, req, sac ->
                {
                    File out = sac.exportScript(Minecraft.getInstance().gameDirectory);
                    MCEFUI.injectScript(out != null ? "toast('脚本已导出到 bbs_scripts/')" : "toast('脚本导出失败', true)");
                });
                break;
            case "aeAddKeyframe":
                aeAddKeyframe(panel,
                    req.has("channel") ? req.get("channel").getAsString() : "",
                    req.has("tick") ? req.get("tick").getAsInt() : 0,
                    req.has("value") ? req.get("value").getAsDouble() : 0D);
                break;
            case "aeDelKeyframe":
                aeDelKeyframe(panel,
                    req.has("channel") ? req.get("channel").getAsString() : "",
                    req.has("index") ? req.get("index").getAsInt() : -1);
                break;
            case "aeSetKeyframeValue":
                aeSetKeyframeValue(panel,
                    req.has("channel") ? req.get("channel").getAsString() : "",
                    req.has("index") ? req.get("index").getAsInt() : -1,
                    req.has("value") ? req.get("value").getAsDouble() : 0D);
                break;
            case "setCharacterType":
                setCharacterType(panel,
                    req.has("index") ? req.get("index").getAsInt() : -1,
                    req.has("type") ? req.get("type").getAsString() : "keyframe");
                break;
            case "setCharacterMasked":
                setCharacterMasked(panel,
                    req.has("index") ? req.get("index").getAsInt() : -1,
                    req.has("masked") && req.get("masked").getAsBoolean());
                break;
            case "deleteReplay":
                /* F0: prefer stable replayId; fall back to legacy index only. */
                deleteReplay(panel, req.has("replayId")
                    ? req.get("replayId").getAsString()
                    : resolveReplayIdByIndex(panel, req.has("index") ? req.get("index").getAsInt() : -1));
                break;
            case "reorderTrack":
                reorderTrack(panel,
                    req.has("replayId") ? req.get("replayId").getAsString() : "",
                    req.has("targetReplayId") ? req.get("targetReplayId").getAsString() : "");
                break;
            case "addMarker":
                addMarker(panel, req.has("tick") ? req.get("tick").getAsInt() : panel.getCursor());
                break;
            case "removeMarker":
                removeMarker(panel, req.has("tick") ? req.get("tick").getAsInt() : -1);
                break;
            case "setTrackFlag":
                setTrackFlag(panel,
                    req.has("replayId") ? req.get("replayId").getAsString() : "",
                    req.has("flag") ? req.get("flag").getAsString() : "",
                    req.has("value") ? req.get("value").getAsBoolean() : false);
                break;
            case "unplaceActor":
                unplaceActor(panel, req.has("replayId") ? req.get("replayId").getAsString() : "");
                break;
            case "setTrackProp":
                setTrackProp(panel,
                    req.has("replayId") ? req.get("replayId").getAsString() : "",
                    req.has("prop") ? req.get("prop").getAsString() : "",
                    req.has("value") ? req.get("value").getAsString() : "");
                break;
            case "leashTool":
                leashTool(panel, req.has("on") && req.get("on").getAsBoolean());
                break;
            case "leashClearAnchors":
                leashClearAnchors(panel);
                break;
            case "leashPickAnchor":
                leashPickAnchor(panel,
                    req.has("which") ? req.get("which").getAsString() : "a",
                    req.has("sx") ? req.get("sx").getAsDouble() : 0D,
                    req.has("sy") ? req.get("sy").getAsDouble() : 0D);
                break;
            case "leashPickTarget":
                leashPickTarget(panel, req.has("replayId") ? req.get("replayId").getAsString() : "");
                break;
            case "leashClipStart":
                leashClipStart(panel, req.has("tick") ? req.get("tick").getAsInt() : 0);
                break;
            case "leashClipEnd":
                leashClipEnd(panel, req.has("tick") ? req.get("tick").getAsInt() : 0);
                break;
            case "leashCommit":
                leashBind(panel,
                    req.has("replayId") ? req.get("replayId").getAsString() : "",
                    req.has("bone") ? req.get("bone").getAsString() : "");
                break;
            case "leashBind":
                leashBind(panel,
                    req.has("replayId") ? req.get("replayId").getAsString() : "",
                    req.has("bone") ? req.get("bone").getAsString() : "");
                break;
            case "leashCancel":
                leashCancel(panel);
                break;
            case "leashSetWindow":
                leashSetWindow(panel,
                    req.has("replayId") ? req.get("replayId").getAsString() : "",
                    req.has("startTick") ? req.get("startTick").getAsInt() : 0,
                    req.has("endTick") ? req.get("endTick").getAsInt() : 0);
                break;
            case "leashUnbind":
                leashUnbind(panel, req.has("replayId") ? req.get("replayId").getAsString() : "");
                break;
            case "leashSetBone":
                leashSetBone(panel,
                    req.has("replayId") ? req.get("replayId").getAsString() : "",
                    req.has("bone") ? req.get("bone").getAsString() : "");
                break;
            case "deleteScene":
                deleteScene(panel, req.has("id") ? req.get("id").getAsString() : "");
                break;
            case "deleteSequence":
                deleteSequence(panel, req.has("id") ? req.get("id").getAsString() : "");
                break;
            case "shiftAllKeyframes":
            {
                int t = req.has("tick") ? req.get("tick").getAsInt() : 0;
                shiftAllKeyframes(panel, t);
                break;
            }
            case "renameSequence":
            {
                String id = req.has("id") ? req.get("id").getAsString() : "";
                SequenceManager sm = SequenceManager.get();
                Sequence seq = sm == null ? null : sm.getById(id);
                if (seq != null)
                {
                    JsonObject r = new JsonObject();
                    r.addProperty("kind", "sequence");
                    r.addProperty("target", id);
                    r.addProperty("current", seq.name);
                    renameReq = r;
                    refreshHtml();
                }
                break;
            }
            case "setCameraMode":
                panel.getController().setPov(req.get("mode").getAsInt());
                break;
            case "recordCharacter":
                recordCharacter(panel, req.has("index") ? req.get("index").getAsInt() : -1);
                break;
            case "recordToAction":
                recordToAction(panel, req.has("index") ? req.get("index").getAsInt() : -1);
                break;
            case "newEntity":
                createEntity(panel, null);
                break;
            case "newParticle":
                createParticle(panel, null);
                break;
            case "newItem":
                createItem(panel, "");
                break;
            case "enterSceneWorld":
                enterSceneWorld(panel);
                break;
            case "exitPreviewWorld":
                exitPreviewWorld();
                break;
            case "setToolbarMode":
            {
                /* Task #19: 工具栏模式开关。HTML 切换时把标志同步给 Java，
                 * 让 MCEFUI 暂停/恢复世界 blit 预览（透明露世界时不需二次 blit）。 */
                boolean on = req.has("on") ? req.get("on").getAsBoolean() : !toolbarMode;

                toolbarMode = on;
                MCEFUI.setToolbarMode(on);
                /* Task #19/HUD: 工具栏模式开启即启用 HUD 强移游玩区，关闭时还原。 */
                hudRelocation = on;
                hudRect = on ? new float[]{0.03f, 0.03f, 0.94f, 0.94f} : new float[]{0f, 0f, 1f, 1f};
                refreshHtml();
                break;
            }
            case "recordCamera":
            {
                int ci = req.has("index") ? req.get("index").getAsInt() : -1;

                recordCamera(panel, ci);
                break;
            }
            case "deleteCamera":
            {
                String camId = req.has("cameraId") ? req.get("cameraId").getAsString() : "";

                Minecraft.getInstance().execute(() ->
                {
                    Film film = panel.getData();

                    if (film != null)
                    {
                        Clip c = findCameraClip(film, camId);

                        if (c != null)
                        {
                            int idx = film.camera.get().indexOf(c);

                            if (idx >= 0)
                            {
                                final int i = idx;

                                BaseValue.edit(film, f -> f.camera.get().remove(i));
                                /* Also drop it from the timeline track (if placed). */
                                CameraTrackStore.remove(film.getId(), camId);
                                /* Persist immediately — without this the deletion only
                                 * marks the film dirty and the stale camera reappears
                                 * on next load. */
                                panel.save();
                                refreshHtml();
                            }
                        }
                    }
                });

                break;
            }
            case "renameCamera":
            {
                String camId = req.has("cameraId") ? req.get("cameraId").getAsString() : "";

                renameCamera(panel, camId);

                break;
            }
            case "exportCameraFile":
            {
                int ci = req.has("index") ? req.get("index").getAsInt() : -1;

                return exportCameraFile(panel, ci);
            }
            case "exportCameraGroupFile":
                return exportCameraGroupFile(panel, req.has("id") ? req.get("id").getAsString() : "");
            case "createCameraGroup":
            {
                String name = req.has("name") ? req.get("name").getAsString() : "";
                List<String> ids = new ArrayList<>();

                if (req.has("ids") && req.get("ids").isJsonArray())
                {
                    for (com.google.gson.JsonElement e : req.getAsJsonArray("ids"))
                    {
                        ids.add(e.getAsString());
                    }
                }

                createCameraGroup(panel, name, ids);

                break;
            }
            case "renameCameraGroup":
                renameCameraGroup(panel, req.has("id") ? req.get("id").getAsString() : "");
                break;
            case "renameCommit":
            {
                if (renameReq != null)
                {
                    String kind = renameReq.has("kind") ? renameReq.get("kind").getAsString() : "";
                    String name = req.has("name") ? req.get("name").getAsString() : "";

                    if (name != null)
                    {
                        Film film = panel.getData();

                        if (film != null)
                        {
                            if ("camera".equals(kind))
                            {
                                String camId = renameReq.has("target") ? renameReq.get("target").getAsString() : "";
                                final String cid = camId;
                                final String n = name;

                                BaseValue.edit(film, f ->
                                {
                                    Clip c = findCameraClip(f, cid);

                                    if (c != null)
                                    {
                                        c.title.set(n);
                                    }
                                });
                            }
                            else if ("cameragroup".equals(kind))
                            {
                                String id = renameReq.has("target") ? renameReq.get("target").getAsString() : "";
                                final String aid = id;
                                final String n = name;

                                BaseValue.edit(film, f ->
                                {
                                    CameraGroup g = f.cameraGroups.getByAssetId(aid);

                                    if (g != null)
                                    {
                                        g.name.set(n);
                                    }
                                });
                            }
                            else if ("sequence".equals(kind))
                            {
                                String id = renameReq.has("target") ? renameReq.get("target").getAsString() : "";
                                final String aid = id;
                                final String n = name;
                                SequenceManager sm = SequenceManager.get();

                                if (sm != null)
                                {
                                    Sequence s = sm.getById(aid);

                                    if (s != null)
                                    {
                                        sm.rename(s, n);
                                    }
                                }
                            }
                        }
                    }

                    renameReq = null;
                    panel.save();
                    refreshHtml();
                }

                break;
            }
            case "renameCancel":
            {
                renameReq = null;
                refreshHtml();
                break;
            }
            case "deleteCameraGroup":
                deleteCameraGroup(panel, req.has("id") ? req.get("id").getAsString() : "");
                break;
            case "openEquip":
                openEquipDialog(panel, req.has("index") ? req.get("index").getAsInt() : -1);
                break;
            case "equipClose":
                equipReplay = -1;
                MCEFUI.injectScript("document.getElementById('equipModal').classList.remove('show');");
                break;
            case "equip":
                equip(panel,
                    req.has("index") ? req.get("index").getAsInt() : -1,
                    req.has("slot") ? req.get("slot").getAsString() : "",
                    req.has("item") ? req.get("item").getAsString() : "");
                break;
            case "clipOp":
                clipOp(panel,
                    req.has("op") ? req.get("op").getAsString() : "",
                    req.has("index") ? req.get("index").getAsInt() : -1,
                    req.has("id") ? req.get("id").getAsString() : "");
                break;
            case "moveClip":
                return moveClip(panel,
                    req.has("id") ? req.get("id").getAsString() : "",
                    req.has("tick") ? req.get("tick").getAsInt() : 0);
            case "resizeClip":
                return resizeClip(panel,
                    req.has("id") ? req.get("id").getAsString() : "",
                    req.has("tick") ? req.get("tick").getAsInt() : 0,
                    req.has("duration") ? req.get("duration").getAsInt() : 1);
            case "toBackpack":
                return toBackpack(panel,
                    req.has("type") ? req.get("type").getAsString() : "",
                    req.has("id") ? req.get("id").getAsString() : "");
            case "fromBackpack":
                return fromBackpack(panel, req.has("name") ? req.get("name").getAsString() : "");
            case "deleteBackpackItem":
                BackpackService.remove(req.has("name") ? req.get("name").getAsString() : "");
                panel.assetBin.refresh();
                refreshHtml();
                break;
            case "enterSequence":
            {
                String seqId = req.has("id") ? req.get("id").getAsString() : null;

                activeSequenceId = seqId;
                refreshHtml();

                /* 泠沨定稿：主预览 = 本地无世界 PiP 渲染，选中序列**不再进世界**。 */
                break;
            }
            case "addToCurrent":
                /* Click an asset -> it auto-enters the active (or first)
                 * sequence. Characters map to the native "mcpr" ref type. */
                return addToCurrent(bridge,
                    req.has("type") ? req.get("type").getAsString() : "",
                    req.has("id") ? req.get("id").getAsString() : "");
            case "updateNow":
                UpdateChecker.applyUpdate();
                break;
            case "dialog":
                showDialog(req);
                break;
            case "dialogResult":
                handleDialogResult(req);
                break;
            case "dialogOpened":
                /* no-op: client-side dialog opened; nothing to do on server */
                break;
            case "dismissUpdate":
                UpdateChecker.dismiss();
                break;
            default:
                return "{\"ok\":false,\"error\":\"unknown action " + action + "\"}";
        }

        return "{\"ok\":true}";
    }

    /* -------- backpack (cross-work asset library) -------- */

    /**
     * Put an asset of the current work into the global backpack. Scenes go
     * in with their whole film payload, sequences drag the scenes they
     * reference along, so the item is usable in any other work. Characters
     * (角色单独入背包) export the whole replay (form + keyframes + actions).
     */
    private static String toBackpack(UIFilmPanel panel, String type, String id)
    {
        if ("character".equals(type))
        {
            return toBackpackCharacter(panel, id);
        }

        if (Backpack.TYPE_CAMERA.equals(type))
        {
            int index = -1;

            try
            {
                index = Integer.parseInt(id);
            }
            catch (NumberFormatException ignored)
            {
            }

            String r = toBackpackCamera(panel, index);

            panel.assetBin.refresh();

            return r;
        }

        if (Backpack.TYPE_CAMERAGROUP.equals(type))
        {
            String r = toBackpackCameraGroup(panel, id);

            panel.assetBin.refresh();

            return r;
        }

        java.util.List<String> errors = BackpackService.put(type, id);

        panel.assetBin.refresh();

        if (!errors.isEmpty())
        {
            return "{\"ok\":false,\"error\":" + GSON.toJson(errors.get(0)) + "}";
        }

        return "{\"ok\":true}";
    }

    /** Export one character replay (form + keyframes + actions) into the backpack. */
    private static String toBackpackCharacter(UIFilmPanel panel, String id)
    {
        Film film = panel.getData();
        int index = -1;

        try
        {
            index = Integer.parseInt(id);
        }
        catch (NumberFormatException ignored)
        {
        }

        if (film == null || index < 0 || index >= film.replays.getList().size())
        {
            return "{\"ok\":false,\"error\":\"角色不存在\"}";
        }

        Replay replay = film.replays.getList().get(index);
        BBSProject project = ProjectManager.get() == null ? null : ProjectManager.get().getCurrent();

        if (project == null)
        {
            return "{\"ok\":false,\"error\":\"没有打开的作品\"}";
        }

        BaseType data = replay.toData();
        MapType document = data instanceof MapType map ? map : new MapType();

        java.util.List<String> errors = Backpack.exportDocument(project, replay.getName(), Backpack.TYPE_REPLAY, document);

        panel.assetBin.refresh();

        return errors.isEmpty() ? "{\"ok\":true}" : "{\"ok\":false,\"error\":" + GSON.toJson(errors.get(0)) + "}";
    }

    /** Take one backpack item into the current work (never overwrites). */
    private static String fromBackpack(UIFilmPanel panel, String name)
    {
        String type = Backpack.typeOf(name);

        if (Backpack.TYPE_REPLAY.equals(type))
        {
            return importReplay(panel, name);
        }

        if (Backpack.TYPE_CAMERA.equals(type))
        {
            return importCamera(panel, Backpack.readDocument(name));
        }

        if (Backpack.TYPE_CAMERAGROUP.equals(type))
        {
            return importCameraGroup(panel, Backpack.readDocument(name));
        }

        java.util.List<String> errors = BackpackService.take(name);

        panel.assetBin.refresh();

        if (!errors.isEmpty())
        {
            return "{\"ok\":false,\"error\":" + GSON.toJson(errors.get(0)) + "}";
        }

        refreshHtml();

        return "{\"ok\":true}";
    }

    /** Import a backpack character replay into the current film. */
    private static String importReplay(UIFilmPanel panel, String name)
    {
        BBSProject project = ProjectManager.get() == null ? null : ProjectManager.get().getCurrent();

        if (project == null)
        {
            return "{\"ok\":false,\"error\":\"没有打开的作品\"}";
        }

        java.util.List<String> errors = new ArrayList<>(Backpack.restoreAssets(project, name));

        MapType document = Backpack.readDocument(name);

        if (document == null)
        {
            errors.add("背包项 '" + name + "' 没有文档");
        }

        if (!errors.isEmpty())
        {
            return "{\"ok\":false,\"error\":" + GSON.toJson(errors.get(0)) + "}";
        }

        Film film = panel.getData();

        if (film == null)
        {
            return "{\"ok\":false,\"error\":\"没有打开的作品\"}";
        }

        Replay replay = film.replays.addReplay();

        replay.fromData(document);
        panel.replayEditor.setReplay(replay);
        panel.assetBin.refresh();
        panel.fillData();
        refreshHtml();

        return "{\"ok\":true}";
    }

    /* -------- tool / clip actions -------- */

    /** Create a new particle replay (like the entity panel's PARTICLE type). */
    private static void newParticle(UIFilmPanel panel, String name)
    {
        Film film = panel.getData();

        if (film == null)
        {
            return;
        }

        Replay replay = film.replays.addReplay();
        ParticleForm pf = new ParticleForm();
        replay.form.set(pf);

        /* C: a freshly created particle replay has no effect scheme, so the
         * ParticleFormRenderer has nothing to emit and the asset looks like a
         * decoration. Seed it with the first available particle scheme so it
         * actually sprays particles during playback (no scheme -> stays inert,
         * which the user must fix by creating one in the particle library). */
        String scheme = null;

        for (String key : mchorse.bbs_mod.BBSModClient.getParticles().getKeys())
        {
            scheme = key;
            break;
        }

        if (scheme != null)
        {
            pf.effect.set(scheme);
        }

        replay.label.set(name);
        panel.replayEditor.setReplay(replay);
        panel.showPanel(1);
        panel.fillData();
        refreshHtml();
    }

    /**
     * Create a new item replay (an ItemForm you can place in the scene).
     * This replaces the old "new armor" idea - armor is equipment you put ON a
     * character (see {@link #equip}), not a standalone asset.
     */
    private static void newItem(UIFilmPanel panel, String itemId)
    {
        Film film = panel.getData();

        if (film == null)
        {
            return;
        }

        Replay replay = film.replays.addReplay();
        ItemForm form = new ItemForm();

        if (itemId != null && !itemId.isEmpty())
        {
            try
            {
                form.stack.set(new ItemStack(BuiltInRegistries.ITEM.get(Identifier.parse(itemId)).orElseThrow().value()));
            }
            catch (Throwable t)
            {
                /* keep empty stack if the id is invalid */
            }
        }

        replay.form.set(form);
        replay.label.set("物品");
        replay.actor.set(false);
        panel.replayEditor.setReplay(replay);
        panel.showPanel(1);
        panel.fillData();
        refreshHtml();
    }

    /**
     * Equip an item onto a character (actor) replay at the current playhead.
     * BBS stores actor equipment as keyframe channels on
     * {@code replay.keyframes} (armorHead/armorChest/armorLegs/armorFeet/
     * mainHand/offHand) - the same tracks ActionPlayer.apply() reads when
     * spawning the actor. An empty item id clears the slot.
     */
    private static void equip(UIFilmPanel panel, int index, String slot, String itemId)
    {
        Film film = panel.getData();

        if (film == null || index < 0 || index >= film.replays.getList().size())
        {
            return;
        }

        Replay replay = film.replays.getList().get(index);

        KeyframeChannel<ItemStack> channel = switch (slot)
        {
            case "head" -> replay.keyframes.armorHead;
            case "chest" -> replay.keyframes.armorChest;
            case "legs" -> replay.keyframes.armorLegs;
            case "feet" -> replay.keyframes.armorFeet;
            case "mainhand" -> replay.keyframes.mainHand;
            case "offhand" -> replay.keyframes.offHand;
            default -> null;
        };

        if (channel == null)
        {
            return;
        }

        final KeyframeChannel<ItemStack> ch = channel;
        final boolean clear = itemId == null || itemId.isEmpty();
        final String id = clear ? "" : itemId;

        Minecraft.getInstance().execute(() ->
        {
            BaseValue.edit(film, f ->
            {
                if (clear)
                {
                    ch.removeAll();
                }
                else
                {
                    try
                    {
                        Item item = BuiltInRegistries.ITEM.get(Identifier.parse(id)).orElseThrow().value();

                        ch.insert(0, new ItemStack(item));
                    }
                    catch (Throwable t)
                    {
                    }
                }
            });

            panel.save();
            refreshHtml();
        });
    }

    /* -------- camera actions -------- */

    /** Create a new idle camera at the current playhead tick. The name comes
     *  from the HTML modal (the old Swing dialog was hidden by the MCEF
     *  overlay). */

    private static volatile long enteringWorldUntil = 0L;
    private static final long ENTERING_WORLD_TIMEOUT_MS = 15000L;

    private static void markEnteringWorld()
    {
        enteringWorldUntil = System.currentTimeMillis() + ENTERING_WORLD_TIMEOUT_MS;

        /* D5: drive the web-side #worldLoad spinner through the clean
         * injection point window.bbsSetWorldLoading(on) (defined in
         * editor_ui.html). It sets window._sceneWorldEntering AND toggles the
         * element, so Java only ever calls this one hook. The reopened editor
         * also re-pushes state.worldLoading each tick, so the spinner is driven
         * from two independent channels and never gets stuck. */
        MCEFUI.injectScript("window.bbsSetWorldLoading(true);");
    }

    private static void clearEnteringWorld()
    {
        enteringWorldUntil = 0L;

        /* Hide the web-side loading spinner via the same injection point. */
        MCEFUI.injectScript("window.bbsSetWorldLoading(false);");
    }

    public static boolean isEnteringWorld()
    {
        if (System.currentTimeMillis() < enteringWorldUntil)
        {
            return true;
        }

        /* Timed out: drop the stale flag so it cannot suppress the loading
         * overlay of a subsequent, unrelated (normal) world join. */
        enteringWorldUntil = 0L;
        return false;
    }

    /**
     * True when the editor currently owns a preview world (i.e. we entered a
     * scene/sequence-bound world). Used by the LoadingOverlay mixin to decide
     * whether to paint the browser on top of the native loading screen. When
     * false (a normal single-player world join the editor does not own) the
     * vanilla LoadingOverlay is left completely alone.
     */
    public static boolean isBrowserOverlayActive()
    {
        return owningPreviewWorld && MCEFUI.isReady();
    }

    /**
     * Re-open the dashboard (and the currently-edited film panel) as the active
     * screen so the HTML editor overlay stays visible after {@code openWorld()}
     * swapped the screen away from the dashboard. The dashboard renders as a
     * transparent overlay above the live world, so the game keeps rendering in
     * the background while the editor UI is usable.
     */
    private static void reopenEditorUi()
    {
        Minecraft mc = Minecraft.getInstance();

        /* Silence ambient background music while the editor overlay is up. */
        stopBackgroundMusic();
        warnKnownConflicts();

        try
        {
            UIDashboard dashboard = BBSModClient.getDashboard();
            UIFilmPanel panel = dashboard.getPanel(UIFilmPanel.class);

            /* 重开时恢复影片编辑器面板（而非默认项目面板），并标记 returnToEditor
             * 让 onOpen 据此 setPanel(filmPanel)，修复"进/出世界后编辑器不回来"。 */
            dashboard.setReturnToEditor(true);

            if (panel != null && panel.getData() != null)
            {
                dashboard.setPanel(panel);
            }

            /* Defer one tick: openWorld's completion callback fires while MC is
             * still settling its own in-game screen, so opening the dashboard
             * immediately can be overridden by MC's screen transition. Running
             * it on the next client tick guarantees the editor overlay wins. */
            mc.execute(() ->
            {
                UIScreen.open(dashboard);

                /* openWorld 把 dashboard 的 screen 顶掉时，UIScreen.removed() 触发
                 * UIDashboard.onClose() -> panels.close() -> UIFilmPanel 关闭逻辑里
                 * closeHtmlEditor() -> ultralightOverlay.setVisible(false) ->
                 * MCEFUI.close()，把编辑器浏览器销毁了。而 UIDashboard.onOpen 并不
                 * 重新打开它，所以若不在这里补一句，进/出预览世界后编辑器 UI 会永久
                 * 消失（连"退出预览世界"按钮都看不到）。openHtmlEditor 是幂等的，
                 * overlay 已显示时直接 no-op，这里调用安全。 */
                if (panel != null)
                {
                    panel.setKeepBrowserAlive(false);
                    panel.openHtmlEditor();
                }

                /* B3: the reopened editor reuses the existing MCEF instance
                 * (the page is NOT reloaded), so window.bbsState is never
                 * refreshed automatically. Without this, owningPreviewWorld /
                 * inWorld stay stale and the "退出预览世界" button never appears
                 * after entering / leaving a preview or scene world. */
                refreshHtml();
            });
        }
        catch (Throwable t)
        {
            BBSMod.LOGGER.error("[EditorBridge] reopenEditorUi failed", t);
        }
    }

    /** Stop MC's ambient/menu background music. The editor is a rendering surface
     *  for the preview world, not a thing the user "plays", so we silence music
     *  whenever the editor overlay is (re)shown. Best-effort: any failure is
     *  ignored and the user can still mute via the in-game slider. */
    private static void stopBackgroundMusic()
    {
        try
        {
            Minecraft.getInstance().getMusicManager().stopPlaying();
        }
        catch (Throwable t)
        {
            /* ignore - music is non-critical */
        }
    }

    /** One-time warning for known conflicting mods (see KNOWN_CONFLICTING_MODS).
     *  Guarded so it logs at most once per session, when the editor first opens. */
    private static void warnKnownConflicts()
    {
        if (conflictsWarned)
        {
            return;
        }

        conflictsWarned = true;

        try
        {
            net.fabricmc.loader.api.FabricLoader loader = net.fabricmc.loader.api.FabricLoader.getInstance();

            for (String[] entry : KNOWN_CONFLICTING_MODS)
            {
                if (loader.isModLoaded(entry[0]))
                {
                    BBSMod.LOGGER.warn("[EditorBridge] 已知冲突模组已加载: '{}' — {}", entry[0], entry[1]);
                }
            }
        }
        catch (Throwable t)
        {
            /* loader API unavailable - ignore */
        }
    }

    /** OS window title: which project is being edited + whether it is saved.
     *  WindowMixin intercepts every Window.setTitle and paints this instead, so
     *  the title bar always reflects the current BBS project and dirty state
     *  rather than MC's own (version / world name) title. */
    public static String getWindowTitle()
    {
        BBSProject project = ProjectManager.get() == null ? null : ProjectManager.get().getCurrent();
        String projectName = project == null ? "未打开项目" : project.name;

        boolean dirty = false;
        UIDashboard dashboard = BBSModClient.getDashboard();
        UIFilmPanel filmPanel = dashboard == null ? null : dashboard.getPanel(UIFilmPanel.class);

        if (filmPanel != null)
        {
            dirty = filmPanel.isDirty();
        }

        return "Blockbuster Studio Next — " + projectName + (dirty ? " • 未保存" : " • 已保存");
    }

    private static boolean beginWorldSwitch()
    {
        long now = System.currentTimeMillis();

        if (now < worldSwitchUntil)
        {
            return false;
        }

        worldSwitchUntil = now + WORLD_SWITCH_TIMEOUT_MS;
        return true;
    }

    private static void endWorldSwitch()
    {
        worldSwitchUntil = 0L;
    }

    /** True between the clearClientLevel of a scene switch and the completion
     *  callback of the replacement openWorld. Used to stop the periodic state
     *  push from clearing the loading spinner mid-switch. */
    private static boolean isSwitchingWorld()
    {
        return System.currentTimeMillis() < worldSwitchUntil;
    }

    /** Name of the world currently loaded as far as the editor is concerned.
     *  Falls back to the level's own display name so a world the user opened
     *  outside the editor is still recognised as "some world, not the target". */
    private static String resolveLoadedWorldName(Minecraft mc)
    {
        if (loadedPreviewWorldName != null && !loadedPreviewWorldName.isEmpty())
        {
            return loadedPreviewWorldName;
        }

        if (mc.level == null)
        {
            return "";
        }

        try
        {
            String name = mc.getSingleplayerServer() == null ? "" : mc.getSingleplayerServer().getWorldData().getLevelSettings().levelName();
            return name == null ? "" : name;
        }
        catch (Throwable t)
        {
            return "";
        }
    }

    private static void enterSceneWorld(UIFilmPanel panel)
    {
        SceneManager scenes = SceneManager.get();
        Scene current = scenes == null ? null : scenes.getCurrent();
        String world = (current == null || current.background == null || current.background.isEmpty()) ? null : current.background;

        enterSceneWorldNamed(panel, world);
    }

    /**
     * 公开入口：编辑器打开（或场景菜单选完场景）后，若当前场景绑定了世界，自动静默进世界预览。
     * 复用 {@link #enterSceneWorld(UIFilmPanel)}；background 为空则 no-op，不会误进世界、也不会卡死。
     * 用于修复「编辑器默认选中了场景却不自动进世界」——此前只有 HTML 的 openScene 动作走了这条路，
     * 而 dashboard 菜单 / 编辑器打开路径（UISceneMenu.openScene）只选中场景、不进世界。
     */
    public static void enterCurrentSceneWorld()
    {
        enterSceneWorld((UIFilmPanel) null);
    }

    /** 核心：进入指定名称的绑定世界预览。 {@link #enterSceneWorld(UIFilmPanel)} 从"当前场景"
     *  推导 world；序列自动进预览（Task #18）则直接传入解析出的场景世界名，二者共用此实现。 */
    private static void enterSceneWorldNamed(UIFilmPanel panel, String world)
    {
        Minecraft mc = Minecraft.getInstance();

        if (world == null || world.isEmpty())
        {
            BBSMod.LOGGER.warn("[EditorBridge] enterSceneWorld: target scene has no bound world (background empty) - nothing to enter");
            return;
        }

        UIDashboard dashboard = BBSModClient.getDashboard();
        UIFilmPanel target = panel != null ? panel : (dashboard == null ? null : dashboard.getPanel(UIFilmPanel.class));

        /* The editor is an overlay on top of a live world, so mc.level != null
         * is the NORMAL case after the first scene entry, not a reason to bail.
         * Branch on which world is loaded instead: same world is a no-op, any
         * other world (preview-owned or the user's own) is unloaded and
         * replaced, and no level at all is a plain open. */
        boolean inLevel = mc.level != null;
        String loaded = inLevel ? resolveLoadedWorldName(mc) : "";

        if (inLevel && (world.equals(loaded) || (isReservedWorld(loaded) && world.equals(previewSourceWorld))))
        {
            BBSMod.LOGGER.info("[EditorBridge] enterSceneWorld: already previewing bound world '{}' - reusing it", world);

            owningPreviewWorld = true;
            inWorld = true;
            loadedPreviewWorldName = loaded.isEmpty() ? world : loaded;
            refreshHtml();
            return;
        }

        if (!beginWorldSwitch())
        {
            BBSMod.LOGGER.warn("[EditorBridge] enterSceneWorld: a world switch is already in flight - ignoring request for '{}'", world);
            return;
        }

        try
        {
            /* Keep the browser alive across the teardown: clearClientLevel
             * unhooks the dashboard screen, which closes the film panel and
             * would otherwise destroy the MCEF editor instance. */
            if (target != null)
            {
                target.setKeepBrowserAlive(true);
            }

            markEnteringWorld();
            setPreviewError("");
            owningPreviewWorld = true;
            loadedPreviewWorldName = null;
            previewSourceWorld = null;
            inWorld = false;

            if (inLevel)
            {
                BBSMod.LOGGER.info("[EditorBridge] enterSceneWorld: switching away from '{}' to preview '{}' (source '{}')", loaded, PREVIEW_WORLD, world);

                Film old = target == null ? null : target.getData();

                if (old != null)
                {
                    Films.stopFilm(old.getId());
                }

                /* Closing the current level releases its session.lock so the old
                 * bbs_preview can be deleted/copied safely below. */
                mc.clearClientLevel(null);
            }
            else
            {
                BBSMod.LOGGER.info("[EditorBridge] enterSceneWorld: copying '{}' -> '{}' for preview", world, PREVIEW_WORLD);
            }

            /* Copy the scene's bound world into the reserved preview world (delete
             * the stale copy first), then open THAT. Skips the copy when the
             * source is unchanged so re-entering the same scene is instant. */
            boolean copied = copyWorldIfChanged(world, PREVIEW_WORLD);
            String openName = copied ? PREVIEW_WORLD : world;

            loadedPreviewWorldName = openName;
            previewSourceWorld = copied ? world : null;

            if (!copied)
            {
                BBSMod.LOGGER.warn("[EditorBridge] enterSceneWorld: copy '{}' -> '{}' failed, opening source directly", world, PREVIEW_WORLD);
            }

            mc.createWorldOpenFlows().openWorld(openName, () ->
            {
                endWorldSwitch();
                clearEnteringWorld();

                /* Diagnostic: confirms whether MC's world load actually completed and
                 * fired this callback. If the log shows "opening bound world" but never
                 * this line, the hang is inside MC's native world loading (e.g. the
                 * scene's bound save is missing/corrupt), not in our post-load setup. */
                BBSMod.LOGGER.info("[EditorBridge] enterSceneWorld: openWorld callback fired (world loaded, completing entry)");

                setPreviewError("");

                if (owningPreviewWorld)
                {
                    try
                    {
                        reopenEditorUi();
                        inWorld = true;
                        spawnReplayActors(target);

                        Film film = target == null ? null : target.getData();

                        if (film != null)
                        {
                            /* Start the Film playing in the preview world so replays
                             * animate along their keyframes, and drive the camera via
                             * the editor runner. Keep withCamera=false so the runner
                             * (not a second conflicting controller) owns the camera. */
                            Films.stopFilm(film.getId());
                            Films.playFilm(film, false);

                            target.setCursor(0);
                            target.getRunner().setWork(film.camera);
                            target.getRunner().toggle(0);
                        }
                    }
                    catch (Throwable t)
                    {
                        /* A failure in post-load setup (spawning replay actors,
                         * starting the film, toggling the camera runner, ...) must
                         * NOT propagate out of the openWorld callback: doing so
                         * aborts MC's world-load finalisation and leaves the
                         * LoadingOverlay up forever ("stuck on loading"). Log and
                         * keep the world usable instead. */
                        BBSMod.LOGGER.error("[EditorBridge] enterSceneWorld post-load setup failed (world still loaded)", t);

                        setPreviewError("世界已加载，但回放初始化失败：" + t);
                    }
                }
            });
        }
        catch (Throwable t)
        {
            endWorldSwitch();
            clearEnteringWorld();
            owningPreviewWorld = false;
            loadedPreviewWorldName = null;
            previewSourceWorld = null;
            BBSMod.LOGGER.error("[EditorBridge] enterSceneWorld failed to open world '{}'", world, t);

            setPreviewError("进入世界失败：" + t);
        }
    }

    /**
     * Copy a singleplayer save folder {@code srcName} into the reserved preview
     * world {@code dstName}, deleting any previous copy first. Skips the copy
     * (returns true, reusing the existing dst) when the source's level.dat is not
     * newer than the destination's, so re-entering the same scene is instant.
     * Returns false only if the source is missing or the copy threw.
     */
    private static boolean copyWorldIfChanged(String srcName, String dstName)
    {
        try
        {
            LevelStorageSource source = Minecraft.getInstance().getLevelSource();
            Path base = source.getBaseDir();
            Path src = base.resolve(srcName);
            Path dst = base.resolve(dstName);

            if (!Files.exists(src))
            {
                BBSMod.LOGGER.warn("[EditorBridge] copyWorldIfChanged: source world '{}' does not exist - cannot build preview", srcName);
                return false;
            }

            Path srcLevel = src.resolve("level.dat");
            Path dstLevel = dst.resolve("level.dat");

            if (Files.exists(dst) && Files.exists(srcLevel) && Files.exists(dstLevel))
            {
                long srcMod = Files.getLastModifiedTime(srcLevel).toMillis();
                long dstMod = Files.getLastModifiedTime(dstLevel).toMillis();

                if (srcMod <= dstMod)
                {
                    /* Source unchanged since last copy: reuse the existing preview. */
                    return true;
                }
            }

            if (Files.exists(dst))
            {
                deleteRecursive(dst);
            }

            copyRecursive(src, dst);
            return true;
        }
        catch (Throwable t)
        {
            BBSMod.LOGGER.error("[EditorBridge] copyWorldIfChanged: failed to copy '{}' -> '{}'", srcName, dstName, t);
            return false;
        }
    }

    private static void deleteRecursive(Path path) throws IOException
    {
        if (!Files.exists(path))
        {
            return;
        }

        Files.walkFileTree(path, new SimpleFileVisitor<Path>()
        {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException
            {
                Files.delete(file);
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException
            {
                if (exc != null)
                {
                    throw exc;
                }

                Files.delete(dir);
                return FileVisitResult.CONTINUE;
            }
        });
    }

    private static void copyRecursive(Path src, Path dst) throws IOException
    {
        Files.walkFileTree(src, new SimpleFileVisitor<Path>()
        {
            @Override
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException
            {
                Files.createDirectories(dst.resolve(src.relativize(dir).toString()));
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException
            {
                /* session.lock is held by the open world and must NOT be copied
                 * into the preview; MC re-creates it on openWorld. */
                if (file.getFileName() != null && "session.lock".equals(file.getFileName().toString()))
                {
                    return FileVisitResult.CONTINUE;
                }

                Files.copy(file, dst.resolve(src.relativize(file).toString()), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.COPY_ATTRIBUTES);
                return FileVisitResult.CONTINUE;
            }
        });
    }

    /**
     * Instantiate the current film's replays as client-side ActorEntity
     * instances in the freshly opened world, then publish the
     * replayId -> entityId mapping so BaseFilmController.updateEntities() can
     * drive them every frame via applyClientActions(). This is the client-only
     * preview path (no server ActionPlayer / ClientNetwork replay packet);
     * it mirrors ActionPlayer.updateReplayEntities() spawn logic but runs on
     * the client Level directly.
     */
    /**
     * Instantiate the current film's replays as {@link ActorEntity} instances and
     * publish the replayId -&gt; entityId mapping so {@link BaseFilmController} can
     * drive them every frame. D1: in singleplayer the actors are spawned into the
     * {@link ServerLevel} (not the client {@code ClientLevel}) so vanilla
     * {@link Leashable#tickLeash(ServerLevel, net.minecraft.world.entity.Entity)}
     * actually runs and the rope gets real pull / snap / knot physics. The client
     * {@code ClientLevel} is used as a fallback when no integrated server exists
     * (no leash ticking possible there, but the preview still opens).
     */
    private static void spawnReplayActors(UIFilmPanel panel)
    {
        if (panel == null)
        {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        Film film = panel.getData();

        if (mc.level == null || film == null)
        {
            return;
        }

        String filmId = film.getId();
        ServerLevel serverLevel = previewServerLevel();
        final IntegratedServer server = mc.getSingleplayerServer();

        /* Clean up previously spawned actors for this film before adding new ones,
           so re-entering the world does not leak orphan entities. When the actors
           live on the server level we must discard them there (a client-only
           removeEntity would desync and orphan the server entity). */
        Map<String, Integer> oldMap = BBSModClient.getFilms().actors.get(filmId);

        if (oldMap != null)
        {
            if (serverLevel != null && server != null)
            {
                server.submit(() -> discardFrom(oldMap, serverLevel));
            }
            else
            {
                discardFrom(oldMap, mc.level);
            }
        }

        final Map<String, Integer> map = new HashMap<>();

        Runnable build = () ->
        {
            Level level = serverLevel != null ? serverLevel : mc.level;
            List<Replay> list = film.replays.getList();

            for (int i = 0; i < list.size(); i++)
            {
                Replay replay = list.get(i);
                boolean isActor = replay.actor.get() || replay.fp.get();

                if (!isActor || !replay.enabled.get())
                {
                    continue;
                }

                ActorEntity actor = new ActorEntity(BBSMod.ACTOR_ENTITY, level);

                Form f = replay.form.get();

                if (f != null)
                {
                    actor.setForm(FormUtils.copy(f));
                }

                actor.setPos(replay.keyframes.x.sample(0), replay.keyframes.y.sample(0), replay.keyframes.z.sample(0));
                level.addFreshEntity(actor);
                map.put(replay.getId(), actor.getId());
            }

            replayLeashRelationships(filmId, map, level);
        };

        try
        {
            if (serverLevel != null && server != null)
            {
                server.submit(build).join();
            }
            else
            {
                build.run();
            }
        }
        catch (Throwable t)
        {
            BBSMod.LOGGER.error("[EditorBridge] spawnReplayActors failed", t);

            try
            {
                build.run();
            }
            catch (Throwable t2)
            {
                BBSMod.LOGGER.error("[EditorBridge] spawnReplayActors client fallback failed", t2);
            }
        }

        BBSModClient.getFilms().updateActors(filmId, map);
        panel.updateActors(filmId, map);

        if (panel.getController() != null)
        {
            panel.getController().createEntities();
        }

        refreshLeashBones(filmId);
    }

    /**
     * Leave the preview world (or any world the editor opened) and restore the
     * editor overlay without joining a separate world. Mirrors closeEditor's
     * clearClientLevel but keeps the editor open.
     */
    public static void exitPreviewWorld()
    {
        if (exitingPreviewWorld)
        {
            return;
        }

        exitingPreviewWorld = true;

        try
        {
            Minecraft mc = Minecraft.getInstance();

            if (mc.level != null)
            {
                /* Remove any editor-spawned replay actors before tearing down the level. */
                UIDashboard dashboard = BBSModClient.getDashboard();
                UIFilmPanel filmPanel = dashboard == null ? null : dashboard.getPanel(UIFilmPanel.class);
                Film film = filmPanel == null ? null : filmPanel.getData();

                if (film != null)
                {
                    Map<String, Integer> oldMap = BBSModClient.getFilms().actors.get(film.getId());

                    if (oldMap != null)
                    {
                        ServerLevel serverLevel = previewServerLevel();
                        IntegratedServer server = mc.getSingleplayerServer();

                        if (serverLevel != null && server != null)
                        {
                            server.submit(() -> discardFrom(oldMap, serverLevel));
                        }
                        else
                        {
                            discardFrom(oldMap, mc.level);
                        }
                    }
                }

                /* Release preview playback and stop the camera runner so the
                 * actors freeze and the camera returns to the editor on exit. */
                if (film != null)
                {
                    Films.stopFilm(film.getId());
                }

                if (filmPanel != null && filmPanel.getRunner() != null)
                {
                    filmPanel.getRunner().setPlaying(false);
                }

                /* Keep the editor interface on screen: clear the level with no
                 * replacement screen (the MC title screen is never shown); the
                 * editor overlay is restored on the next tick by reopenEditorUi
                 * below, so exiting preview never kicks the user out. */
                mc.clearClientLevel(null);
            }

            clearEnteringWorld();
            owningPreviewWorld = false;
            inWorld = false;
            loadedPreviewWorldName = null;
            previewSourceWorld = null;
            endWorldSwitch();
            reopenEditorUi();
        }
        finally
        {
            exitingPreviewWorld = false;
        }
    }

    private static void createCamera(UIFilmPanel panel, String name)
    {
        Film film = panel.getData();

        if (film == null)
        {
            return;
        }

        IdleClip idle = new IdleClip();
        Camera camera = new Camera();
        Minecraft mc = Minecraft.getInstance();

        if (mc.player != null)
        {
            camera.set(mc.player, MathUtils.toRad(mc.options.fov().get()));
        }

        if (name != null && !name.isEmpty())
        {
            idle.title.set(name);
        }
        else
        {
            idle.title.set("相机 " + (film.camera.get().size() + 1));
        }

        idle.tick.set(panel.getCursor());
        idle.layer.set(0);
        idle.duration.set(BBSSettings.getDefaultDuration());
        idle.fromCamera(camera);

        BaseValue.edit(film, f -> f.camera.addClip(idle));
        refreshHtml();
    }

    /** Open the in-page HTML rename modal for a camera clip. Replaces the
     *  Swing text-input dialog, which the MCEF exclusive-fullscreen overlay
     *  buries and prevents from ever popping up. */
    private static void renameCamera(UIFilmPanel panel, String cameraId)
    {
        Film film = panel.getData();

        if (film == null || cameraId == null || cameraId.isEmpty())
        {
            return;
        }

        Clip c = findCameraClip(film, cameraId);

        if (c == null)
        {
            return;
        }

        renameReq = new JsonObject();
        renameReq.addProperty("kind", "camera");
        renameReq.addProperty("target", cameraId);
        renameReq.addProperty("current", c.title.get());
        refreshHtml();
    }

    /* ------------------------------------------------------------------ */
    /* Camera assetization: serialize / export / import                    */
    /* ------------------------------------------------------------------ */

    private static String okJson()
    {
        return "{\"ok\":true}";
    }

    private static String errJson(String m)
    {
        return "{\"ok\":false,\"error\":" + GSON.toJson(m == null ? "error" : m) + "}";
    }

    private static String newId8()
    {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    }

    /** Find a camera clip by its stable asset id. */
    /** Find a camera clip on the timeline track by its stable clip id. */
    private static Clip findCameraClip(Film film, String id)
    {
        if (film == null || id == null)
        {
            return null;
        }

        for (Clip c : film.camera.get())
        {
            if (id.equals(c.id.get()))
            {
                return c;
            }
        }

        return null;
    }

    private static Clip findClipByStableId(Film film, String assetId)
    {
        return findCameraClip(film, assetId);
    }

    /** Wrap a camera clip into a self-contained export document. */
    private static MapType cameraToDoc(Clip clip)
    {
        MapType doc = new MapType();

        doc.putString("type", Backpack.TYPE_CAMERA);
        doc.putString("id", clip.id.get());
        doc.putString("title", clip.title.get());
        doc.put("clip", BBSMod.getFactoryCameraClips().toData(clip));

        return doc;
    }

    /** Rebuild a camera clip from its export document (fresh stable id). */
    private static Clip cameraFromDoc(MapType doc)
    {
        MapType clipMap = doc == null ? null : doc.getMap("clip");

        if (clipMap == null)
        {
            return null;
        }

        Clip clip = BBSMod.getFactoryCameraClips().fromData(clipMap);

        if (clip != null)
        {
            clip.id.set(newId8());
        }

        return clip;
    }

    /** Export one camera clip to <exportFolder>/<title>.cambbs */
    private static String exportCameraFile(UIFilmPanel panel, int index)
    {
        Film film = panel.getData();

        if (film == null || index < 0 || index >= film.camera.get().size())
        {
            return errJson("相机不存在");
        }

        Clip clip = film.camera.get().get(index);

        try
        {
            MapType doc = cameraToDoc(clip);
            File folder = BBSMod.getExportFolder();

            Files.createDirectories(folder.toPath());

            String name = clip.title.get().isEmpty() ? ("camera_" + clip.id.get()) : clip.title.get();
            File file = new File(folder, Backpack.sanitize(name) + ".cambbs");

            Files.write(file.toPath(), DataStorageUtils.writeToBytes(doc), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

            return okJson();
        }
        catch (Exception e)
        {
            return errJson(e.getMessage());
        }
    }

    /** Wrap a camera group into a self-contained export document (bundles
     *  the camera clips it references so the file is usable on its own). */
    private static MapType cameraGroupToDoc(CameraGroup group, Film film)
    {
        MapType doc = new MapType();

        doc.putString("type", Backpack.TYPE_CAMERAGROUP);
        doc.putString("id", group.id.get());
        doc.putString("name", group.name.get());

        ListType refs = new ListType();
        MapType clips = new MapType();

        for (String cid : group.cameraIds())
        {
            Clip clip = findClipByStableId(film, cid);

            refs.add(new StringType(cid));

            if (clip != null)
            {
                clips.put(cid, BBSMod.getFactoryCameraClips().toData(clip));
            }
        }

        doc.put("refs", refs);
        doc.put("clips", clips);

        return doc;
    }

    /** Export a camera group to <exportFolder>/<name>.camgrp */
    private static String exportCameraGroupFile(UIFilmPanel panel, String assetId)
    {
        Film film = panel.getData();
        CameraGroup group = film == null ? null : film.cameraGroups.getByAssetId(assetId);

        if (group == null)
        {
            return errJson("相机组不存在");
        }

        try
        {
            MapType doc = cameraGroupToDoc(group, film);
            File folder = BBSMod.getExportFolder();

            Files.createDirectories(folder.toPath());

            String name = group.name.get().isEmpty() ? ("camera_group_" + group.id.get()) : group.name.get();
            File file = new File(folder, Backpack.sanitize(name) + ".camgrp");

            Files.write(file.toPath(), DataStorageUtils.writeToBytes(doc), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

            return okJson();
        }
        catch (Exception e)
        {
            return errJson(e.getMessage());
        }
    }

    /** Import a camera clip document into the current film (fresh id). */
    private static String importCamera(UIFilmPanel panel, MapType doc)
    {
        Clip clip = cameraFromDoc(doc);

        if (clip == null)
        {
            return errJson("相机数据损坏");
        }

        Film film = panel.getData();

        if (film == null)
        {
            return errJson("没有打开的作品");
        }

        BaseValue.edit(film, f -> f.camera.addClip(clip));
        refreshHtml();

        return okJson();
    }

    /** Import a camera group document: bundle its camera clips into the film
     *  and recreate the group referencing the (new) clip ids. */
    private static String importCameraGroup(UIFilmPanel panel, MapType doc)
    {
        Film film = panel.getData();

        if (film == null)
        {
            return errJson("没有打开的作品");
        }

        if (doc == null)
        {
            return errJson("相机组数据损坏");
        }

        CameraGroup group = new CameraGroup("tmp");

        group.id.set(newId8());
        group.name.set(doc.getString("name", ""));

        MapType clips = doc.getMap("clips");
        BaseType refsRaw = doc.get("refs");

        if (refsRaw != null && refsRaw.isList())
        {
            for (BaseType ref : refsRaw.asList())
            {
                String cid = ref.isString() ? ref.asString() : (ref.isMap() ? ref.asMap().getString("id", "") : "");

                if (cid == null || cid.isEmpty())
                {
                    continue;
                }

                MapType clipMap = clips == null ? null : clips.getMap(cid);

                if (clipMap == null)
                {
                    /* Camera wasn't bundled in the export (or was missing at
                     * export time). Skip rather than add a dangling reference
                     * that can never resolve in this work. */
                    continue;
                }

                Clip clip = BBSMod.getFactoryCameraClips().fromData(clipMap);

                if (clip == null)
                {
                    /* Corrupt clip payload; skip to avoid a dead link. */
                    continue;
                }

                clip.id.set(newId8());

                final Clip c = clip;
                BaseValue.edit(film, f -> f.camera.addClip(c));

                group.addCamera(clip.id.get());
            }
        }

        final CameraGroup g = group;

        BaseValue.edit(film, f -> f.cameraGroups.add(g));
        refreshHtml();

        return okJson();
    }

    /** Put a camera clip into the global backpack. */
    private static String toBackpackCamera(UIFilmPanel panel, int index)
    {
        Film film = panel.getData();

        if (film == null || index < 0 || index >= film.camera.get().size())
        {
            return errJson("相机不存在");
        }

        Clip clip = film.camera.get().get(index);
        BBSProject project = ProjectManager.get() == null ? null : ProjectManager.get().getCurrent();

        if (project == null)
        {
            return errJson("没有打开的作品");
        }

        java.util.List<String> errors = Backpack.exportDocument(project, clip.title.get().isEmpty() ? ("camera_" + clip.id.get()) : clip.title.get(), Backpack.TYPE_CAMERA, cameraToDoc(clip));

        panel.assetBin.refresh();

        return errors.isEmpty() ? okJson() : errJson(errors.get(0));
    }

    /** Put a camera group into the global backpack (bundles its cameras). */
    private static String toBackpackCameraGroup(UIFilmPanel panel, String assetId)
    {
        Film film = panel.getData();
        CameraGroup group = film == null ? null : film.cameraGroups.getByAssetId(assetId);

        if (group == null)
        {
            return errJson("相机组不存在");
        }

        BBSProject project = ProjectManager.get() == null ? null : ProjectManager.get().getCurrent();

        if (project == null)
        {
            return errJson("没有打开的作品");
        }

        java.util.List<String> errors = Backpack.exportDocument(project, group.name.get().isEmpty() ? ("camera_group_" + group.id.get()) : group.name.get(), Backpack.TYPE_CAMERAGROUP, cameraGroupToDoc(group, film));

        panel.assetBin.refresh();

        return errors.isEmpty() ? okJson() : errJson(errors.get(0));
    }

    /** Build a camera group from a list of camera stable ids. */
    private static void createCameraGroup(UIFilmPanel panel, String name, List<String> cameraIds)
    {
        Film film = panel.getData();

        if (film == null || cameraIds == null || cameraIds.isEmpty())
        {
            return;
        }

        CameraGroup group = new CameraGroup("tmp");

        group.id.set(newId8());
        group.name.set(name == null || name.isEmpty() ? ("相机组 " + (film.cameraGroups.getList().size() + 1)) : name);

        for (String cid : cameraIds)
        {
            /* Only keep ids that actually resolve to a camera clip, so a
             * selection that mixes cameras with other clips can't create a
             * group full of dangling references. */
            if (findClipByStableId(film, cid) != null)
            {
                group.addCamera(cid);
            }
        }

        final CameraGroup g = group;

        BaseValue.edit(film, f -> f.cameraGroups.add(g));
        refreshHtml();
    }

    /** Open the in-page HTML rename modal for a camera group. Replaces the
     *  Swing text-input dialog, which the MCEF exclusive-fullscreen overlay
     *  buries and prevents from ever popping up. */
    private static void renameCameraGroup(UIFilmPanel panel, String assetId)
    {
        Film film = panel.getData();
        CameraGroup group = film == null ? null : film.cameraGroups.getByAssetId(assetId);

        if (group == null)
        {
            return;
        }

        renameReq = new JsonObject();
        renameReq.addProperty("kind", "cameragroup");
        renameReq.addProperty("target", assetId);
        renameReq.addProperty("current", group.name.get());
        refreshHtml();
    }

    /** Delete a camera group (cameras it referenced are NOT removed). */
    private static void deleteCameraGroup(UIFilmPanel panel, String assetId)
    {
        Film film = panel.getData();

        if (film == null)
        {
            return;
        }

        BaseValue.edit(film, f ->
        {
            CameraGroup g = f.cameraGroups.getByAssetId(assetId);

            if (g != null)
            {
                f.cameraGroups.getList().remove(g);
                f.cameraGroups.sync();
            }
        });

        /* Persist immediately, same reason as deleteCamera. */
        panel.save();
        refreshHtml();
    }

    /** Place a library camera onto the timeline track at the dropped tick. */
    private static void dropCamera(UIFilmPanel panel, String cameraId, int tick)
    {
        Film film = panel.getData();

        if (film == null || cameraId == null || cameraId.isEmpty())
        {
            return;
        }

        Clip c = findCameraClip(film, cameraId);

        if (c == null)
        {
            return;
        }

        int t = Math.max(0, tick);
        String filmId = film.getId();

        BaseValue.edit(film, f ->
        {
            Clip cc = findCameraClip(f, cameraId);

            if (cc != null)
            {
                cc.tick.set(t);
            }
        });

        /* Ensure the track order exists before inserting (mirrors the
         * getStateJson legacy-seed) so a drop never drops existing cameras. */
        if (!CameraTrackStore.has(filmId))
        {
            List<String> allCam = new ArrayList<>();

            for (Clip cl : film.camera.get())
            {
                allCam.add(cl.id.get());
            }

            CameraTrackStore.set(filmId, allCam);
        }

        int pos = CameraTrackStore.get(filmId).size();
        CameraTrackStore.insert(filmId, cameraId, pos);
        panel.save();
        refreshHtml();
    }

    /** Toggle in-world path recording for the camera at the given index. */
    private static void recordCamera(UIFilmPanel panel, int index)
    {
        Film film = panel.getData();

        if (film == null || index < 0 || index >= film.camera.get().size())
        {
            return;
        }

        Clip c = film.camera.get().get(index);

        if (!isBaseCameraType(c))
        {
            return;
        }

        PathClip path;

        if (c instanceof PathClip)
        {
            path = (PathClip) c;
        }
        else
        {
            path = new PathClip();
            path.tick.set(c.tick.get());
            path.layer.set(c.layer.get());
            path.duration.set(c.duration.get());
            path.title.set(c.title.get());
            path.enabled.set(c.enabled.get());

            final Clip old = c;

            BaseValue.edit(film, f ->
            {
                int i = f.camera.get().indexOf(old);

                if (i >= 0)
                {
                    f.camera.get().remove(i);
                    f.camera.get().add(i, path);
                }
            });
        }

        CameraPathRecorder.toggle(path, panel);
    }

    /** Phase C: 把该角色设为当前，进入世界录制走位（写回该角色 keyframes）。
     *  走完后按 右 Alt（record_replay 键位）结束并写回。 */
    private static void recordCharacter(UIFilmPanel panel, int index)
    {
        Minecraft.getInstance().execute(() ->
        {
            Film film = panel.getData();

            if (film == null || index < 0 || index >= film.replays.getList().size())
            {
                return;
            }

            Replay replay = film.replays.getList().get(index);

            panel.replayEditor.setReplay(replay);
            panel.getController().startRecording(List.of("outside"));
        });
    }

    /** Phase D: 把该角色已录制的走位轨迹打包成可复用动作（RecordedPathActionClip），
     *  加入该角色的动作列表，可拖入时间轴。 */
    private static void recordToAction(UIFilmPanel panel, int index)
    {
        Minecraft.getInstance().execute(() ->
        {
            Film film = panel.getData();

            if (film == null || index < 0 || index >= film.replays.getList().size())
            {
                return;
            }

            Replay replay = film.replays.getList().get(index);

            if (replay.keyframes.x.isEmpty())
            {
                return;
            }

            RecordedPathActionClip clip = new RecordedPathActionClip();

            clip.copyFrom(replay.keyframes);
            clip.tick.set(0);
            clip.duration.set(Math.max(1, clip.pathDuration()));

            BaseValue.edit(film, f -> replay.actions.addClip(clip));
        });
    }

    /* -------- native (OS window) dialogs -------- */

    /**
     * Pop a real OS window to collect the scene name + background world, then
     * create the scene. Replaces {@code UIFilmPanel.newScene()}'s in-game
     * overlay panel, which renders *under* the MCEF HTML texture and is
     * therefore buried/unclickable.
     */
    /** Push the latest editor state into the HTML page so the asset bin /
     *  timeline reflect freshly created (or otherwise changed) objects. The
     *  native assetBin.refresh() only updates the native layout -- when the
     *  HTML editor is the active UI we must also refresh the page.
     *
     *  B1: instead of rebuilding the whole page synchronously on every call,
     *  we only arm {@link #pendingRefresh}. The real {@code pushState()} is
     *  drained once per frame by the {@link ClientTickEvents#END_CLIENT_TICK}
     *  hook, so a burst of calls in a single frame collapses into one rebuild. */
    private static void refreshHtml()
    {
        pendingRefresh = true;
        ensureTickHook();
    }

    /** B1: explicit merged-refresh entry point (semantically identical to
     *  {@link #refreshHtml()}); used where the intent is "re-render soon, at
     *  most once per frame". */
    public static void scheduleRefresh()
    {
        pendingRefresh = true;
        ensureTickHook();
    }

    /** B1: register the per-tick consumer that drains {@link #pendingRefresh}
     *  at most once per client tick. Registered lazily and exactly once. Runs
     *  on the client thread, so calling {@link MCEFUI#pushState()} directly is
     *  safe (it only touches the CEF browser and reads panel state). This does
     *  NOT touch the render pipeline, so Vulkan / Iris+Sodium stay unaffected. */
    private static void ensureTickHook()
    {
        if (tickHookRegistered)
        {
            return;
        }

        tickHookRegistered = true;

        ClientTickEvents.END_CLIENT_TICK.register(client ->
        {
            if (instance != null && instance.panel != null && instance.panel.isRunning())
            {
                int c = instance.panel.getCursor();
                MCEFUI.injectScript("window.bbsState.cursor=" + c + ";if(window.bbsState&&typeof renderTimeline==='function')renderTimeline(window.bbsState);");
            }

            if (pendingRefresh)
            {
                pendingRefresh = false;
                MCEFUI.pushState();
            }

            /* Task #21: 进世界预览期间，若编辑器屏（承载 UIDashboard 的 UIScreen）
             * 被 MC 顶掉（原生世界屏 / LoadingOverlay / 暂停菜单 / 错误屏 等），
             * 立即重开编辑器屏使其常驻最顶层绘制，浏览器永不被"顶掉"。
             * 仅在：① 本编辑器拥有预览世界；② 当前确实已加载某世界（mc.level!=null，
             * 避免在缺世界时把错误屏强行盖成编辑器）；③ 没有世界切换在进行中
             * （避开 LoadingOverlay 期间反复重开干扰 openWorld）；④ 当前屏不是
             * 编辑器 UIScreen 时，才执行重断言。重开用 mc.execute 保证主线程。 */
            if (owningPreviewWorld && Minecraft.getInstance().level != null && !isSwitchingWorld())
            {
                if (!(UIScreen.getCurrentMenu() instanceof UIDashboard))
                {
                    UIDashboard dashboard = BBSModClient.getDashboard();

                    dashboard.setReturnToEditor(true);
                    Minecraft.getInstance().execute(() -> UIScreen.open(dashboard));
                }
            }
        });
    }

    /* -------- B2: lightweight view-state patches -------- */

    /**
     * B2: Build the {@code focusedCharacter} state slice (or null when no
     *  character is focused). Mirrors the inline slice previously emitted by
     *  {@link #getStateJson(EditorBridge)} so it can be pushed on its own
     *  without rebuilding the whole editor.
     */
    private static JsonObject buildFocusedCharacterSlice(UIFilmPanel panel)
    {
        Film film = panel.getData();

        if (focusedCharacterId == null || film == null)
        {
            return null;
        }

        int idx = replayIndexById(film, focusedCharacterId);

        if (idx < 0)
        {
            focusedCharacterId = null;
            focusedCharacterIndex = -1;

            return null;
        }

        Replay fcr = film.replays.getList().get(idx);
        JsonObject focused = new JsonObject();
        focused.addProperty("index", idx);
        focused.addProperty("id", fcr.getId());
        focused.addProperty("label", fcr.getName());
        focused.addProperty("characterType", fcr.characterType.get());
        focused.addProperty("enabled", fcr.enabled.get());
        focused.addProperty("masked", fcr.masked.get());
        focused.addProperty("fp", fcr.fp.get());
        focused.addProperty("shadow", fcr.shadow.get());
        focused.addProperty("nameTag", fcr.nameTag.get());
        focused.add("props", TrackPropStore.get(film.getId(), fcr.getId()).toJson());
        LeashBoneStore.LeashBone flb = LeashBoneStore.get(film.getId(), fcr.getId());
        focused.addProperty("leashBone", flb == null ? "" : flb.bone);

        return focused;
    }

    /**
     * B2: Push only the action-editor slice and re-render it (plus the asset
     *  detail panel, which reuses the same slice). Used for pure in-editor
     *  selection/navigation changes that don't alter the underlying data model
     *  -- far cheaper than a full {@code pushState()}.
     */
    private static void pushActionEditorSlice(EditorBridge bridge)
    {
        JsonObject ae = buildActionEditorState(bridge);

        if (ae == null)
        {
            MCEFUI.injectScript("window.bbsState.actionEditorOpen=false;renderActionEditor(window.bbsState);renderAssetDetail(window.bbsState);");

            return;
        }

        MCEFUI.injectScript("window.bbsState.actionEditor=" + GSON.toJson(ae)
            + ";window.bbsState.actionEditorOpen=true;renderActionEditor(window.bbsState);renderAssetDetail(window.bbsState);");
    }

    /** B2: Push only the focused-character slice and re-render the asset-detail panel. */
    private static void pushFocusedCharacterSlice(UIFilmPanel panel)
    {
        JsonObject focused = buildFocusedCharacterSlice(panel);

        if (focused == null)
        {
            MCEFUI.injectScript("window.bbsState.focusedCharacter=null;renderAssetDetail(window.bbsState);");

            return;
        }

        MCEFUI.injectScript("window.bbsState.focusedCharacter=" + GSON.toJson(focused) + ";renderAssetDetail(window.bbsState);");
    }

    /** B2: Toggle only the play/pause highlight (the {@code running} flag). */
    private static void patchRunning(boolean running)
    {
        MCEFUI.injectScript("window.bbsState.running=" + (running ? "true" : "false") + ";renderViewportToolbar(window.bbsState);");
    }

    private static void createScene(UIFilmPanel panel, String name, String world)
    {
        Minecraft.getInstance().execute(() ->
        {
            SceneManager scenes = SceneManager.get();

            if (scenes == null)
            {
                return;
            }

            String sceneName = (name == null || name.isEmpty()) ? ("Scene " + (scenes.getScenes().size() + 1)) : name;
            Scene scene = scenes.create(sceneName, world == null ? "" : world);

            panel.assetBin.refresh();
            panel.openScene(scene);
            refreshHtml();
        });
    }

    /**
     * Pop a real OS window to collect character/entity options (name, form
     * type, actor/shadow/looping), then create the replay. Replaces
     * {@code UIFilmPanel.newCharacter()}'s buried overlay panel.
     */
    private static void newAction(UIFilmPanel panel, int index)
    {
        Film film = panel.getData();

        if (film == null || index < 0 || index >= film.replays.getList().size())
        {
            return;
        }

        /* Open the HTML in-page action editor for this character (the Swing
         * window is gone - it was buried by the fullscreen MCEF editor). */
        actionEditorReplay = index;
        actionEditorReplayId = replayIdByIndex(film, index);
        focusedCharacterIndex = index;
        focusedCharacterId = actionEditorReplayId;
        actionEditorLeftMode = "action";
        actionEditorSelected = -1;
        actionEditorSelectedChannel = null;
        refreshHtml();
    }

    /** Create a character/entity directly from the HTML modal fields. Replaces
     *  the Swing NativeDialog, which the MCEF overlay buried. */
    private static void createCharacter(UIFilmPanel panel, JsonObject req)
    {
        String name = req.has("name") ? req.get("name").getAsString() : "";
        String type = req.has("type") ? req.get("type").getAsString() : "MOB";
        String charType = req.has("charType") ? req.get("charType").getAsString() : "action";
        String model = req.has("model") ? req.get("model").getAsString() : "";
        boolean actor = !req.has("actor") || req.get("actor").getAsBoolean();
        boolean shadow = !req.has("shadow") || req.get("shadow").getAsBoolean();
        boolean looping = req.has("looping") && req.get("looping").getAsBoolean();

        createCharacter(panel, name, type, charType, model, actor, shadow, looping);
    }

    /** Create a character/entity from a {@link NativeDialog.CharResult}
     *  (the OS-native new-character window). */
    private static void createCharacter(UIFilmPanel panel, NativeDialog.CharResult r)
    {
        if (r == null)
        {
            return;
        }

        createCharacter(panel, r.name, r.type, r.charType, "", r.actor, r.shadow, r.looping);
    }

    private static void createCharacter(UIFilmPanel panel, String name, String type,
        String charType, String model, boolean actor, boolean shadow, boolean looping)
    {
        Minecraft.getInstance().execute(() ->
        {
            Film film = panel.getData();

            if (film == null)
            {
                panel.getContext().notifyError(UIKeys.ASSETS_NEED_SCENE);

                return;
            }

            Replay replay = film.replays.addReplay();

            Form form = switch (type)
            {
                case "MODEL" ->
                {
                    ModelForm mf = new ModelForm();

                    if (model != null && !model.isEmpty())
                    {
                        if (model.startsWith("group:"))
                        {
                            String g = model.substring("group:".length());

                            mf.modelGroup.set(g);

                            String[] parts = g.split("\\|");

                            if (parts.length > 0)
                            {
                                mf.model.set(parts[0].trim());
                            }
                        }
                        else
                        {
                            mf.model.set(model);
                        }
                    }

                    yield mf;
                }
                case "PARTICLE" -> new ParticleForm();
                case "BLOCK" -> new BlockForm();
                default ->
                {
                    MobForm mf = new MobForm();

                    if (model != null && !model.isEmpty())
                    {
                        if (model.startsWith("group:"))
                        {
                            String g = model.substring("group:".length());

                            mf.mobGroup.set(g);

                            String[] parts = g.split("\\|");

                            if (parts.length > 0)
                            {
                                mf.mobID.set(parts[0].trim());
                            }
                        }
                        else
                        {
                            mf.mobID.set(model);
                        }
                    }

                    yield mf;
                }
            };

            replay.form.set(form);

            if (name != null && !name.isEmpty())
            {
                replay.label.set(name);
            }

            replay.actor.set(actor);
            replay.shadow.set(shadow);
            replay.looping.set(looping ? 1 : 0);
            replay.characterType.set("action".equals(charType) ? "action" : ("playback".equals(charType) ? "playback" : "keyframe"));

            panel.replayEditor.setReplay(replay);
            panel.showPanel(1);
            panel.fillData();
            refreshHtml();
            pushWebglModels(panel);
        });
    }

    /** Create an item replay directly (id from the HTML modal). */
    private static void createItem(UIFilmPanel panel, String itemId)
    {
        Minecraft.getInstance().execute(() -> newItem(panel, itemId == null ? "" : itemId));
    }

    /**
     * Open the real OS-native "new X" window for the requested type, then run
     * the matching BBS creator once the user confirms. The browser blit is
     * suspended while the native window is open so it is never buried under
     * the full-screen HTML editor (the earlier 2.0.237 HTML-modal workaround
     * is hereby reverted in favour of a proper system-level dialog).
     */
    /**
     * Exclusive (real) fullscreen on Windows owns the display and hides other
     * top-level windows, so the OS-level Swing create dialogs would be
     * invisible. Drop to windowed mode so the native window can float above
     * the game. Done here (not only in openHtmlEditor) so it covers every
     * editor entry path - including dashboard -> editor navigation that
     * switches the CEF page without calling openHtmlEditor.
     */
    private static void dropFullscreenForNativeDialog()
    {
        var window = Minecraft.getInstance().getWindow();

        if (window.isFullscreen())
        {
            window.toggleFullScreen();
        }
    }

    private static void openNativeCreate(UIFilmPanel panel, String type)
    {
        if (type == null || type.isEmpty())
        {
            return;
        }

        dropFullscreenForNativeDialog();
        MCEFUI.setBrowserSuspended(true);

        Runnable resume = () -> MCEFUI.setBrowserSuspended(false);

        switch (type)
        {
            case "newScene":
                NativeDialog.sceneDialog((name, world) ->
                {
                    if (name != null)
                    {
                        Minecraft.getInstance().execute(() -> createScene(panel, name, world));
                    }

                    resume.run();
                });
                break;
            case "newCharacter":
                NativeDialog.characterDialog(r ->
                {
                    Minecraft.getInstance().execute(() -> createCharacter(panel, r));
                    resume.run();
                });
                break;
            case "newItem":
                NativeDialog.itemDialog(id ->
                {
                    Minecraft.getInstance().execute(() -> createItem(panel, id));
                    resume.run();
                });
                break;
            case "newCamera":
                NativeDialog.textInput("新建相机", "相机名称：", "", name ->
                {
                    if (name != null && !name.isEmpty())
                    {
                        Minecraft.getInstance().execute(() -> createCamera(panel, name));
                    }

                    resume.run();
                });
                break;
            case "newSequence":
                NativeDialog.textInput("新建序列", "序列名称：", "", name ->
                {
                    if (name != null && !name.isEmpty())
                    {
                        Minecraft.getInstance().execute(() -> createSequence(panel, name));
                    }

                    resume.run();
                });
                break;
            case "newEntity":
                NativeDialog.textInput("新建实体", "实体名称：", "实体", name ->
                {
                    if (name != null && !name.isEmpty())
                    {
                        Minecraft.getInstance().execute(() -> createEntity(panel, name));
                    }

                    resume.run();
                });
                break;
            case "newParticle":
                NativeDialog.textInput("新建粒子", "粒子名称：", "粒子", name ->
                {
                    if (name != null && !name.isEmpty())
                    {
                        Minecraft.getInstance().execute(() -> createParticle(panel, name));
                    }

                    resume.run();
                });
                break;
            default:
                resume.run();
        }
    }

    /** Pop a real OS equipment window for the selected actor replay. */
    private static void openEquipDialog(UIFilmPanel panel, int index)
    {
        Film film = panel.getData();

        if (film == null || index < 0 || index >= film.replays.getList().size())
        {
            return;
        }

        /* Push the equipment editor as an in-page HTML modal instead of a
         * Swing JDialog. The Swing window is buried by the OS under exclusive
         * fullscreen, so the button looked dead; the HTML modal stays visible
         * in both windowed and fullscreen modes. The NativeDialog.equipDialog
         * method is kept for any remaining vanilla (windowed) callers. */
        equipReplay = index;
        refreshHtml();
    }

    /**
     * Create a new Sequence (a higher-level container that can reference
     * scenes but NOT characters/entities), referencing the current scene.
     * Name comes from the HTML modal.
     */
    private static void createSequence(UIFilmPanel panel, String name)
    {
        if (name == null || name.isEmpty())
        {
            return;
        }

        SceneManager scenes = SceneManager.get();

        if (scenes == null || scenes.getCurrent() == null)
        {
            return;
        }

        Scene current = scenes.getCurrent();

        Minecraft.getInstance().execute(() ->
        {
            SequenceManager sequences = SequenceManager.get();
            Sequence sequence = sequences.create(name);

            panel.fillData();
            refreshHtml();
        });
    }

    /** Create a new entity replay directly (name from the HTML modal). */
    private static void createEntity(UIFilmPanel panel, String name)
    {
        if (name == null || name.isEmpty())
        {
            return;
        }

        Minecraft.getInstance().execute(() ->
        {
            Film film = panel.getData();

            if (film == null)
            {
                return;
            }

            panel.getController().createEntities();

            java.util.List<Replay> list = film.replays.getList();

            if (!list.isEmpty())
            {
                Replay replay = list.get(list.size() - 1);

                replay.label.set(name);
                panel.replayEditor.setReplay(replay);
                panel.showPanel(1);
                panel.fillData();
                refreshHtml();
            }
        });
    }

    /** Create a new particle replay directly (name from the HTML modal). */
    private static void createParticle(UIFilmPanel panel, String name)
    {
        if (name == null || name.isEmpty())
        {
            return;
        }

        Minecraft.getInstance().execute(() -> newParticle(panel, name));
    }

    /** Switch a character between keyframe-driven and action-driven mode. */
    private static void setCharacterType(UIFilmPanel panel, int index, String type)
    {
        Film film = panel.getData();

        if (film == null || index < 0 || index >= film.replays.getList().size())
        {
            return;
        }

        final String t = "action".equals(type) ? "action" : "keyframe";

        BaseValue.edit(film, f -> f.replays.getList().get(index).characterType.set(t));
    }

    /** Toggle the mask flag of a character: masked characters are not
     *  rendered (created) by BaseFilmController.createEntities. */
    private static void setCharacterMasked(UIFilmPanel panel, int index, boolean masked)
    {
        Film film = panel.getData();

        if (film == null || index < 0 || index >= film.replays.getList().size())
        {
            return;
        }

        BaseValue.edit(film, f -> f.replays.getList().get(index).masked.set(masked));
        refreshHtml();
    }

    /** Open the standalone action-editor window for a character (Replay). */
    private static void openActionEditor(UIFilmPanel panel, int index, int actionIndex)
    {
        Film film = panel.getData();

        if (film == null || film.replays.getList().isEmpty())
        {
            MCEFUI.injectScript("toast('请先创建至少一个角色', true)");
            return;
        }

        if (index < 0 || index >= film.replays.getList().size())
        {
            /* Prefer the first action character, else the first character. */
            index = 0;
            for (int i = 0; i < film.replays.getList().size(); i++)
            {
                if ("action".equals(film.replays.getList().get(i).characterType.get()))
                {
                    index = i;
                    break;
                }
            }
        }

        /* Render the action editor as an in-page HTML modal instead of a Swing
         * window - the Swing JDialog was buried by the OS in exclusive
         * fullscreen, so it never appeared. The modal lives inside editor_ui.html
         * and is driven entirely by window.bbsState.actionEditor. */
        actionEditorReplay = index;
        actionEditorReplayId = replayIdByIndex(film, index);
        focusedCharacterIndex = index;
        focusedCharacterId = actionEditorReplayId;
        actionEditorLeftMode = "action";
        actionEditorSelected = actionIndex >= 0 && actionIndex < film.replays.getList().get(index).actions.get().size() ? actionIndex : -1;
        actionEditorSelectedChannel = null;
        refreshHtml();
    }

    /* -------- action editor (HTML in-page modal) -------- */

    /** Build the action-editor state pushed to the page as
     *  window.bbsState.actionEditor. Returns null when the editor is closed. */
    private static JsonObject buildActionEditorState(EditorBridge bridge)
    {
        Film film = bridge.panel.getData();

        int idx = editorReplayIndex();

        if (film == null || idx < 0 || idx >= film.replays.getList().size())
        {
            return null;
        }

        Replay replay = film.replays.getList().get(idx);
        JsonObject o = new JsonObject();

        o.addProperty("replayIndex", idx);
        o.addProperty("replayLabel", replay.getName());
        String type = replay.characterType.get();
        o.addProperty("characterType", type);
        o.addProperty("leftMode", actionEditorLeftMode);
        o.addProperty("selectedIndex", actionEditorSelected);
        if (actionEditorSelectedChannel != null) o.addProperty("selectedChannel", actionEditorSelectedChannel);

        JsonArray chars = new JsonArray();
        int ci = 0;
        for (Replay r : film.replays.getList())
        {
            JsonObject c = new JsonObject();
            c.addProperty("index", ci);
            c.addProperty("label", r.getName());
            chars.add(c);
            ci++;
        }
        o.add("characters", chars);

        if ("action".equals(type))
        {
            if ("path".equals(actionEditorLeftMode))
            {
                JsonArray ch = new JsonArray();
                for (KeyframeChannel<Double> kc : java.util.Arrays.asList(replay.keyframes.x, replay.keyframes.y, replay.keyframes.z, replay.keyframes.yaw))
                {
                    ch.add(channelJson(kc));
                }
                o.add("channels", ch);
            }
            else
            {
                JsonArray acts = new JsonArray();
                int ai = 0;
                for (Clip clip : replay.actions.get())
                {
                    ActionClip ac = (ActionClip) clip;
                    JsonObject a = new JsonObject();
                    a.addProperty("index", ai);
                    a.addProperty("title", clip.title.get().isEmpty() ? "(未命名动作)" : clip.title.get());
                    a.addProperty("tick", clip.tick.get());
                    a.addProperty("duration", clip.duration.get());
                    a.addProperty("frequency", ac.frequency.get());
                    a.addProperty("kind", clip instanceof ScriptActionClip ? "script" : clip instanceof LocomotionActionClip ? "locomotion" : "action");
                    a.addProperty("layer", clip.layer.get());
                    a.addProperty("enabled", clip.enabled.get());
                    a.addProperty("blendIn", clip.envelope.fadeIn.get());
                    a.addProperty("blendOut", clip.envelope.fadeOut.get());
                    if (clip instanceof LocomotionActionClip loc)
                    {
                        a.addProperty("mode", loc.mode.get());
                        a.addProperty("step", loc.step.get());
                    }
                    if (clip instanceof BlockActionClip block)
                    {
                        /* 方块动作（放置/破坏）：坐标 + 方块状态，本地预览按时间轴渲染虚拟方块层。 */
                        JsonObject b = new JsonObject();

                        b.addProperty("x", block.x.get());
                        b.addProperty("y", block.y.get());
                        b.addProperty("z", block.z.get());

                        if (clip instanceof PlaceBlockActionClip place)
                        {
                            b.addProperty("placeKind", "place");
                            b.addProperty("blockState", blockStateToString(place.state.get()));
                            b.addProperty("drop", place.drop.get());
                        }
                        else if (clip instanceof BreakBlockActionClip brk)
                        {
                            b.addProperty("placeKind", "break");
                            b.addProperty("progress", brk.progress.get());
                        }

                        a.add("block", b);
                    }
                    if (clip instanceof ScriptActionClip sac)
                    {
                        a.addProperty("script", sac.script.get());
                        JsonArray params = new JsonArray();
                        int pi = 0;
                        for (ValueFloat v : sac.params.getList())
                        {
                            JsonObject p = new JsonObject();
                            p.addProperty("index", pi);
                            p.addProperty("value", v.get());
                            params.add(p);
                            pi++;
                        }
                        a.add("params", params);
                    }
                    acts.add(a);
                    ai++;
                }
                o.add("actions", acts);
            }
        }
        else
        {
            JsonArray ch = new JsonArray();
            for (KeyframeChannel<?> kc : replay.keyframes.getChannels())
            {
                if (kc instanceof KeyframeChannel && isDoubleChannel(kc))
                {
                    ch.add(channelJson((KeyframeChannel<Double>) kc));
                }
            }
            o.add("channels", ch);
        }

        int maxTick = film.camera.calculateDuration();
        o.addProperty("timelineMax", maxTick > 0 ? maxTick : 600);

        /* Material timeline: always present, independent of character type. */
        JsonArray mats = new JsonArray();
        int mi = 0;
        for (MaterialClip mc : replay.materials.getAllTyped())
        {
            JsonObject m = new JsonObject();
            m.addProperty("index", mi);
            m.addProperty("type", mc.type.get());
            m.addProperty("target", mc.target.get());
            m.addProperty("slot", mc.slot.get());
            m.addProperty("item", mc.item.get());
            m.addProperty("tick", mc.tick.get());
            m.addProperty("duration", mc.duration.get());
            m.addProperty("enabled", mc.enabled.get());
            m.addProperty("expression", mc.expression.get());
            mats.add(m);
            mi++;
        }
        o.add("materials", mats);
        o.addProperty("selectedMaterial", actionEditorSelectedMaterial);

        o.addProperty("materialCount", replay.materials.getAllTyped().size());
        o.addProperty("actionCount", "action".equals(type) ? replay.actions.get().size() : 0);
        o.addProperty("potionCount", "action".equals(type) ? replay.potions.getAllTyped().size() : 0);
        o.addProperty("selectedPotion", actionEditorSelectedPotion);
        Map<String, Boolean> laneVis = actionEditorLaneVisible.get(replay.getId());
        o.addProperty("showMaterial", laneVis == null || !laneVis.containsKey("material") || laneVis.get("material"));
        o.addProperty("showAction", laneVis == null || !laneVis.containsKey("action") || laneVis.get("action"));
        o.addProperty("showPotion", laneVis != null && laneVis.containsKey("potion") && laneVis.get("potion"));

        if ("action".equals(type))
        {
            JsonArray pots = new JsonArray();
            int pi = 0;
            for (PotionClip pc : replay.potions.getAllTyped())
            {
                JsonObject p = new JsonObject();
                p.addProperty("index", pi);
                p.addProperty("type", pc.type.get());
                p.addProperty("effect", pc.effect.get());
                p.addProperty("name", pc.name.get());
                p.addProperty("tick", pc.tick.get());
                p.addProperty("duration", pc.duration.get());
                p.addProperty("enabled", pc.enabled.get());
                pots.add(p);
                pi++;
            }
            o.add("potions", pots);
            o.addProperty("selectedPotion", actionEditorSelectedPotion);
        }

        JsonArray groups = new JsonArray();
        for (Clip g : ActionGroupLibrary.get().get())
        {
            if (g instanceof ActionGroup group)
            {
                JsonObject go = new JsonObject();
                go.addProperty("id", group.id.get());
                go.addProperty("title", group.title.get().isEmpty() ? ("动作组" + (groups.size() + 1)) : group.title.get());
                go.addProperty("count", group.subActions.get().size());
                go.addProperty("author", group.author.get());
                go.addProperty("appliesTo", group.appliesTo.get());

                boolean allClient = !group.subActions.get().isEmpty();

                for (Clip sub : group.subActions.get())
                {
                    if (sub instanceof ActionClip subAction && !subAction.isClient())
                    {
                        allClient = false;
                        break;
                    }
                }

                go.addProperty("client", allClient);
                groups.add(go);
            }
        }
        o.add("actionGroups", groups);

        return o;
    }

    private static JsonObject buildEquipState(EditorBridge bridge)
    {
        UIFilmPanel panel = bridge.panel;
        Film film = panel.getData();

        if (film == null || equipReplay < 0 || equipReplay >= film.replays.getList().size())
        {
            return null;
        }

        Replay replay = film.replays.getList().get(equipReplay);
        JsonObject o = new JsonObject();

        o.addProperty("replayIndex", equipReplay);
        o.addProperty("label", replay.label.get());

        JsonArray slots = new JsonArray();
        slots.add(equipSlot("head", "头盔", replay.keyframes.armorHead));
        slots.add(equipSlot("chest", "胸甲", replay.keyframes.armorChest));
        slots.add(equipSlot("legs", "护腿", replay.keyframes.armorLegs));
        slots.add(equipSlot("feet", "靴子", replay.keyframes.armorFeet));
        slots.add(equipSlot("mainhand", "主手", replay.keyframes.mainHand));
        slots.add(equipSlot("offhand", "副手", replay.keyframes.offHand));
        o.add("slots", slots);

        return o;
    }

    private static JsonObject equipSlot(String key, String name, KeyframeChannel<ItemStack> channel)
    {
        JsonObject o = new JsonObject();

        o.addProperty("key", key);
        o.addProperty("name", name);

        ItemStack current = channel.interpolate(0, ItemStack.EMPTY);
        String id = "";

        if (current != null && !current.isEmpty())
        {
            Identifier rl = BuiltInRegistries.ITEM.getKey(current.getItem());

            if (rl != null)
            {
                id = rl.toString();
            }
        }

        o.addProperty("itemId", id);

        return o;
    }

    private static JsonObject channelJson(KeyframeChannel<Double> ch)
    {
        JsonObject o = new JsonObject();
        o.addProperty("id", ch.getId());
        JsonArray kfs = new JsonArray();
        int i = 0;
        for (Keyframe<Double> kf : ch.getKeyframes())
        {
            JsonObject k = new JsonObject();
            k.addProperty("index", i);
            k.addProperty("tick", (int) kf.getTick());
            k.addProperty("value", kf.getValue());
            kfs.add(k);
            i++;
        }
        o.add("keyframes", kfs);
        return o;
    }

    private static boolean isDoubleChannel(KeyframeChannel<?> ch)
    {
        if (ch.getKeyframes().isEmpty()) return true;
        Object v = ch.getKeyframes().get(0).getValue();
        return v instanceof Double;
    }

    private static KeyframeChannel<Double> findDoubleChannel(Replay replay, String id)
    {
        if (id == null) return null;
        for (KeyframeChannel<Double> kc : java.util.Arrays.asList(replay.keyframes.x, replay.keyframes.y, replay.keyframes.z, replay.keyframes.yaw))
        {
            if (id.equals(kc.getId())) return kc;
        }
        for (KeyframeChannel<?> kc : replay.keyframes.getChannels())
        {
            if (id.equals(kc.getId()) && kc instanceof KeyframeChannel && isDoubleChannel(kc))
            {
                return (KeyframeChannel<Double>) kc;
            }
        }
        return null;
    }

    private static void aeSetCharType(UIFilmPanel panel, String type)
    {
        Film film = panel.getData();
        if (film == null || actionEditorReplay < 0 || actionEditorReplay >= film.replays.getList().size()) return;
        String t = "action".equals(type) ? "action" : "keyframe";
        BaseValue.edit(film, f -> film.replays.getList().get(actionEditorReplay).characterType.set(t));
        actionEditorLeftMode = "action";
        actionEditorSelected = -1;
        actionEditorSelectedChannel = null;
        refreshHtml();
    }

    private static void aeCreateAction(UIFilmPanel panel, int presetIndex)
    {
        Film film = panel.getData();
        int ri = editorReplayIndex();
        if (film == null || ri < 0 || ri >= film.replays.getList().size()) return;
        Replay replay = film.replays.getList().get(ri);
        String[][] presets = {
            {"走路", "locomotion", "walk"},
            {"奔跑", "locomotion", "run"},
            {"空闲", "locomotion", "idle"},
            {"攻击", "attack", null},
            {"挥击", "swipe", null},
            {"破坏方块", "break_block", null},
            {"放置方块", "place_block", null},
            {"钓鱼", "use_item", "fishing_rod"},
            {"聊天", "chat", null},
            {"命令", "command", null},
            {"丢物品", "drop_item", null},
            {"脚本动作", "script", null}
        };
        if (presetIndex < 0 || presetIndex >= presets.length) return;
        if (!"action".equals(replay.characterType.get()))
        {
            MCEFUI.injectScript("toast('关键帧角色不支持动作，请先设为动作角色', true)");
            return;
        }
        String[] p = presets[presetIndex];
        BaseValue.edit(film, f ->
        {
            Clip c = BBSMod.getFactoryActionClips().create(Link.bbs(p[1]));
            if (c instanceof ActionClip ac)
            {
                ac.title.set(p[0]);
                ac.duration.set(20);
                if (c instanceof LocomotionActionClip loc && p[2] != null) loc.mode.set(p[2]);
                if (c instanceof ItemActionClip item && p[2] != null) item.itemStack.set(p[2].equals("fishing_rod") ? new ItemStack(Items.FISHING_ROD) : ItemStack.EMPTY);
                replay.actions.addClip(ac);
                actionEditorSelected = replay.actions.get().size() - 1;
            }
        });
        refreshHtml();
    }

    private static void aeDeleteAction(UIFilmPanel panel, int ai)
    {
        Film film = panel.getData();
        int ri = editorReplayIndex();
        if (film == null || ri < 0 || ri >= film.replays.getList().size()) return;
        Replay replay = film.replays.getList().get(ri);
        Clip c = replay.actions.get(ai);
        if (c == null) return;
        BaseValue.edit(film, f -> replay.actions.remove(c));
        int size = replay.actions.get().size();
        actionEditorSelected = size <= 0 ? -1 : Math.min(actionEditorSelected, size - 1);
        refreshHtml();
    }

    /* ============ 动作编辑器：聚焦角色动作实时预览 ============
     * 驱动聚焦角色（Replay）已生成的 ActorEntity，按 tick 应用其真实动作
     * （replay.applyActions，与 ActionPlayer 生产路径一致）。预览在集成服务器线程上
     * 执行，attack / command / script 等动作得到真实执行；不另起 ActionPlayer，复用
     * spawnReplayActors 已生成的可见 ActorEntity，避免重复生成实体。
     * 实体 id、film、replay 仅在起点（客户端线程）读取一次并缓存，daemon 线程不再触碰
     * 客户端集合，仅通过 world.getEntity 在服务端线程取实体，规避并发读写。 */

    private static Replay aePreviewResolveReplay(UIFilmPanel panel)
    {
        Film film = panel == null ? null : panel.getData();
        if (film == null) return null;
        int ri = editorReplayIndex();
        if (ri < 0 || ri >= film.replays.getList().size()) return null;
        Replay replay = film.replays.getList().get(ri);
        if (!"action".equals(replay.characterType.get())) return null;
        return replay;
    }

    private static int aePreviewComputeDuration(Replay replay)
    {
        return Math.max(1, replay.actions.calculateDuration());
    }

    private static void aePreviewPushTick(int tick, int duration, boolean playing)
    {
        MCEFUI.injectScript("window.__aePreview={tick:" + tick + ",duration:" + duration + ",playing:" + playing + "};updateAePlayhead();");
    }

    private static void aePreviewApplyAt(int tick)
    {
        /* 无世界 / 无实体：形态渲染在 PiP 画布的每帧回调里完成，这里只记录当前 tick。 */
        aePreviewTick = tick;
    }

    private static void aePreviewStart(UIFilmPanel panel)
    {
        Replay replay = aePreviewResolveReplay(panel);
        if (replay == null)
        {
            MCEFUI.injectScript("toast('请先选中一个动作角色再预览', true)");
            return;
        }
        /* 无世界 / 无实体：直接用 StubEntity 承载 morph，由 PiP 独立画布渲染
           （见 aePreviewSubmitPip / aePreviewRenderInPip）。不需要进世界、不需要生成 ActorEntity。 */
        aePreviewPanel = panel;
        aePreviewFilm = panel.getData();
        aePreviewReplayRef = replay;
        aePreviewEntityId = -1;
        aePreviewDuration = Math.max(1, aePreviewComputeDuration(replay));
        aePreviewTick = 0;
        aePreviewPlaying = true;
        aePreviewStub = new StubEntity();
        aePreviewStub.setForm(replay.form.get());
        aePreviewEnsureOrbit();
        if (aePreviewThread == null || !aePreviewThread.isAlive())
        {
            aePreviewThread = new Thread(EditorBridge::aePreviewLoop, "bbs-ae-preview");
            aePreviewThread.setDaemon(true);
            aePreviewThread.start();
        }
        aePreviewPushTick(0, aePreviewDuration, true);
    }

    private static void aePreviewLoop()
    {
        while (aePreviewPlaying)
        {
            if (aePreviewReplayRef == null)
            {
                aePreviewPlaying = false;
                break;
            }
            final int t = aePreviewTick;
            final int dur = aePreviewDuration;
            aePreviewPushTick(t, dur, true);
            try
            {
                Thread.sleep(50);
            }
            catch (InterruptedException ie)
            {
                Thread.currentThread().interrupt();
                break;
            }
            aePreviewTick++;
            if (aePreviewTick > dur) aePreviewTick = 0;
        }
        if (aePreviewPanel != null) aePreviewPushTick(aePreviewTick, aePreviewDuration, false);
    }

    private static void aePreviewStop(UIFilmPanel panel)
    {
        aePreviewPlaying = false;
        aePreviewCameraDisable();
        if (aePreviewThread != null)
        {
            try
            {
                aePreviewThread.join(300);
            }
            catch (InterruptedException ie)
            {
                Thread.currentThread().interrupt();
            }
            aePreviewThread = null;
        }
        aePreviewStub = null;
        aePreviewPushTick(aePreviewTick, aePreviewDuration, false);
    }

    private static void aePreviewToStart(UIFilmPanel panel)
    {
        aePreviewTick = 0;
        aePreviewApplyAt(0);
        aePreviewPushTick(0, aePreviewDuration, aePreviewPlaying);
    }

    private static void aePreviewScrub(UIFilmPanel panel, int tick)
    {
        aePreviewTick = Math.max(0, Math.min(tick, aePreviewDuration));
        aePreviewApplyAt(aePreviewTick);
        aePreviewPushTick(aePreviewTick, aePreviewDuration, aePreviewPlaying);
    }

    /** 动作预览是否正在播放（供 MCEFUI 判断是否跳过世界截图预览）。 */
    public static boolean aePreviewActive()
    {
        return aePreviewPlaying && aePreviewStub != null;
    }

    /** 在 GUI 提取阶段把动作预览形态提交为 PiP 独立画布（无世界、无实体）。
     *  由 MCEFUI.renderBrowser 在浏览器 blit 之后调用，使 3D 画面盖在浏览器之上。 */
    public static void aePreviewSubmitPip(GuiGraphicsExtractor extractor, int width, int height)
    {
        if (!aePreviewActive() || aePreviewReplayRef == null || aePreviewFilm == null || aePreviewOrbit == null || !vpValid)
        {
            return;
        }
        if (vpW <= 0 || vpH <= 0)
        {
            return;
        }
        final int bx0 = vpX;
        final int by0 = vpY;
        final int bx1 = vpX + vpW;
        final int by1 = vpY + vpH;
        extractor.guiRenderState.addPicturesInPictureState(new UIModelPipRenderState(
            (poseStack, collector) -> aePreviewRenderInPip(poseStack, collector),
            bx0, by0, bx1, by1, null
        ));
    }

    /** PiP 画布回调：每帧把当前 tick 的形态渲染进视口矩形（无世界、无实体）。 */
    private static void aePreviewRenderInPip(PoseStack stack, SubmitNodeCollector collector)
    {
        StubEntity stub = aePreviewStub;
        Replay replay = aePreviewReplayRef;
        Film film = aePreviewFilm;
        OrbitCamera orbit = aePreviewOrbit;
        if (stub == null || replay == null || film == null || orbit == null || !vpValid)
        {
            return;
        }
        /* 按当前 tick 应用 morph（基础形态 + 材质/换形切片 + 关键帧姿态），与生产路径一致。 */
        stub.setForm(replay.form.get());
        replay.applyClientActions(aePreviewTick, stub, film);
        replay.keyframes.apply(aePreviewTick, stub);
        Form form = stub.getForm();
        if (form == null)
        {
            return;
        }
        float unitsHeight = vpH / 16F;
        float dist = Math.max((float) orbit.speed.getValue(), 0.1F);
        float zoom = unitsHeight / (2F * dist * (float) Math.tan(orbit.fov / 2D));
        /* 由 OrbitCamera 的环绕焦点 + 距离推算眼睛位置（与 OrbitCamera.rotateVector 一致）。 */
        org.joml.Matrix3f m = new org.joml.Matrix3f();
        m.rotateY((float) (Math.PI - orbit.rotation.y));
        m.rotateX(orbit.rotation.x);
        org.joml.Vector3f back = new org.joml.Vector3f(0, 0, -dist);
        m.transform(back);
        org.joml.Vector3d eye = new org.joml.Vector3d(orbit.position.x + back.x, orbit.position.y + back.y, orbit.position.z + back.z);
        Camera cam = new Camera();
        cam.position.set(eye.x, eye.y, eye.z);
        cam.rotation.set(orbit.rotation.x, orbit.rotation.y, orbit.rotation.z);
        cam.fov = orbit.fov;
        cam.updateView();
        stack.pushPose();
        stack.translate(0F, -unitsHeight / 2F, 0F);
        stack.scale(zoom, -zoom, zoom);
        PoseStackUtils.multiply(stack, cam.view);
        stack.translate(-eye.x, -eye.y - 0.5F, -eye.z);
        PipGeometry.setCollector(collector);
        try
        {
            FormUtilsClient.render(form, new FormRenderingContext()
                .set(FormRenderType.ENTITY, stub, stack, 0xF000F0, 0, 1.0F)
                .modelRenderer()
                .camera(cam));
        }
        finally
        {
            PipGeometry.setCollector(null);
        }
        stack.popPose();
    }

    /* ---------- 预览时拖动 3D 视口旋转/缩放相机 ---------- */

    /** 指针是否落在 #mainViewport 矩形内（浏览器全屏坐标，与鼠标事件同坐标系）。 */
    private static boolean aePreviewInViewport(double x, double y)
    {
        return vpValid && x >= vpX && x <= vpX + vpW && y >= vpY && y <= vpY + vpH;
    }

    /** 确保轨道相机已创建并挂入 cameraController（从当前游戏相机视角起步，
     *  避免跳动）。仅在预览播放且指针位于视口内时由输入线程调用。 */
    private static void aePreviewEnsureOrbit()
    {
        if (aePreviewOrbit == null)
        {
            /* 以角色中心（约 y=1）为环绕焦点，初始距离 5、3/4 视角；无需 MC 玩家或世界。 */
            aePreviewOrbit = new OrbitCamera();
            aePreviewOrbit.position.set(0, 1, 0);
            aePreviewOrbit.rotation.set(0.2F, 0.6F, 0F);
            aePreviewOrbit.fov = MathUtils.toRad(60F);
            aePreviewOrbit.speed.setX(5);
        }
        if (aePreviewOrbitCtrl == null)
        {
            aePreviewOrbitCtrl = new OrbitCameraController(aePreviewOrbit, 1000);
            BBSModClient.getCameraController().add(aePreviewOrbitCtrl);
        }
    }

    /** 在 3D 视口内按下左键：开始轨道拖拽（旋转），吞掉事件不让 HTML 收到。
     *  动作编辑器预览激活时归它，否则归主预览本地相机（无世界也能拖）。 */
    public static boolean aePreviewCameraStart(double x, double y)
    {
        if (!mainPreviewCameraUsable(x, y))
        {
            return false;
        }

        if (aePreviewPlaying)
        {
            aePreviewEnsureOrbit();

            if (aePreviewOrbit == null)
            {
                return false;
            }

            aePreviewOrbit.start((int) x, (int) y);

            return true;
        }

        /* 网页 WebGL 渲染器接管时，视口拖拽归页面相机，Java 不吞事件。 */
        if (webglPreviewActive)
        {
            return false;
        }

        previewEnsureOrbit();
        previewOrbit.start((int) x, (int) y);

        return true;
    }

    /** 拖拽中：旋转轨道相机，吞掉事件。 */
    public static boolean aePreviewCameraDrag(double x, double y)
    {
        if (aePreviewOrbit == null || !aePreviewOrbit.isDragging()) return false;
        aePreviewOrbit.drag((int) x, (int) y);
        return true;
    }

    /** 松开左键：结束拖拽。 */
    public static boolean aePreviewCameraEnd()
    {
        if (aePreviewOrbit == null || !aePreviewOrbit.isDragging()) return false;
        aePreviewOrbit.release();
        return true;
    }

    /** 在 3D 视口内滚轮：沿视线方向推拉（dolly），吞掉事件。动作编辑器
     *  预览激活时归它，否则归主预览本地相机。 */
    public static boolean aePreviewCameraScroll(double x, double y, double delta)
    {
        if (!mainPreviewCameraUsable(x, y))
        {
            return false;
        }

        OrbitCamera orbit;

        if (aePreviewPlaying)
        {
            aePreviewEnsureOrbit();
            orbit = aePreviewOrbit;
        }
        else if (webglPreviewActive)
        {
            /* 网页渲染器接管：滚轮归页面相机。 */
            return false;
        }
        else
        {
            previewEnsureOrbit();
            orbit = previewOrbit;
        }

        if (orbit == null)
        {
            return false;
        }

        org.joml.Vector3f look = orbit.getLook();
        float k = (float) (delta * 0.15F);
        orbit.position.add(look.x * k, look.y * k, look.z * k);

        return true;
    }

    /** 停止预览时移除轨道相机控制器，交还游戏相机。 */
    private static void aePreviewCameraDisable()
    {
        if (aePreviewOrbitCtrl != null)
        {
            BBSModClient.getCameraController().remove(aePreviewOrbitCtrl);
            aePreviewOrbitCtrl = null;
        }
        if (aePreviewOrbit != null)
        {
            aePreviewOrbit.release();
            aePreviewOrbit = null;
        }
    }

    /* ---------- 主预览：无世界本地渲染（PiP，对标原版内嵌预览） ----------
     *
     * 泠沨定稿：编辑器预览**不进世界**。主预览区直接把当前 film 的所有角色
     * （form + keyframes + actions @ cursor）用轨道相机渲染进 #mainViewport
     * 矩形——与动作编辑器 PiP（aePreviewSubmitPip）同一条渲染管线，只是
     * 多角色 + 时间源改为面板 cursor。选中场景/序列不再触发 openWorld，
     * bbs_preview 复制世界/LoadingOverlay/HUD 强移链路仅保留给手动进世界。 */

    /** Per-replay stub entities for the main preview, keyed by replay index.
     *  Only touched from the PiP render callback (render thread). */
    private static final java.util.Map<Integer, StubEntity> previewStubs = new java.util.HashMap<>();

    /** Main-preview orbit camera (drag/scroll to look around). Pure data -
     *  no game camera controller involved, the PiP callback builds its own
     *  Camera from it. */
    private static OrbitCamera previewOrbit = null;

    /** Local playback state for the main preview (independent from the
     *  world-bound UIFilmController runner). */
    private static volatile boolean previewPlaying = false;
    private static Thread previewThread = null;

    /** True once the page's WebGL preview renderer has models to show. The
     *  PiP submission yields to it (no double rendering) and viewport drag
     *  events are routed to the page camera instead of the Java orbit. */
    private static volatile boolean webglPreviewActive = false;

    /** True when the big viewport can be filled with the local (no-world)
     *  film preview. Exposed to the HTML so placeholders/state rows can
     *  switch to the "local preview" semantics. */
    public static boolean isLocalPreviewActive()
    {
        return true;
    }

    /** Local playback is running (drives the play/pause button + camera
     *  drag availability while no action-editor preview takes precedence). */
    public static boolean isPreviewPlaybackRunning()
    {
        return previewPlaying;
    }

    /** Timeline length for local playback: the longest replay action track.
     *  (Camera-clips timing is not part of the local preview yet.) */
    private static int previewComputeDuration(UIFilmPanel panel)
    {
        Film film = panel.getData();
        int duration = 1;

        if (film != null)
        {
            for (Replay r : film.replays.getList())
            {
                duration = Math.max(duration, r.actions.calculateDuration());
            }
        }

        return duration;
    }

    /** Toggle local playback of the main preview. Advances the panel cursor
     *  (runner.ticks) on a background thread so the timeline playhead and
     *  every scrub-linked view stay in sync with zero extra plumbing. */
    private static void previewTogglePlay(UIFilmPanel panel)
    {
        if (previewPlaying)
        {
            previewPlaying = false;

            if (previewThread != null)
            {
                try
                {
                    previewThread.join(300);
                }
                catch (InterruptedException ie)
                {
                    Thread.currentThread().interrupt();
                }

                previewThread = null;
            }
        }
        else
        {
            previewPlaying = true;
            previewThread = new Thread(() -> previewLoop(panel), "bbs-preview");
            previewThread.setDaemon(true);
            previewThread.start();
        }

        patchRunning(previewPlaying);
    }

    /** Local playback loop: tick the panel cursor at 20 Hz. setCursor only
     *  assigns runner.ticks + sends a lightweight SEEK, so this is safe off
     *  the render thread (the aePreview loop injects scripts the same way). */
    private static void previewLoop(UIFilmPanel panel)
    {
        while (previewPlaying)
        {
            try
            {
                Thread.sleep(50);
            }
            catch (InterruptedException ie)
            {
                Thread.currentThread().interrupt();
                break;
            }

            int duration = previewComputeDuration(panel);
            int cursor = panel.getCursor() + 1;

            if (cursor > duration)
            {
                cursor = 0;
            }

            panel.setCursor(cursor);
            MCEFUI.injectScript("window.bbsState.cursor=" + cursor + ";if(window.bbsState&&typeof renderTimeline==='function')renderTimeline(window.bbsState);");
        }
    }

    /** Ensure the main-preview orbit camera exists (focus near the origin,
     *  3/4 view). Data-only: never touches the game camera controller. */
    private static void previewEnsureOrbit()
    {
        if (previewOrbit == null)
        {
            previewOrbit = new OrbitCamera();
            previewOrbit.position.set(0, 1, 0);
            previewOrbit.rotation.set(0.2F, 0.6F, 0F);
            previewOrbit.fov = MathUtils.toRad(60F);
            previewOrbit.speed.setX(6);
        }
    }

    /** Submit the main-preview PiP canvas (all film characters rendered at
     *  the panel cursor). Called from MCEFUI.renderBrowser BEFORE the action
     *  editor's PiP so the modal preview wins when both are active. The menu
     *  is the active dashboard panel - the film panel is resolved from it. */
    public static void mainPreviewSubmitPip(GuiGraphicsExtractor extractor, UIBaseMenu menu)
    {
        /* 网页 WebGL 渲染器已接管主预览时让位，避免同一模型双份渲染。 */
        if (webglPreviewActive)
        {
            return;
        }

        if (!(menu instanceof UIDashboard) || !vpValid || vpW <= 0 || vpH <= 0)
        {
            return;
        }

        UIFilmPanel panel = ((UIDashboard) menu).getPanel(UIFilmPanel.class);
        Film film = panel == null ? null : panel.getData();

        if (film == null || film.replays.getList().isEmpty())
        {
            return;
        }

        extractor.guiRenderState.addPicturesInPictureState(new UIModelPipRenderState(
            (poseStack, collector) -> renderPreviewInPip(poseStack, collector, panel),
            vpX, vpY, vpX + vpW, vpY + vpH, null
        ));
    }

    /** PiP callback: render every enabled replay at the current cursor tick.
     *  Each stub is positioned by its own keyframes (position channels write
     *  into the stub via IEntity.setPosition), so the scene is a real multi-
     *  character composition - not one model pinned to the origin. */
    private static void renderPreviewInPip(PoseStack stack, SubmitNodeCollector collector, UIFilmPanel panel)
    {
        Film film = panel.getData();

        if (film == null)
        {
            return;
        }

        List<Replay> replays = film.replays.getList();

        if (replays.isEmpty())
        {
            return;
        }

        if (previewStubs.size() > replays.size())
        {
            previewStubs.clear();
        }

        int tick = panel.getCursor();
        previewEnsureOrbit();
        OrbitCamera orbit = previewOrbit;

        /* Same camera math as aePreviewRenderInPip (proven in-game). */
        float unitsHeight = vpH / 16F;
        float dist = Math.max((float) orbit.speed.getValue(), 0.1F);
        float zoom = unitsHeight / (2F * dist * (float) Math.tan(orbit.fov / 2D));
        org.joml.Matrix3f m = new org.joml.Matrix3f();

        m.rotateY((float) (Math.PI - orbit.rotation.y));
        m.rotateX(orbit.rotation.x);

        org.joml.Vector3f back = new org.joml.Vector3f(0, 0, -dist);

        m.transform(back);

        org.joml.Vector3d eye = new org.joml.Vector3d(orbit.position.x + back.x, orbit.position.y + back.y, orbit.position.z + back.z);
        Camera cam = new Camera();

        cam.position.set(eye.x, eye.y, eye.z);
        cam.rotation.set(orbit.rotation.x, orbit.rotation.y, orbit.rotation.z);
        cam.fov = orbit.fov;
        cam.updateView();

        stack.pushPose();
        stack.translate(0F, -unitsHeight / 2F, 0F);
        stack.scale(zoom, -zoom, zoom);
        PoseStackUtils.multiply(stack, cam.view);
        stack.translate(-eye.x, -eye.y - 0.5F, -eye.z);

        PipGeometry.setCollector(collector);

        try
        {
            for (int i = 0; i < replays.size(); i++)
            {
                Replay replay = replays.get(i);

                if (!replay.enabled.get())
                {
                    continue;
                }

                StubEntity stub = previewStubs.computeIfAbsent(i, k -> new StubEntity());

                stub.setForm(replay.form.get());
                replay.applyClientActions(tick, stub, film);
                replay.keyframes.apply(tick, stub);

                Form form = stub.getForm();

                if (form == null)
                {
                    continue;
                }

                stack.pushPose();
                stack.translate((float) stub.getX(), (float) stub.getY(), (float) stub.getZ());
                FormUtilsClient.render(form, new FormRenderingContext()
                    .set(FormRenderType.ENTITY, stub, stack, 0xF000F0, 0, 1.0F)
                    .modelRenderer()
                    .camera(cam));
                stack.popPose();
            }

            /* 动作方块层：放置/破坏方块动作的虚拟方块（无世界，按时间轴模拟）。 */
            renderPreviewBlocks(stack, collector, film, tick);
        }
        finally
        {
            PipGeometry.setCollector(null);
            stack.popPose();
        }
    }

    /** Lazily created block model resolver (thread-confined to the PiP
     *  render callback, like {@code previewStubs}). */
    private static BlockModelResolver previewBlockResolver = null;

    /** A virtual block shown in the local preview: its state plus the break
     *  progress stage currently visible (-1 = intact). */
    private record PreviewBlock(net.minecraft.world.level.block.state.BlockState state, int breaking)
    {
    }

    /** Simulate the block action clips of the film up to {@code tick}:
     *  place clips put their state (AIR clears), break clips show the
     *  configured destruction stage while active and remove the block once
     *  they end. Same-position clips apply in timeline order. */
    private static Map<Long, PreviewBlock> previewCollectBlocks(Film film, int tick)
    {
        Map<Long, BlockState> placed = new LinkedHashMap<>();
        Map<Long, Integer> breaking = new LinkedHashMap<>();
        List<BlockActionClip> clips = new ArrayList<>();

        for (Replay r : film.replays.getList())
        {
            for (Clip c : r.actions.get())
            {
                if (c instanceof BlockActionClip block)
                {
                    clips.add(block);
                }
            }
        }

        clips.sort(Comparator.comparingInt(c -> c.tick.get()));

        for (BlockActionClip clip : clips)
        {
            int start = clip.tick.get();
            int end = start + clip.duration.get();
            long key = BlockPos.asLong(clip.x.get(), clip.y.get(), clip.z.get());

            if (tick < start)
            {
                continue;
            }

            if (clip instanceof PlaceBlockActionClip place)
            {
                if (place.state.get().getBlock() == Blocks.AIR)
                {
                    placed.remove(key);
                    breaking.remove(key);
                }
                else
                {
                    placed.put(key, place.state.get());
                    breaking.remove(key);
                }
            }
            else if (clip instanceof BreakBlockActionClip brk)
            {
                if (tick < end && placed.containsKey(key))
                {
                    breaking.put(key, brk.progress.get());
                }
                else if (tick >= end)
                {
                    placed.remove(key);
                    breaking.remove(key);
                }
            }
        }

        Map<Long, PreviewBlock> result = new LinkedHashMap<>();

        for (Map.Entry<Long, BlockState> e : placed.entrySet())
        {
            Integer stage = breaking.get(e.getKey());

            result.put(e.getKey(), new PreviewBlock(e.getValue(), stage == null ? -1 : stage));
        }

        return result;
    }

    /** Submit the virtual block layer into the PiP canvas. Uses the vanilla
     *  26.1+ block model pipeline (BlockModelResolver -> BlockModelRenderState),
     *  so blocks render exactly like block displays - no world required.
     *  Breaking blocks go through submitBreakingBlockModel (crack overlay). */
    private static void renderPreviewBlocks(PoseStack stack, SubmitNodeCollector collector, Film film, int tick)
    {
        Map<Long, PreviewBlock> blocks = previewCollectBlocks(film, tick);

        if (blocks.isEmpty())
        {
            return;
        }

        if (previewBlockResolver == null)
        {
            previewBlockResolver = new BlockModelResolver(Minecraft.getInstance().getModelManager());
        }

        for (Map.Entry<Long, PreviewBlock> e : blocks.entrySet())
        {
            PreviewBlock block = e.getValue();
            int x = BlockPos.getX(e.getKey());
            int y = BlockPos.getY(e.getKey());
            int z = BlockPos.getZ(e.getKey());

            stack.pushPose();
            stack.translate(x, y, z);

            try
            {
                BlockModelRenderState renderState = new BlockModelRenderState();

                previewBlockResolver.update(renderState, block.state(), BlockDisplayContext.create());

                if (block.breaking() < 0)
                {
                    renderState.submit(stack, collector, 0xF000F0, 0, 0);
                }
                else
                {
                    List<BlockStateModelPart> parts = renderState.setupModel(new org.joml.Matrix4f(), false);

                    if (!parts.isEmpty())
                    {
                        collector.submitBreakingBlockModel(stack, parts, block.breaking());
                    }
                }
            }
            catch (Throwable t)
            {
                BBSMod.LOGGER.error("[EditorBridge] preview block render failed", t);
            }
            finally
            {
                stack.popPose();
            }
        }
    }

    /** True when the pointer is inside the big viewport and the editor page
     *  can accept camera drags (no world required - this is the local
     *  preview's own orbit camera). */
    private static boolean mainPreviewCameraUsable(double x, double y)
    {
        return vpValid && x >= vpX && x <= vpX + vpW && y >= vpY && y <= vpY + vpH;
    }

    /* ---------- 网页 WebGL 预览：模型资产导出（泠沨定稿：预览用网页渲染，
     *  Java 只当资产服务器——模型 mesh/纹理推给页面，Chromium WebGL 绘制，
     *  不依赖 MC 渲染 API。过渡期与 PiP 渲染并存。） ---------- */

    /** Export every ModelForm replay as a flat quad mesh (positions + UVs,
     *  baked in model space by ModelCube.generateQuads) plus the texture as a
     *  base64 data URL, then push it to the page. The page's WebGL renderer
     *  owns the camera and the draw loop from there. */
    private static void pushWebglModels(UIFilmPanel panel)
    {
        Film film = panel.getData();
        JsonArray models = new JsonArray();

        if (film != null)
        {
            int ri = 0;

            for (Replay r : film.replays.getList())
            {
                if (r.form.get() instanceof ModelForm mf)
                {
                    ModelInstance instance = BBSModClient.getModels().getModel(mf.model.get());

                    if (instance != null && instance.model instanceof Model model)
                    {
                        JsonObject m = new JsonObject();

                        m.addProperty("replay", ri);
                        m.addProperty("label", r.getName());
                        m.addProperty("tw", model.textureWidth);
                        m.addProperty("th", model.textureHeight);
                        m.addProperty("texture", textureDataUrl(mf.texture.get() == null ? instance.texture : mf.texture.get()));

                        JsonArray quads = new JsonArray();

                        for (ModelGroup group : model.getOrderedGroups())
                        {
                            if (!group.visible)
                            {
                                continue;
                            }

                            for (ModelCube cube : group.cubes)
                            {
                                for (ModelQuad quad : cube.quads)
                                {
                                    for (ModelVertex vertex : quad.vertices)
                                    {
                                        quads.add(vertex.vertex.x);
                                        quads.add(vertex.vertex.y);
                                        quads.add(vertex.vertex.z);
                                        quads.add(vertex.uv.x);
                                        quads.add(vertex.uv.y);
                                    }
                                }
                            }
                        }

                        m.add("quads", quads);
                        models.add(m);
                    }
                }

                ri++;
            }
        }

        JsonObject root = new JsonObject();

        root.add("models", models);
        MCEFUI.injectScript("window.bbsGlSetModels && window.bbsGlSetModels(" + root + ");");
    }

    /** 把环境推给页面：时间(来自播放头 tick)、雾色、可选光影包、可用生物列表，
     *  并注入已注册的模组插件 JS（模组借此拿到"大接口"改写渲染）。 */
    private static void pushWebglEnv(UIFilmPanel panel)
    {
        JsonObject env = new JsonObject();

        int cursor = panel.getCursor();
        float time = ((cursor % 24000) / 24000.0f); // 0..1, 0.5 = 正午
        // 用户若手动拖动过时间滑块，则保留其覆盖值，否则跟随时间轴游标
        if (WEBGL_LAST_ENV.has("time")) time = WEBGL_LAST_ENV.get("time").getAsFloat();
        env.addProperty("time", time);

        // 还原用户此前在面板里改过的渲染偏好（太阳/环境光/雾/光影包/生物转发等）
        for (String k : new String[]{"sun", "amb", "fog", "fogColor", "activePack", "pack",
                "creatureIndex", "creatureScale", "creatureRot", "creatureTint", "creatureTintColor",
                "vign", "tone", "bloom"})
        {
            if (WEBGL_LAST_ENV.has(k)) env.add(k, WEBGL_LAST_ENV.get(k));
        }

        JsonArray fog = new JsonArray();
        fog.add(0.6); fog.add(0.72); fog.add(0.85);
        env.add("fogColor", fog);

        JsonArray packs = new JsonArray();
        packs.add(webglPack("vanilla", "原版 Vanilla"));
        packs.add(webglPack("golden", "黄金时刻"));
        packs.add(webglPack("night", "夜晚"));
        env.add("packs", packs);
        env.addProperty("activePack", "vanilla");

        JsonArray creatures = new JsonArray();
        Film film = panel.getData();
        if (film != null)
        {
            int ri = 0;
            for (Replay r : film.replays.getList())
            {
                if (r.form.get() instanceof ModelForm)
                {
                    JsonObject c = new JsonObject();
                    c.addProperty("name", r.getName());
                    c.addProperty("index", ri);
                    creatures.add(c);
                }
                ri++;
            }
        }
        env.add("creatures", creatures);

        MCEFUI.injectScript("window.bbsGlSetEnv && window.bbsGlSetEnv(" + env + ");");

        String pjs = getWebglPluginJS();
        if (!pjs.isEmpty())
        {
            MCEFUI.injectScript(pjs);
        }
    }

    /** 把选中的生物(角色)模型作为可染色/缩放的额外模型转发到页面。 */
    private static void pushWebglCreature(UIFilmPanel panel, int index)
    {
        if (index < 0)
        {
            MCEFUI.injectScript("window.BBS._extra=[];");
            return;
        }

        Film film = panel.getData();
        if (film == null || index >= film.replays.getList().size())
        {
            MCEFUI.injectScript("window.BBS._extra=[];");
            return;
        }

        Replay r = film.replays.getList().get(index);
        if (!(r.form.get() instanceof ModelForm mf))
        {
            MCEFUI.injectScript("window.BBS._extra=[];");
            return;
        }

        ModelInstance instance = BBSModClient.getModels().getModel(mf.model.get());
        if (instance == null || !(instance.model instanceof Model model))
        {
            MCEFUI.injectScript("window.BBS._extra=[];");
            return;
        }

        JsonObject m = new JsonObject();
        m.addProperty("kind", "creature");
        m.addProperty("texture", textureDataUrl(mf.texture.get() == null ? instance.texture : mf.texture.get()));

        JsonArray quads = new JsonArray();
        for (ModelGroup group : model.getOrderedGroups())
        {
            if (!group.visible) continue;
            for (ModelCube cube : group.cubes)
            {
                for (ModelQuad quad : cube.quads)
                {
                    for (ModelVertex vertex : quad.vertices)
                    {
                        quads.add(vertex.vertex.x);
                        quads.add(vertex.vertex.y);
                        quads.add(vertex.vertex.z);
                        quads.add(vertex.uv.x);
                        quads.add(vertex.uv.y);
                    }
                }
            }
        }
        m.add("quads", quads);

        MCEFUI.injectScript("window.BBS._extra=[];window.BBS.addModel && window.BBS.addModel(" + m + ");");
    }

    /** 读取当前场景绑定的世界(Scene.background)地形，生成高度场地形网格推给页面。
     *  纯解析 .mca 区域文件 + 区块 NBT（1.18+ Anvil：sections[].block_states.palette/data），
     *  不进世界、不依赖 RegionFile 的易变 API。整段包在 try/catch：任何失败都降级发空世界，绝不崩游戏。 */
    private static void pushWebglWorld(UIFilmPanel panel)
    {
        try
        {
            Scene scene = SceneManager.get() == null ? null : SceneManager.get().getCurrent();
            String bg = scene == null ? null : scene.background;
            if (bg == null || bg.isEmpty())
            {
                MCEFUI.injectScript("window.bbsGlSetWorld && window.bbsGlSetWorld([]);");
                return;
            }

            java.nio.file.Path regionDir = Minecraft.getInstance().getLevelSource().getBaseDir().resolve(bg).resolve("region");
            if (!java.nio.file.Files.isDirectory(regionDir))
            {
                MCEFUI.injectScript("window.bbsGlSetWorld && window.bbsGlSetWorld([]);");
                return;
            }

            final float HSCALE = 0.08f, VSCALE = 0.06f, CELL = 0.08f, SEA = 64f, VBASE = -1.0f;
            final int RADIUS = 4; // 绝对区块半径（块坐标 ±RADIUS*16）

            JsonArray quads = new JsonArray();

            java.util.List<java.nio.file.Path> files = new java.util.ArrayList<>();
            try (java.util.stream.Stream<java.nio.file.Path> s = java.nio.file.Files.list(regionDir))
            {
                s.filter(p -> p.getFileName() != null && p.getFileName().toString().endsWith(".mca")).forEach(files::add);
            }

            for (java.nio.file.Path mca : files)
            {
                String name = mca.getFileName().toString();
                String[] parts = name.split("\\.");
                if (parts.length < 3) continue;
                int RX, RZ;
                try { RX = Integer.parseInt(parts[1]); RZ = Integer.parseInt(parts[2]); }
                catch (NumberFormatException e) { continue; }

                byte[] bytes = java.nio.file.Files.readAllBytes(mca);
                if (bytes.length < 8192) continue;

                for (int slot = 0; slot < 1024; slot++)
                {
                    int off = (slot * 4);
                    int offset = ((bytes[off] & 0xFF) << 16) | ((bytes[off + 1] & 0xFF) << 8) | (bytes[off + 2] & 0xFF);
                    if (offset == 0) continue;

                    int absCx = RX * 32 + (slot % 32);
                    int absCz = RZ * 32 + (slot / 32);
                    if (Math.abs(absCx) > RADIUS || Math.abs(absCz) > RADIUS) continue;

                    int dataStart = offset * 4096;
                    if (dataStart + 5 >= bytes.length) continue;
                    int len = ((bytes[dataStart] & 0xFF) << 24) | ((bytes[dataStart + 1] & 0xFF) << 16)
                            | ((bytes[dataStart + 2] & 0xFF) << 8) | (bytes[dataStart + 3] & 0xFF);
                    if (len <= 0 || dataStart + 5 + len > bytes.length) continue;

                    byte[] chunkBytes = java.util.Arrays.copyOfRange(bytes, dataStart + 5, dataStart + 5 + len);
                    CompoundTag root;
                    try (java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(chunkBytes))
                    {
                        root = NbtIo.readCompressed(bis, NbtAccounter.unlimitedHeap());
                    }
                    catch (Exception e) { continue; }

                    CompoundTag sectionsRoot = root.contains("sections") ? root
                            : root.getCompound("Level").orElse(null);
                    if (sectionsRoot == null) continue;

                    ListTag sections = sectionsRoot.getList("sections").orElse(null);
                    if (sections == null) continue;

                    // 按 Y 降序排区块分段，便于自顶向下求地表高度
                    java.util.TreeMap<Integer, CompoundTag> byY = new java.util.TreeMap<>(java.util.Collections.reverseOrder());
                    for (int si = 0; si < sections.size(); si++)
                    {
                        CompoundTag sec = sections.getCompound(si).orElse(null);
                        if (sec == null || !sec.contains("block_states")) continue;
                        byY.put((int) (byte) sec.getByte("Y").orElse((byte) 0), sec);
                    }

                    for (int lx = 0; lx < 16; lx++)
                    {
                        for (int lz = 0; lz < 16; lz++)
                        {
                            int h = -1;
                            for (java.util.Map.Entry<Integer, CompoundTag> e : byY.entrySet())
                            {
                                CompoundTag bs = e.getValue().getCompound("block_states").orElse(null);
                                if (bs == null) continue;
                                ListTag palette = bs.getList("palette").orElse(null);
                                if (palette == null) continue;
                                int ps = palette.size();
                                if (ps == 0) continue;
                                long[] data = bs.getLongArray("data").orElse(new long[0]);
                                int bits = ps <= 1 ? 0 : Math.max(4, 32 - Integer.numberOfLeadingZeros(ps - 1));
                                int baseY = e.getKey() * 16;
                                boolean found = false;
                                for (int ly = 15; ly >= 0 && !found; ly--)
                                {
                                    int idx = ((ly & 15) << 8) | ((lz & 15) << 4) | (lx & 15);
                                    int p = decodePalette(data, bits, idx);
                                    CompoundTag pm = palette.getCompound(p).orElse(null);
                                    String nm = pm == null ? "" : pm.getString("Name").orElse("");
                                    if (!isAir(nm))
                                    {
                                        h = baseY + ly + 1;
                                        found = true;
                                    }
                                }
                                if (found) break;
                            }
                            if (h < 0) continue;

                            float wx = (absCx * 16 + lx) * HSCALE;
                            float wz = (absCz * 16 + lz) * HSCALE;
                            float hy = (h - SEA) * VSCALE + VBASE;
                            addQuad(quads, wx, hy, wz, CELL);
                        }
                    }
                }
            }

            JsonObject entry = new JsonObject();
            entry.add("quads", quads);
            JsonArray color = new JsonArray();
            color.add(0.42f); color.add(0.55f); color.add(0.32f);
            entry.add("color", color);
            JsonArray pos = new JsonArray();
            pos.add(0); pos.add(0); pos.add(0);
            entry.add("pos", pos);
            JsonArray world = new JsonArray();
            world.add(entry);
            MCEFUI.injectScript("window.bbsGlSetWorld && window.bbsGlSetWorld(" + world + ");");
        }
        catch (Throwable t)
        {
            BBSMod.LOGGER.error("[EditorBridge] pushWebglWorld failed, sending empty world", t);
            try { MCEFUI.injectScript("window.bbsGlSetWorld && window.bbsGlSetWorld([]);"); } catch (Throwable ignored) {}
        }
    }

    private static boolean isAir(String name)
    {
        return "minecraft:air".equals(name) || "minecraft:cave_air".equals(name) || "minecraft:void_air".equals(name);
    }

    private static int decodePalette(long[] data, int bits, int index)
    {
        if (bits == 0) return 0;
        int bitPos = index * bits;
        int longIdx = bitPos / 64;
        int startBit = bitPos % 64;
        long mask = (bits >= 64) ? -1L : ((1L << bits) - 1);
        long val;
        if (startBit + bits <= 64)
        {
            val = (data[longIdx] >>> startBit) & mask;
        }
        else
        {
            int low = 64 - startBit;
            val = (data[longIdx] >>> startBit) & ((1L << low) - 1);
            int rem = bits - low;
            val |= (data[longIdx + 1] & ((1L << rem) - 1)) << low;
        }
        return (int) val;
    }

    private static void addQuad(JsonArray quads, float wx, float h, float wz, float cell)
    {
        // 朝上法线：顶点顺序 (wx,h,wz) -> (wx,h,wz+cell) -> (wx+cell,h,wz+cell) -> (wx+cell,h,wz)
        quads.add(wx);     quads.add(h); quads.add(wz);        quads.add(0f); quads.add(0f);
        quads.add(wx);     quads.add(h); quads.add(wz + cell); quads.add(0f); quads.add(1f);
        quads.add(wx + cell); quads.add(h); quads.add(wz + cell); quads.add(1f); quads.add(1f);
        quads.add(wx + cell); quads.add(h); quads.add(wz);        quads.add(1f); quads.add(0f);
    }

    /** Read the texture behind a Link through the asset provider and encode
     *  it as a PNG data URL for the page. Empty string on any failure (the
     *  page falls back to a flat colour). */
    private static String textureDataUrl(Link tex)
    {
        if (tex == null)
        {
            return "";
        }

        try (java.io.InputStream in = BBSMod.getProvider().getAsset(tex))
        {
            if (in == null)
            {
                return "";
            }

            return "data:image/png;base64," + java.util.Base64.getEncoder().encodeToString(in.readAllBytes());
        }
        catch (Exception e)
        {
            return "";
        }
    }

    /** The replay index whose action-editor state is currently shown, either
     *  because the big modal is open ({@code actionEditorReplay}) or because a
     *  character is focused in the asset-detail panel ({@code focusedCharacterIndex}).
     *  The modal takes precedence; falls back to the focused character. */
    /** Compose the current replay's action-track sub-actions into one
     *  {@link ActionGroup}, replace the loose actions on the track with that
     *  single group, and store a reusable copy in the group library so it can
     *  be bound onto other characters from the dropdown. */
    private static void composeActionGroup(UIFilmPanel panel, JsonObject req)
    {
        Film film = panel.getData();
        int ri = editorReplayIndex();
        if (film == null || ri < 0 || ri >= film.replays.getList().size()) return;
        Replay replay = film.replays.getList().get(ri);
        String name = (req != null && req.has("name") && !req.get("name").isJsonNull()) ? req.get("name").getAsString() : "";
        ActionGroup group = new ActionGroup();
        group.title.set(name.isEmpty() ? ("动作组" + (ActionGroupLibrary.get().get().size() + 1)) : name);
        if (req != null)
        {
            if (req.has("author") && !req.get("author").isJsonNull()) group.author.set(req.get("author").getAsString());
            if (req.has("appliesTo") && !req.get("appliesTo").isJsonNull()) group.appliesTo.set(req.get("appliesTo").getAsString());
        }
        BaseValue.edit(film, f ->
        {
            int end = 0;
            List<Clip> current = new ArrayList<>(replay.actions.get());

            for (Clip c : current)
            {
                if (c instanceof ActionClip)
                {
                    Clip copy = c.copy();
                    group.subActions.addClip(copy);
                    end = Math.max(end, copy.tick.get() + copy.duration.get());
                    replay.actions.remove(c);
                }
            }

            group.tick.set(0);
            group.duration.set(Math.max(1, end));
            replay.actions.addClip(group);
        });
        ActionGroupLibrary.addGroup(group.copy());
        refreshHtml();
    }

    /** Bind a library action group onto the current replay's action timeline
     *  as a clip (optionally at the dropped tick, else appended at the end). */
    private static void addActionGroup(UIFilmPanel panel, JsonObject req)
    {
        if (req == null || !req.has("id") || req.get("id").isJsonNull())
        {
            MCEFUI.injectScript("toast('动作组参数缺失', true);");
            return;
        }
        String id = req.get("id").getAsString();
        if (id == null || id.isEmpty())
        {
            MCEFUI.injectScript("toast('动作组参数缺失', true);");
            return;
        }
        ActionGroup group = ActionGroupLibrary.find(id);
        if (group == null)
        {
            MCEFUI.injectScript("toast('未找到该动作组', true);");
            return;
        }
        Film film = panel.getData();
        int ri = -1;
        if (req != null && req.has("replayId") && !req.get("replayId").isJsonNull())
        {
            /* F0: resolve target replay by stable id. */
            String rid = req.get("replayId").getAsString();
            List<Replay> replays = film.replays.getList();

            for (int i = 0; i < replays.size(); i++)
            {
                if (rid.equals(replays.get(i).getId()))
                {
                    ri = i;
                    break;
                }
            }

            if (ri < 0)
            {
                MCEFUI.injectScript("toast('目标轨道不存在', true);");
                return;
            }
        }
        else if (req != null && req.has("index") && !req.get("index").isJsonNull())
        {
            int idx = req.get("index").getAsInt();
            if (idx >= 0 && idx < film.replays.getList().size())
            {
                ri = idx;
            }
            else
            {
                MCEFUI.injectScript("toast('目标轨道不存在', true);");
                return;
            }
        }
        else
        {
            ri = editorReplayIndex();
        }
        if (film == null || ri < 0 || ri >= film.replays.getList().size()) return;
        Replay replay = film.replays.getList().get(ri);
        int tick = (req.has("tick") && !req.get("tick").isJsonNull()) ? req.get("tick").getAsInt() : replay.actions.calculateDuration();
        BaseValue.edit(film, f ->
        {
            ActionGroup copy = (ActionGroup) group.copy();
            copy.tick.set(Math.max(0, tick));
            copy.layer.set(replay.actions.findFreeLayer(copy));
            replay.actions.addClip(copy);
        });
        refreshHtml();
    }

    /** Edit the shareable metadata of a library action group (author / appliesTo). */
    private static void setActionGroupMeta(UIFilmPanel panel, JsonObject req)
    {
        if (req == null || !req.has("id") || req.get("id").isJsonNull())
        {
            return;
        }

        String id = req.get("id").getAsString();
        ActionGroup group = ActionGroupLibrary.find(id);

        if (group == null)
        {
            MCEFUI.injectScript("toast('未找到该动作组', true);");
            return;
        }

        if (req.has("author") && !req.get("author").isJsonNull())
        {
            group.author.set(req.get("author").getAsString());
        }

        if (req.has("appliesTo") && !req.get("appliesTo").isJsonNull())
        {
            group.appliesTo.set(req.get("appliesTo").getAsString());
        }

        ActionGroupLibrary.addGroup(group);
        refreshHtml();
    }

    /**
     * In-editor language switch. Setting {@link BBSSettings#language} fires its
     * postCallback (BBSModClient:487) which reloads the localization and pushes
     * the new editor state, so the page re-renders in the chosen language with
     * no extra wiring here. We only persist the choice.
     */
    private static void setLanguage(UIFilmPanel panel, JsonObject req)
    {
        if (req == null || !req.has("code") || req.get("code").isJsonNull())
        {
            return;
        }

        String code = req.get("code").getAsString();

        if (code == null || code.isEmpty())
        {
            return;
        }

        BBSSettings.language.set(code);

        var module = BBSMod.getSettings().modules.get("bbs");
        if (module != null) module.save();
    }

    private static int editorReplayIndex()
    {
        Film film = instance != null && instance.panel != null ? instance.panel.getData() : null;

        if (actionEditorReplayId != null)
        {
            int idx = replayIndexById(film, actionEditorReplayId);

            if (idx >= 0)
            {
                return idx;
            }
        }

        if (actionEditorReplay >= 0)
        {
            return actionEditorReplay;
        }

        return focusedCharacterIndex;
    }

    private static void aeSetActionField(UIFilmPanel panel, JsonObject req, java.util.function.Consumer<ActionClip> editor)
    {
        Film film = panel.getData();
        int ri = editorReplayIndex();
        if (film == null || ri < 0 || ri >= film.replays.getList().size()) return;
        Replay replay = film.replays.getList().get(ri);
        int ai = req.has("ai") ? req.get("ai").getAsInt() : -1;
        Clip clip = replay.actions.get(ai);
        if (!(clip instanceof ActionClip ac)) return;
        BaseValue.edit(film, f -> editor.accept(ac));
        refreshHtml();
    }

    /* ---- Material timeline commands (lingfeng.bbsnext) ---- */

    private static void aeSetMaterialField(UIFilmPanel panel, JsonObject req, java.util.function.Consumer<MaterialClip> editor)
    {
        Film film = panel.getData();
        int ri = editorReplayIndex();
        if (film == null || ri < 0 || ri >= film.replays.getList().size()) return;
        Replay replay = film.replays.getList().get(ri);
        int mi = req.has("mi") ? req.get("mi").getAsInt() : -1;
        if (mi < 0 || mi >= replay.materials.getAllTyped().size()) return;
        MaterialClip mc = replay.materials.getAllTyped().get(mi);
        BaseValue.edit(film, f -> editor.accept(mc));
        refreshHtml();
    }

    private static void aeAddMaterial(UIFilmPanel panel, String type)
    {
        Film film = panel.getData();
        int ri = editorReplayIndex();
        if (film == null || ri < 0 || ri >= film.replays.getList().size()) return;
        Replay replay = film.replays.getList().get(ri);
        BaseValue.edit(film, f ->
        {
            MaterialClip mc = new MaterialClip("material_" + replay.materials.getAllTyped().size());
            mc.type.set(type == null ? MaterialClip.TYPE_MODEL : type);
            replay.materials.add(mc);
            replay.materials.sync();
            actionEditorSelectedMaterial = replay.materials.getAllTyped().size() - 1;
        });
        refreshHtml();
    }

    private static void aeDeleteMaterial(UIFilmPanel panel, int mi)
    {
        Film film = panel.getData();
        int ri = editorReplayIndex();
        if (film == null || ri < 0 || ri >= film.replays.getList().size()) return;
        Replay replay = film.replays.getList().get(ri);
        if (mi < 0 || mi >= replay.materials.getAllTyped().size()) return;
        BaseValue.edit(film, f ->
        {
            replay.materials.getAllTyped().remove(mi);
            replay.materials.sync();
        });
        int size = replay.materials.getAllTyped().size();
        actionEditorSelectedMaterial = size <= 0 ? -1 : Math.min(actionEditorSelectedMaterial, size - 1);
        refreshHtml();
    }

    private static void aeSelectMaterial(UIFilmPanel panel, int mi)
    {
        actionEditorSelectedMaterial = mi;
        MCEFUI.injectScript("window.bbsState.actionEditor.selectedMaterial=" + mi
            + ";renderActionEditor(window.bbsState);renderAssetDetail(window.bbsState);");
    }

    /* ---- Camera material timeline commands (lingfeng.bbsnext) ----
       Operate on Film.cameraMaterials (film-level, shared across the whole camera
       replay) instead of a single replay's materials. Applied during camera
       playback to the first-person actor (see WorldFilmController.render). */
    private static void camAddMaterial(UIFilmPanel panel, String type)
    {
        Film film = panel.getData();

        if (film == null)
        {
            return;
        }

        BaseValue.edit(film, f ->
        {
            MaterialClip mc = new MaterialClip("camera_material_" + film.cameraMaterials.getAllTyped().size());
            mc.type.set(type == null ? MaterialClip.TYPE_MODEL : type);
            film.cameraMaterials.add(mc);
            film.cameraMaterials.sync();
        });
        refreshHtml();
    }

    private static void camDeleteMaterial(UIFilmPanel panel, int mi)
    {
        Film film = panel.getData();

        if (film == null)
        {
            return;
        }

        if (mi < 0 || mi >= film.cameraMaterials.getAllTyped().size())
        {
            return;
        }

        BaseValue.edit(film, f ->
        {
            film.cameraMaterials.getAllTyped().remove(mi);
            film.cameraMaterials.sync();
        });
        refreshHtml();
    }

    private static void camSetMaterialField(UIFilmPanel panel, JsonObject req, java.util.function.Consumer<MaterialClip> editor)
    {
        Film film = panel.getData();

        if (film == null)
        {
            return;
        }

        int mi = req.has("mi") ? req.get("mi").getAsInt() : -1;

        if (mi < 0 || mi >= film.cameraMaterials.getAllTyped().size())
        {
            return;
        }

        MaterialClip mc = film.cameraMaterials.getAllTyped().get(mi);

        BaseValue.edit(film, f -> editor.accept(mc));
        refreshHtml();
    }


    private static void aeSetTrackVisible(UIFilmPanel panel, String track, boolean visible)
    {
        Film film = panel.getData();
        int ri = editorReplayIndex();
        if (film == null || ri < 0 || ri >= film.replays.getList().size()) return;
        Replay replay = film.replays.getList().get(ri);
        Map<String, Boolean> vis = actionEditorLaneVisible.computeIfAbsent(replay.getId(), k -> new HashMap<>());
        vis.put(track, visible);
        refreshHtml();
    }

    /* ---- Potion timeline commands (lingfeng.bbsnext) ---- */

    private static void aeSetPotionField(UIFilmPanel panel, JsonObject req, java.util.function.Consumer<PotionClip> editor)
    {
        Film film = panel.getData();
        int ri = editorReplayIndex();
        if (film == null || ri < 0 || ri >= film.replays.getList().size()) return;
        Replay replay = film.replays.getList().get(ri);
        int pi = req.has("pi") ? req.get("pi").getAsInt() : -1;
        if (pi < 0 || pi >= replay.potions.getAllTyped().size()) return;
        PotionClip pc = replay.potions.getAllTyped().get(pi);
        BaseValue.edit(film, f -> editor.accept(pc));
        refreshHtml();
    }

    private static void aeAddPotion(UIFilmPanel panel, JsonObject req)
    {
        Film film = panel.getData();
        int ri = editorReplayIndex();
        if (film == null || ri < 0 || ri >= film.replays.getList().size()) return;
        Replay replay = film.replays.getList().get(ri);
        if (!"action".equals(replay.characterType.get()))
        {
            MCEFUI.injectScript("toast('关键帧角色不支持药水效果，请先设为动作角色', true)");
            return;
        }
        String type = req.has("type") ? req.get("type").getAsString() : PotionClip.TYPE_SPEED;
        String effect = req.has("effect") ? req.get("effect").getAsString() : "速度";
        String name = req.has("name") ? req.get("name").getAsString() : "";
        BaseValue.edit(film, f ->
        {
            PotionClip pc = new PotionClip("potion_" + replay.potions.getAllTyped().size());
            pc.type.set(type);
            pc.effect.set(effect);
            pc.name.set(name.isEmpty() ? ("药水" + (replay.potions.getAllTyped().size() + 1)) : name);
            replay.potions.add(pc);
            replay.potions.sync();
            actionEditorSelectedPotion = replay.potions.getAllTyped().size() - 1;
        });
        revealLane(replay, "potion");
        refreshHtml();
    }

    private static void aeDeletePotion(UIFilmPanel panel, int pi)
    {
        Film film = panel.getData();
        int ri = editorReplayIndex();
        if (film == null || ri < 0 || ri >= film.replays.getList().size()) return;
        Replay replay = film.replays.getList().get(ri);
        if (pi < 0 || pi >= replay.potions.getAllTyped().size()) return;
        BaseValue.edit(film, f ->
        {
            replay.potions.getAllTyped().remove(pi);
            replay.potions.sync();
        });
        int size = replay.potions.getAllTyped().size();
        actionEditorSelectedPotion = size <= 0 ? -1 : Math.min(actionEditorSelectedPotion, size - 1);
        refreshHtml();
    }

    private static void aeSelectPotion(UIFilmPanel panel, int pi)
    {
        actionEditorSelectedPotion = pi;
        MCEFUI.injectScript("window.bbsState.actionEditor.selectedPotion=" + pi
            + ";renderActionEditor(window.bbsState);renderAssetDetail(window.bbsState);");
    }

    private static void aeSetTrackCount(UIFilmPanel panel, String track, int count)
    {
        Film film = panel.getData();
        int ri = editorReplayIndex();
        if (film == null || ri < 0 || ri >= film.replays.getList().size()) return;
        Replay replay = film.replays.getList().get(ri);
        if (!"action".equals(replay.characterType.get()))
        {
            MCEFUI.injectScript("toast('关键帧角色不支持此操作', true)");
            return;
        }
        final int target = Math.max(0, Math.min(64, count));
        BaseValue.edit(film, f ->
        {
            if ("material".equals(track)) resizeMaterialTrack(replay, target);
            else if ("potion".equals(track)) resizePotionTrack(replay, target);
            else if ("action".equals(track)) resizeActionTrack(replay, target);
        });
        if (target > 0) revealLane(replay, track);
        refreshHtml();
    }

    /** Keep a track's lane visible whenever the user explicitly grows its clip
     *  count (the count control) or drops a new clip onto it (the +药水 button).
     *  Without this the potion lane — hidden by default — would stay empty-looking
     *  after the user adds potions, even though the data model was updated. */
    private static void revealLane(Replay replay, String track)
    {
        Map<String, Boolean> vis = actionEditorLaneVisible.computeIfAbsent(replay.getId(), k -> new HashMap<>());
        vis.put(track, true);
    }

    private static void resizeMaterialTrack(Replay replay, int target)
    {
        int cur = replay.materials.getAllTyped().size();
        while (cur < target) { replay.materials.add(new MaterialClip("material_" + cur)); cur++; }
        while (cur > target) { replay.materials.getAllTyped().remove(cur - 1); cur--; }
        replay.materials.sync();
    }

    private static void resizePotionTrack(Replay replay, int target)
    {
        int cur = replay.potions.getAllTyped().size();
        while (cur < target) { PotionClip pc = new PotionClip("potion_" + cur); pc.name.set("药水" + (cur + 1)); replay.potions.add(pc); cur++; }
        while (cur > target) { replay.potions.getAllTyped().remove(cur - 1); cur--; }
        replay.potions.sync();
    }

    private static void resizeActionTrack(Replay replay, int target)
    {
        int cur = replay.actions.get().size();
        while (cur < target)
        {
            Clip c = BBSMod.getFactoryActionClips().create(Link.bbs("locomotion"));
            if (c instanceof ActionClip ac) { ac.title.set("动作" + (cur + 1)); ac.duration.set(20); replay.actions.addClip(ac); }
            cur++;
        }
        while (cur > target) { Clip last = replay.actions.get(cur - 1); if (last != null) replay.actions.remove(last); cur--; }
    }

    /** Toggle a character-level field (enabled / fp / shadow) on the focused or
     *  open replay, then persist + re-render. */
    private static void toggleCharField(UIFilmPanel panel, java.util.function.Consumer<Replay> editor)
    {
        int ri = editorReplayIndex();
        Film film = panel.getData();
        if (film == null || ri < 0 || ri >= film.replays.getList().size()) return;
        BaseValue.edit(film, f -> editor.accept(f.replays.getList().get(ri)));
        panel.save();
        pushFocusedCharacterSlice(panel);
    }

    /** Edit a field of the selected ActionClip (layer / enabled / blendIn / blendOut)
     *  on the focused or open replay. */
    private static void aeSetClipField(UIFilmPanel panel, JsonObject req, java.util.function.Consumer<Clip> editor)
    {
        Film film = panel.getData();
        int ri = editorReplayIndex();
        if (film == null || ri < 0 || ri >= film.replays.getList().size()) return;
        Replay replay = film.replays.getList().get(ri);
        int ai = req.has("ai") ? req.get("ai").getAsInt() : -1;
        if (ai < 0 || ai >= replay.actions.get().size()) return;
        Clip clip = replay.actions.get(ai);
        BaseValue.edit(film, f -> editor.accept(clip));
        refreshHtml();
    }

    /** Write back one block-action property (x/y/z/progress/drop/blockState)
     *  from the action editor. Values arrive as JSON primitives; the block
     *  id string is resolved against BuiltInRegistries (default state). */
    private static void aeSetActionProp(UIFilmPanel panel, JsonObject req)
    {
        Film film = panel.getData();
        int ri = editorReplayIndex();
        if (film == null || ri < 0 || ri >= film.replays.getList().size()) return;
        Replay replay = film.replays.getList().get(ri);
        int ai = req.has("ai") ? req.get("ai").getAsInt() : -1;
        String key = req.has("key") ? req.get("key").getAsString() : "";
        if (ai < 0 || ai >= replay.actions.get().size() || key.isEmpty()) return;

        Clip clip = replay.actions.get(ai);

        if (!(clip instanceof BlockActionClip block))
        {
            return;
        }

        String error = null;

        switch (key)
        {
            case "x" -> block.x.set(req.get("value").getAsInt());
            case "y" -> block.y.set(req.get("value").getAsInt());
            case "z" -> block.z.set(req.get("value").getAsInt());
            case "progress" ->
            {
                if (clip instanceof BreakBlockActionClip brk)
                {
                    brk.progress.set(Math.max(0, Math.min(9, req.get("value").getAsInt())));
                }
            }
            case "drop" ->
            {
                if (clip instanceof PlaceBlockActionClip place)
                {
                    place.drop.set(req.get("value").getAsBoolean());
                }
            }
            case "blockState" ->
            {
                if (clip instanceof PlaceBlockActionClip place)
                {
                    net.minecraft.world.level.block.state.BlockState state = parseBlockState(req.get("value").getAsString());

                    if (state == null)
                    {
                        error = "未知方块: " + req.get("value").getAsString();
                    }
                    else
                    {
                        place.state.set(state);
                    }
                }
            }
        }

        if (error != null)
        {
            MCEFUI.injectScript("toast('" + error.replace("'", "\\'") + "', true)");
        }

        BaseValue.edit(film, f -> {});
        refreshHtml();
    }

    /** Render a BlockState as its registry id (e.g. "minecraft:stone") for
     *  the action editor property panel. Block state properties are not
     *  round-tripped (the editor edits at block-id granularity). */
    private static String blockStateToString(net.minecraft.world.level.block.state.BlockState state)
    {
        return BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
    }

    /** Parse a block id string ("stone" / "minecraft:stone") into its
     *  default block state. Returns null when the id is unknown. */
    private static net.minecraft.world.level.block.state.BlockState parseBlockState(String id)
    {
        if (id == null || id.isBlank())
        {
            return null;
        }

        String normalized = id.trim();

        if (!normalized.contains(":"))
        {
            normalized = "minecraft:" + normalized;
        }

        try
        {
            return BuiltInRegistries.BLOCK.get(Identifier.parse(normalized)).orElseThrow().value().defaultBlockState();
        }
        catch (Exception e)
        {
            return null;
        }
    }

    /** Capture the live 3D world (Minecraft's main render target) to a PNG in
     *  bbs_editor/screenshots and toast the path back to the page. */
    private static void screenshot(UIFilmPanel panel)
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc.level == null || mc.gameRenderer == null || mc.gameRenderer.mainRenderTarget() == null)
        {
            MCEFUI.injectScript("toast('没有可截图的画面', true)");
            return;
        }

        try
        {
            byte[] png = GlTextureBridge.captureMainRenderTarget(mc.gameRenderer.mainRenderTarget(), 1280);

            if (png == null)
            {
                MCEFUI.injectScript("toast('截图失败', true)");
                return;
            }

            File dir = new File(mc.gameDirectory, "bbs_editor/screenshots");
            dir.mkdirs();
            String name = "shot_" + System.currentTimeMillis() + ".png";
            Files.write(dir.toPath().resolve(name), png);
            MCEFUI.injectScript("toast('已保存截图：bbs_editor/screenshots/" + name + "')");
        }
        catch (Throwable t)
        {
            BBSMod.LOGGER.error("[MCEF] screenshot failed", t);
            MCEFUI.injectScript("toast('截图失败', true)");
        }
    }

    private static void aeMutateSelectedScript(UIFilmPanel panel, JsonObject req, java.util.function.Consumer<ScriptActionClip> editor)
    {
        Film film = panel.getData();
        int ri = editorReplayIndex();
        if (film == null || ri < 0 || ri >= film.replays.getList().size()) return;
        Replay replay = film.replays.getList().get(ri);
        int ai = req.has("ai") ? req.get("ai").getAsInt() : -1;
        Clip clip = replay.actions.get(ai);
        if (!(clip instanceof ScriptActionClip sac)) return;
        BaseValue.edit(film, f -> editor.accept(sac));
        refreshHtml();
    }

    private static void aeAddKeyframe(UIFilmPanel panel, String channel, int tick, double value)
    {
        Film film = panel.getData();
        int ri = editorReplayIndex();
        if (film == null || ri < 0 || ri >= film.replays.getList().size()) return;
        Replay replay = film.replays.getList().get(ri);
        KeyframeChannel<Double> ch = findDoubleChannel(replay, channel);
        if (ch == null) return;
        BaseValue.edit(film, f -> ch.insert(tick, value));
        actionEditorSelectedChannel = channel;
        refreshHtml();
    }

    private static void aeDelKeyframe(UIFilmPanel panel, String channel, int index)
    {
        Film film = panel.getData();
        int ri = editorReplayIndex();
        if (film == null || ri < 0 || ri >= film.replays.getList().size()) return;
        Replay replay = film.replays.getList().get(ri);
        KeyframeChannel<Double> ch = findDoubleChannel(replay, channel);
        if (ch == null) return;
        List<Keyframe<Double>> kfs = ch.getKeyframes();
        if (index < 0 || index >= kfs.size()) return;
        BaseValue.edit(film, f -> ch.getKeyframes().remove(index));
        actionEditorSelectedChannel = channel;
        refreshHtml();
    }

    private static void aeSetKeyframeValue(UIFilmPanel panel, String channel, int index, double value)
    {
        Film film = panel.getData();
        int ri = editorReplayIndex();
        if (film == null || ri < 0 || ri >= film.replays.getList().size()) return;
        Replay replay = film.replays.getList().get(ri);
        KeyframeChannel<Double> ch = findDoubleChannel(replay, channel);
        if (ch == null) return;
        List<Keyframe<Double>> kfs = ch.getKeyframes();
        if (index < 0 || index >= kfs.size()) return;
        BaseValue.edit(film, f -> kfs.get(index).setValue(value));
        actionEditorSelectedChannel = channel;
        refreshHtml();
    }

    /**
     * Drop an asset into the active (or first) sequence. Characters use the
     * native "mcpr" ref type; scenes/sequences map to their own types;
     * entity/particle/item use a custom type string (persisted, visualized by
     * the editor's ref list).
     */
    private static String addToCurrent(EditorBridge bridge, String type, String id)
    {
        SequenceManager sequences = SequenceManager.get();

        if (sequences == null)
        {
            return "{\"ok\":false,\"error\":\"no sequence manager\"}";
        }

        Sequence target = null;

        if (bridge.activeSequenceId != null)
        {
            target = sequences.getById(bridge.activeSequenceId);
        }

        if (target == null && !sequences.getSequences().isEmpty())
        {
            target = sequences.getSequences().get(0);
        }

        if (target == null)
        {
            return "{\"ok\":false,\"error\":\"no sequence to add into\"}";
        }

        String refType = type;

        if ("character".equals(type))
        {
            refType = Sequence.SequenceRef.MCPR;
        }
        else if ("scene".equals(type))
        {
            refType = Sequence.SequenceRef.SCENE;
        }
        else if ("sequence".equals(type))
        {
            refType = Sequence.SequenceRef.SEQUENCE;
        }
        else if (Backpack.TYPE_CAMERA.equals(type))
        {
            refType = Sequence.SequenceRef.CAMERA;
        }
        else if (Backpack.TYPE_CAMERAGROUP.equals(type))
        {
            refType = Sequence.SequenceRef.CAMERAGROUP;
        }

        sequences.addRef(target, refType, id);

        /* 资产进序列可能新增/改变角色形态，网页渲染器需要新 mesh。 */
        pushWebglModels(bridge.panel);

        return "{\"ok\":true}";
    }

    /** Map the reference UI's left toolbar buttons to real BBS functions. */
    private static void setTool(UIFilmPanel panel, String tool)
    {
        if (tool == null || tool.isEmpty())
        {
            return;
        }

        switch (tool.charAt(0))
        {
            case 'Q': /* 选择/跟随相机 */ panel.getController().setPov(0); break;
            case 'W': /* 平移/自由相机 */ panel.getController().setPov(1); break;
            case 'E': /* 旋转/轨道相机 */ panel.getController().setPov(2); break;
            case 'R': /* 缩放/第三人称 */ panel.getController().setPov(4); break;
            case 'C': /* 切片/第一人称 */ panel.getController().setPov(3); break;
            case 'S': /* 吸附/瞬间关键帧 */ panel.getController().toggleInstantKeyframes(); break;
            case 'F': /* 录制 */ panel.getController().startRecording(null); break;
            case 'T': /* 骨骼/演员控制 */ panel.getController().toggleControl(); break;
            case 'Y': /* 动作模板/创建实体 */ panel.getController().createEntities(); break;
            default: break;
        }
    }

    private static void shiftAllKeyframes(UIFilmPanel panel, int tick)
    {
        if (tick == 0)
        {
            return;
        }

        Film film = panel.getData();

        if (film == null)
        {
            return;
        }

        BaseValue.edit(film, f ->
        {
            for (var r : f.replays.getList())
            {
                r.shift(tick);
            }
        });

        panel.save();
        refreshHtml();
    }

    private static void clipOp(UIFilmPanel panel, String op, int index, String id)
    {
        Film film = panel.getData();

        if (film == null)
        {
            return;
        }

        if ("select".equals(op))
        {
            /* Camera track clips are identified by stable clip id, so resolve
             * that to the library index the delete/split ops operate on. */
            if (id != null && !id.isEmpty())
            {
                Clip sel = findCameraClip(film, id);

                if (sel != null)
                {
                    int i = film.camera.get().indexOf(sel);

                    if (i >= 0)
                    {
                        selectedClipIndex = i;
                    }
                }

                return;
            }

            /* Remember the selected clip so index-less clipOp requests
             * (delete/split from the menu) can target it later. */
            if (index >= 0 && index < film.camera.get().size())
            {
                selectedClipIndex = index;
            }

            return;
        }

        /* Most clip operations arrive without an explicit index (the menu /
         * context items send index -1). Fall back to the last selection. */
        int target = index;

        if (target < 0 || target >= film.camera.get().size())
        {
            target = selectedClipIndex;
        }

        if (target < 0 || target >= film.camera.get().size())
        {
            return;
        }

        final int i = target;

        switch (op)
        {
            case "delete":
            {
                BaseValue.edit(film, f -> f.camera.get().remove(i));

                /* Keep the selection valid after removal. */
                if (selectedClipIndex == i)
                {
                    selectedClipIndex = -1;
                }

                break;
            }
            case "split":
            {
                /* Split the clip at the playhead. */
                final int offset = panel.getCursor() - film.camera.get().get(i).tick.get();

                if (offset > 0 && offset < film.camera.get().get(i).duration.get())
                {
                    BaseValue.edit(film, f ->
                    {
                        Clip clip = f.camera.get().get(i);
                        int splitOffset = Math.max(1, Math.min(offset, clip.duration.get() - 1));
                        clip.duration.set(splitOffset);

                        Clip rest = clip.copy();
                        rest.tick.set(clip.tick.get() + splitOffset);
                        rest.duration.set(Math.max(1, clip.duration.get() - splitOffset));
                        f.camera.get().add(i + 1, rest);
                    });
                }

                break;
            }
            default:
                break;
        }
    }

    /* ----- clip move / resize (B) ----- */
    private static Clip findClipById(Film film, String id)
    {
        for (Clip c : film.camera.get())
        {
            if (c.id.get().equals(id))
            {
                return c;
            }
        }

        for (Replay r : film.replays.getList())
        {
            for (Clip c : r.actions.get())
            {
                if (c.id.get().equals(id))
                {
                    return c;
                }
            }
        }

        return null;
    }

    private static String moveClip(UIFilmPanel panel, String id, int tick)
    {
        Film film = panel.getData();

        if (film == null || id == null || id.isEmpty())
        {
            return "{\"ok\":false}";
        }

        Replay owner = findReplayOwningClip(film, id);

        if (owner != null && owner.locked.get())
        {
            return "{\"ok\":false,\"locked\":true}";
        }

        BaseValue.edit(film, f ->
        {
            Clip c = findClipById(f, id);

            if (c != null)
            {
                c.tick.set(Math.max(0, tick));
            }
        });

        refreshHtml();

        return "{\"ok\":true}";
    }

    private static String resizeClip(UIFilmPanel panel, String id, int tick, int duration)
    {
        Film film = panel.getData();

        if (film == null || id == null || id.isEmpty())
        {
            return "{\"ok\":false}";
        }

        Replay owner = findReplayOwningClip(film, id);

        if (owner != null && owner.locked.get())
        {
            return "{\"ok\":false,\"locked\":true}";
        }

        BaseValue.edit(film, f ->
        {
            Clip c = findClipById(f, id);

            if (c != null)
            {
                c.tick.set(Math.max(0, tick));
                c.duration.set(Math.max(1, duration));
            }
        });

        refreshHtml();

        return "{\"ok\":true}";
    }

    /**
     * Register a one-shot callback for the result of a dialog opened via
     * {@link #showDialog(JsonObject)}. The callback is keyed by the dialog's id
     * (the same id the HTML page echoes back in its "dialogResult" action). When
     * the page reports a result, {@link #handleDialogResult(JsonObject)} removes
     * and invokes it exactly once. Pass null id/cb to no-op (defensive).
     */
    public static void registerDialogCallback(String id, java.util.function.Consumer<com.google.gson.JsonObject> cb)
    {
        if (id != null && cb != null) dialogCallbacks.put(id, cb);
    }

    /**
     * Receive a "dialogResult" action from the HTML page. Looks up the
     * registered callback for {@code req.id}, removes it (one-shot), and hands
     * the whole request to the consumer so it can read id/type/value/inputs.
     * Never throws: a missing/empty id or an unknown id is logged at debug level
     * and ignored, because the page may also echo results for dialogs that were
     * opened without a Java-side callback (e.g. purely informational dialogs).
     */
    private static void handleDialogResult(com.google.gson.JsonObject req)
    {
        String id = req != null && req.has("id") ? req.get("id").getAsString() : null;

        if (id == null || id.isEmpty())
        {
            BBSMod.LOGGER.debug("[EditorBridge] dialogResult missing id - ignoring");
            return;
        }

        java.util.function.Consumer<com.google.gson.JsonObject> cb = dialogCallbacks.remove(id);

        if (cb != null)
        {
            cb.accept(req);
        }
        else
        {
            BBSMod.LOGGER.debug("[EditorBridge] dialogResult: no callback registered for id " + id);
        }
    }

    /**
     * Push a rich notification / interactive dialog to the HTML editor. Mirrors
     * the client-side dialog() helper: type alert(!)/info(i)/custom(SVG),
     * optional duration (ms, 0 = sticky), iconColor, barColor, progress, id,
     * buttons (id/label/style/dismiss) and inputs (id/key/label/type/value/
     * options/placeholder).
     *
     * <p>The full opts object is assembled as a {@link JsonObject} and serialized
     * by Gson in one shot, then injected as {@code dialog(<json>);}. This keeps
     * button labels and input values that contain quotes or other JS-hostile
     * characters from breaking the generated JavaScript (the old hand-built
     * string could be corrupted by a stray quote).</p>
     *
     * <p>Backward compatible: callers that don't pass buttons/inputs still get a
     * plain notification dialog; callers that don't pass id get a random UUID so
     * any future callback registration can still match the result.</p>
     */
    private static void showDialog(JsonObject req)
    {
        JsonObject opts = new JsonObject();

        String type = req.has("type") ? req.get("type").getAsString() : "info";
        opts.addProperty("type", type);

        String id = req.has("id") ? req.get("id").getAsString() : java.util.UUID.randomUUID().toString();
        opts.addProperty("id", id);

        String title = req.has("title") ? req.get("title").getAsString() : "";
        if (!title.isEmpty()) opts.addProperty("title", title);

        String msg = req.has("msg") ? req.get("msg").getAsString()
                : (req.has("message") ? req.get("message").getAsString() : "");
        opts.addProperty("msg", msg);

        int duration = req.has("duration") ? req.get("duration").getAsInt() : 4000;
        opts.addProperty("duration", duration);

        if (req.has("icon")) opts.addProperty("icon", req.get("icon").getAsString());
        if (req.has("iconColor")) opts.addProperty("iconColor", req.get("iconColor").getAsString());
        if (req.has("barColor")) opts.addProperty("barColor", req.get("barColor").getAsString());

        if (req.has("progress")) opts.add("progress", req.get("progress"));

        /* Forward button / input definitions verbatim (they are already valid
         * JSON in the request, so re-serializing them via Gson is safe). */
        if (req.has("buttons")) opts.add("buttons", req.get("buttons"));
        if (req.has("inputs")) opts.add("inputs", req.get("inputs"));

        MCEFUI.injectScript("dialog(" + GSON.toJson(opts) + ");");
    }

    private static void openScene(UIFilmPanel panel, String sceneId)
    {
        SceneManager scenes = SceneManager.get();

        if (scenes == null || sceneId == null)
        {
            return;
        }

        for (Scene scene : scenes.getScenes())
        {
            if (scene.id.equals(sceneId))
            {
                panel.save();
                panel.openScene(scene);

                activeSequenceId = null;

                /* B: the Java side changed the current scene + active sequence,
                 * but the HTML asset tree is only repainted when we push state.
                 * Without this the left-sidebar highlight never moves and the
                 * user sees "clicked a scene, nothing switched". */
                refreshHtml();
                pushWebglModels(panel);

                /* 泠沨定稿：主预览 = 本地无世界 PiP 渲染，选中场景**不再进世界**。 */

                return;
            }
        }
    }

    private static void closeEditor(UIFilmPanel panel)
    {
        UIDashboard dashboard = panel.dashboard;

        panel.save();
        dashboard.setPanel(dashboard.getPanel(lingfeng.bbsnext.ui.dashboard.panels.UIProjectsPanel.class));

        /* Stop the preview world (if any) but keep the editor interface on
         * screen: clear the level with no replacement screen, then reopen the
         * dashboard (now showing the projects panel) so closing the editor
         * never ejects the user to the MC title screen. */
        Minecraft mc = Minecraft.getInstance();

        if (mc.level != null)
        {
            mc.clearClientLevel(null);
        }

        clearEnteringWorld();
        owningPreviewWorld = false;
        inWorld = false;
        loadedPreviewWorldName = null;
        endWorldSwitch();

        mc.execute(() -> UIScreen.open(dashboard));
    }

    /* F0: legacy fallback — a few older call sites still send a list index; map
     * it back to the stable replay id before anything reads it. */
    private static String resolveReplayIdByIndex(UIFilmPanel panel, int index)
    {
        Film film = panel.getData();

        if (film == null || index < 0 || index >= film.replays.getList().size())
        {
            return "";
        }

        return film.replays.getList().get(index).getId();
    }

    /* F0/S12: reverse lookup — stable replay id to its current list index. */
    private static int replayIndexById(Film film, String id)
    {
        if (film == null || id == null)
        {
            return -1;
        }

        List<Replay> list = film.replays.getList();

        for (int i = 0; i < list.size(); i++)
        {
            if (id.equals(list.get(i).getId()))
            {
                return i;
            }
        }

        return -1;
    }

    private static String replayIdByIndex(Film film, int index)
    {
        if (film == null || index < 0 || index >= film.replays.getList().size())
        {
            return null;
        }

        return film.replays.getList().get(index).getId();
    }

    /* F0/D2: delete a replay by its stable id and cascade the lingfeng
     * side-tables (track order, track props, matte sources) and any MCPR
     * sequence references into ONE undoable transaction. Snapshot-style: the
     * pre-delete state of every affected side-table/reference is captured and a
     * custom IUndo is pushed so a single Ctrl+Z restores the replay AND every
     * cascade. D1: focus is tracked by stable id, so the deletion cannot
     * mis-target the focused character. */
    private static void deleteReplay(UIFilmPanel panel, String replayId)
    {
        if (replayId == null || replayId.isEmpty())
        {
            return;
        }

        Minecraft.getInstance().execute(() ->
        {
            Film f = panel.getData();

            if (f == null)
            {
                return;
            }

            int removedIndex = replayIndexById(f, replayId);

            if (removedIndex < 0)
            {
                return;
            }

            String filmId = f.getId();

            BaseType replayBefore = f.replays.getList().get(removedIndex).toData();
            List<String> orderBefore = TrackOrderStore.get(filmId);
            JsonObject propBefore = snapshotTrackProp(filmId, replayId);
            List<JsonObject> matteBefore = snapshotMatteSources(f, filmId, replayId);
            List<JsonObject> seqRefsBefore = snapshotSeqRefs(filmId, replayId);
            MapType uiBefore = panel.getRoot() == null ? null : panel.getRoot().collectAllUndoData();

            DeleteReplayUndo undo = new DeleteReplayUndo(panel, filmId, replayId, removedIndex, replayBefore, orderBefore, propBefore, matteBefore, seqRefsBefore);

            applyDeleteReplay(panel, f, filmId, replayId);

            undo.uiAfter = panel.getRoot() == null ? null : panel.getRoot().collectAllUndoData();

            if (panel.getUndoHandler() != null)
            {
                panel.getUndoHandler().getUndoManager().pushUndo(undo);
            }

            refreshHtml();
        });
    }

    private static final String SNAP_REPLAY_ID = "__rid";

    private static JsonObject snapshotTrackProp(String filmId, String replayId)
    {
        TrackProp tp = TrackPropStore.getIfPresent(filmId, replayId);

        return tp == null ? null : tp.toJson();
    }

    private static List<JsonObject> snapshotMatteSources(Film film, String filmId, String replayId)
    {
        List<JsonObject> snaps = new ArrayList<>();

        for (Replay r : film.replays.getList())
        {
            if (replayId.equals(r.getId()))
            {
                continue;
            }

            TrackProp tp = TrackPropStore.getIfPresent(filmId, r.getId());

            if (tp != null && replayId.equals(tp.matteSource))
            {
                JsonObject snap = tp.toJson();
                snap.addProperty(SNAP_REPLAY_ID, r.getId());
                snaps.add(snap);
            }
        }

        return snaps;
    }

    private static List<JsonObject> snapshotSeqRefs(String filmId, String replayId)
    {
        List<JsonObject> snaps = new ArrayList<>();
        SequenceManager seqMgr = SequenceManager.get();

        if (seqMgr != null)
        {
            for (Sequence seq : seqMgr.getSequences())
            {
                for (Sequence.SequenceRef ref : seq.refs)
                {
                    if (Sequence.SequenceRef.MCPR.equals(ref.type) && replayId.equals(ref.id))
                    {
                        JsonObject snap = new JsonObject();
                        snap.addProperty("seqId", seq.id);
                        snap.addProperty("type", ref.type);
                        snap.addProperty("refId", ref.id);
                        snaps.add(snap);
                    }
                }
            }
        }

        return snaps;
    }

    /* D2: apply the deletion (replay + every cascade) without pushing an undo.
     * Shared by the initial delete and the custom undo's redo(). */
    private static void applyDeleteReplay(UIFilmPanel panel, Film f, String filmId, String replayId)
    {
        int removedIndex = replayIndexById(f, replayId);

        if (removedIndex < 0)
        {
            return;
        }

        Replay removed = f.replays.getList().get(removedIndex);
        List<Replay> list = f.replays.getAllTyped();

        list.remove(removed);

        for (int i = 0; i < list.size(); i++)
        {
            list.get(i).setId(String.valueOf(i));
            list.get(i).setParent(f.replays);
        }

        f.replays.postNotify();

        TrackPropStore.removeForReplay(filmId, replayId);
        TrackOrderStore.remove(filmId, replayId);
        TrackPropStore.clearMatteSource(filmId, replayId);
        LeashStore.removeForReplay(filmId, replayId);
        LeashBoneStore.removeForReplay(filmId, replayId);

        SequenceManager seqMgr = SequenceManager.get();

        if (seqMgr != null)
        {
            for (Sequence seq : seqMgr.getSequences())
            {
                List<Sequence.SequenceRef> dangling = new ArrayList<>();

                for (Sequence.SequenceRef ref : seq.refs)
                {
                    if (Sequence.SequenceRef.MCPR.equals(ref.type) && replayId.equals(ref.id))
                    {
                        dangling.add(ref);
                    }
                }

                for (Sequence.SequenceRef ref : dangling)
                {
                    seqMgr.removeRef(seq, ref);
                }
            }
        }

        /* D1: maintain the index caches so neither the asset-detail panel nor the
         * action editor can mis-target a neighbour after the list shifts. */
        if (replayId.equals(focusedCharacterId))
        {
            focusedCharacterId = null;
            focusedCharacterIndex = -1;
        }
        else if (removedIndex >= 0 && removedIndex < focusedCharacterIndex)
        {
            focusedCharacterIndex--;
        }

        if (replayId.equals(actionEditorReplayId))
        {
            actionEditorReplayId = null;
            actionEditorReplay = -1;
        }
        else if (removedIndex >= 0 && removedIndex < actionEditorReplay)
        {
            actionEditorReplay--;
        }

        panel.save();
    }

    /* D2: reverse of applyDeleteReplay — rebuild the replay and every cascade
     * from the captured snapshots. */
    private static void applyRestoreReplay(UIFilmPanel panel, Film f, String filmId, String replayId, int removedIndex, BaseType replayBefore, List<String> orderBefore, JsonObject propBefore, List<JsonObject> matteBefore, List<JsonObject> seqRefsBefore)
    {
        Replay r = new Replay(String.valueOf(Math.max(0, removedIndex)));
        r.fromData(replayBefore);

        List<Replay> list = f.replays.getAllTyped();
        int insertAt = (removedIndex < 0 || removedIndex > list.size()) ? list.size() : removedIndex;

        list.add(insertAt, r);

        for (int i = 0; i < list.size(); i++)
        {
            list.get(i).setId(String.valueOf(i));
            list.get(i).setParent(f.replays);
        }

        f.replays.postNotify();

        TrackOrderStore.set(filmId, orderBefore);

        if (propBefore != null)
        {
            restoreTrackProp(filmId, replayId, propBefore);
        }

        for (JsonObject snap : matteBefore)
        {
            String otherId = snap.has(SNAP_REPLAY_ID) ? snap.get(SNAP_REPLAY_ID).getAsString() : null;
            snap.remove(SNAP_REPLAY_ID);

            if (otherId != null)
            {
                restoreTrackProp(filmId, otherId, snap);
            }
        }

        SequenceManager seqMgr = SequenceManager.get();

        if (seqMgr != null)
        {
            for (JsonObject snap : seqRefsBefore)
            {
                Sequence seq = seqMgr.getById(snap.get("seqId").getAsString());

                if (seq != null)
                {
                    seqMgr.addRef(seq, snap.get("type").getAsString(), snap.get("refId").getAsString());
                }
            }
        }

        /* D1: re-pin the index caches from the stable ids after re-insertion. */
        if (focusedCharacterId != null)
        {
            focusedCharacterIndex = replayIndexById(f, focusedCharacterId);
        }

        if (actionEditorReplayId != null)
        {
            actionEditorReplay = replayIndexById(f, actionEditorReplayId);
        }

        panel.save();
    }

    private static void restoreTrackProp(String filmId, String replayId, JsonObject json)
    {
        if (json == null)
        {
            return;
        }

        if (json.has("blendMode")) TrackPropStore.set(filmId, replayId, "blendMode", json.get("blendMode").getAsString());
        if (json.has("opacity")) TrackPropStore.set(filmId, replayId, "opacity", String.valueOf(json.get("opacity").getAsFloat()));
        if (json.has("matteSource")) TrackPropStore.set(filmId, replayId, "matteSource", json.get("matteSource").getAsString());
        if (json.has("matteMode")) TrackPropStore.set(filmId, replayId, "matteMode", json.get("matteMode").getAsString());
    }

    /* D2: single undo entry covering the replay deletion and all its cascades. */
    private static class DeleteReplayUndo implements IUndo<ValueGroup>
    {
        private final UIFilmPanel panel;
        private final String filmId;
        private final String replayId;
        private final int removedIndex;
        private final BaseType replayBefore;
        private final List<String> orderBefore;
        private final JsonObject propBefore;
        private final List<JsonObject> matteBefore;
        private final List<JsonObject> seqRefsBefore;
        private MapType uiBefore;
        private MapType uiAfter;

        DeleteReplayUndo(UIFilmPanel panel, String filmId, String replayId, int removedIndex, BaseType replayBefore, List<String> orderBefore, JsonObject propBefore, List<JsonObject> matteBefore, List<JsonObject> seqRefsBefore)
        {
            this.panel = panel;
            this.filmId = filmId;
            this.replayId = replayId;
            this.removedIndex = removedIndex;
            this.replayBefore = replayBefore;
            this.orderBefore = orderBefore;
            this.propBefore = propBefore;
            this.matteBefore = matteBefore;
            this.seqRefsBefore = seqRefsBefore;
        }

        @Override
        public IUndo<ValueGroup> noMerging()
        {
            return this;
        }

        @Override
        public boolean isMergeable(IUndo<ValueGroup> undo)
        {
            return false;
        }

        @Override
        public void merge(IUndo<ValueGroup> undo)
        {}

        @Override
        public void undo(ValueGroup context)
        {
            Film f = panel.getData();

            if (f == null)
            {
                return;
            }

            applyRestoreReplay(panel, f, filmId, replayId, removedIndex, replayBefore, orderBefore, propBefore, matteBefore, seqRefsBefore);
            applyUi(uiBefore);
            refreshHtml();
        }

        @Override
        public void redo(ValueGroup context)
        {
            Film f = panel.getData();

            if (f == null)
            {
                return;
            }

            applyDeleteReplay(panel, f, filmId, replayId);
            applyUi(uiAfter);
            refreshHtml();
        }

        private void applyUi(MapType data)
        {
            if (data != null && panel.getRoot() != null)
            {
                panel.getRoot().applyAllUndoData(data);
            }
        }
    }

    /* Flash target: the replay id of a track that was just created via a
     * library drop. Consumed once by refreshHtml() so the HTML can play a one-
     * shot highlight on the new track row. */
    private static String lastPlacedReplayId = "";

    /* Drag a library character (replay) onto the timeline, or move a placed
     * track to a new position. Both are expressed purely in stable replay ids:
     * an id not yet on the timeline is placed (inserted before targetReplayId,
     * or appended when targetReplayId is empty); an already-placed id is
     * reordered. Track order lives in TrackOrderStore, so film.replays order is
     * never mutated for display purposes. */
    private static void dropActor(UIFilmPanel panel, String replayId, String targetReplayId)
    {
        placeOrReorderTrack(panel, replayId, targetReplayId);
    }

    private static void placeActor(UIFilmPanel panel, String replayId, String targetReplayId)
    {
        placeOrReorderTrack(panel, replayId, targetReplayId);
    }

    private static void reorderTrack(UIFilmPanel panel, String replayId, String targetReplayId)
    {
        placeOrReorderTrack(panel, replayId, targetReplayId);
    }

    /* Persistent timeline markers. addMarker drops a marker at the given tick
     * (defaulting to the current playhead); removeMarker deletes the one at the
     * given tick. Both mutate the film, persist via panel.save() and refresh. */
    private static void addMarker(UIFilmPanel panel, int tick)
    {
        Film film = panel.getData();

        if (film == null)
        {
            return;
        }

        for (ValueInt m : film.markers.getList())
        {
            if (m.get() == tick)
            {
                return;
            }
        }

        ValueInt marker = new ValueInt(String.valueOf(film.markers.getList().size()), tick);

        film.markers.add(marker);
        panel.save();
        refreshHtml();
    }

    private static void removeMarker(UIFilmPanel panel, int tick)
    {
        Film film = panel.getData();

        if (film == null || tick < 0)
        {
            return;
        }

        List<ValueInt> list = film.markers.getAllTyped();
        int index = -1;

        for (int i = 0; i < list.size(); i++)
        {
            if (list.get(i).get() == tick)
            {
                index = i;
                break;
            }
        }

        if (index >= 0)
        {
            list.remove(index);
            film.markers.sync();
            panel.save();
            refreshHtml();
        }
    }

    /* Per-track header toggles (eye = enabled, lock = locked). Lets the editor's
     * track-header buttons flip a specific replay's flag without going through the
     * focused-character path. enabled already gates rendering in BaseFilmController. */
    private static void setTrackFlag(UIFilmPanel panel, String replayId, String flag, boolean value)
    {
        Film film = panel.getData();

        if (film == null || replayId == null || replayId.isEmpty() || flag == null || flag.isEmpty())
        {
            return;
        }

        for (Replay r : film.replays.getList())
        {
            if (r.getId().equals(replayId))
            {
                if ("enabled".equals(flag))
                {
                    r.enabled.set(value);
                }
                else if ("locked".equals(flag))
                {
                    r.locked.set(value);
                }

                break;
            }
        }

        panel.save();
        refreshHtml();
    }

    /* Find the replay that owns a clip (by id), for the track-lock guard. */
    private static Replay findReplayOwningClip(Film film, String clipId)
    {
        if (film == null || clipId == null || clipId.isEmpty())
        {
            return null;
        }

        for (Replay r : film.replays.getList())
        {
            for (Clip c : r.actions.get())
            {
                if (c.id.get().equals(clipId))
                {
                    return r;
                }
            }
        }

        return null;
    }

    private static void placeOrReorderTrack(UIFilmPanel panel, String replayId, String targetReplayId)
    {
        Film film = panel.getData();

        if (film == null || replayId == null || replayId.isEmpty())
        {
            return;
        }

        String filmId = film.getId();
        List<String> order = TrackOrderStore.get(filmId);

        if (order.contains(replayId))
        {
            order.remove(replayId);

            int idx = (targetReplayId != null && !targetReplayId.isEmpty()) ? order.indexOf(targetReplayId) : order.size();

            if (idx < 0)
            {
                idx = order.size();
            }

            order.add(idx, replayId);
            TrackOrderStore.set(filmId, order);
        }
        else
        {
            int tgt = order.size();

            if (targetReplayId != null && !targetReplayId.isEmpty())
            {
                int idx = order.indexOf(targetReplayId);

                if (idx >= 0)
                {
                    tgt = idx;
                }
            }

            TrackOrderStore.insert(filmId, replayId, tgt);
            lastPlacedReplayId = replayId;
        }

        panel.save();
        refreshHtml();
    }

    /* F3.2/D2: destroy a track without deleting the replay. The replay returns to
     * the asset library; matte references on other tracks are cleared (S15). The
     * whole operation is a single undoable transaction so Ctrl+Z re-places the
     * track AND restores the matte references. */
    private static void unplaceActor(UIFilmPanel panel, String replayId)
    {
        Film film = panel.getData();

        if (film == null || replayId == null || replayId.isEmpty())
        {
            return;
        }

        String filmId = film.getId();
        List<String> orderBefore = TrackOrderStore.get(filmId);
        List<JsonObject> matteBefore = snapshotMatteSources(film, filmId, replayId);
        MapType uiBefore = panel.getRoot() == null ? null : panel.getRoot().collectAllUndoData();

        TrackOrderStore.remove(filmId, replayId);
        TrackPropStore.clearMatteSource(filmId, replayId);
        LeashStore.removeForReplay(filmId, replayId);
        LeashBoneStore.removeForReplay(filmId, replayId);
        panel.save();

        MapType uiAfter = panel.getRoot() == null ? null : panel.getRoot().collectAllUndoData();

        UnplaceActorUndo undo = new UnplaceActorUndo(panel, filmId, replayId, orderBefore, matteBefore);
        undo.uiAfter = uiAfter;

        if (panel.getUndoHandler() != null)
        {
            panel.getUndoHandler().getUndoManager().pushUndo(undo);
        }

        refreshHtml();
    }

    /* D2: single undo entry for unplaceActor (track removal + matte cascade). */
    private static class UnplaceActorUndo implements IUndo<ValueGroup>
    {
        private final UIFilmPanel panel;
        private final String filmId;
        private final String replayId;
        private final List<String> orderBefore;
        private final List<JsonObject> matteBefore;
        private MapType uiBefore;
        private MapType uiAfter;

        UnplaceActorUndo(UIFilmPanel panel, String filmId, String replayId, List<String> orderBefore, List<JsonObject> matteBefore)
        {
            this.panel = panel;
            this.filmId = filmId;
            this.replayId = replayId;
            this.orderBefore = orderBefore;
            this.matteBefore = matteBefore;
        }

        @Override
        public IUndo<ValueGroup> noMerging()
        {
            return this;
        }

        @Override
        public boolean isMergeable(IUndo<ValueGroup> undo)
        {
            return false;
        }

        @Override
        public void merge(IUndo<ValueGroup> undo)
        {}

        @Override
        public void undo(ValueGroup context)
        {
            TrackOrderStore.set(filmId, orderBefore);

            for (JsonObject snap : matteBefore)
            {
                String otherId = snap.has(SNAP_REPLAY_ID) ? snap.get(SNAP_REPLAY_ID).getAsString() : null;
                snap.remove(SNAP_REPLAY_ID);

                if (otherId != null)
                {
                    restoreTrackProp(filmId, otherId, snap);
                }
            }

            panel.save();
            applyUi(uiBefore);
            refreshHtml();
        }

        @Override
        public void redo(ValueGroup context)
        {
            TrackOrderStore.remove(filmId, replayId);
            TrackPropStore.clearMatteSource(filmId, replayId);
            panel.save();
            applyUi(uiAfter);
            refreshHtml();
        }

        private void applyUi(MapType data)
        {
            if (data != null && panel.getRoot() != null)
            {
                panel.getRoot().applyAllUndoData(data);
            }
        }
    }

    /* -------- Leash (D1) -------- */

    private static ServerLevel previewServerLevel()
    {
        Minecraft mc = Minecraft.getInstance();
        IntegratedServer server = mc.getSingleplayerServer();
        if (server != null && mc.level != null)
        {
            ServerLevel level = server.getLevel(mc.level.dimension());
            if (level != null) return level;
        }
        return null;
    }

    private static void discardFrom(Map<String, Integer> ids, Level level)
    {
        if (ids == null || level == null) return;
        for (Integer eid : ids.values())
        {
            if (eid == null) continue;
            Entity e = level.getEntity(eid);
            if (e != null) e.discard();
        }
    }

    /* Replay stored leash links onto freshly spawned actors. Runs on the server
       thread (ServerLevel) so setLeashedTo drives vanilla tickLeash; the per-frame
       bone offset is filled client-side by BaseFilmController. */
    private static void replayLeashRelationships(String filmId, Map<String, Integer> map, Level level)
    {
        for (LeashStore.LeashLink link : LeashStore.getAll(filmId))
        {
            Integer leashedId = map.get(link.leashedReplayId);
            Entity holder = resolveHolder(filmId, link, level, map);
            Entity leashed = leashedId != null ? level.getEntity(leashedId) : null;
            if (leashed instanceof Leashable l && holder != null)
            {
                l.setLeashedTo(holder, true);
            }
            if (leashed instanceof ActorEntity ae)
            {
                ae.setLeashBone(link.leashedBone);
                if (holder != null) ae.setLeashHolderId(holder.getId());
                ae.setLeashWindow(link.startTick, link.endTick);
            }
        }
    }

    /* Toggle the leash on the SERVER-side actor so vanilla tickLeash physics
       only pulls while the timeline clip window is active. Called on window
       transitions only (event-driven), never every frame. */
    public static void applyLeashOnServer(int actorId, int holderId, boolean leash)
    {
        ServerLevel serverLevel = previewServerLevel();
        IntegratedServer server = Minecraft.getInstance().getSingleplayerServer();
        if (serverLevel == null || server == null) return;
        final int aid = actorId;
        final int hid = holderId;
        server.submit(() -> {
            Entity sa = serverLevel.getEntity(aid);
            if (sa == null) return;
            if (leash)
            {
                Entity sh = hid >= 0 ? serverLevel.getEntity(hid) : null;
                if (sa instanceof Leashable sl && sh != null) sl.setLeashedTo(sh, true);
            }
            else if (sa instanceof Leashable sl)
            {
                sl.removeLeash();
            }
        });
    }

    private static void refreshLeashBones(String filmId)
    {
        Minecraft mc = Minecraft.getInstance();
        Map<String, Integer> map = BBSModClient.getFilms().actors.get(filmId);
        if (map == null) return;
        for (LeashStore.LeashLink link : LeashStore.getAll(filmId))
        {
            Integer id = map.get(link.leashedReplayId);
            if (id == null) continue;
            Entity e = mc.level.getEntity(id);
            if (e instanceof ActorEntity ae)
            {
                ae.setLeashBone(link.leashedBone);
                ae.setLeashOffset(computeBoneOffset(ae, link.leashedBone));
            }
        }
    }

    /* Build a lightweight IEntity bound to the actor's form so the form
       renderer can compute bone matrices. The actor itself is a LivingEntity,
       not a BBS IEntity, and its form has no owner, so we wrap it in a
       StubEntity for geometry extraction only. */
    private static mchorse.bbs_mod.forms.entities.IEntity formEntityFor(ActorEntity actor)
    {
        net.minecraft.world.level.Level lvl = actor.level();
        if (lvl == null) lvl = Minecraft.getInstance().level;
        mchorse.bbs_mod.forms.entities.StubEntity e = new mchorse.bbs_mod.forms.entities.StubEntity(lvl);
        e.setForm(actor.getForm());
        return e;
    }

    /* Relative leash offset (entity-local) for a bone. Model space carries
       Axis.YP.rotation(PI); it is undone so the rope attaches in entity-local
       space. Sign/pivot still warrants an in-game log check (risk #1). */
    public static Vec3 computeBoneOffset(ActorEntity actor, String bone)
    {
        if (bone == null || bone.isEmpty() || actor.getForm() == null) return Vec3.ZERO;
        try
        {
            FormRenderer renderer = FormUtilsClient.getRenderer(actor.getForm());
            if (renderer == null) return Vec3.ZERO;
            MatrixCache cache = renderer.collectMatrices(formEntityFor(actor), 0F);
            MatrixCacheEntry entry = cache.get(bone);
            Matrix4f m = entry.matrix();
            if (m == null) return Vec3.ZERO;
            Vector3f t = m.getTranslation(new Vector3f());
            return new Vec3(-t.x, t.y, -t.z);
        }
        catch (Throwable t)
        {
            return Vec3.ZERO;
        }
    }

    private static double[] projectToScreen(Vec3 world)
    {
        Minecraft mc = Minecraft.getInstance();
        if (mc.getWindow() == null || mc.gameRenderer == null || mc.player == null) return null;
        Vec3 pos = mc.player.getEyePosition();
        Vec3 forward = mc.player.getLookAngle();
        Vec3 worldUp = new Vec3(0, 1, 0);
        Vec3 right = forward.cross(worldUp).normalize();
        Vec3 up = right.cross(forward).normalize();
        double fov = Math.toRadians(mc.options.fov().get());
        int width = mc.getWindow().getWidth();
        int height = mc.getWindow().getHeight();
        double aspect = (double) width / height;
        double tanHalf = Math.tan(fov / 2);
        Vec3 d = world.subtract(pos);
        double z = d.dot(forward);
        if (z <= 0.05) return null;
        double x = d.dot(right);
        double y = d.dot(up);
        double focal = (height / 2D) / Math.tan(fov / 2);
        double sx = width / 2D + x * focal / z;
        double sy = height / 2D - y * focal / z;
        return new double[] {sx, sy};
    }

    private static Vec3 rayBox(Vec3 origin, Vec3 dir, AABB box)
    {
        double tEnter = -1e30, tExit = 1e30;
        double[] o = {origin.x, origin.y, origin.z};
        double[] d = {dir.x, dir.y, dir.z};
        double[] mn = {box.minX, box.minY, box.minZ};
        double[] mx = {box.maxX, box.maxY, box.maxZ};
        for (int i = 0; i < 3; i++)
        {
            if (Math.abs(d[i]) < 1e-8)
            {
                if (o[i] < mn[i] || o[i] > mx[i]) return null;
            }
            else
            {
                double t1 = (mn[i] - o[i]) / d[i];
                double t2 = (mx[i] - o[i]) / d[i];
                if (t1 > t2) { double tmp = t1; t1 = t2; t2 = tmp; }
                tEnter = Math.max(tEnter, t1);
                tExit = Math.min(tExit, t2);
            }
        }
        if (tEnter > tExit || tExit < 0) return null;
        double t = tEnter > 0 ? tEnter : tExit;
        if (t < 0) return null;
        return new Vec3(origin.x + dir.x * t, origin.y + dir.y * t, origin.z + dir.z * t);
    }

    private static String reverseReplayId(Map<String, Integer> map, int entityId)
    {
        if (map == null) return "";
        for (Map.Entry<String, Integer> e : map.entrySet())
        {
            if (e.getValue() != null && e.getValue() == entityId) return e.getKey();
        }
        return "";
    }

    private static String currentFilmId()
    {
        if (instance != null && instance.panel != null)
        {
            Film f = instance.panel.getData();
            if (f != null) return f.getId();
        }
        return null;
    }

    private static LeashPickResult pickAnchorAt(double sx, double sy)
    {
        LeashPickResult r = new LeashPickResult();
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.getWindow() == null || mc.gameRenderer == null) return r;
        Vec3 origin = mc.player.getEyePosition();
        Vec3 forward = mc.player.getLookAngle();
        Vec3 worldUp = new Vec3(0, 1, 0);
        Vec3 right = forward.cross(worldUp).normalize();
        Vec3 up = right.cross(forward).normalize();
        double fov = Math.toRadians(mc.options.fov().get());
        int width = mc.getWindow().getWidth();
        int height = mc.getWindow().getHeight();
        double aspect = (double) width / height;
        double tanHalf = Math.tan(fov / 2);
        double ndcX = (sx / width) * 2 - 1;
        double ndcY = 1 - (sy / height) * 2;
        Vec3 dir = forward.scale(1).add(right.scale(ndcX * aspect * tanHalf)).add(up.scale(ndcY * tanHalf)).normalize();
        String filmId = currentFilmId();
        Map<String, Integer> map = filmId != null ? BBSModClient.getFilms().actors.get(filmId) : null;
        if (map == null) return r;
        double bestT = Double.MAX_VALUE;
        ActorEntity best = null;
        Vec3 bestHit = null;
        for (Integer eid : map.values())
        {
            if (eid == null) continue;
            if (!(mc.level.getEntity(eid) instanceof ActorEntity actor)) continue;
            AABB box = actor.getBoundingBox().inflate(0.4);
            Vec3 hit = rayBox(origin, dir, box);
            if (hit != null)
            {
                double t = hit.subtract(origin).lengthSqr();
                if (t < bestT) { bestT = t; best = actor; bestHit = hit; }
            }
        }
        if (best == null) return r;
        r.replayId = reverseReplayId(map, best.getId());
        r.valid = true;
        if (bestHit != null) { r.wx = bestHit.x; r.wy = bestHit.y; r.wz = bestHit.z; }
        String bestBone = "";
        double bestDist = 36D;
        if (best.getForm() != null)
        {
            try
            {
                FormRenderer renderer = FormUtilsClient.getRenderer(best.getForm());
                if (renderer != null)
                {
                    for (Map.Entry<String, MatrixCacheEntry> e : renderer.collectMatrices(formEntityFor(best), 0F).entrySet())
                    {
                        Matrix4f m = e.getValue().matrix();
                        if (m == null) continue;
                        Vector3f tv = m.getTranslation(new Vector3f());
                        Vec3 bp = new Vec3(best.getX() - tv.x, best.getY() + tv.y, best.getZ() - tv.z);
                        double[] scr = projectToScreen(bp);
                        if (scr == null) continue;
                        double dx = scr[0] - sx, dy = scr[1] - sy;
                        double d2 = dx * dx + dy * dy;
                        if (d2 < bestDist) { bestDist = d2; bestBone = e.getKey(); }
                    }
                }
            }
            catch (Throwable t) {}
        }
        r.bone = bestBone;
        return r;
    }

    private static void leashTool(UIFilmPanel panel, boolean on)
    {
        leashToolOn = on;
        if (on)
        {
            leashAnchorA.clear();
            leashAnchorB.clear();
            leashMode = "pickHolder";
            leashClipRange = "idle";
            leashTargetReplayId = "";
            leashPendingStart = -1;
            leashPendingEnd = -1;
            leashPendingBone = "";
        }
        else
        {
            leashMode = "idle";
        }
        refreshHtml();
    }

    private static void leashClearAnchors(UIFilmPanel panel)
    {
        leashAnchorA.clear();
        leashAnchorB.clear();
        refreshHtml();
    }

    private static void leashPickAnchor(UIFilmPanel panel, String which, double sx, double sy)
    {
        LeashAnchor anchor = "b".equals(which) ? leashAnchorB : leashAnchorA;
        LeashPickResult pick = pickAnchorAt(sx, sy);
        if (pick != null && pick.valid)
        {
            anchor.valid = true;
            anchor.proxy = false;
            anchor.replayId = pick.replayId;
            anchor.bone = pick.bone;
            anchor.sx = sx;
            anchor.sy = sy;
            anchor.wx = pick.wx;
            anchor.wy = pick.wy;
            anchor.wz = pick.wz;
        }
        else
        {
            /* No actor under the cursor: fall back to a fixed-world-point (proxy)
               endpoint so the lead can be tied to a fence / block. This is what the
               "点角色/空地(代理端点)" hint promises but was previously unreachable. */
            Vec3 p = pickProxyPoint(sx, sy);
            if (p == null)
            {
                MCEFUI.injectScript("toast('拴绳：未拾取到角色或空地，请对准角色或方块后重试', true);");
                return;
            }
            anchor.valid = true;
            anchor.proxy = true;
            anchor.replayId = "";
            anchor.bone = "";
            anchor.sx = sx;
            anchor.sy = sy;
            anchor.wx = p.x;
            anchor.wy = p.y;
            anchor.wz = p.z;
        }
        refreshHtml();
    }

    /* Raycast the preview world for a solid block (fence / any block) and return
       the hit point; falls back to the far reach point if nothing is hit. Returns
       null if the level/player is unavailable. Shared by the proxy (fixed-world-
       point) leash endpoint so a lead can be tied to a fence or any block. */
    private static Vec3 pickProxyPoint(double sx, double sy)
    {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.getWindow() == null) return null;
        Vec3 origin = mc.player.getEyePosition();
        Vec3 forward = mc.player.getLookAngle();
        Vec3 worldUp = new Vec3(0, 1, 0);
        Vec3 right = forward.cross(worldUp).normalize();
        Vec3 up = right.cross(forward).normalize();
        double fov = Math.toRadians(mc.options.fov().get());
        int width = mc.getWindow().getWidth();
        int height = mc.getWindow().getHeight();
        double aspect = (double) width / height;
        double tanHalf = Math.tan(fov / 2);
        double ndcX = (sx / width) * 2 - 1;
        double ndcY = 1 - (sy / height) * 2;
        Vec3 dir = forward.scale(1).add(right.scale(ndcX * aspect * tanHalf)).add(up.scale(ndcY * tanHalf)).normalize();
        double reach = 64D;
        Vec3 to = origin.add(dir.scale(reach));
        ClipContext ctx = new ClipContext(origin, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mc.player);
        BlockHitResult hit = mc.level.clip(ctx);
        return hit != null ? hit.getLocation() : to;
    }

    /* Pick an empty-world point as the holder endpoint. Raycasts the screen point
       against the preview world (proxy endpoint); the chosen position is stored
       on anchor A flagged proxy=true and materialised later as a BlockDisplay. */
    private static void leashPickProxy(UIFilmPanel panel, double sx, double sy)
    {
        Vec3 point = pickProxyPoint(sx, sy);
        if (point == null) return;
        leashAnchorA.valid = true;
        leashAnchorA.proxy = true;
        leashAnchorA.replayId = "";
        leashAnchorA.bone = "";
        leashAnchorA.sx = sx;
        leashAnchorA.sy = sy;
        leashAnchorA.wx = point.x;
        leashAnchorA.wy = point.y;
        leashAnchorA.wz = point.z;
        refreshHtml();
    }

    private static void leashBind(UIFilmPanel panel, String replayId, String bone)
    {
        Minecraft mc = Minecraft.getInstance();
        Film film = panel.getData();
        String targetId = (replayId != null && !replayId.isEmpty()) ? replayId : leashTargetReplayId;
        if (film == null || targetId == null || targetId.isEmpty()) return;
        String filmId = film.getId();
        if (!leashAnchorA.valid)
        {
            MCEFUI.injectScript("toast('拴绳：请先选择牵绳持有端（锚点 A：对准角色或空地点选）', true);");
            return;
        }
        Map<String, Integer> map = BBSModClient.getFilms().actors.get(filmId);
        if (map == null) return;
        Integer leashedId = map.get(targetId);
        if (leashedId == null)
        {
            MCEFUI.injectScript("toast('拴绳：被拴角色尚未生成', true);");
            return;
        }
        final boolean proxy = leashAnchorA.proxy;
        final String fHolderReplayId = proxy ? "" : leashAnchorA.replayId;
        final String fHolderBone = leashAnchorA.bone == null ? "" : leashAnchorA.bone;
        final double hx = leashAnchorA.wx, hy = leashAnchorA.wy, hz = leashAnchorA.wz;
        if (!proxy && fHolderReplayId.isEmpty())
        {
            MCEFUI.injectScript("toast('拴绳：锚点 A 未拾取到角色', true);");
            return;
        }
        if (!proxy && fHolderReplayId.equals(targetId))
        {
            MCEFUI.injectScript("toast('拴绳：持有端与被拴端不能是同一角色', true);");
            return;
        }
        if (!proxy)
        {
            Integer holderId = map.get(fHolderReplayId);
            if (holderId == null)
            {
                MCEFUI.injectScript("toast('拴绳：持有端角色尚未生成', true);");
                return;
            }
        }
        final String fTarget = targetId;
        final String fBone = (bone != null) ? bone : leashPendingBone;
        final int fStart = leashPendingStart;
        final int fEnd = leashPendingEnd;
        LeashStore.LeashLink oldLink = LeashStore.getIfPresent(filmId, fTarget);
        ServerLevel serverLevel = previewServerLevel();
        IntegratedServer server = mc.getSingleplayerServer();
        final Integer fLeashedId = leashedId;
        final String fFilmId = filmId;
        Runnable apply = () -> {
            Level level = serverLevel != null ? serverLevel : Minecraft.getInstance().level;
            LeashStore.LeashLink tmp = new LeashStore.LeashLink(fHolderReplayId, fTarget, fHolderBone, fBone);
            tmp.holderType = proxy ? "proxy" : "replay";
            tmp.holderX = hx; tmp.holderY = hy; tmp.holderZ = hz;
            tmp.startTick = fStart;
            tmp.endTick = fEnd;
            Entity holder = resolveHolder(fFilmId, tmp, level, map);
            Entity leashed = level.getEntity(fLeashedId);
            if (leashed instanceof Leashable l && holder != null) l.setLeashedTo(holder, true);
            if (leashed instanceof ActorEntity ae) ae.setLeashBone(fBone);
        };
        if (serverLevel != null && server != null)
        {
            try { server.submit(apply).join(); } catch (Throwable t) { BBSMod.LOGGER.error("[EditorBridge] leashBind failed", t); apply.run(); }
        }
        else apply.run();
        if (mc.level.getEntity(fLeashedId) instanceof ActorEntity cae)
        {
            cae.setLeashBone(fBone);
            cae.setLeashOffset(computeBoneOffset(cae, fBone));
        }
        if (proxy)
        {
            LeashStore.setProxy(filmId, fTarget, fBone, hx, hy, hz);
        }
        else
        {
            LeashStore.set(filmId, fHolderReplayId, fTarget, fHolderBone, fBone);
        }
        LeashStore.LeashLink stored = LeashStore.getIfPresent(filmId, fTarget);
        if (stored != null) { stored.startTick = fStart; stored.endTick = fEnd; LeashStore.save(); }
        LeashBoneStore.set(filmId, fTarget, fBone, new double[] {0D, 0D, 0D});
        LeashStore.LeashLink newLink = LeashStore.getIfPresent(filmId, fTarget);
        /* reset timeline-clip pending after commit */
        leashTargetReplayId = "";
        leashPendingStart = -1;
        leashPendingEnd = -1;
        leashPendingBone = "";
        leashClipRange = "idle";
        pushLeashUndo(filmId, oldLink, newLink);
        refreshHtml();
    }

    /* PICK_TARGET: timeline click selects the leashed (target) replay. Also the
       clip's owning track. */
    private static void leashPickTarget(UIFilmPanel panel, String replayId)
    {
        if (replayId == null || replayId.isEmpty()) return;
        leashTargetReplayId = replayId;
        leashMode = "pickTarget";
        leashClipRange = "awaitingStart";
        refreshHtml();
    }

    /* CLIP_RANGE click 2: set the leash window start tick. */
    private static void leashClipStart(UIFilmPanel panel, int tick)
    {
        leashPendingStart = tick;
        leashClipRange = "awaitingEnd";
        refreshHtml();
    }

    /* CLIP_RANGE click 3: set the leash window end tick. end < start auto-swaps;
       equal ticks get a 20-tick default so the clip is never zero-length. */
    private static void leashClipEnd(UIFilmPanel panel, int tick)
    {
        int s = leashPendingStart;
        int e = tick;
        if (s < 0) s = tick;
        if (e < s) { int t = s; s = e; e = t; }
        if (e == s) { e = s + 20; MCEFUI.injectScript("toast('已给默认 20 tick 长度，可拖动两端调整', true);"); }
        leashPendingStart = s;
        leashPendingEnd = e;
        leashClipRange = "idle";
        refreshHtml();
    }

    /* Esc in PICK_HOLDER / PICK_TARGET: leave the tool, clear pending. */
    private static void leashCancel(UIFilmPanel panel)
    {
        leashToolOn = false;
        leashMode = "idle";
        leashClipRange = "idle";
        leashTargetReplayId = "";
        leashPendingStart = -1;
        leashPendingEnd = -1;
        leashPendingBone = "";
        leashAnchorA.clear();
        leashAnchorB.clear();
        refreshHtml();
    }

    /* Drag/resize an existing leash clip on the timeline: persist the new window
       and push it to the live preview actor so the rope window updates live. */
    private static void leashSetWindow(UIFilmPanel panel, String replayId, int startTick, int endTick)
    {
        if (replayId == null || replayId.isEmpty()) return;
        Film film = panel.getData();
        if (film == null) return;
        String filmId = film.getId();
        if (startTick < 0) startTick = 0;
        if (endTick < startTick) { int t = startTick; startTick = endTick; endTick = t; }
        LeashStore.setWindow(filmId, replayId, startTick, endTick);
        Map<String, Integer> map = BBSModClient.getFilms().actors.get(filmId);
        if (map != null)
        {
            Integer id = map.get(replayId);
            if (id != null)
            {
                Entity e = Minecraft.getInstance().level.getEntity(id);
                if (e instanceof ActorEntity ae) ae.setLeashWindow(startTick, endTick);
            }
        }
        refreshHtml();
    }

    private static void leashUnbind(UIFilmPanel panel, String replayId)
    {
        Minecraft mc = Minecraft.getInstance();
        Film film = panel.getData();
        if (film == null || replayId == null || replayId.isEmpty()) return;
        String filmId = film.getId();
        LeashStore.LeashLink oldLink = LeashStore.getIfPresent(filmId, replayId);
        if (oldLink == null) { refreshHtml(); return; }
        Map<String, Integer> map = BBSModClient.getFilms().actors.get(filmId);
        Integer leashedId = map != null ? map.get(replayId) : null;
        ServerLevel serverLevel = previewServerLevel();
        IntegratedServer server = mc.getSingleplayerServer();
        final Integer fLeashedId = leashedId;
        Runnable apply = () -> {
            Level level = serverLevel != null ? serverLevel : Minecraft.getInstance().level;
            Entity leashed = level.getEntity(fLeashedId);
            if (leashed instanceof Leashable l) l.removeLeash();
            clearProxy(leashKey(filmId, replayId), level);
        };
        if (serverLevel != null && server != null)
        {
            try { server.submit(apply).join(); } catch (Throwable t) { apply.run(); }
        }
        else apply.run();
        if (fLeashedId != null && mc.level.getEntity(fLeashedId) instanceof ActorEntity cae)
        {
            cae.setLeashBone("");
            cae.setLeashOffset(Vec3.ZERO);
        }
        LeashStore.removeLeash(filmId, replayId);
        LeashBoneStore.removeForReplay(filmId, replayId);
        pushLeashUndo(filmId, oldLink, null);
        refreshHtml();
    }

    private static void leashSetBone(UIFilmPanel panel, String replayId, String bone)
    {
        Minecraft mc = Minecraft.getInstance();
        Film film = panel.getData();
        if (film == null || replayId == null || replayId.isEmpty()) return;
        String filmId = film.getId();
        LeashStore.LeashLink oldLink = LeashStore.getIfPresent(filmId, replayId);
        if (oldLink == null)
        {
            MCEFUI.injectScript("toast('拴绳：该角色尚未建立拴系', true);");
            return;
        }
        Map<String, Integer> map = BBSModClient.getFilms().actors.get(filmId);
        Integer leashedId = map != null ? map.get(replayId) : null;
        String fBone = bone == null ? "" : bone;
        LeashStore.LeashLink updated = new LeashStore.LeashLink(oldLink.holderReplayId, replayId, oldLink.holderBone, fBone);
        ServerLevel serverLevel = previewServerLevel();
        IntegratedServer server = mc.getSingleplayerServer();
        final Integer fLeashedId = leashedId;
        if (serverLevel != null && server != null)
        {
            try
            {
                server.submit(() -> {
                    Entity leashed = serverLevel.getEntity(fLeashedId);
                    if (leashed instanceof ActorEntity ae) ae.setLeashBone(fBone);
                }).join();
            }
            catch (Throwable t) {}
        }
        if (fLeashedId != null && mc.level.getEntity(fLeashedId) instanceof ActorEntity cae)
        {
            cae.setLeashBone(fBone);
            cae.setLeashOffset(computeBoneOffset(cae, fBone));
        }
        LeashStore.set(filmId, updated);
        LeashBoneStore.set(filmId, replayId, fBone, new double[] {0D, 0D, 0D});
        pushLeashUndo(filmId, oldLink, updated);
        refreshHtml();
    }

    private static void pushLeashUndo(String filmId, LeashStore.LeashLink oldLink, LeashStore.LeashLink newLink)
    {
        UIFilmPanel panel = instance != null ? instance.panel : null;
        if (panel == null || panel.getUndoHandler() == null) return;
        panel.getUndoHandler().getUndoManager().pushUndo(new LeashUndo(filmId, oldLink, newLink));
    }

    private static JsonObject buildLeashState(UIFilmPanel panel)
    {
        JsonObject leash = new JsonObject();
        leash.addProperty("tool", leashToolOn);
        leash.addProperty("mode", leashMode);
        leash.addProperty("clipRange", leashClipRange);
        JsonObject anchors = new JsonObject();
        anchors.add("a", anchorToJson(leashAnchorA));
        anchors.add("b", anchorToJson(leashAnchorB));
        leash.add("anchors", anchors);
        JsonObject pending = new JsonObject();
        pending.addProperty("targetReplayId", leashTargetReplayId);
        pending.addProperty("startTick", leashPendingStart);
        pending.addProperty("endTick", leashPendingEnd);
        pending.addProperty("bone", leashPendingBone);
        leash.add("pending", pending);
        JsonArray links = new JsonArray();
        Film film = panel.getData();
        if (film != null)
        {
            for (LeashStore.LeashLink link : LeashStore.getAll(film.getId()))
            {
                links.add(link.toJson());
            }
        }
        leash.add("links", links);
        return leash;
    }

    private static JsonObject anchorToJson(LeashAnchor a)
    {
        JsonObject o = new JsonObject();
        o.addProperty("valid", a.valid);
        o.addProperty("proxy", a.proxy);
        o.addProperty("replayId", a.replayId);
        o.addProperty("bone", a.bone);
        o.addProperty("sx", a.sx);
        o.addProperty("sy", a.sy);
        o.addProperty("wx", a.wx);
        o.addProperty("wy", a.wy);
        o.addProperty("wz", a.wz);
        return o;
    }

    /* F4: update a track's visual property in the lingfeng side-table, keyed by
     * stable replay id. Guards: blendMode whitelist (default normal), opacity is
     * clamped by TrackProp.apply, matteSource may not reference the track itself
     * (S14) and invalid sources degrade to no mask (S15). */
    private static void setTrackProp(UIFilmPanel panel, String replayId, String prop, String value)
    {
        Film film = panel.getData();

        if (film == null || replayId == null || replayId.isEmpty() || prop == null)
        {
            return;
        }

        /* F4.1/S14: a track cannot be its own matte source. */
        if ("matteSource".equals(prop) && replayId.equals(value))
        {
            return;
        }

        /* F4.3: reject unsupported blend modes; default (normal) is retained. */
        if ("blendMode".equals(prop) && !TrackProp.isSupportedBlendMode(value))
        {
            return;
        }

        TrackPropStore.set(film.getId(), replayId, prop, value);
        panel.save();
        refreshHtml();
    }

    private static void deleteScene(UIFilmPanel panel, String sceneId)
    {
        SceneManager scenes = SceneManager.get();

        if (scenes == null || sceneId == null || sceneId.isEmpty())
        {
            return;
        }

        Scene target = scenes.getById(sceneId);

        if (target == null)
        {
            return;
        }

        scenes.delete(target);
        panel.save();
        refreshHtml();
    }

    private static void deleteSequence(UIFilmPanel panel, String seqId)
    {
        SequenceManager sequences = SequenceManager.get();

        if (sequences == null || seqId == null || seqId.isEmpty())
        {
            return;
        }

        Sequence target = sequences.getById(seqId);

        if (target == null)
        {
            return;
        }

        sequences.delete(target);

        if (activeSequenceId != null && activeSequenceId.equals(seqId))
        {
            activeSequenceId = null;
        }

        panel.save();
        refreshHtml();
    }

    private static void toggleReplay(UIFilmPanel panel, int index)
    {
        Film film = panel.getData();

        if (film == null)
        {
            return;
        }

        int i = 0;

        for (Replay replay : film.replays.getList())
        {
            if (i++ == index)
            {
                BaseValue.edit(film, f ->
                {
                    Replay r = f.replays.getList().get(index);
                    r.enabled.set(!r.enabled.get());
                });

                return;
            }
        }
    }
}
