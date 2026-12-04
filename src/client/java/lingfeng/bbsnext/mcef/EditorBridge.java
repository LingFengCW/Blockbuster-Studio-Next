package lingfeng.bbsnext.mcef;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import lingfeng.bbsnext.film.Film;
import lingfeng.bbsnext.film.Films;
import lingfeng.bbsnext.film.CameraGroup;
import lingfeng.bbsnext.film.CameraGroups;
import lingfeng.bbsnext.film.replays.Replay;
import lingfeng.bbsnext.film.replays.ReplayKeyframes;
import lingfeng.bbsnext.projects.Backpack;
import lingfeng.bbsnext.projects.BackpackService;
import lingfeng.bbsnext.projects.BBSProject;
import lingfeng.bbsnext.projects.ProjectManager;
import lingfeng.bbsnext.projects.Scene;
import lingfeng.bbsnext.projects.SceneManager;
import lingfeng.bbsnext.projects.Sequence;
import lingfeng.bbsnext.projects.SequenceManager;
import lingfeng.bbsnext.forms.forms.BlockForm;
import lingfeng.bbsnext.forms.forms.Form;
import lingfeng.bbsnext.forms.forms.ItemForm;
import lingfeng.bbsnext.forms.forms.ModelForm;
import lingfeng.bbsnext.forms.forms.MobForm;
import lingfeng.bbsnext.forms.forms.ParticleForm;
import lingfeng.bbsnext.forms.FormUtils;
import lingfeng.bbsnext.forms.FormUtilsClient;
import lingfeng.bbsnext.forms.renderers.FormRenderer;
import lingfeng.bbsnext.forms.renderers.utils.MatrixCache;
import lingfeng.bbsnext.forms.renderers.utils.MatrixCacheEntry;
import lingfeng.bbsnext.BBSMod;
import lingfeng.bbsnext.BBSModClient;
import lingfeng.bbsnext.cubic.ModelInstance;
import lingfeng.bbsnext.cubic.data.model.Model;
import lingfeng.bbsnext.cubic.data.model.ModelCube;
import lingfeng.bbsnext.cubic.data.model.ModelGroup;
import lingfeng.bbsnext.cubic.data.model.ModelQuad;
import lingfeng.bbsnext.cubic.data.model.ModelVertex;
import lingfeng.bbsnext.entity.ActorEntity;
import lingfeng.bbsnext.settings.Settings;
import lingfeng.bbsnext.settings.SettingsThread;
import lingfeng.bbsnext.settings.values.base.BaseValue;
import lingfeng.bbsnext.settings.values.core.ValueGroup;
import lingfeng.bbsnext.ui.UIKeys;
import lingfeng.bbsnext.utils.undo.IUndo;
import lingfeng.bbsnext.ui.dashboard.UIDashboard;
import lingfeng.bbsnext.ui.film.UIFilmPanel;
import lingfeng.bbsnext.ui.framework.UIBaseMenu;
import lingfeng.bbsnext.ui.framework.UIScreen;
import lingfeng.bbsnext.update.UpdateChecker;
import lingfeng.bbsnext.update.UpdateConfig;
import lingfeng.bbsnext.actors.ActorDefinition;
import lingfeng.bbsnext.actors.ActorLibrary;
import lingfeng.bbsnext.actors.ItemDefinition;
import lingfeng.bbsnext.actors.ItemLibrary;
import lingfeng.bbsnext.actors.ModuleRegistry;
import lingfeng.bbsnext.cubic.model.extract.ItemImporter;
import lingfeng.bbsnext.update.LiveUi;
import lingfeng.bbsnext.BBSSettings;
import lingfeng.bbsnext.ui.utils.Label;
import lingfeng.bbsnext.camera.clips.overwrite.IdleClip;
import lingfeng.bbsnext.data.types.BaseType;
import lingfeng.bbsnext.data.types.MapType;
import lingfeng.bbsnext.data.types.ListType;
import lingfeng.bbsnext.data.types.StringType;
import lingfeng.bbsnext.data.types.FloatType;
import lingfeng.bbsnext.data.types.IntType;
import lingfeng.bbsnext.data.types.ByteType;
import lingfeng.bbsnext.plugins.PluginAPI;
import lingfeng.bbsnext.plugins.PropertyRegistry;
import com.google.gson.JsonPrimitive;
import lingfeng.bbsnext.data.DataStorageUtils;
import lingfeng.bbsnext.camera.clips.overwrite.PathClip;
import lingfeng.bbsnext.camera.Camera;
import lingfeng.bbsnext.camera.clips.CameraClip;
import lingfeng.bbsnext.camera.clips.CameraClipContext;
import lingfeng.bbsnext.camera.clips.misc.AudioClip;
import lingfeng.bbsnext.camera.data.Position;
import lingfeng.bbsnext.camera.OrbitCamera;
import lingfeng.bbsnext.camera.controller.OrbitCameraController;
import lingfeng.bbsnext.utils.MathUtils;
import lingfeng.bbsnext.actions.types.ActionClip;
import lingfeng.bbsnext.actions.types.LocomotionActionClip;
import lingfeng.bbsnext.actions.types.PathActionClip;
import lingfeng.bbsnext.actions.types.RecordedPathActionClip;
import lingfeng.bbsnext.actions.types.ScriptActionClip;
import lingfeng.bbsnext.actions.types.blocks.BlockActionClip;
import lingfeng.bbsnext.actions.types.blocks.BreakBlockActionClip;
import lingfeng.bbsnext.actions.types.blocks.PlaceBlockActionClip;
import lingfeng.bbsnext.actions.types.item.ItemActionClip;
import lingfeng.bbsnext.actions.SuperFakePlayer;
import lingfeng.bbsnext.forms.entities.MCEntity;
import net.minecraft.world.entity.LivingEntity;
import lingfeng.bbsnext.resources.Link;
import lingfeng.bbsnext.settings.values.numeric.ValueFloat;
import lingfeng.bbsnext.settings.values.numeric.ValueInt;
import lingfeng.bbsnext.utils.clips.Clip;
import lingfeng.bbsnext.utils.interps.Interpolation;
import lingfeng.bbsnext.utils.interps.Interpolations;
import lingfeng.bbsnext.utils.keyframes.Keyframe;
import lingfeng.bbsnext.utils.keyframes.KeyframeChannel;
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
import net.minecraft.client.renderer.block.BlockQuadOutput;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.resources.model.geometry.BakedQuad;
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
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.item.Items;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.storage.LevelStorageSource;
import lingfeng.bbsnext.film.replays.LeashStore;
import lingfeng.bbsnext.film.replays.LeashBoneStore;
import lingfeng.bbsnext.film.replays.LeashUndo;
// MC Camera referenced inline as net.minecraft.client.Camera to avoid single-type-name clash with lingfeng.bbsnext.camera.Camera
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.storage.RegionFileStorage;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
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

import lingfeng.bbsnext.client.PipGeometry;
import lingfeng.bbsnext.forms.entities.StubEntity;
import lingfeng.bbsnext.forms.renderers.FormRenderingContext;
import lingfeng.bbsnext.forms.renderers.FormRenderType;
import lingfeng.bbsnext.ui.framework.elements.utils.UIModelPipRenderState;
import lingfeng.bbsnext.utils.PoseStackUtils;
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

    /* 网页预览与世界/角色共用的坐标映射（必须与 pushWebglWorld 的地形映射完全一致，
     * 否则角色会浮在地形上方或陷进地里）。1 方块水平 = HSCALE，垂直压缩 VSCALE 并整体下移 VBASE。 */
    private static final float WEBGL_HSCALE = 0.08F;
    private static final float WEBGL_VSCALE = 0.06F;
    private static final float WEBGL_SEA = 64F;
    private static final float WEBGL_VBASE = -1.0F;
    /** 角色朝向补偿（度）：BBS 角色 yaw 0 与原版实体朝向的偏移，需要时在编辑器里翻这一项即可。 */
    private static final float WEBGL_YAW_OFFSET_DEG = 0F;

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
        /* 交互诊断：把每个真正到达 Java 的动作记一条日志（跳过每帧级别的
         * viewportMetrics）。这样"点了没反应"能一眼区分是断在 页面→Java
         * 通道，还是断在 Java 的执行里；每次用户操作只产生一行，不刷屏。 */
        if (request != null && request.indexOf("viewportMetrics") < 0)
        {
            BBSMod.LOGGER.info("[EditorBridge] action: {}", request.length() > 300 ? request.substring(0, 300) : request);
        }

        return handle(request, this);
    }

    @Override
    public String pageUrl()
    {
        return MCEFUI.pageFileUrl("editor_ui.html");
    }

    /* -------- state (JSON) -------- */

    /* ---------- 插件：页面 + 特效库 ---------- */

    private static String pushedPluginsHash = "";

    /** 把插件注册的**页面**、**特效库**（粒子特效 / 药水效果）与**图片**推给编辑器页面。
     *
     *  <p>这两份数据里带粒子贴图的 data URL（几十 KB 起），**绝不能**塞进每 150ms 推一次的
     *  {@code bbsState} —— 那样每帧都要序列化几百 KB。这里按内容哈希去重，只在真变了时推一次。</p>
     *
     *  <p>页面拿到的是 {@code window.bbsPlugins = {pages, effects, textures, images}}：
     *  pages 里每项 {id,title,body}，effects 里每项是一个特效定义，
     *  textures 是 贴图名 → data URL，images 是 图片 key → data URL
     *  （插件用 {@code bbs.registerImage} 注册，页面按 key 取用）。</p> */
    private static void pushPlugins()
    {
        try
        {
            JsonObject payload = new JsonObject();

            payload.add("pages", lingfeng.bbsnext.plugins.PluginRegistry.pagesJson());
            payload.add("effects", lingfeng.bbsnext.plugins.PluginRegistry.effectsJson());
            payload.add("images", lingfeng.bbsnext.plugins.PluginRegistry.imagesMap());

            JsonObject textures = new JsonObject();

            for (com.google.gson.JsonElement el : payload.getAsJsonArray("effects"))
            {
                JsonObject effect = el.getAsJsonObject();

                if (!effect.has("textureName"))
                {
                    continue;
                }

                /* 贴图名允许给多个候选（逗号分隔），第一个存在的赢。 */
                for (String candidate : effect.get("textureName").getAsString().split(","))
                {
                    String name = candidate.trim();

                    if (name.isEmpty() || textures.has(name))
                    {
                        continue;
                    }

                    String url = textureDataUrl("minecraft:particle/" + name, ACTIVE_PACKS);

                    if (!url.isEmpty())
                    {
                        textures.addProperty(name, url);

                        break;
                    }
                }
            }

            payload.add("textures", textures);

            String json = payload.toString();
            String hash = Integer.toHexString(json.hashCode());

            if (hash.equals(pushedPluginsHash))
            {
                return;
            }

            pushedPluginsHash = hash;

            MCEFUI.injectScript("window.bbsPlugins = " + json + "; if(window.__onPlugins) __onPlugins();");
        }
        catch (Throwable t)
        {
            BBSMod.LOGGER.warn("[EditorBridge] pushPlugins failed: {}", t.toString());
        }
    }

    /** Full editor state as a JSON string, pushed to the page as window.bbsState. */
    public static String getStateJson(EditorBridge bridge)
    {
        JsonObject root = new JsonObject();

        /* State-injected i18n: tell the page which language is active and hand
         * it the full editor string dictionary (EditorStrings.TABLE) so every
         * visible label can switch without a page reload. */
        String currentLang = lingfeng.bbsnext.BBSModClient.getLanguageKey();
        if (currentLang == null || currentLang.isEmpty())
        {
            currentLang = "zh_cn";
        }
        root.addProperty("lang", currentLang);
        root.add("strings", EditorStrings.stringsFor(currentLang));

        /* UI prefs that must outlive a CEF cache wipe (see UiPrefs): the
         * onboarding tour is remembered here, not in localStorage, so
         * "shown exactly once" stays true across cache wipes. */
        root.addProperty("tourSeen", UiPrefs.get().tourSeen);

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
        root.addProperty("toolbarMode", toolbarMode);

        /* 插件页面 + 特效库（带粒子贴图）单独推一次 —— 几十 KB 起，不能进这个每 150ms 推的 state。 */
        pushPlugins();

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
        /* 新建场景对话框默认选中它，省掉"忘了选世界 → 预览空白" */
        root.addProperty("defaultWorld", defaultWorldName());

        /* BBS-N 自定义资源：一个角色 / 物品一个独立文件（bbs-n/act、bbs-n/actthing）。
           素材箱靠这两个列表列出它们，点/拖的时候按 id 走 useActorDef / useItemDef。 */
        JsonArray actorDefs = new JsonArray();

        for (ActorDefinition def : ActorLibrary.getAll())
        {
            JsonObject actor = new JsonObject();

            actor.addProperty("id", def.id);
            actor.addProperty("name", def.name);
            actor.addProperty("kind", def.kind);
            actor.addProperty("model", def.model);
            actor.addProperty("author", def.author == null ? "" : def.author);
            actor.addProperty("appearanceType", def.appearanceType == null ? ActorDefinition.APPEARANCE_TEXTURED : def.appearanceType);
            actorDefs.add(actor);
        }

        root.add("actorDefs", actorDefs);

        /* 角色清单：动作适配声明（bindSpec）编辑时挑选目标用。放进根状态，
         * 这样即使动作编辑器没打开（从素材箱右键编辑动作信息）也能拿到。 */
        JsonArray actorOpts = new JsonArray();
        for (ActorDefinition ad : ActorLibrary.getAll())
        {
            JsonObject ao = new JsonObject();
            ao.addProperty("id", ad.id);
            ao.addProperty("name", ad.name);
            ao.addProperty("kind", ad.kind);
            actorOpts.add(ao);
        }
        root.add("actorOptions", actorOpts);

        JsonArray itemDefs = new JsonArray();

        for (ItemDefinition def : ItemLibrary.getAll())
        {
            JsonObject item = new JsonObject();

            item.addProperty("id", def.id);
            item.addProperty("name", def.name);
            item.addProperty("source", def.modelSource);
            item.addProperty("ref", def.modelRef);
            item.addProperty("texture", def.texture);
            itemDefs.add(item);
        }

        root.add("itemDefs", itemDefs);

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
                    /* in/out 落盘时有（SequenceManager），但投影给页面时曾被丢弃，
                     * 页面无法按序列片段的起止帧显示。补齐使状态成为落盘格式的严格投影。 */
                    r.addProperty("in", ref.in);
                    r.addProperty("out", ref.out);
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

        /* 音频素材：assets/audio 下的 .ogg/.wav。AudioReader 只认这两种，别列 .mp3 骗人。 */
        JsonArray audioAssets = new JsonArray();
        java.io.File audioDir = lingfeng.bbsnext.BBSMod.getAudioFolder();

        if (audioDir.isDirectory())
        {
            java.io.File[] afs = audioDir.listFiles((d, n) ->
            {
                String l = n.toLowerCase();
                return l.endsWith(".ogg") || l.endsWith(".wav");
            });

            if (afs != null)
            {
                java.util.Arrays.sort(afs, (a, b) -> a.getName().compareToIgnoreCase(b.getName()));
                for (java.io.File f : afs)
                {
                    String base = f.getName().substring(0, f.getName().lastIndexOf('.'));
                    JsonObject a = new JsonObject();
                    a.addProperty("file", base);
                    a.addProperty("name", base);
                    audioAssets.add(a);
                }
            }
        }
        root.add("audioAssets", audioAssets);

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

        /* 音频轨片段：AudioClip 挂在 film.camera 里，但页面单独渲染成一行。
           与 clips 同源，不另建存储域，避免双写漂移。 */
        JsonArray audioClips = new JsonArray();

        if (film != null && (activeSequenceId == null || activeSequenceId.isEmpty()))
        {
            for (lingfeng.bbsnext.utils.clips.Clip clip : film.camera.get())
            {
                if (!(clip instanceof lingfeng.bbsnext.camera.clips.misc.AudioClip)) continue;
                lingfeng.bbsnext.camera.clips.misc.AudioClip a =
                    (lingfeng.bbsnext.camera.clips.misc.AudioClip) clip;
                JsonObject o = new JsonObject();
                o.addProperty("id", a.id.get());
                o.addProperty("tick", a.tick.get());
                o.addProperty("duration", a.duration.get());
                o.addProperty("enabled", a.enabled.get());
                o.addProperty("title", a.title.get());
                o.addProperty("file", a.audio.get() == null ? "" : a.audio.get().path.replaceFirst("^audio/", ""));
                audioClips.add(o);
            }
        }
        root.add("audioClips", audioClips);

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

            /* 素材箱读根 s.actionGroups（renderAssets），动作编辑器读 s.actionEditor.actionGroups。
             * 之前根里没有 → "通用动作"分组永远空。复用同一份数组，不重复构造。 */
            if (actionEditor.has("actionGroups"))
            {
                root.add("actionGroups", actionEditor.get("actionGroups").deepCopy());
            }
        }

        /* 子时间轴数据切片：所有角色的双精度通道关键帧 + 材质/药水块（紧凑），
           让角色轨下方的子泳道不依赖动作编辑器打开即可展示与拖动。 */
        root.add("replaySlices", buildReplaySlices(film));

        /* 插件注册的自定义子时间轴泳道（全局，随状态节拍推送）。 */
        root.add("subLanes", lingfeng.bbsnext.plugins.PluginRegistry.subLanesJson());

        /* 特效预设清单：bbs_editor/fx/*.frag，供特效工作区列出/切换。 */
        root.add("fxList", BuiltinFxLoader.listJson());

        /* 动作库卡片清单：后端单一事实源，前端不再硬编码预设索引顺序。 */
        root.add("actionPresets", actionPresetsJson());

        /* 社区商店地址（config/bbs-n/store.json 的 url 字段），页面据此拉清单，不再硬编码。 */
        root.addProperty("storeUrl", storeBaseUrl());

        root.addProperty("actionEditorOpen", actionEditorReplay >= 0);

        JsonObject focused = buildFocusedCharacterSlice(bridge.panel);
        if (focused != null)
        {
            root.add("focusedCharacter", focused);
        }

        /* Editor preferences the page needs as its starting values. Read live from
         * BBSSettings every push, so changing them in the settings page takes effect
         * without a restart. */
        JsonObject editorPrefs = new JsonObject();

        editorPrefs.addProperty("gizmos", BBSSettings.gizmos == null || BBSSettings.gizmos.get());
        editorPrefs.addProperty("gizmoMode", BBSSettings.editorGizmoMode == null ? 3 : BBSSettings.editorGizmoMode.get());
        root.add("editorPrefs", editorPrefs);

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
        return clip.getClass().getName().startsWith("lingfeng.bbsnext.camera.clips.overwrite.");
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
                /* 场景切换后重推预览数据：世界绑定可能随之变化——
                   在世界里走真几何管线，标题屏走 .mca 扒盘回退。 */
                pushWebglWorld(panel);
                break;
            case "togglePlay":
                /* 主预览 = 本地无世界渲染：播放只推进面板 cursor，不启动
                 * 依赖 Level/ActorEntity 的原生 runner（那需要进世界）。 */
                previewTogglePlay(panel);
                break;
            case "setCursor":
            {
                int c = req.has("tick") ? req.get("tick").getAsInt() : panel.getCursor();
                panel.setCursor(c);
                pushWebglTransforms(panel);
                Minecraft.getInstance().execute(() -> audioPreview(panel, c, previewPlaying));
                break;
            }
            case "setActorPos":
                /* 预览区鼠标直接拖拽角色：把世界坐标(方块单位)+朝向(度)写回关键帧。
                 * 由 HTML gizmo 调用，ri=角色索引，x/y/z 为方块世界坐标，yaw/pitch 为度，
                 * commit=true 时落盘并刷新编辑器 UI（拖拽过程只改内存、不刷 UI）。 */
                pushWebglActorPos(panel, req);
                break;
            case "setEditorPref":
                /* 视口右上角改了手柄档位 → 写回设置，设置页与下次启动都跟着变。 */
                setEditorPref(req.has("key") ? req.get("key").getAsString() : "",
                              req.has("value") ? req.get("value").getAsInt() : -1);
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
            case "createParticle":
                createParticle(panel, req.has("name") ? req.get("name").getAsString() : null);
                break;
            case "createItem":
                createItem(panel, req.has("id") ? req.get("id").getAsString() : "");
                break;
            case "createCharacter":
                createCharacter(panel, req);
                break;
            case "useActorDef":
                useActorDef(panel, req.has("id") ? req.get("id").getAsString() : "");
                break;
            case "createActorDef":
                createActorDef(req.has("name") ? req.get("name").getAsString() : "",
                    req.has("model") ? req.get("model").getAsString() : "",
                    req.has("author") ? req.get("author").getAsString() : "",
                    req.has("appearanceType") ? req.get("appearanceType").getAsString() : "");
                break;
            case "setActorDefMeta":
                setActorDefMeta(panel, req);
                break;
            case "renameActorDef":
            {
                String id = req.has("id") ? req.get("id").getAsString() : "";
                String name = req.has("name") ? req.get("name").getAsString() : "";
                ActorDefinition rd = id.isEmpty() ? null : ActorLibrary.find(id);
                if (rd != null && !name.trim().isEmpty())
                {
                    rd.name = name.trim();
                    ActorLibrary.save(rd);
                    ActorLibrary.reload();
                    refreshHtml();
                }
                break;
            }
            case "useItemDef":
                useItemDef(bridge, panel, req.has("id") ? req.get("id").getAsString() : "");
                break;
            case "importVanillaItem":
                importVanillaItem(req.has("id") ? req.get("id").getAsString() : "");
                break;
            case "addActorSlot":
                addActorSlot(req);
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
                    /* 只给了 index（预览画布点击就是这种情况）：把 id 一并补上。
                     * 否则 buildFocusedCharacterSlice 会因为 id 为空而什么都不输出，
                     * 网页就收不到焦点状态，时间轴那一轨也就无从高亮。 */
                    List<Replay> reps = f == null ? null : f.replays.getList();
                    Replay pick = (reps != null && fcIdx >= 0 && fcIdx < reps.size()) ? reps.get(fcIdx) : null;

                    focusedCharacterId = pick == null ? null : pick.getId();
                    focusedCharacterIndex = pick == null ? -1 : fcIdx;
                }

                if (focusedCharacterIndex >= 0)
                {
                    actionEditorLeftMode = "action";
                    actionEditorSelected = -1;
                    actionEditorSelectedChannel = null;
                }
                pushFocusedCharacterSlice(bridge.panel);
                pushActorInspector(bridge.panel, focusedCharacterId, focusedCharacterIndex);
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
            case "webglRequestWorld":
                pushWebglWorld(panel);
                break;
            case "tourDone":
            {
                /* Only sent once the tour has genuinely been displayed. */
                UiPrefs prefs = UiPrefs.get();

                if (!prefs.tourSeen)
                {
                    prefs.tourSeen = true;
                    prefs.save();
                    BBSMod.LOGGER.info("[EditorBridge] onboarding tour shown once - remembering it");
                }

                break;
            }
            case "webglSetEnv":
                WEBGL_LAST_ENV = req.deepCopy();
                break;
            case "setSceneLight":
                setSceneLight(panel, req);
                break;
            case "setScenePacks":
                setScenePacks(panel, req);
                break;
            case "lightKeyMove":
                lightKeyMove(panel, req);
                break;
            case "lightKeyDelete":
                lightKeyDelete(panel, req);
                break;
            case "setScenePackKeys":
                setScenePackKeys(panel, req);
                break;
            case "packKeyMove":
                packKeyMove(panel, req);
                break;
            case "packKeyDelete":
                packKeyDelete(panel, req);
                break;
            case "requestProperties":
                /* 页面初始化时拉一次属性注册表（规范 §3.6 检视面板数据源）。 */
                MCEFUI.injectScript("window.bbsGlSetProperties && window.bbsGlSetProperties(" + PropertyRegistry.toJson() + ");");
                break;
            case "getPageLayout":
                getPageLayout(panel, req);
                break;
            case "setPageLayout":
                setPageLayout(panel, req);
                break;
            case "setActorProp":
                setActorProp(panel, req);
                break;
            case "actorPropKeyMove":
                actorPropKeyMove(panel, req);
                break;
            case "actorPropKeyDelete":
                actorPropKeyDelete(panel, req);
                break;
            case "setActorMeta":
                setActorMeta(panel, req);
                break;
            case "setWebglActive":
                webglPreviewActive = req.has("on") && req.get("on").getAsBoolean();
                break;
            case "pointerOwner":
                /* 指针归属由页面判定（elementFromPoint）：true = 页面要自己处理，Java 放行。 */
                pagePointerOwner = req.has("html") && req.get("html").getAsInt() != 0;
                break;
            case "setStoreUrl":
                /* 商店地址改为界面可配置：写入 config/bbs-n/store.json 的 url 字段，
                   并实时更新页面 bbsState.storeUrl，不再强制本机 localhost:8080。 */
                try
                {
                    String u = req.has("url") ? req.get("url").getAsString().trim() : "";
                    java.nio.file.Path cfgDir = Minecraft.getInstance().gameDirectory.toPath()
                        .resolve("config").resolve("bbs-n");
                    java.nio.file.Files.createDirectories(cfgDir);
                    JsonObject o = new JsonObject();
                    o.addProperty("url", u);
                    java.nio.file.Files.writeString(cfgDir.resolve("store.json"), GSON.toJson(o));
                    storeBaseCache = null;
                    MCEFUI.injectScript("window.bbsState = window.bbsState || {}; window.bbsState.storeUrl = " + GSON.toJson(u) + ";");
                }
                catch (Exception e) { BBSMod.LOGGER.error("[BBS] setStoreUrl failed", e); }
                break;
            case "exportVideo":
                handleExportVideo(req);
                break;
            case "exportAnim":
                handleExportAnim(panel, req);
                break;
            case "videoBegin":
                videoBegin(req);
                break;
            case "videoChunk":
                videoChunk(req);
                break;
            case "videoEnd":
                videoEnd();
                break;
            case "exportDone":
                pushWebglTransforms(panel);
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
            /* 动作组状态机：态内条件/钩子/变量/转换 + 单帧求值（任务书批次二 §5）。 */
            case "agSetTransition":
            case "agSetCondition":
            case "agSetVar":
            case "agEvaluate":
            {
                JsonObject res = agAction(panel, action, req);
                if (req.has("__id")) res.addProperty("__id", req.get("__id").getAsString());
                MCEFUI.injectScript("window.__bbsAgResult && window.__bbsAgResult(" + res + ");");
                break;
            }
            case "setLanguage":
                setLanguage(panel, req);
                break;
            case "aeCreateAction":
                aeCreateAction(panel, req.has("preset") ? req.get("preset").getAsInt() : -1);
                break;
            case "actionQuickAdd":
                actionQuickAdd(panel, req.has("preset") ? req.get("preset").getAsInt() : -1);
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
                    /* 页面报来的是 **CSS 像素**（CEF 视口是按物理像素创建的，所以 1 CSS px = 1 物理 px），
                       而这里所有消费者用的都是 MC 的 **GUI 单位**：
                         · 鼠标事件 —— MCEFUI 把 MouseButtonEvent 原样转发，坐标就是 GUI 单位；
                         · PiP 提交 —— addPicturesInPictureState 也吃 GUI 单位。
                       以前直接把物理像素当 GUI 用，矩形被放大 guiScale 倍 →
                       PiP 画出屏幕、canvas 只覆盖一部分，看起来就是画面中间一条裂缝。
                       这里统一换算成 GUI 单位，两边就对齐了。 */
                    double gs = Minecraft.getInstance().getWindow().getGuiScale();

                    vpX = (int) Math.round(req.get("x").getAsDouble() / gs);
                    vpY = (int) Math.round(req.get("y").getAsDouble() / gs);
                    vpW = (int) Math.round(req.get("w").getAsDouble() / gs);
                    vpH = (int) Math.round(req.get("h").getAsDouble() / gs);
                    /* 布局未完成时页面上报的尺寸是退化值（实测首次上报过 95x2，高只有 2 像素）。
                       只判 >0 会把这种尺寸当成有效视口去 blit 世界，闪一帧错位。
                       给一个人类视口的最低尺寸，低于就当无效、等下一次上报（实测 200ms 后
                       会补报真实尺寸，自愈）。 */
                    vpValid = vpW >= 32 && vpH >= 32;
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
            case "requestVanillaItems":
                sendVanillaItems();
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
            case "aeSetLoopCount":
                aeSetActionField(panel, req, c -> c.loopCount.set(req.get("value").getAsInt()));
                break;
            case "aeSetEase":
                aeSetActionField(panel, req, c -> c.ease.set(req.get("value").getAsString()));
                break;
            case "aeSetEaseScript":
                aeSetActionField(panel, req, c -> c.easeScript.set(req.get("value").getAsString()));
                break;
            case "aeSetBindMode":
                aeSetActionField(panel, req, c -> c.bindMode.set(req.get("value").getAsString()));
                break;
            case "aeSetBindTarget":
                aeSetActionField(panel, req, c -> c.bindTarget.set(req.get("value").getAsString()));
                break;
            case "aeSetTransitionScript":
                aeSetActionField(panel, req, c ->
                {
                    if (c instanceof lingfeng.bbsnext.film.replays.ActionGroup grp)
                        grp.transitionScript.set(req.get("value").getAsString());
                });
                break;
            case "aeSetPathField":
                aeSetActionField(panel, req, c ->
                {
                    if (c instanceof PathActionClip path && req.has("field") && req.has("value"))
                        path.setField(req.get("field").getAsString(), req.get("value"));
                });
                break;
            case "aeRecordToPath":
                aeRecordToPath(panel, req.has("ai") ? req.get("ai").getAsInt() : -1);
                break;
            case "aeSetBindOffset":
            {
                String axis = req.has("axis") ? req.get("axis").getAsString() : "x";
                float v = (float) req.get("value").getAsDouble();
                aeSetActionField(panel, req, c ->
                {
                    if ("x".equals(axis)) c.bindOffsetX.set(v);
                    else if ("y".equals(axis)) c.bindOffsetY.set(v);
                    else c.bindOffsetZ.set(v);
                });
                break;
            }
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
            case "aeSetKeyInterp":
                aeSetKeyInterp(panel,
                    req.has("channel") ? req.get("channel").getAsString() : "",
                    req.has("index") ? req.get("index").getAsInt() : -1,
                    req.has("interp") ? req.get("interp").getAsString() : "linear",
                    req.has("v1") ? req.get("v1").getAsDouble() : 0D,
                    req.has("v2") ? req.get("v2").getAsDouble() : 0D,
                    req.has("v3") ? req.get("v3").getAsDouble() : 0D,
                    req.has("v4") ? req.get("v4").getAsDouble() : 0D);
                break;
            case "aeSetKeyBezier":
                aeSetKeyBezier(panel,
                    req.has("channel") ? req.get("channel").getAsString() : "",
                    req.has("index") ? req.get("index").getAsInt() : -1,
                    req.has("lx") ? req.get("lx").getAsFloat() : 5F,
                    req.has("ly") ? req.get("ly").getAsFloat() : 0F,
                    req.has("rx") ? req.get("rx").getAsFloat() : 5F,
                    req.has("ry") ? req.get("ry").getAsFloat() : 0F);
                break;
            case "aeSetKeyframeValue":
                aeSetKeyframeValue(panel,
                    req.has("channel") ? req.get("channel").getAsString() : "",
                    req.has("index") ? req.get("index").getAsInt() : -1,
                    req.has("value") ? req.get("value").getAsDouble() : 0D);
                break;
            case "subTlEdit":
                subTlEdit(panel,
                    req.has("replayId") ? req.get("replayId").getAsString() : "",
                    req.has("kind") ? req.get("kind").getAsString() : "",
                    req.has("channel") ? req.get("channel").getAsString() : "",
                    req.has("index") ? req.get("index").getAsInt() : -1,
                    req.has("tick") ? req.get("tick").getAsInt() : 0);
                break;
            case "subLaneMove":
                lingfeng.bbsnext.plugins.PluginRegistry.moveSubLaneItem(
                    req.has("lane") ? req.get("lane").getAsString() : "",
                    req.has("index") ? req.get("index").getAsInt() : -1,
                    req.has("tick") ? req.get("tick").getAsInt() : 0);
                refreshHtml();
                break;
            case "__devtools":
                MCEFUI.openDevTools();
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
            case "dropActor":
            case "placeActor":
                {
                    String dropId = req.has("replayId") ? req.get("replayId").getAsString() : "";
                    String dropBefore = req.has("targetReplayId") ? req.get("targetReplayId").getAsString() : "";
                    if (!dropId.isEmpty()) {
                        if ("dropActor".equals(action)) {
                            dropActor(panel, dropId, dropBefore);
                        } else {
                            placeActor(panel, dropId, dropBefore);
                        }
                    }
                }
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
            case "newParticle":
                createParticle(panel, null);
                break;
            case "newItem":
                createItem(panel, "");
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
                    req.has("tick") ? req.get("tick").getAsInt() : 0,
                    req.has("replayId") ? req.get("replayId").getAsString() : "");
            case "moveClips":
            {
                /* 批量移动（框选 / 对齐播放头）：一次 edit 设好全部 tick，refresh 一次 ——
                   逐条 moveClip 每条都 refreshHtml，连发就是全量回推风暴。 */
                java.util.List<String> ids = new java.util.ArrayList<>();
                java.util.List<Integer> ticks = new java.util.ArrayList<>();

                if (req.has("moves") && req.get("moves").isJsonArray())
                {
                    req.get("moves").getAsJsonArray().forEach(el ->
                    {
                        com.google.gson.JsonObject mo = el.getAsJsonObject();

                        ids.add(mo.has("id") ? mo.get("id").getAsString() : "");
                        ticks.add(mo.has("tick") ? mo.get("tick").getAsInt() : 0);
                    });
                }

                moveClips(panel, ids, ticks);
                refreshHtml();

                return "{\"ok\":true}";
            }
            case "patchClip":
                return patchClip(panel,
                    req.has("id") ? req.get("id").getAsString() : "",
                    req.has("key") ? req.get("key").getAsString() : "",
                    req.get("value"));
            case "deleteClips":
            {
                java.util.List<String> ids = new java.util.ArrayList<>();

                if (req.has("ids") && req.get("ids").isJsonArray())
                {
                    req.get("ids").getAsJsonArray().forEach(e2 -> ids.add(e2.getAsString()));
                }

                deleteClips(panel, ids);
                refreshHtml();

                return "{\"ok\":true}";
            }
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
            case "quickKitList":
            case "quickKitRead":
            case "quickKitSave":
            case "quickKitDelete":
            case "quickKitCapture":
            case "quickKitApply":
            case "quickKitKeys":
            {
                JsonObject res = quickKitAction(panel, bridge, action, req);
                if (req.has("__id")) res.addProperty("__id", req.get("__id").getAsString());
                MCEFUI.injectScript("window.__bbsQuickResult && window.__bbsQuickResult(" + res + ");");
                break;
            }
            /* 模块工作台：模块自描述参数的编辑、挂载、卸载。参数声明写进 .bsm，
             * reload 时自动注册到检视面板，玩家用鼠标调整后写回 config.module.<id>.<key>。 */
            /* 录制转动作：把选中角色已录进 ReplayKeyframes 的世界行走轨迹打包成动作片段。 */
            case "recordToAction":
            {
                JsonObject res = recordToAction(panel,
                    req.has("ri") ? req.get("ri").getAsInt() : -1,
                    req.has("tick") ? req.get("tick").getAsInt() : 0);
                MCEFUI.injectScript("if(window.__bbsRecordResult) window.__bbsRecordResult(" + res + ");");
                break;
            }
            case "moduleList":
            case "moduleRead":
            case "moduleSave":
            case "moduleDelete":
            case "moduleAttach":
            case "moduleDetach":
            {
                JsonObject res = moduleAction(panel, action, req);
                if (req.has("__id")) res.addProperty("__id", req.get("__id").getAsString());
                MCEFUI.injectScript("window.__bbsModuleResult && window.__bbsModuleResult(" + res + ");");
                break;
            }
            /* 编辑器内建模工作台：自定义模型的读写、父对象/3D 蒙版编译、套用到角色。 */
            case "studioList":
            case "studioRead":
            case "studioSave":
            case "studioDelete":
            case "studioApply":
            case "studioReload":
            {
                JsonObject res;
                String studioId = req.has("id") ? req.get("id").getAsString() : "";
                if ("studioList".equals(action)) {
                    res = ModelStudio.list();
                } else if ("studioRead".equals(action)) {
                    res = ModelStudio.read(studioId);
                } else if ("studioDelete".equals(action)) {
                    res = ModelStudio.remove(studioId);
                } else if ("studioSave".equals(action)) {
                    res = ModelStudio.save(studioId, req.getAsJsonObject("model"));
                } else if ("studioApply".equals(action)) {
                    res = studioApply(panel, studioId,
                        req.has("ri") ? req.get("ri").getAsInt() : -1);
                } else {
                    res = resultOf(true, "已重载模型");
                }
                if (res == null) res = resultOf(false, "建模操作失败");
                if (req.has("__id")) res.addProperty("__id", req.get("__id").getAsString());
                if (res.has("ok") && res.get("ok").getAsBoolean()
                    && ("studioSave".equals(action) || "studioDelete".equals(action) || "studioReload".equals(action))) {
                    BBSModClient.getModels().reload();
                    pushWebglModels(panel);
                }
                MCEFUI.injectScript("window.__bbsStudioResult && window.__bbsStudioResult(" + res + ");");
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
            /* 页面诊断上报：此前没有对应 case，全部落进 default 返回 unknown action，
               导致"点了没反应"和 JS 顶层异常在 Java 日志里完全看不见。 */
            case "__jsError":
                BBSMod.LOGGER.error("[BBS:JS] {} ({}:{})",
                    req.has("msg") ? req.get("msg").getAsString() : "",
                    req.has("file") ? req.get("file").getAsString() : "",
                    req.has("line") ? req.get("line").getAsInt() : 0);
                break;
            case "__click":
                BBSMod.LOGGER.info("[BBS:CLICK] {} {}",
                    req.has("tag") ? req.get("tag").getAsString() : "",
                    req.has("sel") ? req.get("sel").getAsString() : "");
                break;
            case "__tour":
                BBSMod.LOGGER.info("[BBS:TOUR] {} idx={}",
                    req.has("phase") ? req.get("phase").getAsString() : "",
                    req.has("idx") ? req.get("idx").getAsInt() : -1);
                break;
            case "bbsFxList":
            case "bbsFxSelect":
            case "bbsFxRead":
            case "bbsFxSave":
            case "bbsFxDelete":
            {
                String op = action.substring(6);
                JsonObject res = BuiltinFxLoader.action(op, req);

                if (req.has("__id")) res.addProperty("__id", req.get("__id").getAsString());
                MCEFUI.injectScript("window.__bbsFxResult && window.__bbsFxResult(" + res + ");");
                break;
            }
            case "storeImport":
            {
                /* 社区下载闭环：字节由页面 base64 传回，按后缀落进对应资源库并 reload。 */
                JsonObject res = importStoreAsset(req);
                MCEFUI.injectScript("window.__bbsStoreImportResult && window.__bbsStoreImportResult(" + res + ");");
                break;
            }
            case "workPackageExport":
            {
                try
                {
                    java.io.File dir = new java.io.File(Minecraft.getInstance().gameDirectory, "bbs_editor/packages");
                    dir.mkdirs();
                    String name = req.has("name") ? req.get("name").getAsString() : "bbs_package";
                    name = name.replaceAll("[^A-Za-z0-9_\\-]", "_");
                    name = name + "_" + java.time.LocalDateTime.now().format(
                        java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));

                    lingfeng.bbsnext.distribution.WorkPackage.Spec spec =
                        new lingfeng.bbsnext.distribution.WorkPackage.Spec();
                    spec.name(name).author(req.has("author") ? req.get("author").getAsString() : "")
                        .modVersion("bbs-next");

                    for (lingfeng.bbsnext.actors.ActorDefinition def : lingfeng.bbsnext.actors.ActorLibrary.getAll())
                    {
                        spec.actor(def);
                    }
                    for (lingfeng.bbsnext.actors.ItemDefinition def : lingfeng.bbsnext.actors.ItemLibrary.getAll())
                    {
                        spec.item(def);
                    }
                    for (lingfeng.bbsnext.actions.types.ActionClip clip :
                        lingfeng.bbsnext.film.replays.ActionGroupLibrary.get().getClips(lingfeng.bbsnext.actions.types.ActionClip.class))
                    {
                        spec.action(clip);
                    }
                    collectWorkAssets(lingfeng.bbsnext.BBSMod.getAssetsFolder(), "", spec);

                    lingfeng.bbsnext.projects.BBSProject project = lingfeng.bbsnext.projects.ProjectManager.get() == null
                        ? null : lingfeng.bbsnext.projects.ProjectManager.get().getCurrent();
                    lingfeng.bbsnext.projects.SceneManager scenes = lingfeng.bbsnext.projects.SceneManager.get();

                    if (scenes != null && java.nio.file.Files.isDirectory(scenes.getDirectory()))
                    {
                        try (java.util.stream.Stream<java.nio.file.Path> st = java.nio.file.Files.list(scenes.getDirectory()))
                        {
                            for (java.nio.file.Path p : (Iterable<java.nio.file.Path>) st::iterator)
                            {
                                if (java.nio.file.Files.isRegularFile(p))
                                {
                                    spec.scene(p.getFileName().toString(), java.nio.file.Files.readAllBytes(p));
                                }
                            }
                        }
                    }
                    if (project != null)
                    {
                        java.nio.file.Path meta = project.getDirectory().resolve("project.json");
                        if (java.nio.file.Files.isRegularFile(meta))
                        {
                            spec.projectMeta(java.nio.file.Files.readString(meta));
                        }
                    }

                    java.nio.file.Path out = dir.toPath().resolve(name + ".zip");
                    lingfeng.bbsnext.distribution.WorkPackage.export(out, spec);
                    BBSMod.LOGGER.info("[EditorBridge] work package exported: {}", out);
                    MCEFUI.injectScript("toast(" + GSON.toJson("已导出作品包：" + out.getFileName()) + ");");
                }
                catch (Throwable t)
                {
                    BBSMod.LOGGER.error("[EditorBridge] workPackageExport failed", t);
                    MCEFUI.injectScript("toast('作品包导出失败：" + String.valueOf(t.getMessage()).replace('\'', ' ') + "', true);");
                }
                break;
            }
            case "workPackageList":
            {
                com.google.gson.JsonArray arr = new com.google.gson.JsonArray();
                java.io.File dir = new java.io.File(Minecraft.getInstance().gameDirectory, "bbs_editor/packages");

                if (dir.isDirectory())
                {
                    java.io.File[] fs = dir.listFiles((d, n) -> n.toLowerCase().endsWith(".zip"));
                    if (fs != null)
                    {
                        java.util.Arrays.sort(fs, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
                        for (java.io.File f : fs) arr.add(f.getName());
                    }
                }
                MCEFUI.injectScript("window.__bbsPackageListResult && window.__bbsPackageListResult(" + arr + ");");
                break;
            }
            case "workPackageImport":
            {
                String file = req.has("name") ? req.get("name").getAsString() : "";
                if (!file.endsWith(".zip") || file.contains("/") || file.contains("\\") || file.contains(".."))
                {
                    MCEFUI.injectScript("toast('作品包文件名不合法', true);");
                    break;
                }

                java.nio.file.Path zip = new java.io.File(
                    Minecraft.getInstance().gameDirectory, "bbs_editor/packages/" + file).toPath();
                try
                {
                    lingfeng.bbsnext.distribution.WorkPackage.Manifest manifest =
                        lingfeng.bbsnext.distribution.WorkPackage.validate(zip);
                    lingfeng.bbsnext.distribution.WorkPackage.importInto(zip,
                        lingfeng.bbsnext.distribution.WorkPackage.ImportPolicy.OVERWRITE);
                    MCEFUI.injectScript("toast(" + GSON.toJson("已导入作品包：" + manifest.name) + ");");
                }
                catch (Throwable t)
                {
                    BBSMod.LOGGER.error("[EditorBridge] workPackageImport failed", t);
                    MCEFUI.injectScript("toast('作品包导入失败：" + String.valueOf(t.getMessage()).replace('\'', ' ') + "', true);");
                }
                break;
            }
            case "audioAddClip":
            {
                lingfeng.bbsnext.film.Film film = panel == null ? null : panel.getData();
                String file = req.has("file") ? req.get("file").getAsString() : "";
                int tick = req.has("tick") ? Math.max(0, req.get("tick").getAsInt()) : 0;
                int duration = req.has("duration") ? Math.max(1, Math.min(20 * 600, req.get("duration").getAsInt())) : 120;

                if (film == null || !file.matches("[A-Za-z0-9_\\-]+"))
                {
                    MCEFUI.injectScript("toast('音频文件名不合法', true);");
                    break;
                }

                java.io.File audioDir = lingfeng.bbsnext.BBSMod.getAudioFolder();
                boolean exists = new java.io.File(audioDir, file + ".ogg").isFile()
                    || new java.io.File(audioDir, file + ".wav").isFile();

                if (!exists)
                {
                    MCEFUI.injectScript("toast(" + GSON.toJson("未找到音频：" + file + "（放在 assets/audio/，ogg 或 wav）") + ", true);");
                    break;
                }

                lingfeng.bbsnext.camera.clips.misc.AudioClientClip clip =
                    new lingfeng.bbsnext.camera.clips.misc.AudioClientClip();
                clip.audio.set(lingfeng.bbsnext.resources.Link.assets("audio/" + file));
                clip.tick.set(tick);
                clip.duration.set(duration);
                clip.title.set(file);
                film.camera.addClip(clip);
                panel.save();
                refreshHtml();
                MCEFUI.injectScript("toast(" + GSON.toJson("已添加音频：" + file + " @ tick " + tick) + ");");
                break;
            }
            case "audioDeleteClip":
            {
                lingfeng.bbsnext.film.Film film = panel == null ? null : panel.getData();
                String id = req.has("id") ? req.get("id").getAsString() : "";

                if (film != null && !id.isEmpty())
                {
                    for (lingfeng.bbsnext.utils.clips.Clip c : new java.util.ArrayList<>(film.camera.get()))
                    {
                        if (c instanceof lingfeng.bbsnext.camera.clips.misc.AudioClip && id.equals(c.id.get()))
                        {
                            lingfeng.bbsnext.resources.Link link =
                                ((lingfeng.bbsnext.camera.clips.misc.AudioClip) c).audio.get();
                            if (link != null) lingfeng.bbsnext.BBSModClient.getSounds().stop(link);
                            film.camera.remove(c);
                            break;
                        }
                    }
                    panel.save();
                    refreshHtml();
                }
                break;
            }
            case "audioScrub":
            {
                /* 页面拖动播放头时停声/对齐，避免暂停后音频还在响。 */
                int cursor = req.has("tick") ? req.get("tick").getAsInt() : (panel == null ? 0 : panel.getCursor());
                final int c = cursor;
                Minecraft.getInstance().execute(() -> audioPreview(panel, c, previewPlaying));
                break;
            }
            case "previewShot":
            {
                /* 抓页面预览 canvas（含后处理特效），落盘为 PNG。 */
                String data = req.has("data") ? req.get("data").getAsString() : "";
                try
                {
                    byte[] png = java.util.Base64.getDecoder().decode(data);
                    File dir = new File(Minecraft.getInstance().gameDirectory, "bbs_editor/screenshots");
                    dir.mkdirs();
                    String name = "preview_" + System.currentTimeMillis() + ".png";
                    Files.write(dir.toPath().resolve(name), png);
                    MCEFUI.injectScript("toast(" + GSON.toJson("已保存预览截图：bbs_editor/screenshots/" + name) + ");");
                }
                catch (Throwable t)
                {
                    MCEFUI.injectScript("toast('预览截图失败', true)");
                }
                break;
            }
            /* Evaluator 资产：曲线/路径/函数/修饰器/组件统一走 .eval，
             * 前端曲线库/节点图/社区上架共用这套读写（任务书 §5）。 */
            case "evalList":
            case "evalRead":
            case "evalSave":
            case "evalDelete":
            case "evalEval":
            {
                JsonObject res = evalAction(panel, action, req);
                if (req.has("__id")) res.addProperty("__id", req.get("__id").getAsString());
                MCEFUI.injectScript("window.__bbsEvalResult && window.__bbsEvalResult(" + res + ");");
                break;
            }
            /* 动画控制台：求值系统的文本入口，与节点图同一份数据（任务书批次二 §1）。 */
            case "consoleEval":
            case "consoleSave":
            case "consoleList":
            {
                JsonObject res = consoleAction(panel, action, req);
                if (req.has("__id")) res.addProperty("__id", req.get("__id").getAsString());
                MCEFUI.injectScript("window.__bbsConsoleResult && window.__bbsConsoleResult(" + res + ");");
                break;
            }
            case "exportProjectDoc":
            {
                /* 工程文档导出：此前只有 Java API，没有编辑器入口。 */
                String kind = req.has("kind") ? req.get("kind").getAsString() : "scene";
                java.io.File out = null;
                try
                {
                    if ("sequence".equals(kind))
                    {
                        SequenceManager mgr = SequenceManager.get();
                        lingfeng.bbsnext.projects.Sequence seq = (mgr == null || activeSequenceId == null)
                            ? null : mgr.getById(activeSequenceId);
                        if (seq != null) out = mgr.exportSequence(seq);
                    }
                    else
                    {
                        SceneManager mgr = SceneManager.get();
                        lingfeng.bbsnext.projects.Scene scene = mgr == null ? null : mgr.getCurrent();
                        if (scene != null) out = mgr.exportScene(scene);
                    }
                }
                catch (Throwable t)
                {
                    BBSMod.LOGGER.error("[EditorBridge] exportProjectDoc failed", t);
                }

                if (out != null)
                {
                    MCEFUI.injectScript("toast(" + GSON.toJson("已导出：" + out.getName()) + ");");
                }
                else
                {
                    MCEFUI.injectScript("toast('导出失败：当前没有激活的" + ("sequence".equals(kind) ? "序列" : "场景") + "', true);");
                }
                break;
            }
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


            return r;
        }

        if (Backpack.TYPE_CAMERAGROUP.equals(type))
        {
            String r = toBackpackCameraGroup(panel, id);


            return r;
        }

        java.util.List<String> errors = BackpackService.put(type, id);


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

        /* 角色剥离：把场景级"角色属性关键帧轨"里属于本角色的那部分一起打包。
         * 这些轨存在 Scene 而非 Replay 里，历史上放入背包会静默丢失。 */
        SceneManager sm = SceneManager.get();
        Scene sc = sm == null ? null : sm.getCurrent();

        if (sc != null)
        {
            sc.ensureActorPropTracks();
            java.util.List<Scene.ActorPropTrack> mine = new ArrayList<>();

            for (Scene.ActorPropTrack t : sc.actorPropTracks)
            {
                if (t.ri == index) mine.add(t);
            }

            if (!mine.isEmpty())
            {
                document.putString("_bbs_actor_props", GSON.toJson(mine));
            }
        }

        java.util.List<String> errors = Backpack.exportDocument(project, replay.getName(), Backpack.TYPE_REPLAY, document);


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

        int newIndex = film.replays.getAllTyped().size();
        Replay replay = film.replays.addReplay();

        replay.fromData(document);

        /* 还原随角色打包过来的属性关键帧轨，ri 重绑定到新角色下标。 */
        String propsJson = document.has("_bbs_actor_props") ? document.getString("_bbs_actor_props") : null;

        if (propsJson != null && !propsJson.isEmpty())
        {
            try
            {
                java.util.List<Scene.ActorPropTrack> tracks = GSON.fromJson(propsJson,
                    new com.google.gson.reflect.TypeToken<java.util.List<Scene.ActorPropTrack>>() {}.getType());

                SceneManager sm = SceneManager.get();
                Scene sc = sm == null ? null : sm.getCurrent();

                if (sc != null && tracks != null)
                {
                    sc.ensureActorPropTracks();

                    for (Scene.ActorPropTrack t : tracks)
                    {
                        t.ri = newIndex;
                        sc.actorPropTracks.add(t);
                    }

                    sm.saveIndex();
                }
            }
            catch (Throwable t)
            {
                BBSMod.LOGGER.warn("[Backpack] 角色属性轨还原失败: {}", t.toString());
            }

            document.remove("_bbs_actor_props");
        }

        panel.setReplay(replay);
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

        for (String key : lingfeng.bbsnext.BBSModClient.getParticles().getKeys())
        {
            scheme = key;
            break;
        }

        if (scheme != null)
        {
            pf.effect.set(scheme);
        }

        replay.label.set(name);
        panel.setReplay(replay);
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
        panel.setReplay(replay);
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
            /* .mca 离线地形的阶段 B：每 tick 推进一小片 tesselate。
               必须限时间片 —— 整段同步跑会把渲染线程堵死（实测进程被强杀）。 */
            drainMcaWorld();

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

        });
    }

    /* -------- B2: lightweight view-state patches -------- */

    /**
     * B2: Build the {@code focusedCharacter} state slice (or null when no
     *  character is focused). Mirrors the inline slice previously emitted by
     *  {@link #getStateJson(EditorBridge)} so it can be pushed on its own
     *  without rebuilding the whole editor.
     */
    /**
     * Write an editor preference back into BBSSettings, so the HTML page and the
     * settings screen always agree. The settings file is saved a couple of seconds
     * later by SettingsThread, exactly like the native settings UI does it.
     */
    private static void setEditorPref(String key, int value)
    {
        if (!"gizmoMode".equals(key) || BBSSettings.editorGizmoMode == null)
        {
            return;
        }

        BBSSettings.editorGizmoMode.set(Math.max(0, Math.min(3, value)));

        Settings bbs = BBSMod.getSettings().modules.get("bbs");

        if (bbs != null)
        {
            SettingsThread.add(bbs);
        }
    }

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
            /* 没选世界时直接绑默认世界 —— 否则预览里永远只有天空 */
            String bgWorld = (world == null || world.isEmpty()) ? defaultWorldName() : world;
            Scene scene = scenes.create(sceneName, bgWorld);

            panel.openScene(scene);
            refreshHtml();
            pushSceneLight(scene);
            pushWebglModels(panel);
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

            panel.setReplay(replay);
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

            refreshHtml();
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
        /* 轨迹类型表由注册表给出：贡献者注册新类型后，编辑器下拉自动多一项。 */
        o.add("pathTypes", lingfeng.bbsnext.paths.PathRegistry.toJson());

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
                    /* 动作绑定：片段内重复、位置绑定源/偏移、曲线缓动。 */
                    a.addProperty("loopCount", ac.loopCount.get());
                    a.addProperty("bindMode", ac.bindMode.get());
                    a.addProperty("bindTarget", ac.bindTarget.get());
                    a.addProperty("bindX", ac.bindOffsetX.get());
                    a.addProperty("bindY", ac.bindOffsetY.get());
                    a.addProperty("bindZ", ac.bindOffsetZ.get());
                    a.addProperty("ease", ac.ease.get());
                    a.addProperty("easeScript", ac.easeScript.get());
                    a.addProperty("pivotMode", ac instanceof PathActionClip ? ((PathActionClip) ac).pivotMode.get() : "none");
                    a.addProperty("pivotTarget", ac instanceof PathActionClip ? ((PathActionClip) ac).pivotTarget.get() : "");
                    a.addProperty("pivotX", ac instanceof PathActionClip ? ((PathActionClip) ac).pivotX.get() : 0F);
                    a.addProperty("pivotY", ac instanceof PathActionClip ? ((PathActionClip) ac).pivotY.get() : 0F);
                    a.addProperty("pivotZ", ac instanceof PathActionClip ? ((PathActionClip) ac).pivotZ.get() : 0F);
                    a.addProperty("anchorX", ac instanceof PathActionClip ? ((PathActionClip) ac).anchorX.get() : 0F);
                    a.addProperty("anchorY", ac instanceof PathActionClip ? ((PathActionClip) ac).anchorY.get() : 0F);
                    a.addProperty("anchorZ", ac instanceof PathActionClip ? ((PathActionClip) ac).anchorZ.get() : 0F);
                    a.addProperty("kind", clip instanceof ScriptActionClip ? "script"
                        : clip instanceof PathActionClip ? "path"
                        : clip instanceof LocomotionActionClip ? "locomotion" : "action");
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
                    /* 轨迹动作：起点/终点/朝向 + 关键点/脚本源码，检查器据此生成控件。 */
                    if (clip instanceof PathActionClip path)
                    {
                        a.addProperty("pathType", path.pathType.get());
                        a.addProperty("fromX", path.fromX.get());
                        a.addProperty("fromY", path.fromY.get());
                        a.addProperty("fromZ", path.fromZ.get());
                        a.addProperty("toX", path.toX.get());
                        a.addProperty("toY", path.toY.get());
                        a.addProperty("toZ", path.toZ.get());
                        a.addProperty("yawFrom", path.yawFrom.get());
                        a.addProperty("yawTo", path.yawTo.get());
                        a.addProperty("keysJson", path.keysJson.get());
                        a.addProperty("pathScript", path.pathScript.get());
                    }
                    /* 动作组：输出子动作，前端据此展开成"子时间轴"（倒三角）。
                     * 子动作的 tick 是相对组起点，与 ActionGroup.applyAction 一致。 */
                    if (clip instanceof lingfeng.bbsnext.film.replays.ActionGroup grp)
                    {
                        a.addProperty("kind", "group");
                        a.addProperty("author", grp.author.get());
                        a.addProperty("appliesTo", grp.appliesTo.get());
                        a.addProperty("transitionScript", grp.transitionScript.get());

                        JsonArray subs = new JsonArray();
                        int si = 0;

                        for (Clip sub : grp.subActions.get())
                        {
                            JsonObject s = new JsonObject();

                            s.addProperty("index", si);
                            s.addProperty("title", sub.title.get().isEmpty() ? "(未命名)" : sub.title.get());
                            s.addProperty("tick", sub.tick.get());
                            s.addProperty("duration", sub.duration.get());
                            s.addProperty("kind", sub instanceof ScriptActionClip ? "script"
                                : sub instanceof LocomotionActionClip ? "locomotion" : "action");

                            subs.add(s);
                            si++;
                        }

                        a.add("subs", subs);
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
                go.addProperty("bindSpec", group.bindSpec.get());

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

        /* 动作适配角色（bindSpec）编辑需要一份可用角色清单：id + 名字 + 类型。 */
        JsonArray actorOpts = new JsonArray();
        for (ActorDefinition ad : ActorLibrary.getAll())
        {
            JsonObject ao = new JsonObject();
            ao.addProperty("id", ad.id);
            ao.addProperty("name", ad.name);
            ao.addProperty("kind", ad.kind);
            actorOpts.add(ao);
        }
        o.add("actorOptions", actorOpts);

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

    /* 子时间轴：每个角色的紧凑切片（双精度通道关键帧 + 材质/药水块）。
       keyframes 数组顺序与 channelJson 一致，index 可直接用于 subTlEdit 的删改定位。 */
    private static JsonArray buildReplaySlices(Film film)
    {
        JsonArray arr = new JsonArray();
        if (film == null) return arr;
        int i = 0;
        for (Replay r : film.replays.getList())
        {
            JsonObject o = new JsonObject();
            o.addProperty("index", i);
            o.addProperty("id", String.valueOf(r.getId()));

            JsonArray ch = new JsonArray();
            for (KeyframeChannel<?> kc : r.keyframes.getChannels())
            {
                if (kc instanceof KeyframeChannel && isDoubleChannel(kc))
                {
                    ch.add(channelJson((KeyframeChannel<Double>) kc));
                }
            }
            o.add("channels", ch);

            JsonArray mats = new JsonArray();
            int mi = 0;
            for (MaterialClip mc : r.materials.getAllTyped())
            {
                JsonObject m = new JsonObject();
                m.addProperty("index", mi);
                String label = mc.type.get() == null ? "材质" : mc.type.get();
                if (mc.slot.get() != null && !mc.slot.get().isEmpty()) label += "·" + mc.slot.get();
                m.addProperty("label", label);
                m.addProperty("tick", mc.tick.get());
                m.addProperty("duration", mc.duration.get());
                m.addProperty("enabled", mc.enabled.get());
                mats.add(m);
                mi++;
            }
            o.add("materials", mats);

            JsonArray pots = new JsonArray();
            int pi = 0;
            for (PotionClip pc : r.potions.getAllTyped())
            {
                JsonObject p = new JsonObject();
                p.addProperty("index", pi);
                p.addProperty("label", pc.name.get() == null || pc.name.get().isEmpty() ? pc.effect.get() : pc.name.get());
                p.addProperty("tick", pc.tick.get());
                p.addProperty("duration", pc.duration.get());
                p.addProperty("enabled", pc.enabled.get());
                pots.add(p);
                pi++;
            }
            o.add("potions", pots);

            arr.add(o);
            i++;
        }
        return arr;
    }

    /* 子时间轴写通道：不经动作编辑器，直接改某个角色的关键帧时间 / 材质块 / 药水块起点。 */
    private static void subTlEdit(UIFilmPanel panel, String replayId, String kind, String channel, int index, int tick)
    {
        Film film = panel.getData();
        if (film == null || replayId == null || replayId.isEmpty()) return;
        Replay replay = null;
        for (Replay r : film.replays.getList())
        {
            if (replayId.equals(String.valueOf(r.getId())))
            {
                replay = r;
                break;
            }
        }
        if (replay == null) return;

        if ("key".equals(kind))
        {
            KeyframeChannel<Double> ch = findDoubleChannel(replay, channel);
            if (ch == null) return;
            List<Keyframe<Double>> kfs = ch.getKeyframes();
            if (index < 0 || index >= kfs.size()) return;
            double value = kfs.get(index).getValue();
            int nt = Math.max(0, tick);
            BaseValue.edit(film, f ->
            {
                kfs.remove(index);
                ch.insert(nt, value);
            });
        }
        else if ("material".equals(kind))
        {
            java.util.List<MaterialClip> list = replay.materials.getAllTyped();
            if (index < 0 || index >= list.size()) return;
            int nt = Math.max(0, tick);
            BaseValue.edit(film, f -> list.get(index).tick.set(nt));
        }
        else if ("potion".equals(kind))
        {
            java.util.List<PotionClip> list = replay.potions.getAllTyped();
            if (index < 0 || index >= list.size()) return;
            int nt = Math.max(0, tick);
            BaseValue.edit(film, f -> list.get(index).tick.set(nt));
        }
        refreshHtml();
    }

    private static String storeBaseCache;
    private static long storeBaseAt;

    /** 商店地址：读 config/bbs-n/store.json 的 {@code url} 字段，缓存 10s，缺省 localhost:8080。 */
    /**
     * 社区商店下载的字节落库。按文件后缀分流到对应资源库，写完 reload 让素材箱可见。
     * 返回 JSON 供页面 __bbsStoreImportResult 回调。
     */
    private static JsonObject importStoreAsset(JsonObject req)
    {
        JsonObject out = new JsonObject();

        try
        {
            String data = req.has("data") ? req.get("data").getAsString() : "";
            String fileName = req.has("fileName") ? req.get("fileName").getAsString() : "";

            if (data.isEmpty())
            {
                out.addProperty("ok", false);
                out.addProperty("error", "空文件");
                return out;
            }

            byte[] bytes = java.util.Base64.getDecoder().decode(data);
            String lower = fileName.toLowerCase();

            if (lower.endsWith(".bsa"))
            {
                ActorDefinition def = ActorDefinition.fromJson(
                    com.google.gson.JsonParser.parseString(new String(bytes, java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject());
                ActorLibrary.save(def);
                ActorLibrary.reload();
            }
            else if (lower.endsWith(".bsi"))
            {
                ItemDefinition def = ItemDefinition.fromJson(
                    com.google.gson.JsonParser.parseString(new String(bytes, java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject());
                ItemLibrary.save(def);
                ItemLibrary.reload();
            }
            else if (lower.endsWith(".bsm"))
            {
                lingfeng.bbsnext.actors.ModuleDefinition def = lingfeng.bbsnext.actors.ModuleDefinition.fromJson(
                    com.google.gson.JsonParser.parseString(new String(bytes, java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject());
                ModuleRegistry.save(def);
                ModuleRegistry.reload();
            }
            else if (lower.endsWith(".bsac"))
            {
                /* 动作组：写到动作库目录，随后全量重载。 */
                java.nio.file.Path dir = ActionGroupLibrary.getFolder().toPath();
                java.nio.file.Files.createDirectories(dir);
                java.nio.file.Files.write(dir.resolve(safeStoreName(fileName)), bytes);
                ActionGroupLibrary.loadAll();
            }
            else
            {
                out.addProperty("ok", false);
                out.addProperty("error", "不支持的文件类型: " + fileName);
                return out;
            }

            out.addProperty("ok", true);
            out.addProperty("name", fileName);
        }
        catch (Throwable t)
        {
            out.addProperty("ok", false);
            out.addProperty("error", t.toString());
            BBSMod.LOGGER.warn("[Store] 导入失败: {}", t.toString());
        }

        return out;
    }

    /** 商店文件名消毒：去路径分隔符，防目录穿越。 */
    private static String safeStoreName(String name)
    {
        String n = name.replace('\\', '/');
        int slash = n.lastIndexOf('/');
        if (slash >= 0) n = n.substring(slash + 1);
        return n.replace("..", "_").trim();
    }

    private static String storeBaseUrl()
    {
        long now = System.currentTimeMillis();
        if (storeBaseCache != null && now - storeBaseAt < 10000) return storeBaseCache;
        String url = "http://localhost:8080";
        try
        {
            java.nio.file.Path p = Minecraft.getInstance().gameDirectory.toPath()
                .resolve("config").resolve("bbs-n").resolve("store.json");
            if (java.nio.file.Files.exists(p))
            {
                JsonObject o = new Gson().fromJson(java.nio.file.Files.readString(p), JsonObject.class);
                if (o != null && o.has("url") && !o.get("url").getAsString().isEmpty())
                {
                    url = o.get("url").getAsString();
                }
            }
        }
        catch (Exception ignored) {}
        storeBaseCache = url;
        storeBaseAt = now;
        return url;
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

    /** 动作库预设：{标题, 片段类型, 子参数, 图标, 一句话说明, 是否开发者向}。
     *  单一事实源：既喂素材箱卡片（getStateJson），也喂老的动作创建菜单。 */
    private static final String[][] ACTION_PRESETS = {
        {"走路", "locomotion", "walk", "character", "角色向前走 · 20 帧", "false"},
        {"奔跑", "locomotion", "run", "character", "跑步循环 · 20 帧", "false"},
        {"空闲", "locomotion", "idle", "character", "原地待机 · 20 帧", "false"},
        {"攻击", "attack", null, "entity", "挥拳攻击 · 20 帧", "false"},
        {"挥击", "swipe", null, "item", "手臂挥动 · 20 帧", "false"},
        {"破坏方块", "break_block", null, "work", "对着方块挖掘 · 20 帧", "false"},
        {"放置方块", "place_block", null, "work", "放下方块 · 20 帧", "false"},
        {"钓鱼", "use_item", "fishing_rod", "item", "持竿钓鱼 · 20 帧", "false"},
        {"聊天", "chat", null, "info", "播放聊天消息 · 20 帧", "false"},
        {"命令", "command", null, "code", "执行一条命令 · 20 帧", "false"},
        {"丢物品", "drop_item", null, "item", "丢出手上物品 · 20 帧", "false"},
        {"脚本动作", "script", null, "code", "用 JavaScript 自定义（开发者）", "true"},
        {"轨迹动作", "path_follow", null, "map", "自定义移动轨迹（开发者）", "true"}
    };

    /** 把预设清单推给页面，卡片按此渲染，不再靠前后端各写一份索引顺序。 */
    private static com.google.gson.JsonArray actionPresetsJson()
    {
        com.google.gson.JsonArray arr = new com.google.gson.JsonArray();

        for (String[] p : ACTION_PRESETS)
        {
            com.google.gson.JsonObject o = new com.google.gson.JsonObject();

            o.addProperty("title", p[0]);
            o.addProperty("type", p[1]);
            o.addProperty("icon", p[3]);
            o.addProperty("desc", p[4]);
            o.addProperty("advanced", Boolean.parseBoolean(p[5]));
            arr.add(o);
        }

        return arr;
    }

    private static void aeCreateAction(UIFilmPanel panel, int presetIndex)
    {
        Film film = panel.getData();
        int ri = editorReplayIndex();
        if (film == null || ri < 0 || ri >= film.replays.getList().size()) return;
        Replay replay = film.replays.getList().get(ri);
        if (presetIndex < 0 || presetIndex >= ACTION_PRESETS.length) return;
        if (!"action".equals(replay.characterType.get()))
        {
            MCEFUI.injectScript("toast('关键帧角色不支持动作，请先设为动作角色', true)");
            return;
        }
        addActionPreset(film, replay, ACTION_PRESETS[presetIndex]);
        refreshHtml();
    }

    /** 真正把一条预设插进角色轨；aeCreateAction 与 actionQuickAdd 共用。 */
    private static void addActionPreset(Film film, Replay replay, String[] p)
    {
        BaseValue.edit(film, f ->
        {
            Clip c = BBSMod.getFactoryActionClips().create(Link.bbs(p[1]));
            if (c instanceof ActionClip ac)
            {
                ac.title.set(p[0]);
                ac.duration.set(20);
                if (c instanceof LocomotionActionClip loc && p[2] != null) loc.mode.set(p[2]);
                if (c instanceof ItemActionClip item && p[2] != null) item.itemStack.set(p[2].equals("fishing_rod") ? new ItemStack(Items.FISHING_ROD) : ItemStack.EMPTY);
                if (c instanceof PathActionClip path)
                {
                    /* 新建一个轨迹动作就给可见的默认值：从角色起点向右 4 格，
                     * 拖进角色轨后立刻能看出效果，再在检查器里改起点终点。 */
                    float x = replay.keyframes.x.interpolate(0).floatValue();
                    float y = replay.keyframes.y.interpolate(0).floatValue();
                    float z = replay.keyframes.z.interpolate(0).floatValue();
                    path.fromX.set(x); path.fromY.set(y); path.fromZ.set(z);
                    path.toX.set(x + 4F); path.toY.set(y); path.toZ.set(z);
                }
                replay.actions.addClip(ac);
                actionEditorSelected = replay.actions.get().size() - 1;
            }
        });
    }

    /**
     * 小白路径：点素材箱的一张动作卡片 = 有角色就加到该角色、没角色自动建一个，
     * 然后立刻启动真实预览。脚本/轨迹类预设不在素材箱卡片里出现，但后端仍允许。
     */
    private static void actionQuickAdd(UIFilmPanel panel, int presetIndex)
    {
        Film film = panel == null ? null : panel.getData();

        if (film == null || presetIndex < 0 || presetIndex >= ACTION_PRESETS.length)
        {
            return;
        }

        int ri = editorReplayIndex();
        Replay replay = ri >= 0 && ri < film.replays.getList().size()
            ? film.replays.getList().get(ri) : null;

        /* 没有选中角色时自动建一个动作角色，别让新手卡在"先建角色"这一步。
         * 复用 createCharacter 的真实落盘链路，只把结果留在本方法内继续用。 */
        if (replay == null || !"action".equals(replay.characterType.get()))
        {
            final int newIndex = film.replays.getList().size();
            Minecraft.getInstance().execute(() ->
            {
                createCharacter(panel, "动作角色", "MODEL", "action", "", true, true, false);
                Film f2 = panel.getData();
                Replay r2 = f2 != null && newIndex < f2.replays.getList().size()
                    ? f2.replays.getList().get(newIndex) : null;

                if (r2 == null)
                {
                    return;
                }

                addActionPreset(f2, r2, ACTION_PRESETS[presetIndex]);
                focusedCharacterIndex = newIndex;
                focusedCharacterId = replayIdByIndex(f2, newIndex);
                actionEditorReplay = newIndex;
                actionEditorReplayId = focusedCharacterId;
                refreshHtml();
                pushWebglModels(panel);
                aePreviewStart(panel);
            });

            return;
        }

        addActionPreset(film, replay, ACTION_PRESETS[presetIndex]);
        refreshHtml();
        aePreviewStart(panel);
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
        /* 页面 WebGL 画布自带完整的 orbit / 选角 / gizmo / 滚轮推拉实现，
           预览区一切输入都归页面，Java 不吞任何事件（指针归属页面时）。 */
        if (pagePointerOwner)
        {
            return false;
        }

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
        /* 指针压在 HTML 层上时滚轮归那个层（对话框里的下拉、列表要能滚）→ 放行。 */
        if (pagePointerOwner)
        {
            return false;
        }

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

    /** 网页 WebGL 渲染器是否已接管预览渲染。为 true 时 Java 侧不再做任何
     *  原生预览绘制（角色/模型/粒子/编辑器面板背景），避免与页面重复渲染。
     *  由页面发送 webglPreview{on:true} 置位。 */
    public static boolean isWebglPreviewActive()
    {
        return webglPreviewActive;
    }

    /** 指针归属：为 true 表示**页面要自己处理这一下指针**，Java 必须原样放行。
     *
     *  <p>{@link #aePreviewCameraStart}/{@link #aePreviewCameraScroll} 会在预览视口矩形内
     *  吞掉左键与滚轮，用来拖动旋转 3D 相机。但视口里除了 3D 画面，还压着大量必须由
     *  HTML 自己处理的元素 —— 居中弹出的对话框（矩形与视口重叠）、右键菜单、gizmo 工具条、
     *  视口右上角工具按钮、插件页面。这些点击过去全部被 Java 吃掉，表现就是
     *  "弹窗看得见、确定取消点不动""右键菜单点了没反应"。</p>
     *
     *  <p>指针下面到底压着什么，只有页面知道（{@code document.elementFromPoint}），
     *  所以由页面在指针移动与浮层开关时上报这个状态，Java 不再自己猜。
     *  这样 3D 区域照旧能拖相机，HTML 区域照旧能点 —— 两边互不侵占。</p> */
    /** 指针归属（v2 黑名单制）：默认 HTML 接管一切点击（fail-open），
     *  页面只在指针压到 3D 画布本身时才上报 html:0 交还 Java。 */
    private static volatile boolean pagePointerOwner = true;

    /* ---------------- 离线导出：网页逐帧渲染 -> WebCodecs H.264 -> MP4 分块回传 ----------------
     * 导出不再是「实时录屏」：网页用 WebCodecs 离线逐帧编码 H.264，再用 mp4-muxer 封成 MP4，
     * 最后按块回传这里落盘。控制台通道单包不宜过大，故按 256KB 原始字节分块（见 editor_ui.html）。
     * 角色姿态由 Java 按 tick 插值后一次性喂给网页（handleExportAnim），
     * 这样编码阶段完全离线、无需逐帧往返。 */

    private static java.io.ByteArrayOutputStream videoSink = null;
    private static String videoSinkName = "bbs_export";
    private static String videoSinkExt = "mp4";
    private static boolean videoSinkGif = false;
    private static final java.util.List<String> videoSinkTextures = new java.util.ArrayList<>();
    private static int videoSinkNext = 0;
    private static int videoSinkGot = 0;
    private static int videoSinkSize = 0;

    /** 网页请求一批 tick 的角色变换（导出时逐帧查表，避免编码期间往返）。 */
    private static void handleExportAnim(UIFilmPanel panel, JsonObject req)
    {
        Film film = panel == null ? null : panel.getData();

        if (film == null || !req.has("ticks") || !req.get("ticks").isJsonArray())
        {
            MCEFUI.injectScript("window.bbsGlSetAnim && window.bbsGlSetAnim([]);");

            return;
        }

        JsonArray out = new JsonArray();

        for (JsonElement e : req.getAsJsonArray("ticks"))
        {
            int tick = e.getAsInt();
            JsonArray arr = new JsonArray();
            int ri = 0;

            for (Replay r : film.replays.getList())
            {
                if (r.form.get() instanceof ModelForm)
                {
                    JsonObject t = webglTransform(r, tick, ri);
                    t.addProperty("ri", ri);
                    arr.add(t);
                }

                ri++;
            }

            JsonObject o = new JsonObject();
            o.addProperty("tick", tick);
            o.add("t", arr);
            o.add("c", webglCameraPose(film, tick));   /* 导出该 tick 用相机视角；无相机则回落 0,0,0 */
            out.add(o);
        }

        BBSMod.LOGGER.info("[EditorBridge] exportAnim: {} ticks ({} replays)", out.size(), film.replays.getList().size());
        MCEFUI.injectScript("window.bbsGlSetAnim && window.bbsGlSetAnim(" + out + ");");
    }

    /** 开始接收一个导出文件。 */
    private static void videoBegin(JsonObject req)
    {
        int size = req.has("size") ? req.get("size").getAsInt() : (1 << 20);

        videoSink = new java.io.ByteArrayOutputStream(Math.max(1 << 16, Math.min(size, 1 << 30)));
        videoSinkName = req.has("name") ? req.get("name").getAsString() : "bbs_export";
        videoSinkName = videoSinkName.replaceAll("[^A-Za-z0-9_\\-]", "_");
        videoSinkExt = req.has("ext") ? req.get("ext").getAsString().replaceAll("[^A-Za-z0-9]", "") : "mp4";
        videoSinkGif = req.has("gif") && req.get("gif").getAsBoolean();
        videoSinkTextures.clear();
        if (req.has("textures") && req.get("textures").isJsonArray())
        {
            for (com.google.gson.JsonElement e : req.getAsJsonArray("textures"))
            {
                String b = e.getAsString();
                if (b.matches("bbs_(models|world|blocks|extra)")) videoSinkTextures.add(b);
            }
        }
        videoSinkNext = 0;
        videoSinkGot = 0;
        videoSinkSize = size;

        BBSMod.LOGGER.info("[EditorBridge] video begin: {}.{} ({} bytes)", videoSinkName, videoSinkExt, size);
    }

    private static void videoChunk(JsonObject req)
    {
        if (videoSink == null)
        {
            BBSMod.LOGGER.warn("[EditorBridge] videoChunk without videoBegin");

            return;
        }

        int idx = req.has("idx") ? req.get("idx").getAsInt() : -1;

        if (idx != videoSinkNext)
        {
            BBSMod.LOGGER.warn("[EditorBridge] video chunk out of order: got {} expected {}", idx, videoSinkNext);

            return;
        }

        try
        {
            byte[] bytes = java.util.Base64.getDecoder().decode(req.get("data").getAsString());

            videoSink.write(bytes);
            videoSinkNext++;
            videoSinkGot += bytes.length;
        }
        catch (Throwable t)
        {
            BBSMod.LOGGER.error("[EditorBridge] video chunk {} failed", idx, t);
        }
    }

    private static void videoEnd()
    {
        if (videoSink == null)
        {
            return;
        }

        try
        {
            java.io.File dir = lingfeng.bbsnext.client.BBSRendering.getVideoFolder();

            dir.mkdirs();

            java.io.File out = new java.io.File(dir, videoSinkName + "." + videoSinkExt);

            java.nio.file.Files.write(out.toPath(), videoSink.toByteArray());

            if (videoSinkSize > 0 && videoSinkGot != videoSinkSize)
            {
                /* 控制台通道若在传输中截断，这里能立刻看出来（否则只是一个损坏的 MP4 / OBJ） */
                BBSMod.LOGGER.error("[EditorBridge] video size mismatch: got {} of {} bytes ({} chunks) - transport truncated",
                    videoSinkGot, videoSinkSize, videoSinkNext);
            }

            if ("obj".equals(videoSinkExt))
            {
                /* 贴图已由页面单独落盘；这里只为真实存在的 PNG 写 map_Kd，避免指向空文件。 */
                java.util.Map<String, String> tex = new java.util.HashMap<>();
                for (String b : videoSinkTextures)
                {
                    String fileName = videoSinkName + "_" + b + ".png";
                    if (new java.io.File(dir, fileName).isFile()) tex.put(b, fileName);
                }

                StringBuilder mtl = new StringBuilder("# BBS NEXT (LingPu) materials\n")
                    .append("# static frame snapshot; map_Kd only for buckets with a real texture\n");
                appendMtl(mtl, "bbs_models", 0.62, 0.66, 0.72, 10, tex);
                appendMtl(mtl, "bbs_world", 0.78, 0.78, 0.78, 8, tex);
                appendMtl(mtl, "bbs_blocks", 0.72, 0.72, 0.72, 8, tex);
                appendMtl(mtl, "bbs_extra", 0.70, 0.70, 0.70, 8, tex);
                java.nio.file.Files.writeString(new java.io.File(dir, videoSinkName + ".mtl").toPath(), mtl.toString());
            }
            else if (videoSinkGif && "mp4".equals(videoSinkExt))
            {
                final java.io.File mp4 = out;
                new Thread(() -> convertToGif(mp4), "bbs-gif-export").start();
            }

            BBSMod.LOGGER.info("[EditorBridge] asset exported: {} ({} KB, {} chunks)", out, videoSinkGot / 1024, videoSinkNext);
            /* 贴图只是 OBJ 的附属文件，别为每张 PNG 弹一次「导出完成」。 */
            if (!"png".equals(videoSinkExt))
            {
                MCEFUI.injectScript("window.__bbsExportDone && window.__bbsExportDone(" + GSON.toJson(out.getName()) + ");");
            }
        }
        catch (Throwable t)
        {
            BBSMod.LOGGER.error("[EditorBridge] videoEnd failed", t);
        }
        finally
        {
            videoSink = null;
        }
    }

    /** 递归收集 assets 目录下的外部资产相对路径（/ 分隔），交给 WorkPackage.Spec。 */
    private static void collectWorkAssets(java.io.File root, String prefix,
        lingfeng.bbsnext.distribution.WorkPackage.Spec spec)
    {
        java.io.File[] fs = root.listFiles();
        if (fs == null) return;

        for (java.io.File f : fs)
        {
            String rel = prefix.isEmpty() ? f.getName() : prefix + "/" + f.getName();
            if (f.isDirectory()) collectWorkAssets(f, rel, spec);
            else spec.asset(rel);
        }
    }

    private static void appendMtl(StringBuilder sb, String name, double r, double g, double b, int ns,
        java.util.Map<String, String> tex)
    {
        sb.append("newmtl ").append(name)
            .append("\nKd ").append(r).append(' ').append(g).append(' ').append(b)
            .append("\nKa 0.10 0.10 0.10\nKs 0.05 0.05 0.05\nNs ").append(ns).append('\n');

        String t = tex.get(name);
        if (t != null) sb.append("map_Kd ").append(t).append('\n');
        sb.append('\n');
    }

    /** 定位 ffmpeg：显式环境变量 → 游戏目录 → 用户本机安装 → PATH。 */
    private static java.io.File findFfmpeg()
    {
        String[] candidates = new String[] {
            System.getenv("BBS_FFMPEG"),
            new java.io.File(Minecraft.getInstance().gameDirectory, "bbs_editor/ffmpeg.exe").getAbsolutePath(),
            new java.io.File(Minecraft.getInstance().gameDirectory, "bbs_editor/ffmpeg").getAbsolutePath(),
            "D:/DEV/ffmpeg/ffmpeg.exe",
            "ffmpeg"
        };

        for (String c : candidates)
        {
            if (c == null || c.isEmpty()) continue;
            java.io.File f = new java.io.File(c);
            if (f.isFile() && f.canExecute()) return f;
        }

        /* PATH 查找没有绝对路径，交给 ProcessBuilder 自己解析。 */
        return new java.io.File("ffmpeg");
    }

    /** MP4 → GIF：调外部 ffmpeg，调色板两遍法保证画质。异步执行，不阻塞游戏线程。 */
    private static void convertToGif(java.io.File mp4)
    {
        java.io.File gif = new java.io.File(mp4.getParentFile(), mp4.getName().replaceAll("\\.mp4$", "") + ".gif");

        try
        {
            java.io.File exe = findFfmpeg();
            /* 裸命令名必须原样交给 ProcessBuilder，绝对化会变成「游戏目录/ffmpeg」而找不到 PATH。 */
            String cmd = exe.getPath().indexOf('/') < 0 && exe.getPath().indexOf('\\') < 0
                ? exe.getPath() : exe.getAbsolutePath();
            ProcessBuilder pb = new ProcessBuilder(
                cmd, "-y", "-i", mp4.getAbsolutePath(),
                "-vf", "fps=12,scale=480:-2:flags=lanczos,split[s0][s1];[s0]palettegen[p];[s1][p]paletteuse",
                "-loop", "0", gif.getAbsolutePath());
            pb.redirectErrorStream(true);
            Process p = pb.start();
            String log = new String(p.getInputStream().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            int code = p.waitFor();

            if (code != 0)
            {
                throw new IllegalStateException("ffmpeg exit=" + code + " " + log.substring(Math.max(0, log.length() - 600)));
            }

            BBSMod.LOGGER.info("[EditorBridge] gif exported: {}", gif);
            Minecraft.getInstance().execute(() -> MCEFUI.injectScript("toast(" + GSON.toJson("已导出 GIF：" + gif.getName()) + ");"));
        }
        catch (Throwable t)
        {
            BBSMod.LOGGER.error("[EditorBridge] gif export failed", t);
            String msg = t.getMessage() == null ? t.toString() : t.getMessage();
            Minecraft.getInstance().execute(() -> MCEFUI.injectScript(
                "toast(" + GSON.toJson("GIF 导出失败：" + msg) + ", true);"));
        }
    }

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

    /** 编辑器预览的音频驱动：复用游戏内 AudioClientClip 的同一套 SoundManager，
     *  按播放头定位到 clip 内的相对秒数。后台播放循环通过 Minecraft.execute
     *  把 OpenAL 操作切回主线程；不在有效区间的 link 立即 stop，避免暂停后还在响。 */
    private static void audioPreview(UIFilmPanel panel, int cursor, boolean playing)
    {
        lingfeng.bbsnext.film.Film film = panel == null ? null : panel.getData();

        if (film == null) return;

        java.util.Set<lingfeng.bbsnext.resources.Link> active = new java.util.HashSet<>();

        for (lingfeng.bbsnext.utils.clips.Clip c : film.camera.get())
        {
            if (!(c instanceof lingfeng.bbsnext.camera.clips.misc.AudioClip)) continue;
            lingfeng.bbsnext.camera.clips.misc.AudioClip a =
                (lingfeng.bbsnext.camera.clips.misc.AudioClip) c;
            lingfeng.bbsnext.resources.Link link = a.audio.get();

            if (link == null || !a.enabled.get()) continue;

            int local = cursor - a.tick.get();

            if (!playing || local < 0 || local >= a.duration.get()) continue;

            active.add(link);

            try
            {
                lingfeng.bbsnext.audio.SoundPlayer p = lingfeng.bbsnext.BBSModClient.getSounds().playUnique(link);

                if (p == null) continue;

                if (!p.isPlaying()) p.play();

                float t = lingfeng.bbsnext.camera.utils.TimeUtils.toSeconds(a.offset.get()) + local / 20F;

                if (Math.abs(p.getPlaybackPosition() - t) > 0.05F) p.setPlaybackPosition(t);
            }
            catch (Throwable t)
            {
                BBSMod.LOGGER.warn("[EditorBridge] audio preview failed for {}", link, t);
            }
        }

        for (lingfeng.bbsnext.utils.clips.Clip c : film.camera.get())
        {
            if (!(c instanceof lingfeng.bbsnext.camera.clips.misc.AudioClip)) continue;
            lingfeng.bbsnext.resources.Link link =
                ((lingfeng.bbsnext.camera.clips.misc.AudioClip) c).audio.get();
            if (link != null && !active.contains(link)) lingfeng.bbsnext.BBSModClient.getSounds().stop(link);
        }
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
                Minecraft.getInstance().execute(() -> audioPreview(panel, panel.getCursor(), false));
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
        /* 告诉网页当前是否在播放，renderTimeline 据此自动跟随播放头（必剪手感） */
        MCEFUI.injectScript("window.__tlPlaying=" + previewPlaying + ";");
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
            pushWebglTransforms(panel);
            final int audioCursor = cursor;
            Minecraft.getInstance().execute(() -> audioPreview(panel, audioCursor, true));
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
        /* 原版 PiP 主预览渲染已删除：网页 WebGL 渲染器（editor_ui.html 内 GLR）是唯一的预览面，
         * 角色/世界/动画全部由它负责。mainPreviewSubmitPip 不再绘制任何原生 PiP 画面。 */
        return;
    }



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
        int cursor = panel.getCursor();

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

                        /* 骨骼/肢体列表：把模型真实的 group（骨骼）按层级顺序推给页面，
                         * 检视面板据此列出"这个角色有哪些肢体"，不再靠猜。 */
                        JsonArray bones = new JsonArray();
                        for (ModelGroup g : model.getOrderedGroups())
                        {
                            JsonObject bo = new JsonObject();
                            bo.addProperty("id", g.id);
                            bo.addProperty("visible", g.visible);
                            bo.addProperty("parent", g.parent == null ? "" : g.parent.id);
                            bones.add(bo);
                        }
                        m.add("bones", bones);

                        JsonObject tf = webglTransform(r, cursor, ri);
                        m.addProperty("px", tf.get("px").getAsFloat());
                        m.addProperty("py", tf.get("py").getAsFloat());
                        m.addProperty("pz", tf.get("pz").getAsFloat());
                        m.addProperty("ms", tf.get("ms").getAsFloat());
                        m.addProperty("ry", tf.get("ry").getAsFloat());
                        m.addProperty("rp", tf.get("rp").getAsFloat());
                        m.addProperty("hasPos", !r.keyframes.x.isEmpty());
                        models.add(m);
                    }
                }
                else if (r.form.get() instanceof MobForm mb)
                {
                    /* 玩家皮肤 / 原版生物角色：走 MobPreviewBakery 把实体模型烘成
                     * 同构 quads（entry 字段与 ModelForm 完全一致，页面零改动）。 */
                    MobPreviewBakery.BakedMesh baked = MobPreviewBakery.bake(mb);

                    if (baked != null && baked.quads.size() >= 20)
                    {
                        JsonObject m = new JsonObject();

                        m.addProperty("replay", ri);
                        m.addProperty("label", r.getName());
                        m.addProperty("tw", 64);
                        m.addProperty("th", 64);
                        m.addProperty("texture", baked.texture);
                        m.add("quads", baked.quads);
                        JsonObject tf = webglTransform(r, cursor, ri);
                        m.addProperty("px", tf.get("px").getAsFloat());
                        m.addProperty("py", tf.get("py").getAsFloat());
                        m.addProperty("pz", tf.get("pz").getAsFloat());
                        m.addProperty("ms", tf.get("ms").getAsFloat());
                        m.addProperty("ry", tf.get("ry").getAsFloat());
                        m.addProperty("rp", tf.get("rp").getAsFloat());
                        m.addProperty("hasPos", !r.keyframes.x.isEmpty());
                        models.add(m);
                    }
                }

                ri++;
            }
        }

        JsonObject root = new JsonObject();

        root.add("models", models);
        MCEFUI.injectScript("window.bbsGlSetModels && window.bbsGlSetModels(" + root + ");");
        pushWebglTransforms(panel);
    }

    /** 计算单个角色(Replay)在指定 tick 的世界变换，写成网页可直接消费的字段。
     *  px/py/pz 为网页坐标（与世界地形同一套映射），ms 为模型缩放，ry/rp 为弧度制朝向。
     *  无位置关键帧的角色回落为原点排布的静态占位（保留旧行为，便于没动画的模型也可见）。 */
    /** 某一 tick 上「时间轴相机」的位姿，已换算成网页坐标（与角色同一套映射）。
     *  {@code has=false} 表示该 tick 没有任何启用的相机 clip 覆盖 —— 网页此时回落到默认 0,0,0。
     *  朝向与 MC 一致：yaw=0 面向 +Z，pitch 为正表示俯视。 */
    private static JsonObject webglCameraPose(Film film, int tick)
    {
        JsonObject o = new JsonObject();

        o.addProperty("has", false);
        o.addProperty("x", 0F);
        o.addProperty("y", 0F);
        o.addProperty("z", 0F);
        o.addProperty("yaw", 0F);
        o.addProperty("pitch", 0F);

        if (film == null)
        {
            return o;
        }

        for (Clip c : film.camera.get())
        {
            if (c == null || !c.enabled.get() || !(c instanceof CameraClip))
            {
                continue;
            }

            int t0 = c.tick.get();
            int span = Math.max(1, c.duration.get());

            if (tick < t0 || tick >= t0 + span)
            {
                continue;
            }

            try
            {
                CameraClipContext ctx = new CameraClipContext();
                Position pos = new Position();

                ctx.setup(tick, 0);
                ctx.apply((CameraClip) c, pos);

                o.addProperty("has", true);
                o.addProperty("x", (float) (pos.point.x * WEBGL_HSCALE));
                o.addProperty("y", (float) ((pos.point.y - WEBGL_SEA) * WEBGL_VSCALE + WEBGL_VBASE));
                o.addProperty("z", (float) (pos.point.z * WEBGL_HSCALE));
                o.addProperty("yaw", (float) Math.toRadians(pos.angle.yaw + WEBGL_YAW_OFFSET_DEG));
                o.addProperty("pitch", (float) Math.toRadians(pos.angle.pitch));
            }
            catch (Throwable t)
            {
                BBSMod.LOGGER.warn("[EditorBridge] camera pose at tick {} failed: {}", tick, t.getMessage());
            }

            break;
        }

        return o;
    }

    private static JsonObject webglTransform(Replay r, int cursor, int ri)
    {
        JsonObject t = new JsonObject();

        if (!r.keyframes.x.isEmpty())
        {
            double x = r.keyframes.x.interpolate(cursor);
            double y = r.keyframes.y.interpolate(cursor);
            double z = r.keyframes.z.interpolate(cursor);
            double yaw = r.keyframes.yaw.interpolate(cursor);
            double pitch = r.keyframes.pitch.interpolate(cursor);

            t.addProperty("px", (float) (x * WEBGL_HSCALE));
            t.addProperty("py", (float) ((y - WEBGL_SEA) * WEBGL_VSCALE + WEBGL_VBASE));
            t.addProperty("pz", (float) (z * WEBGL_HSCALE));
            t.addProperty("ms", WEBGL_HSCALE);
            t.addProperty("ry", (float) Math.toRadians(yaw + WEBGL_YAW_OFFSET_DEG));
            t.addProperty("rp", (float) Math.toRadians(pitch));
        }
        else
        {
            t.addProperty("px", ri * 2.2F);
            t.addProperty("py", 0F);
            t.addProperty("pz", 0F);
            t.addProperty("ms", 1F);
            t.addProperty("ry", 0F);
            t.addProperty("rp", 0F);
        }

        /* Uniform scale, driven by the viewport gizmo's scale handle. An empty
         * channel means an older save (or a replay nobody scaled yet) -> 1. */
        t.addProperty("sc", r.keyframes.scale.isEmpty() ? 1F : r.keyframes.scale.interpolate(cursor).floatValue());

        return t;
    }

    /** 仅推送每个角色在**当前游标**下的变换（不含 mesh/纹理，开销极小）。
     *  由播放循环(20Hz)与拖拽/跳转游标时调用，使网页预览随动画实时移动角色。 */
    private static void pushWebglTransforms(UIFilmPanel panel)
    {
        Film film = panel.getData();

        if (film == null)
        {
            return;
        }

        int cursor = panel.getCursor();
        JsonArray arr = new JsonArray();
        int ri = 0;

        for (Replay r : film.replays.getList())
        {
            if (r.form.get() instanceof ModelForm)
            {
                JsonObject t = webglTransform(r, cursor, ri);
                t.addProperty("ri", ri);
                arr.add(t);
            }

            ri++;
        }

        MCEFUI.injectScript("window.bbsGlSetTransforms && window.bbsGlSetTransforms(" + arr + "," + cursor + ");");
        MCEFUI.injectScript("window.bbsGlSetCam && window.bbsGlSetCam(" + webglCameraPose(film, cursor) + ");");
    }

    /** 预览区 gizmo 写回：把角色的世界坐标(方块单位)/朝向(度)/缩放以关键帧形式插在播放头。
     *  x/y/z/yaw/pitch/scale 任一字段存在才写该通道；commit=true 时落盘并刷新编辑器，
     *  否则只插关键帧并推变换（用于拖拽中实时预览，避免每帧刷新 UI 污染撤销栈）。 */
    private static void pushWebglActorPos(UIFilmPanel panel, JsonObject req)
    {
        if (!req.has("ri"))
        {
            return;
        }

        int ri = req.get("ri").getAsInt();
        Film film = panel.getData();

        if (film == null || ri < 0 || ri >= film.replays.getList().size())
        {
            return;
        }

        Replay replay = film.replays.getList().get(ri);

        /* 任意形态的角色都能拖（位置/朝向关键帧与形态无关；原来只允许 ModelForm，
         * 导致生物/方块/粒子角色在画布上拖不动）。 */

        int tick = panel.getCursor();
        boolean commit = req.has("commit") && req.get("commit").getAsBoolean();

        BaseValue.edit(film, f ->
        {
            Replay r = f.replays.getList().get(ri);

            if (req.has("x")) r.keyframes.x.insert(tick, req.get("x").getAsDouble());
            if (req.has("y")) r.keyframes.y.insert(tick, req.get("y").getAsDouble());
            if (req.has("z")) r.keyframes.z.insert(tick, req.get("z").getAsDouble());
            if (req.has("yaw")) r.keyframes.yaw.insert(tick, req.get("yaw").getAsDouble());
            if (req.has("pitch")) r.keyframes.pitch.insert(tick, req.get("pitch").getAsDouble());

            /* 缩放（手柄的「角度」档）。夹住上下限，避免拖成 0 或负数把模型翻没。 */
            if (req.has("scale"))
            {
                double sc = req.get("scale").getAsDouble();

                r.keyframes.scale.insert(tick, Math.max(0.05D, Math.min(16D, sc)));
            }
        });

        pushWebglTransforms(panel);

        if (commit)
        {
            /* 提交编辑后回推检视面板，让变换输入即时反映落帧值（规范 §3.5 方案 A） */
            pushActorInspector(panel, replay.getId(), ri);
            refreshHtml();
        }
    }

    /** 把环境推给页面：时间(来自播放头 tick)、雾色、可选光影包、可用生物列表，
     *  并注入已注册的模组插件 JS（模组借此拿到"大接口"改写渲染）。 */
    /** 最近修改过的存档名（新建场景对话框的世界下拉默认值）。 */
    private static String defaultWorldName()
    {
        try
        {
            java.io.File saves = new java.io.File(
                net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir().toFile(), "saves");
            java.io.File[] dirs = saves.listFiles(java.io.File::isDirectory);

            if (dirs == null)
            {
                return "";
            }

            java.io.File best = null;
            long bestM = -1L;

            for (java.io.File d : dirs)
            {
                long m = new java.io.File(d, "level.dat").lastModified();

                if (m > bestM)
                {
                    bestM = m;
                    best = d;
                }
            }

            return best == null ? "" : best.getName();
        }
        catch (Throwable t)
        {
            return "";
        }
    }

    private static void pushWebglEnv(UIFilmPanel panel)
    {
        JsonObject env = new JsonObject();

        int cursor = panel.getCursor();
        float time = ((cursor % 24000) / 24000.0f); // 0..1, 0.5 = 正午
        // 用户若手动拖动过时间滑块，则保留其覆盖值，否则跟随时间轴游标
        if (WEBGL_LAST_ENV.has("time")) time = WEBGL_LAST_ENV.get("time").getAsFloat();
        env.addProperty("time", time);

        /* 云图（原版 textures/environment/clouds.png，256×256，每像素 = 1 个 12 格的云单元）。
           注：泠沟定稿 —— 预览不渲染世界中本来就有的方块地形，
           但天空/云/光照这些环境要有，所以云图在这里推。 */
        env.addProperty("clouds", textureDataUrl("minecraft:environment/clouds", ACTIVE_PACKS));

        // 还原用户此前在面板里改过的渲染偏好（太阳/环境光/雾/光影包/生物转发等）
        for (String k : new String[]{"sun", "amb", "fog", "fogColor", "activePack", "pack",
                "creatureIndex", "creatureScale", "creatureRot", "creatureTint", "creatureTintColor",
                "tone", "bloom"})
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

        /* 场景绑定光照：初始化/刷新时把当前场景的光照与关键帧推给网页面板。 */
        pushSceneLight(SceneManager.get() == null ? null : SceneManager.get().getCurrent());
    }

    /** 光照快照 -> JSON（网页端字段名与 GLR.env 一致）。 */
    private static JsonObject lightJson(Scene.LightSettings l)
    {
        JsonObject o = new JsonObject();
        o.addProperty("time", l.time);
        o.addProperty("sun", l.sun);
        o.addProperty("amb", l.amb);
        o.addProperty("fog", l.fog);
        o.addProperty("fogOn", l.fogOn);
        o.addProperty("shadow", l.shadow);
        o.addProperty("tone", l.tone);
        o.addProperty("bloom", l.bloom);
        o.addProperty("pack", l.pack);

        return o;
    }

    /**
     * 场景属性：把默认光照 + 属性轨列表（可多条，每条带关键帧与缓动）推给网页。
     * 网页据此在时间轴最上面渲染"场景属性"轨，并按播放头缓动插值驱动 WebGL 预览。
     */
    /** 网页端 MediaRecorder 录下的 WebM（data URL）落盘到视频目录。 */
    private static void handleExportVideo(JsonObject req)
    {
        try
        {
            String data = req.get("data").getAsString();
            int comma = data.indexOf(',');

            if (comma < 0)
            {
                return;
            }

            byte[] bytes = java.util.Base64.getDecoder().decode(data.substring(comma + 1));
            String name = req.has("name") ? req.get("name").getAsString() : "bbs_export";

            name = name.replaceAll("[^A-Za-z0-9_\\-]", "_");

            java.io.File dir = lingfeng.bbsnext.client.BBSRendering.getVideoFolder();
            dir.mkdirs();

            java.io.File out = new java.io.File(dir, name + ".webm");
            java.nio.file.Files.write(out.toPath(), bytes);

            BBSMod.LOGGER.info("[EditorBridge] video exported: {} ({} KB)", out, bytes.length / 1024);
            MCEFUI.injectScript("window.__bbsExportDone && window.__bbsExportDone(" + GSON.toJson(out.getName()) + ");");
        }
        catch (Throwable t)
        {
            BBSMod.LOGGER.error("[EditorBridge] exportVideo failed", t);
        }
    }

    /** 场景绑定的材质包栈（顺序 = 优先级）。改名/排序后立即重取方块纹理。 */
    private static void setScenePacks(UIFilmPanel panel, JsonObject req)
    {
        SceneManager mgr = SceneManager.get();
        Scene scene = mgr == null ? null : mgr.getCurrent();

        if (scene == null)
        {
            return;
        }

        java.util.List<String> oldPacks = new java.util.ArrayList<>(scene.packs);
        scene.packs.clear();

        if (req.has("packs") && req.get("packs").isJsonArray())
        {
            for (com.google.gson.JsonElement e : req.getAsJsonArray("packs"))
            {
                String s = e.getAsString().trim();

                if (!s.isEmpty())
                {
                    scene.packs.add(s);
                }
            }
        }

        mgr.saveIndex();
        setActivePacks(scene.packs);
        pushSceneLight(scene);

        /* 材质包栈变化才重推世界：换包后块纹理须重读，否则已在画面的方块仍显示旧包。 */
        boolean packsChanged = oldPacks.size() != scene.packs.size();
        if (!packsChanged)
        {
            for (int i = 0; i < oldPacks.size(); i++)
            {
                if (!java.util.Objects.equals(oldPacks.get(i), scene.packs.get(i))) { packsChanged = true; break; }
            }
        }
        if (packsChanged) pushWebglWorld(panel);
    }

    private static void pushSceneLight(Scene scene)
    {
        /* 绝不抛出：推场景属性失败不能连累新建/打开场景的 UI 刷新。 */
        try
        {
        Scene.LightSettings l = (scene == null || scene.light == null) ? new Scene.LightSettings() : scene.light;

        JsonObject o = new JsonObject();
        o.addProperty("sceneName", scene == null ? "" : scene.name);
        o.add("light", lightJson(l));

        JsonArray tracks = new JsonArray();

        if (scene != null)
        {
            scene.ensurePropTracks();

            for (Scene.PropTrack t : scene.propTracks)
            {
                JsonObject to = new JsonObject();
                to.addProperty("name", t.name == null ? "场景属性" : t.name);

                JsonArray ks = new JsonArray();

                for (Scene.LightKeyframe k : t.keys)
                {
                    JsonObject ko = new JsonObject();
                    ko.addProperty("tick", k.tick);
                    ko.addProperty("easing", k.easing == null ? "linear" : k.easing);
                    ko.add("light", lightJson(k.light == null ? new Scene.LightSettings() : k.light));
                    ks.add(ko);
                }

                to.add("keys", ks);
                tracks.add(to);
            }
        }

        o.add("tracks", tracks);

        /* 场景材质包栈（顺序 = 优先级）交给页面编辑 */
        JsonArray scenePacks = new JsonArray();

        if (scene != null && scene.packs != null)
        {
            for (String p : scene.packs)
            {
                scenePacks.add(p);
            }
        }

        o.add("packs", scenePacks);
        MCEFUI.injectScript("window.bbsScenePacks=" + scenePacks + ";window.__syncPacks&&window.__syncPacks();");

        JsonArray packs = new JsonArray();
        packs.add(webglPack("vanilla", "原版 Vanilla"));
        packs.add(webglPack("golden", "黄金时刻"));
        packs.add(webglPack("night", "夜晚"));
        o.add("packs", packs);
        o.addProperty("activePack", l.pack);

        MCEFUI.injectScript("window.bbsGlSetSceneLight && window.bbsGlSetSceneLight(" + o + ");");

        /* 逐帧材质包轨一并推给页面（场景打开/改动后页面都要重新渲染材质包轨）。 */
        pushScenePackKeys(scene);
        }
        catch (Throwable t)
        {
            BBSMod.LOGGER.error("[EditorBridge] pushSceneLight failed (ignored)", t);
        }
    }

    /** 把场景的逐帧材质包轨推给页面（window.bbsGlSetScenePackKeys）。 */
    private static void pushScenePackKeys(Scene scene)
    {
        try
        {
            if (scene == null) return;
            scene.ensurePackTracks();

            JsonObject o = new JsonObject();
            JsonArray tracks = new JsonArray();

            for (Scene.PackTrack t : scene.packTracks)
            {
                JsonObject to = new JsonObject();
                to.addProperty("name", t.name == null ? "材质包" : t.name);

                JsonArray ks = new JsonArray();

                for (Scene.PackKeyframe k : t.keys)
                {
                    JsonObject ko = new JsonObject();
                    ko.addProperty("tick", k.tick);

                    JsonArray pa = new JsonArray();
                    java.util.List<String> pl = (k.packs == null) ? java.util.Collections.<String>emptyList() : k.packs;
                    for (String p : pl) pa.add(p);
                    ko.add("packs", pa);

                    ks.add(ko);
                }

                to.add("keys", ks);
                tracks.add(to);
            }

            o.add("tracks", tracks);
            MCEFUI.injectScript("window.bbsGlSetScenePackKeys && window.bbsGlSetScenePackKeys(" + o + ");");
        }
        catch (Throwable t)
        {
            BBSMod.LOGGER.error("[EditorBridge] pushScenePackKeys failed (ignored)", t);
        }
    }

    /** 把角色的属性注册表当前值 + 关键帧轨推给页面，并触发检视面板重渲染。ri 由调用方给出。 */
    private static void pushActorInspector(UIFilmPanel panel, String actorId, int ri)
    {
        try
        {
            ActorDefinition def = (actorId != null && !actorId.isEmpty()) ? ActorLibrary.find(actorId) : null;
            JsonObject vals = new JsonObject();

            /* 角色自身的基础属性（名称/开关/图层）+ 当前游标下的方块坐标变换，
             * 让检视面板选谁都有内容、且变换可直接编辑/关键帧（规范 §3.5/§3.6 方案 A）。
             * 变换用方块单位（与 setActorPos 同一套），不是预览用的网页坐标。 */
            JsonObject meta = new JsonObject();
            JsonObject tr = new JsonObject();
            JsonObject chans = new JsonObject();
            Film film = panel == null ? null : panel.getData();
            Replay replay = (film != null && ri >= 0 && ri < film.replays.getList().size()) ? film.replays.getList().get(ri) : null;

            if (replay != null)
            {
                meta.addProperty("label", replay.getName());
                meta.addProperty("enabled", replay.enabled.get());
                meta.addProperty("shadow", replay.shadow.get());
                meta.addProperty("fp", replay.fp.get());

                int cursor = panel == null ? 0 : panel.getCursor();

                tr.addProperty("x", (float) (replay.keyframes.x.isEmpty() ? 0D : replay.keyframes.x.interpolate(cursor)));
                tr.addProperty("y", (float) (replay.keyframes.y.isEmpty() ? 0D : replay.keyframes.y.interpolate(cursor)));
                tr.addProperty("z", (float) (replay.keyframes.z.isEmpty() ? 0D : replay.keyframes.z.interpolate(cursor)));
                tr.addProperty("yaw", (float) (replay.keyframes.yaw.isEmpty() ? 0D : replay.keyframes.yaw.interpolate(cursor)));
                tr.addProperty("pitch", (float) (replay.keyframes.pitch.isEmpty() ? 0D : replay.keyframes.pitch.interpolate(cursor)));
                tr.addProperty("scale", replay.keyframes.scale.isEmpty() ? 1F : (float) replay.keyframes.scale.interpolate(cursor).floatValue());

                /* 每个变换通道的关键帧明细（tick / 值 / 缓动 / 贝塞尔切线）。
                 * 检视面板据此判 ◆ 三态，曲线编辑器直接读写，不再二次往返。 */
                putChannel(chans, "x", replay.keyframes.x, cursor);
                putChannel(chans, "y", replay.keyframes.y, cursor);
                putChannel(chans, "z", replay.keyframes.z, cursor);
                putChannel(chans, "yaw", replay.keyframes.yaw, cursor);
                putChannel(chans, "pitch", replay.keyframes.pitch, cursor);
                putChannel(chans, "scale", replay.keyframes.scale, cursor);
            }

            if (def != null && def.config != null)
            {
                MapType moduleBag = def.config.getMap("module");

                for (String mid : moduleBag.keys())
                {
                    MapType modMap = moduleBag.getMap(mid);

                    if (modMap == null)
                    {
                        continue;
                    }

                    for (String k : modMap.keys())
                    {
                        BaseType bv = modMap.get(k);

                        if (bv != null)
                        {
                            vals.add(k, toJsonElement(bv));
                        }
                    }
                }

                MapType actorProps = def.config.getMap("actorProps");

                for (String k : actorProps.keys())
                {
                    BaseType bv = actorProps.get(k);

                    if (bv != null && !vals.has(k))
                    {
                        vals.add(k, toJsonElement(bv));
                    }
                }
            }

            JsonObject o = new JsonObject();
            o.addProperty("ri", ri);
            o.addProperty("actorId", actorId == null ? "" : actorId);
            o.add("values", vals);
            o.add("transform", tr);
            o.add("meta", meta);
            o.add("channels", chans);
            MCEFUI.injectScript("window.bbsGlSetActorProps && window.bbsGlSetActorProps(" + o + ");");
            MCEFUI.injectScript("window.bbsGlSetProperties && window.bbsGlSetProperties(" + PropertyRegistry.toJson() + ");");

            Scene scene = SceneManager.get() == null ? null : SceneManager.get().getCurrent();
            pushActorProps(scene);

            MCEFUI.injectScript("if(window.renderInspector) renderInspector(window.bbsState);");
        }
        catch (Throwable t)
        {
            BBSMod.LOGGER.error("[EditorBridge] pushActorInspector failed (ignored)", t);
        }
    }

    /**
     * 把一个 double 关键帧通道序列化成 {keys:[{tick,value,interp,v1..v4,lx,ly,rx,ry}], index, has}。
     *
     * index 是游标所在关键帧的下标（-1 表示当前 tick 无帧），前端据此渲染 ◆ 三态与曲线编辑器。
     * 缓动与切线都是引擎原生字段（Keyframe.interp / Keyframe.lx..ry），直接读写即可生效。
     */
    private static void putChannel(JsonObject out, String id, KeyframeChannel<Double> ch, int cursor)
    {
        JsonObject o = new JsonObject();
        JsonArray keys = new JsonArray();
        List<Keyframe<Double>> list = ch.getKeyframes();

        for (Keyframe<Double> kf : list)
        {
            JsonObject k = new JsonObject();
            Interpolation interp = kf.getInterpolation();

            k.addProperty("tick", kf.getTick());
            k.addProperty("value", kf.getValue() == null ? 0D : kf.getValue().doubleValue());
            k.addProperty("interp", interp == null ? "linear" : interp.getKey());
            k.addProperty("v1", interp == null ? 0D : interp.getV1());
            k.addProperty("v2", interp == null ? 0D : interp.getV2());
            k.addProperty("v3", interp == null ? 0D : interp.getV3());
            k.addProperty("v4", interp == null ? 0D : interp.getV4());
            k.addProperty("lx", kf.lx);
            k.addProperty("ly", kf.ly);
            k.addProperty("rx", kf.rx);
            k.addProperty("ry", kf.ry);
            keys.add(k);
        }

        o.add("keys", keys);

        int index = -1;

        for (int i = 0; i < list.size(); i++)
        {
            if ((int) list.get(i).getTick() == cursor)
            {
                index = i;
                break;
            }
        }

        o.addProperty("index", index);
        o.addProperty("has", !list.isEmpty());
        out.add(id, o);
    }

    /** 把场景的角色属性关键帧轨推给页面（window.bbsGlSetActorPropKeys）。 */
    private static void pushActorProps(Scene scene)
    {
        try
        {
            if (scene == null)
            {
                return;
            }

            scene.ensureActorPropTracks();

            JsonObject o = new JsonObject();
            JsonArray tracks = new JsonArray();

            for (Scene.ActorPropTrack t : scene.actorPropTracks)
            {
                JsonObject to = new JsonObject();
                to.addProperty("ri", t.ri);
                to.addProperty("key", t.key == null ? "" : t.key);

                JsonArray ks = new JsonArray();

                for (Scene.ActorPropKeyframe k : t.keys)
                {
                    JsonObject ko = new JsonObject();
                    ko.addProperty("tick", k.tick);
                    ko.addProperty("value", k.value);
                    ks.add(ko);
                }

                to.add("keys", ks);
                tracks.add(to);
            }

            o.add("tracks", tracks);
            MCEFUI.injectScript("window.bbsGlSetActorPropKeys && window.bbsGlSetActorPropKeys(" + o + ");");
        }
        catch (Throwable t)
        {
            BBSMod.LOGGER.error("[EditorBridge] pushActorProps failed (ignored)", t);
        }
    }

    /** 检视面板改了某属性的静态值：写回角色 config 的 module.<id>.<key>（或 actorProps.<key>），落盘并回推。 */
    private static void setActorProp(UIFilmPanel panel, JsonObject req)
    {
        String actorId = req.has("actorId") ? req.get("actorId").getAsString() : null;
        String key = req.has("key") ? req.get("key").getAsString() : null;

        if (actorId == null || actorId.isEmpty() || key == null || key.isEmpty() || !req.has("value"))
        {
            return;
        }

        ActorDefinition def = ActorLibrary.find(actorId);

        if (def == null || def.config == null)
        {
            return;
        }

        JsonObject spec = PropertyRegistry.specForKey(key);
        String moduleId = (spec != null && spec.has("module")) ? spec.get("module").getAsString() : null;

        BaseType value = parsePropValue(req, spec);

        if (value == null)
        {
            return;
        }

        if (moduleId != null && !moduleId.isEmpty())
        {
            MapType moduleBag = def.config.getMap("module");
            MapType target = moduleBag.getMap(moduleId);
            target.put(key, value);
            moduleBag.put(moduleId, target);
            def.config.put("module", moduleBag);
        }
        else
        {
            MapType actorProps = def.config.getMap("actorProps");
            actorProps.put(key, value);
            def.config.put("actorProps", actorProps);
        }

        ActorLibrary.save(def);

        int ri = -1;

        if (panel != null)
        {
            Film f = panel.getData();
            ri = f == null ? -1 : replayIndexById(f, actorId);
        }

            pushActorInspector(panel, actorId, ri);
        }

    /** 在指定角色的属性轨 tick 处落/覆盖一帧关键帧。 */
    private static void actorPropKeyMove(UIFilmPanel panel, JsonObject req)
    {
        SceneManager scenes = SceneManager.get();
        Scene scene = scenes == null ? null : scenes.getCurrent();

        if (scene == null)
        {
            return;
        }

        int ri = req.has("ri") ? req.get("ri").getAsInt() : -1;
        String key = req.has("key") ? req.get("key").getAsString() : null;
        int tick = req.has("tick") ? req.get("tick").getAsInt() : -1;

        if (ri < 0 || key == null || key.isEmpty() || tick < 0)
        {
            return;
        }

        float value = req.has("value") ? req.get("value").getAsFloat() : 0F;

        scene.setActorPropKeyframe(ri, key, tick, value);
        scenes.saveIndex();
        pushActorProps(scene);
    }

    /** 检视面板「基础」组：改角色自身属性（名称/启用/阴影/第一人称/图层）。
     *  与动作编辑器解耦，按 ri 直接定位 Replay，落盘并刷新检视面板（规范 §3.5 方案 A）。 */
    private static void setActorMeta(UIFilmPanel panel, JsonObject req)
    {
        int ri = req.has("ri") ? req.get("ri").getAsInt() : -1;
        String key = req.has("key") ? req.get("key").getAsString() : null;

        if (ri < 0 || key == null || key.isEmpty() || !req.has("value"))
        {
            return;
        }

        Film f = panel.getData();

        if (f == null || ri < 0 || ri >= f.replays.getList().size())
        {
            return;
        }

        Replay r = f.replays.getList().get(ri);

        BaseValue.edit(f, ff ->
        {
            Replay rr = ff.replays.getList().get(ri);

            switch (key)
            {
                case "label":
                    rr.label.set(req.get("value").getAsString());
                    break;
                case "enabled":
                    rr.enabled.set(req.get("value").getAsBoolean());
                    break;
                case "shadow":
                    rr.shadow.set(req.get("value").getAsBoolean());
                    break;
                case "fp":
                    rr.fp.set(req.get("value").getAsBoolean());
                    break;
                default:
                    break;
            }
        });

        panel.save();
        pushActorInspector(panel, r.getId(), ri);
    }

    /** 角色定义（.bsa）元信息编辑：作者 / 外观类型（纯框架 或 框架+可换贴图）。
     *  按角色定义绝对 ID 解析，写回并落盘。与 setActorMeta（编辑的是场景轨道 Replay）区分开。 */
    private static void setActorDefMeta(UIFilmPanel panel, JsonObject req)
    {
        String actorId = req.has("actorId") ? req.get("actorId").getAsString() : null;

        if (actorId == null || actorId.isEmpty() || !req.has("key") || !req.has("value"))
        {
            return;
        }

        ActorDefinition def = ActorLibrary.find(actorId);

        if (def == null)
        {
            MCEFUI.injectScript("toast('找不到角色定义: " + actorId + "', true);");
            return;
        }

        String key = req.get("key").getAsString();
        String value = req.get("value").getAsString();

        switch (key)
        {
            case "author":
                def.author = value;
                break;
            case "appearanceType":
                if (ActorDefinition.APPEARANCE_FRAME.equals(value) || ActorDefinition.APPEARANCE_TEXTURED.equals(value))
                {
                    def.appearanceType = value;
                }
                break;
            default:
                return;
        }

        ActorLibrary.save(def);
        ActorLibrary.reload();
        refreshHtml();
    }

    /** 删除指定角色属性轨 tick 处的关键帧。 */
    private static void actorPropKeyDelete(UIFilmPanel panel, JsonObject req)
    {
        SceneManager scenes = SceneManager.get();
        Scene scene = scenes == null ? null : scenes.getCurrent();

        if (scene == null)
        {
            return;
        }

        int ri = req.has("ri") ? req.get("ri").getAsInt() : -1;
        String key = req.has("key") ? req.get("key").getAsString() : null;
        int tick = req.has("tick") ? req.get("tick").getAsInt() : -1;

        if (ri < 0 || key == null || key.isEmpty() || tick < 0)
        {
            return;
        }

        scene.removeActorPropKeyframe(ri, key, tick);
        scenes.saveIndex();
        pushActorProps(scene);
    }

    /** 取某页的持久化 layout（覆盖默认 schema）。优先用户文件 bbs_editor/pages/<id>.layout.json，
     *  其次脚本页注册表（PluginAPI.definePage 已存），都没有回 null。结果推给页面经 window.bbsSetPageLayout 应用。 */
    private static void getPageLayout(UIFilmPanel panel, JsonObject req)
    {
        if (!req.has("id"))
        {
            return;
        }

        String id = req.get("id").getAsString();
        String json = null;
        File file = pageLayoutFile(id);

        try
        {
            if (file.exists())
            {
                json = new String(java.nio.file.Files.readAllBytes(file.toPath()), java.nio.charset.StandardCharsets.UTF_8).trim();

                if (json.isEmpty())
                {
                    json = null;
                }
            }
            else
            {
                json = PluginAPI.getPageLayout(id);
            }
        }
        catch (Exception e)
        {
            BBSMod.LOGGER.error("[EditorBridge] getPageLayout failed (ignored): " + e.getMessage());
        }

        String layoutJson = (json == null) ? "null" : com.google.gson.JsonParser.parseString(json).toString();
        String idJson = new com.google.gson.Gson().toJson(id);
        MCEFUI.injectScript("window.bbsSetPageLayout && window.bbsSetPageLayout(" + idJson + ", " + layoutJson + ");");
    }

    /** 写入/清除某页的持久化 layout。layout 为 null/空则删除覆盖文件（回落默认 schema）。 */
    private static void setPageLayout(UIFilmPanel panel, JsonObject req)
    {
        if (!req.has("id"))
        {
            return;
        }

        String id = req.get("id").getAsString();
        File file = pageLayoutFile(id);
        JsonElement layout = req.has("layout") ? req.get("layout") : null;

        try
        {
            if (layout == null || layout.isJsonNull()
                || (layout.isJsonPrimitive() && layout.getAsString().isEmpty()))
            {
                if (file.exists() && !file.delete())
                {
                    BBSMod.LOGGER.warn("[EditorBridge] setPageLayout: 无法删除 " + file);
                }

                return;
            }

            File parent = file.getParentFile();

            if (parent != null && !parent.exists() && !parent.mkdirs())
            {
                BBSMod.LOGGER.warn("[EditorBridge] setPageLayout: 无法创建目录 " + parent);
            }

            java.nio.file.Files.write(file.toPath(), layout.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
        }
        catch (Exception e)
        {
            BBSMod.LOGGER.error("[EditorBridge] setPageLayout failed (ignored): " + e.getMessage());
        }
    }

    private static File pageLayoutFile(String id)
    {
        return new File(net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir().toFile(), "bbs_editor/pages/" + id + ".layout.json");
    }

    /** 把 BaseType 标量/列表转成推给页面用的 JSON 元素（数值→number，字符串→string，vec3→数组）。 */
    private static JsonElement toJsonElement(BaseType bv)
    {
        if (BaseType.isList(bv))
        {
            ListType list = (ListType) bv;
            JsonArray arr = new JsonArray();

            for (BaseType e : list)
            {
                arr.add(e.asNumeric().floatValue());
            }

            return arr;
        }

        if (BaseType.isString(bv))
        {
            return new JsonPrimitive(((StringType) bv).value);
        }

        if (BaseType.isNumeric(bv))
        {
            return new JsonPrimitive(bv.asNumeric().floatValue());
        }

        return new JsonPrimitive(0F);
    }

    /** 把请求里的 value 按属性类型解析成 BaseType（失败返回 null）。 */
    private static BaseType parsePropValue(JsonObject req, JsonObject spec)
    {
        if (!req.has("value"))
        {
            return null;
        }

        JsonElement ve = req.get("value");
        String type = (spec != null && spec.has("type")) ? spec.get("type").getAsString() : "float";

        switch (type)
        {
            case "int":
                return new IntType(ve.getAsInt());
            case "bool":
                return new ByteType((byte) (ve.getAsBoolean() ? 1 : 0));
            case "string":
            case "color":
            case "enum":
                return new StringType(ve.getAsString());
            case "vec3":
            {
                ListType list = new ListType();

                if (ve.isJsonArray())
                {
                    for (JsonElement e : ve.getAsJsonArray())
                    {
                        list.add(new FloatType(e.getAsFloat()));
                    }
                }
                else
                {
                    list.add(new FloatType(0F));
                    list.add(new FloatType(0F));
                    list.add(new FloatType(0F));
                }

                return list;
            }
            default:
                return new FloatType(ve.getAsFloat());
        }
    }

    /**
     * 场景属性轨回调：把改动写入指定轨（默认第 0 条"场景属性"轨）的关键帧并落盘。
     * key=true 时在 tick 处记录/覆盖该轨一帧；easing 可一并写入。第 0 条轨同时充当场景默认光照。
     */
    private static void setSceneLight(UIFilmPanel panel, JsonObject req)
    {
        SceneManager scenes = SceneManager.get();
        Scene scene = scenes == null ? null : scenes.getCurrent();

        if (scene == null)
        {
            return;
        }

        scene.ensurePropTracks();

        int track = req.has("track") ? req.get("track").getAsInt() : 0;
        Scene.PropTrack t = scene.propTrack(track);

        if (t == null)
        {
            return;
        }

        Scene.LightSettings ls = new Scene.LightSettings();

        if (req.has("time")) ls.time = req.get("time").getAsFloat();
        if (req.has("sun")) ls.sun = req.get("sun").getAsFloat();
        if (req.has("amb")) ls.amb = req.get("amb").getAsFloat();
        if (req.has("fog")) ls.fog = req.get("fog").getAsFloat();
        if (req.has("fogOn")) ls.fogOn = req.get("fogOn").getAsBoolean();
        if (req.has("shadow")) ls.shadow = req.get("shadow").getAsBoolean();
        if (req.has("tone")) ls.tone = req.get("tone").getAsBoolean();
        if (req.has("bloom")) ls.bloom = req.get("bloom").getAsBoolean();
        if (req.has("pack")) ls.pack = req.get("pack").getAsString();

        String easing = req.has("easing") ? req.get("easing").getAsString() : null;

        /* 第 0 条轨同时作为场景默认光照（无键帧时的起手值）。 */
        if (track == 0)
        {
            scene.light = ls;
        }

        boolean key = req.has("key") && req.get("key").getAsBoolean();
        int tick = req.has("tick") ? req.get("tick").getAsInt() : -1;

        if (key && tick >= 0)
        {
            Scene.LightKeyframe found = null;

            for (Scene.LightKeyframe k : t.keys)
            {
                if (k.tick == tick)
                {
                    found = k;
                    break;
                }
            }

            if (found == null)
            {
                found = new Scene.LightKeyframe();
                found.tick = tick;
                t.keys.add(found);
            }

            found.light = ls;

            if (easing != null)
            {
                found.easing = easing;
            }

            t.keys.sort((a, b) -> Integer.compare(a.tick, b.tick));
        }

        scene.lightKeys = scene.propTracks.get(0).keys;

        scenes.saveIndex();
    }

    /** 拖动场景属性关键帧：把指定轨 tick=from 的键帧移到 tick=to（目标已有则覆盖），落盘并回推。 */
    private static void lightKeyMove(UIFilmPanel panel, JsonObject req)
    {
        SceneManager scenes = SceneManager.get();
        Scene scene = scenes == null ? null : scenes.getCurrent();

        if (scene == null)
        {
            return;
        }

        scene.ensurePropTracks();

        Scene.PropTrack t = scene.propTrack(req.has("track") ? req.get("track").getAsInt() : 0);

        if (t == null)
        {
            return;
        }

        int from = req.has("from") ? req.get("from").getAsInt() : -1;
        int to = req.has("to") ? req.get("to").getAsInt() : -1;

        if (from < 0 || to < 0 || from == to)
        {
            return;
        }

        Scene.LightKeyframe src = null;

        for (Scene.LightKeyframe k : t.keys)
        {
            if (k.tick == from)
            {
                src = k;
                break;
            }
        }

        if (src == null)
        {
            return;
        }

        final int target = to;

        t.keys.removeIf(k -> k.tick == target);
        src.tick = to;
        t.keys.sort((a, b) -> Integer.compare(a.tick, b.tick));

        scene.lightKeys = scene.propTracks.get(0).keys;

        scenes.saveIndex();
        pushSceneLight(scene);
    }

    /** 删除指定轨 tick 处的场景属性关键帧，落盘并回推。 */
    private static void lightKeyDelete(UIFilmPanel panel, JsonObject req)
    {
        SceneManager scenes = SceneManager.get();
        Scene scene = scenes == null ? null : scenes.getCurrent();

        if (scene == null)
        {
            return;
        }

        scene.ensurePropTracks();

        Scene.PropTrack t = scene.propTrack(req.has("track") ? req.get("track").getAsInt() : 0);

        if (t == null)
        {
            return;
        }

        int tick = req.has("tick") ? req.get("tick").getAsInt() : -1;

        if (tick < 0)
        {
            return;
        }

        final int target = tick;

        if (!t.keys.removeIf(k -> k.tick == target))
        {
            return;
        }

        scene.lightKeys = scene.propTracks.get(0).keys;

        scenes.saveIndex();
        pushSceneLight(scene);
    }

    /** 逐帧材质包轨回调：把改动写入指定轨（默认第 0 条"材质包"轨）的关键帧并落盘。 */
    private static void setScenePackKeys(UIFilmPanel panel, JsonObject req)
    {
        SceneManager scenes = SceneManager.get();
        Scene scene = scenes == null ? null : scenes.getCurrent();

        if (scene == null)
        {
            return;
        }

        scene.ensurePackTracks();

        int track = req.has("track") ? req.get("track").getAsInt() : 0;
        Scene.PackTrack t = scene.packTrack(track);

        if (t == null)
        {
            return;
        }

        java.util.List<String> packs = new java.util.ArrayList<>();

        if (req.has("packs") && req.get("packs").isJsonArray())
        {
            for (com.google.gson.JsonElement e : req.getAsJsonArray("packs"))
            {
                String s = e.getAsString().trim();

                if (!s.isEmpty())
                {
                    packs.add(s);
                }
            }
        }

        boolean key = req.has("key") && req.get("key").getAsBoolean();
        int tick = req.has("tick") ? req.get("tick").getAsInt() : -1;

        if (key && tick >= 0)
        {
            Scene.PackKeyframe found = null;

            for (Scene.PackKeyframe k : t.keys)
            {
                if (k.tick == tick)
                {
                    found = k;
                    break;
                }
            }

            if (found == null)
            {
                found = new Scene.PackKeyframe();
                found.tick = tick;
                t.keys.add(found);
            }

            found.packs = packs;
            t.keys.sort((a, b) -> Integer.compare(a.tick, b.tick));
        }

        scenes.saveIndex();
        pushScenePackKeys(scene);
    }

    /** 拖动材质包关键帧：把指定轨 tick=from 的键帧移到 tick=to（目标已有则覆盖），落盘并回推。 */
    private static void packKeyMove(UIFilmPanel panel, JsonObject req)
    {
        SceneManager scenes = SceneManager.get();
        Scene scene = scenes == null ? null : scenes.getCurrent();

        if (scene == null)
        {
            return;
        }

        scene.ensurePackTracks();

        Scene.PackTrack t = scene.packTrack(req.has("track") ? req.get("track").getAsInt() : 0);

        if (t == null)
        {
            return;
        }

        int from = req.has("from") ? req.get("from").getAsInt() : -1;
        int to = req.has("to") ? req.get("to").getAsInt() : -1;

        if (from < 0 || to < 0 || from == to)
        {
            return;
        }

        Scene.PackKeyframe src = null;

        for (Scene.PackKeyframe k : t.keys)
        {
            if (k.tick == from)
            {
                src = k;
                break;
            }
        }

        if (src == null)
        {
            return;
        }

        final int target = to;

        t.keys.removeIf(k -> k.tick == target);
        src.tick = to;
        t.keys.sort((a, b) -> Integer.compare(a.tick, b.tick));

        scenes.saveIndex();
        pushScenePackKeys(scene);
    }

    /** 删除指定轨 tick 处的材质包关键帧，落盘并回推。 */
    private static void packKeyDelete(UIFilmPanel panel, JsonObject req)
    {
        SceneManager scenes = SceneManager.get();
        Scene scene = scenes == null ? null : scenes.getCurrent();

        if (scene == null)
        {
            return;
        }

        scene.ensurePackTracks();

        Scene.PackTrack t = scene.packTrack(req.has("track") ? req.get("track").getAsInt() : 0);

        if (t == null)
        {
            return;
        }

        int tick = req.has("tick") ? req.get("tick").getAsInt() : -1;

        if (tick < 0)
        {
            return;
        }

        final int target = tick;

        if (!t.keys.removeIf(k -> k.tick == target))
        {
            return;
        }

        scenes.saveIndex();
        pushScenePackKeys(scene);
    }

    /** 场景没绑世界时的默认世界：挑最近改过的存档（= 上次玩过的那个）。 */

    /** 存档里的地形目录。MC 26.2 把 region 搬到了 {@code dimensions/<ns>/<dim>/region}，
     *  只有老布局才直接在存档根下 —— 两种都要认，否则一个有几十 MB、装着好几个 .mca 的
     *  存档会被判成"没有 region"，预览就只剩一个网格。
     *
     *  @return 含 .mca 的那个目录，没有则 null */
    private static java.nio.file.Path resolveRegionDir(java.nio.file.Path saveDir)
    {
        if (saveDir == null)
        {
            return null;
        }

        java.nio.file.Path modern = saveDir.resolve("dimensions/minecraft/overworld/region");

        if (java.nio.file.Files.isDirectory(modern))
        {
            return modern;
        }

        java.nio.file.Path legacy = saveDir.resolve("region");

        return java.nio.file.Files.isDirectory(legacy) ? legacy : null;
    }

    private static boolean hasRegion(File saveDir)
    {
        return saveDir != null && resolveRegionDir(saveDir.toPath()) != null;
    }

    /** 世界名 → 存档目录（含 region 才算数）；两步解析，避免只认 getBaseDir 的路径假设。 */

    /* ---------- 区块读取：交给 MC 自己的 RegionFile，不手写 .mca ---------- */

    /** 按区域目录缓存的区块读取器。只有区域目录变了（换世界）才关掉旧的、建新的 ——
     *  既不漏文件句柄，也不必把整段扫描逻辑包进 try/finally。 */
    private static RegionFileStorage regionStorage;
    private static java.nio.file.Path regionStorageDir;

    private static RegionFileStorage regionStorage(java.nio.file.Path regionDir)
    {
        if (regionStorage != null && regionDir.equals(regionStorageDir))
        {
            return regionStorage;
        }

        closeRegionStorage();

        java.nio.file.Path levelPath = regionDir.getParent();
        String level = levelPath == null || levelPath.getFileName() == null
            ? "world" : levelPath.getFileName().toString();

        regionStorage = new RegionFileStorage(new RegionStorageInfo(level, Level.OVERWORLD, "chunk"), regionDir, true);
        regionStorageDir = regionDir;

        return regionStorage;
    }

    private static void closeRegionStorage()
    {
        if (regionStorage != null)
        {
            try
            {
                regionStorage.close();
            }
            catch (Throwable ignored)
            {
            }

            regionStorage = null;
            regionStorageDir = null;
        }
    }

    /* ---------- 缺失区块：用游戏里正在跑的那个世界的生成器现算 ---------- */

    /** 缺失区块的生成器上下文：只在「游戏里已经加载了一个世界」时可用。
     *
     *  <p>世界生成要动态注册表（biome / noise / density function），那些东西只在
     *  加载过世界之后才存在 —— 单人游戏的集成服务端一定在（编辑器又总是从游戏里
     *  打开的），所以直接问它要 {@code ChunkGenerator} 和 {@code RandomState}：
     *  seed、噪声设置、群系全部跟这个世界自己一致。标题屏那种还没加载世界的
     *  情况拿不到，那就只读存档，不硬凑。
     *
     *  <p>**只用 `getBaseHeight` + 群系现算，绝不调 `getChunk`** —— 那会把区块
     *  真的生成进内存、随后可能被自动存盘，等于改他的存档。 */
    private static boolean genFromServer;

    /* ---------- 标题屏那条路：按 WorldLoader 的做法现场加载一份 worldgen 注册表 ---------- */

    /** 没有集成服务端时（标题屏直接打开编辑器）用的注册表。
     *  照抄 {@code WorldLoader.load} 的前两步：用 SERVER_DATA 打开同一批数据包 →
     *  先加载 {@code WORLDGEN_REGISTRIES}，再把这一层当上下文去加载
     *  {@code DIMENSION_REGISTRIES}（LevelStem 在后者里）。vanilla 客户端 jar 自带
     *  {@code data/minecraft/worldgen/**}，所以不需要服务端在场。
     *  读几千个 JSON 要几百毫秒到几秒 → 放后台线程，好了由下一次 pushWebglWorld 取用。 */
    private static HolderLookup.Provider datapackWorldgen;

    /** 现算列的地表方块名。真正的地表规则在 SurfaceRules 里（那要真生成区块才算得出来），
     *  这里按群系归类给一个足够接近的结果 —— 反正这些列本来就没有存档数据可比。 */

    /* ---------- 渲染层：抄 MC 的 ChunkSectionLayer ---------- */
    /* MC 26.2 只有三层（老的 CUTOUT_MIPPED 已合并掉）：
     *   SOLID       不透明
     *   CUTOUT      alpha 裁剪（阈值 0.1）—— 树叶 / 草花 / 门 / 栏杆 / 铁轨
     *   TRANSLUCENT 混合 —— 水 / 岩浆 / 玻璃族 / 冰族
     * 层是从每个 quad 自己的 materialInfo().layer() 来的（SectionCompiler:65），
     * 而层的内容在模型烘制时就定死了。我们这里按方块名归一，够用且不用加载模型。 */

    private static final java.util.Set<String> LAYER_TRANSLUCENT = java.util.Set.of(
        "water", "lava", "ice", "packed_ice", "blue_ice", "frosted_ice",
        "glass", "tinted_glass", "glass_pane", "slime_block", "honey_block",
        "nether_portal", "end_portal", "end_gateway", "bubble_column");

    private static final java.util.Set<String> LAYER_CUTOUT = java.util.Set.of(
        "short_grass", "tall_grass", "fern", "large_fern", "dead_bush", "sugar_cane", "kelp",
        "seagrass", "bamboo", "cobweb", "tripwire", "lily_pad", "torch", "wall_torch",
        "soul_torch", "soul_wall_torch", "redstone_torch", "redstone_wall_torch", "lantern",
        "soul_lantern", "chain", "ladder", "scaffolding", "iron_bars", "cactus", "vine",
        "cave_vines", "cave_vines_plant", "weeping_vines", "twisting_vines", "glow_lichen",
        "moss_carpet", "hanging_roots", "big_dripleaf", "small_dripleaf", "azalea",
        "flowering_azalea", "spore_blossom", "pointed_dripstone", "chorus_flower", "chorus_plant");

    /** 后缀归层 —— 染色玻璃 / 各种树叶 / 各种门枚举不完，按后缀兜。 */
    private static final String[] LAYER_TRANSLUCENT_SUFFIX = { "_glass", "_glass_pane" };

    private static final String[] LAYER_CUTOUT_SUFFIX = {
        "_leaves", "_sapling", "_door", "_trapdoor", "_bars", "_rail", "_vine", "_fern",
        "_flower", "_carpet", "_candle", "_mushroom", "_coral", "_coral_fan", "_bud",
        "_propagule", "_roots", "_sprouts", "_sign", "_banner" };

    /** 方块 → 渲染层（"solid" / "cutout" / "translucent"）。 */

    /** 该列（方块 x/z）的群系名，用来挑地表方块。 */

        /** 抓取型 VertexConsumer：FluidRenderer 只往 VertexConsumer 写顶点（没有 BakedQuad 回调），
     *  这里照原版调用顺序（addVertex → setColor → setUv → setUv1 → setUv2 → setNormal）
     *  收下 pos/uv/uv2(光照)/color，每 4 顶点拼一张 quad。 */

    /** 把一个方块的流体抓成 entry —— 照抄 SectionCompiler 的调用方式
     *  （BlockAndTintGetter + FluidStateModelSet 交给 FluidRenderer），
     *  uv 从 atlas 绝对坐标归一化回 still sprite 内 0..1，动画纹理裁第一帧。 */

    /** 动画纹理（water_still.png 这类竖排/横排多帧）裁出第一帧 —— 页面按整图采样。 */


    /** 标题屏 / Dashboard 打开编辑器时还没有 ClientLevel —— 从存档 region 把
     *  section 的 block_states 解出来，包成 BlockAndTintGetter，**照样走
     *  tesselateBlock 那条 MC 管线**（几何 / 朝向 / multipart 仍是真的）。
     *  光照在回调里按露天满亮覆盖（LevelLightEngine 用 EMPTY，地表本来就是露天）；
     *  群系染色给 plains 默认绿。 */

    /** palette 里的一个方块状态（Name + Properties）解析成 BlockState。
     *  属性逐个 trySetValue —— 解析不了的单个属性不影响其它。 */

    /** 泛型辅助：Property<?> 的通配符没法直接 trySetValue，这里收窄。 */
    private static <T extends Comparable<T>> BlockState setPropValue(
        BlockState state, net.minecraft.world.level.block.state.properties.Property<T> prop, String valueName)
    {
        var val = prop.getValue(valueName);

        return val.isPresent() ? state.trySetValue(prop, val.get()) : state;
    }

    /** 最近修改过的存档名（有 region 目录才算数）。 */

    /** 26.2 存档布局：<saves>/<world>/dimensions/minecraft/overworld/region；
     *  兼容旧布局 <saves>/<world>/region。 */

    /** 离线世界快照：palette 解出的方块数组包成 BlockAndTintGetter，
     *  让 ModelBlockRenderer 照常工作。光照引擎给 EMPTY（调用方覆盖光照）。 */


/** 把当前运行时世界（编辑器总是从游戏里打开，ClientLevel 一定在场）的地形
     *  推给页面渲染。**几何与光照全部走 MC 自己的编译管线**：
     *  ModelBlockRenderer.tesselateBlock 会做面剔除、朝向、multipart 变体，
     *  并把每顶点的光照/染色烘进 QuadInstance —— 回调里直接拿
     *  BakedQuad（4 顶点 + sprite + 渲染层）与烘好的光照/颜色。
     *  旧实现（解 .mca 的 palette/data、手写"地表皮+侧壁"、每列一个光照值）已整体废弃 ——
     *  实测 MC 26.2 的 section NBT 里没有光照数组（只有 Y / biomes / block_states），
     *  旧路径取回恒为 0，LIGHT_CURVE[0]=0.035，整片渲染成黑。
     *  推送改分块：一批 ~48 个 entry 一次 injectScript（window.bbsGlAddWorld），
     *  结束 window.bbsGlEndWorld() 收尾 —— 一次塞几 MB 的 JSON 是卡顿的来源之一。
     *  只处理已加载的区块（hasChunk），绝不触发 getChunk 同步生成 —— 那会改存档。 */

    /** MC 亮度曲线（0→15：每级 80%），来自 vanilla 光照表。 */

    /** 发一个四边形（4 顶点 x [x,y,z,u,v]）。位置走 r3 三位取整，uv 原样（0..1）。 */
    private static void addQuad(JsonArray quads,
        float ax, float ay, float az, float au, float av,
        float bx, float by, float bz, float bu, float bv,
        float cx, float cy, float cz, float cu, float cv,
        float dx, float dy, float dz, float du, float dv)
    {
        quads.add(r3(ax)); quads.add(r3(ay)); quads.add(r3(az)); quads.add(au); quads.add(av);
        quads.add(r3(bx)); quads.add(r3(by)); quads.add(r3(bz)); quads.add(bu); quads.add(bv);
        quads.add(r3(cx)); quads.add(r3(cy)); quads.add(r3(cz)); quads.add(cu); quads.add(cv);
        quads.add(r3(dx)); quads.add(r3(dy)); quads.add(r3(dz)); quads.add(du); quads.add(dv);
    }

    /** 3 位小数：Gson 原样打印 float 会吐出 0.16000000000000003 这种，体积能差一倍。 */
    private static float r3(float v)
    {
        return Math.round(v * 1000F) / 1000F;
    }

    /* ---------- 世界地形推送：运行时 ClientLevel + MC 编译管线（真几何 / 真贴图） ---------- */

    /** 坐标 / 范围常量：必须与前端 webglToBlock、相机映射、以及角色推送（actor 用 WEBGL_HSCALE 等）完全一致。 */
    private static final float WORLD_HSCALE    = 0.08f;
    private static final float WORLD_VSCALE    = 0.06f;
    private static final float WORLD_SEA       = 64f;
    private static final float WORLD_VBASE      = -1.0f;
    private static final int   WORLD_RADIUS     = 3;      // 以玩家为中心的区块半径（+-3 区块 ~ +-48 格）
    private static final int   WORLD_SHELL      = 6;      // 悬崖侧壁最少下探的方块数
    private static final int   WORLD_MAX_QUADS  = 50000;  // 一次推送的四边形上限（控 JSON 体积）
    private static final int   WORLD_BATCH      = 48;     // 每批 injectScript 的 entry 数

    /* ---------- .mca 离线地形的异步任务状态（阶段 A 后台解析 / 阶段 B 主线程时间片） ---------- */

    /** 每 tick 最多花在 tesselate 上的时间。8ms 在 50tick 下吃掉 40% 一帧，
     *  剩下的留给真正的渲染 —— 「画面慢两秒」远好过「整个游戏卡死被强杀」。 */
    private static final long MCA_TESS_SLICE_NS = 8_000_000L;

    /** 阶段 A 的产物。字段在后台线程写、主线程读，发布靠 {@link #mcaPending} 的 volatile 写。 */
    private static final class McaParse
    {
        java.nio.file.Path regionDir;
        OfflineWorldGetter getter;
        int[][] top;
        int span, radius, minY;
        int files, chunks, readFail, unsup, sections, paletteFail, putBlocks;
        volatile Throwable error;
    }

    /** 解析完、等着主线程消费的结果。volatile：新任务覆盖旧任务。 */
    private static volatile McaParse mcaPending;
    /** 主线程正在时间片消费的那个（null = 空闲）。只在主线程读写。 */
    private static McaParse mcaActive;
    /** 时间片游标（列索引对）与累积产物。 */
    private static int mcaCursorX, mcaCursorZ, mcaQuads;
    private static java.util.LinkedHashMap<String, JsonObject> mcaEntries;
    /** 代次：每次请求 +1，后台线程回来发现代次变了就丢弃自己的结果。 */
    private static long mcaGen;

    /** 把当前运行时世界（编辑器从游戏里打开，ClientLevel 一定在场）的地形推给页面渲染。
     *  **几何与光照全部走 MC 自己的编译管线**：ModelBlockRenderer.tesselateBlock 做面剔除、
     *  朝向、multipart 变体，回调里直接拿 BakedQuad（4 顶点 + sprite + 渲染层）。
     *  地形按"暴露壳"推送：每列只发从「最低相邻列顶 +1」到「本列顶」的方块，
     *  面剔除交给 tesselateBlock（读 ClientLevel 邻居），所以悬崖侧壁也完整。
     *  按 sprite + 渲染层分组（一个 entry 一张贴图，dataURL 只出现一次，JSON 最小）；
     *  顶点烘焙成绝对网页坐标，entry.pos = [0,0,0]。
     *  推送分块：bbsGlSetWorld([]) 清空 -> N 次 bbsGlAddWorld(一批 entry) -> bbsGlEndWorld() 收尾。
     *  只处理已加载的区块（hasChunk），绝不触发 getChunk 同步生成 —— 那会改存档。
     *
     *  <p>⚠️ 标题屏那条路（{@link #pushWebglWorldFromMca}）不是同步的：
     *  解析存档 + 光照在后台线程，tesselate 按 {@link #MCA_SLICE_NS} 时间片在 tick 里跑。
     *  同步跑会直接把渲染线程堵死（实测「由于游戏进程无法响应」→ 被强杀）。 */
    private static void pushWebglWorld(UIFilmPanel panel)
    {
        try
        {
            var mc = Minecraft.getInstance();
            var level = mc.level;
            if (level == null)
            {
                /* 标题屏/未进世界：从场景绑定世界的 .mca 区域文件直接扒地形
                   （2.1.147 实践过的原版读取逻辑恢复；含原版已生成但未加载的区块）。 */
                pushWebglWorldFromMca(panel);
                return;
            }

            var player = mc.player;
            int pcx = player == null ? 0 : player.chunkPosition().x();
            int pcz = player == null ? 0 : player.chunkPosition().z();

            var modelSet = mc.getModelManager().getBlockStateModelSet();
            var renderer = new ModelBlockRenderer(true, true, mc.getBlockColors());

            var entries = new java.util.LinkedHashMap<String, JsonObject>();
            final int[] counter = {0};

            BlockQuadOutput out = (float bx, float by, float bz, BakedQuad quad, com.mojang.blaze3d.vertex.QuadInstance inst) -> {
                if (counter[0] >= WORLD_MAX_QUADS) return;
                counter[0]++;
                addBlockQuad(entries, quad, bx, by, bz, inst);
            };

            outer:
            for (int dcx = -WORLD_RADIUS; dcx <= WORLD_RADIUS; dcx++)
            {
                for (int dcz = -WORLD_RADIUS; dcz <= WORLD_RADIUS; dcz++)
                {
                    if (counter[0] >= WORLD_MAX_QUADS) break outer;
                    int cx = pcx + dcx, cz = pcz + dcz;
                    if (!level.hasChunk(cx, cz)) continue;
                    var chunk = level.getChunk(cx, cz);
                    if (chunk == null) continue;

                    for (int lx = 0; lx < 16; lx++)
                    {
                        for (int lz = 0; lz < 16; lz++)
                        {
                            if (counter[0] >= WORLD_MAX_QUADS) break outer;
                            int top = chunk.getHeight(Heightmap.Types.WORLD_SURFACE, lx, lz);
                            if (top < level.getMinY()) continue;

                            int minN = top;
                            int[][] dirs = { {-1, 0}, {1, 0}, {0, -1}, {0, 1} };
                            for (int[] d : dirs)
                            {
                                int wx = (cx * 16 + lx) + d[0];
                                int wz = (cz * 16 + lz) + d[1];
                                int ncx = wx >> 4, ncz = wz >> 4;
                                int nt = !level.hasChunk(ncx, ncz)
                                    ? top
                                    : level.getChunk(ncx, ncz).getHeight(Heightmap.Types.WORLD_SURFACE, wx & 15, wz & 15);
                                if (nt < minN) minN = nt;
                            }
                            int lo = minN + 1;
                            if (lo > top) lo = top;
                            if (lo < top - WORLD_SHELL) lo = top - WORLD_SHELL;

                            for (int y = lo; y <= top; y++)
                            {
                                if (counter[0] >= WORLD_MAX_QUADS) break outer;
                                BlockPos bp = new BlockPos(cx * 16 + lx, y, cz * 16 + lz);
                                BlockState st = level.getBlockState(bp);
                                /* 只挡空气：!isSolid() 会把水/岩浆/玻璃/冰全滤掉（实测水不渲染） */
                                if (st.isAir()) continue;
                                long seed = st.getSeed(bp);
                                var model = modelSet.get(st);
                                if (model == null) continue;
                                renderer.tesselateBlock(out, bp.getX(), bp.getY(), bp.getZ(), level, bp, st, model, seed);
                            }
                        }
                    }
                }
            }

            var list = new java.util.ArrayList<JsonObject>(entries.values());
            MCEFUI.injectScript("window.bbsGlSetWorld && window.bbsGlSetWorld([]);");
            for (int i = 0; i < list.size(); i += WORLD_BATCH)
            {
                JsonArray batch = new JsonArray();
                for (int j = i; j < Math.min(i + WORLD_BATCH, list.size()); j++) batch.add(list.get(j));
                MCEFUI.injectScript("window.bbsGlAddWorld && window.bbsGlAddWorld(" + batch + ");");
            }
            MCEFUI.injectScript("window.bbsGlEndWorld && window.bbsGlEndWorld();");
        }
        catch (Throwable t)
        {
            BBSMod.LOGGER.error("[EditorBridge] pushWebglWorld failed, sending empty world", t);
            try { MCEFUI.injectScript("window.bbsGlSetWorld && window.bbsGlSetWorld([]);"); } catch (Throwable ignored) {}
        }
    }

    /* ===== 标题屏地形回退：直接解析场景绑定世界(Scene.background)的 .mca 区域文件 =====
       进不去世界（标题屏 / Dashboard 打开编辑器）时没有 ClientLevel，但几何仍走 MC 自己的
       编译管线：.mca 的 palette 解成 BlockState → 装进 {@link OfflineWorldGetter}（它自己
       当邻居）→ 照样调 ModelBlockRenderer.tesselateBlock。所以面剔除、朝向、multipart 变体、
       随机旋转、真实 UV、贴图 sprite 全部由 MC 算，与在线世界那条路是同一份代码。
       旧实现是手搓「每列一个顶面 quad + 猜贴图命名」，半砖/台阶/栅栏/树叶全都没有，已废弃。
       Anvil 解析是纯 NBT 读取，不触发原版区块生成，绝不改存档。 */
    private static void pushWebglWorldFromMca(UIFilmPanel panel)
    {
        try
        {
            Scene sc0 = SceneManager.get() == null ? null : SceneManager.get().getCurrent();
            setActivePacks(sc0 == null ? null : sc0.packs);
            String bg = sc0 == null ? null : sc0.background;
            java.nio.file.Path regionDir = bg == null || bg.isEmpty() ? null : findRegionDir(bg);

            if (regionDir == null)
            {
                BBSMod.LOGGER.info("[EditorBridge] mca world skipped: scene.background = {} (empty? {}), region dir not found under {}",
                    String.valueOf(bg), bg == null || bg.isEmpty(), Minecraft.getInstance().getLevelSource().getBaseDir());
                cancelMcaWork();
                MCEFUI.injectScript("window.bbsGlSetWorld && window.bbsGlSetWorld([]);");
                return;
            }

            /* 区块半径。⚠️ 别往上调：半径 8 = 289 个区块、66049 列，稀疏表 + 光照 BFS
               都是几十万级的量；解析虽已搬到后台线程，但阶段 B 的 tesselate 还得在主线程跑，
               半径越大画面填满越慢。3 = 49 区块 / 9409 列，够看场景。 */
            final int RADIUS = 3;      // 绝对区块半径（块坐标 ±RADIUS*16）
            final int MIN_Y = -64;     // 26.2 世界的 minY
            final int MAX_Y = 320;

            final long gen = ++mcaGen;

            /* 立刻清掉页面上的旧地形 + 作废上一次在途的工作（用户连点会连发请求） */
            mcaPending = null;
            mcaActive = null;
            mcaEntries = null;
            MCEFUI.injectScript("window.bbsGlSetWorld && window.bbsGlSetWorld([]);");
            MCEFUI.injectScript("window.bbsGlWorldLoading && window.bbsGlWorldLoading(true);");

            /* --- 阶段 A：后台线程解存档 --- */
            Thread th = new Thread(() ->
            {
                McaParse job = new McaParse();
                job.regionDir = regionDir;
                try
                {
                    parseMcaRegion(job, regionDir, RADIUS, MIN_Y, MAX_Y);
                }
                catch (Throwable t)
                {
                    job.error = t;
                }
                /* 代次对不上 = 用户已经切场景 / 重新请求了，这份结果直接丢 */
                if (gen != mcaGen)
                {
                    BBSMod.LOGGER.info("[EditorBridge] mca parse discarded (stale gen {})", gen);
                    return;
                }
                mcaPending = job;
            }, "bbs-mca-parse");
            th.setDaemon(true);
            th.setPriority(Thread.MIN_PRIORITY);
            th.start();

            ensureTickHook();
        }
        catch (Throwable t)
        {
            BBSMod.LOGGER.error("[EditorBridge] pushWebglWorldFromMca failed", t);
            mcaPending = null;
            mcaActive = null;
            mcaEntries = null;
            try { MCEFUI.injectScript("window.bbsGlSetWorld && window.bbsGlSetWorld([]);"); }
            catch (Throwable ignored) {}
        }
    }

    /** 丢弃所有在途 / 未消费的 .mca 工作。 */
    private static void cancelMcaWork()
    {
        mcaGen++;
        mcaPending = null;
        mcaActive = null;
        mcaEntries = null;
    }

    /** 阶段 A：读 region → 解 NBT → 装稀疏表 → 跑光照 BFS。全程后台线程。 */
    private static void parseMcaRegion(McaParse job, java.nio.file.Path regionDir, final int RADIUS,
                                       final int MIN_Y, final int MAX_Y)
    {
        /* 诊断计数：blocks=0 时唯一能区分「没读到 chunk」/「palette 解析全灭」/「section 被过滤」的东西 */
        final int[] statChunks = {0};
        final int[] statReadFail = {0};
        final int[] statUnsupported = {0};
        final int[] statPaletteFail = {0};
        final int[] statSections = {0};
        final int[] statBlocks = {0};

        OfflineWorldGetter getter = new OfflineWorldGetter(MIN_Y, MAX_Y);
        int span = RADIUS * 32 + 1;
        int[][] top = new int[span][span];          // 每列最高非空气方块 +1
        for (int[] row : top) java.util.Arrays.fill(row, MIN_Y);

        java.util.List<java.nio.file.Path> files = new java.util.ArrayList<>();
        try
        {
            try (java.util.stream.Stream<java.nio.file.Path> s = java.nio.file.Files.list(regionDir))
            {
                s.filter(f -> f.getFileName() != null && f.getFileName().toString().endsWith(".mca"))
                    .forEach(files::add);
            }
        }
        catch (java.io.IOException ignored) { /* 目录不可列：当没有 .mca，files 保持空 */ }

        for (java.nio.file.Path mca : files)
        {
            String fname = mca.getFileName().toString();
            String[] parts = fname.split("\\.");
            if (parts.length < 3) continue;
            int rx, rz;
            try { rx = Integer.parseInt(parts[1]); rz = Integer.parseInt(parts[2]); }
            catch (NumberFormatException e) { continue; }

            byte[] bytes;
            try { bytes = java.nio.file.Files.readAllBytes(mca); }
            catch (Exception e) { continue; }
            if (bytes.length < 8192) continue;

            for (int slot = 0; slot < 1024; slot++)
            {
                    int off = slot * 4;
                    int offset = ((bytes[off] & 0xFF) << 16) | ((bytes[off + 1] & 0xFF) << 8) | (bytes[off + 2] & 0xFF);
                    if (offset == 0) continue;

                    int absCx = rx * 32 + (slot % 32);
                    int absCz = rz * 32 + (slot / 32);
                    if (Math.abs(absCx) > RADIUS || Math.abs(absCz) > RADIUS) continue;

                    int dataStart = offset * 4096;
                    if (dataStart + 5 >= bytes.length) continue;
                    int len = ((bytes[dataStart] & 0xFF) << 24) | ((bytes[dataStart + 1] & 0xFF) << 16)
                            | ((bytes[dataStart + 2] & 0xFF) << 8) | (bytes[dataStart + 3] & 0xFF);
                    if (len <= 0 || dataStart + 5 + len > bytes.length) continue;

                    /* region chunk 的压缩字节：1=GZIP 2=ZLIB 3=无压缩。
                       26.2 实测 chunk 一律是 2(zlib)，解压头 78 9c。
                       NbtIo.readCompressed 内部固定包一层 GZIPInputStream，
                       喂 zlib 数据会抛"Not in GZIP format" —— 所以这里必须自己分流解压。
                       len 里含压缩字节本身，故真正的载荷长度是 len - 1。 */
                    int compression = bytes[dataStart + 4] & 0xFF;
                    int payloadLen = len - 1;
                    byte[] payload = java.util.Arrays.copyOfRange(bytes, dataStart + 5, dataStart + 5 + payloadLen);

                    java.io.InputStream raw;
                    if (compression == 1)
                    {
                        try { raw = new java.util.zip.GZIPInputStream(new java.io.ByteArrayInputStream(payload)); }
                        catch (java.io.IOException e) { statUnsupported[0]++; continue; }
                    }
                    else if (compression == 2) raw = new java.util.zip.InflaterInputStream(new java.io.ByteArrayInputStream(payload));
                    else if (compression == 3) raw = new java.io.ByteArrayInputStream(payload);
                    else
                    {
                        /* LZ4(4) / ZSTD(0x80)：纯 JDK 流解不了，跳过这个 chunk 而不是让整个 region 报废 */
                        statUnsupported[0]++;
                        continue;
                    }

                    CompoundTag root;
                    /* 已解压成裸 NBT，走NbtIo.read 的裸读入口。千万别再写成
                       NbtIo.read(dec, accounter, CompressionType.GZIP) —— 那是告诉它"这还是 gzipped"，
                       它会再包一层 GZIP，必错。 */
                    try (java.io.DataInputStream dis = new java.io.DataInputStream(raw))
                    {
                        root = NbtIo.read(dis, NbtAccounter.unlimitedHeap());
                    }
                    catch (Exception e)
                    {
                        statReadFail[0]++;
                        continue;
                    }

                    statChunks[0]++;

                    CompoundTag holder = root.contains("sections") ? root : root.getCompound("Level").orElse(null);
                    ListTag sections = holder == null ? null : holder.getList("sections").orElse(null);
                    if (sections == null) continue;

                    for (int si = 0; si < sections.size(); si++)
                    {
                        CompoundTag sec = sections.getCompound(si).orElse(null);
                        if (sec == null) continue;
                        statSections[0]++;

                        CompoundTag bs = sec.getCompound("block_states").orElse(null);
                        if (bs == null) continue;
                        ListTag palette = bs.getList("palette").orElse(null);
                        if (palette == null || palette.isEmpty()) continue;

                        /* palette → BlockState 缓存（一个区块的 palette 通常十几个条目） */
                        BlockState[] pal = new BlockState[palette.size()];
                        for (int p = 0; p < pal.length; p++)
                        {
                            CompoundTag pm = palette.getCompound(p).orElse(null);
                            pal[p] = pm == null ? null : paletteState(pm);
                            if (pm != null && pal[p] == null)
                            {
                                statPaletteFail[0]++;
                            }
                        }

                        /* section 基面 Y。实测 26.2 存 TAG_Byte("Y")，但不同版本/工具可能写成
                           TAG_Int，旧存档键名还可能是 "YPos"。都认，都没有则跳过这个
                           section —— 绝不能静默当 0，那会把地下 section 错算到 y=[0,16)。 */
                        int secY = sectionY(sec);
                        if (secY == Integer.MIN_VALUE) continue;
                        int baseY = secY * 16;

                        long[] data = bs.getLongArray("data").orElse(new long[0]);
                        int bits = pal.length <= 1 ? 0 : Math.max(4, 32 - Integer.numberOfLeadingZeros(pal.length - 1));

                        /* biome：同样在 section 里，但格子是 4x4x4 一个值（索引布局见biomeIndex） */
                        String[] biomePal = null;
                        long[] biomeData = null;
                        int biomeBits = 0;
                        CompoundTag bio = sec.getCompound("biomes").orElse(null);
                        if (bio != null)
                        {
                            ListTag bp = bio.getList("palette").orElse(null);
                            if (bp != null && !bp.isEmpty())
                            {
                                biomePal = new String[bp.size()];
                                for (int p = 0; p < biomePal.length; p++)
                                {
                                    String name = bp.getString(p).orElse("");
                                    biomePal[p] = biomeId(name);
                                }
                                biomeData = bio.getLongArray("data").orElse(new long[0]);
                                biomeBits = biomePal.length <= 1 ? 0
                                    : Math.max(1, 32 - Integer.numberOfLeadingZeros(biomePal.length - 1));
                            }
                        }

                        for (int ly = 0; ly < 16; ly++)
                        {
                            int wy = baseY + ly;
                            if (wy < MIN_Y || wy >= MAX_Y) continue;

                            for (int lz = 0; lz < 16; lz++)
                            {
                                int wz = absCz * 16 + lz;
                                int tzi = wz + RADIUS * 16;
                                if (tzi < 0 || tzi >= span) continue;

                                for (int lx = 0; lx < 16; lx++)
                                {
                                    int idx = ((ly & 15) << 8) | ((lz & 15) << 4) | (lx & 15);
                                    BlockState st = pal[decodePalette(data, bits, idx)];
                                    if (st == null || st.isAir()) continue;

                                    int wx = absCx * 16 + lx;
                                    int txi = wx + RADIUS * 16;
                                    if (txi < 0 || txi >= span) continue;

                                    getter.put(wx, wy, wz, st);
                                    statBlocks[0]++;
                                    if (wy + 1 > top[txi][tzi]) top[txi][tzi] = wy + 1;

                                    /* 顺手记 biome（每4 格一个值，稀疏表只存有值的） */
                                    if (biomePal != null)
                                    {
                                        int bx = ((ly >> 2) & 3) << 4 | ((lz >> 2) & 3) << 2 | ((lx >> 2) & 3);
                                        int bi = decodePalette(biomeData, biomeBits, bx);
                                        if (bi >= 0 && bi < biomePal.length && biomePal[bi] != null)
                                        {
                                            getter.putBiome(wx, wy, wz, biomePal[bi]);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            /* 光照 BFS。体素近似，洞穴有暗部；已知限制见 OfflineWorldGetter.BfsVoxelLight 的类注释。 */
        var bfsLight = new OfflineWorldGetter.BfsVoxelLight(getter);
        bfsLight.build();
        getter.setLightProvider(bfsLight);

        job.getter = getter;
        job.top = top;
        job.span = span;
        job.radius = RADIUS;
        job.minY = MIN_Y;
        job.files = files.size();
        job.chunks = statChunks[0];
        job.readFail = statReadFail[0];
        job.unsup = statUnsupported[0];
        job.sections = statSections[0];
        job.paletteFail = statPaletteFail[0];
        job.putBlocks = statBlocks[0];
    }

    /** 阶段 B：每 tick 只推进 {@link #MCA_TESS_SLICE_NS}，编完一批就推给页面，编完全部才收尾。
     *  必须在主线程 —— addBlockQuad 会调 textureDataUrl 去读 ResourceManager 里的 PNG。 */
    private static void drainMcaWorld()
    {
        McaParse ready = mcaPending;
        if (ready != null)
        {
            mcaPending = null;
            mcaActive = ready;
            mcaCursorX = 0;
            mcaCursorZ = 0;
            mcaEntries = new java.util.LinkedHashMap<>();
            mcaQuads = 0;
            MCEFUI.injectScript("window.bbsGlSetWorld && window.bbsGlSetWorld([]);");
        }

        McaParse job = mcaActive;
        if (job == null) return;

        if (job.error != null)
        {
            BBSMod.LOGGER.error("[EditorBridge] mca parse failed", job.error);
            mcaActive = null;
            mcaEntries = null;
            MCEFUI.injectScript("window.bbsGlWorldLoading && window.bbsGlWorldLoading(false);");
            return;
        }
        if (job.getter == null) return;   // 还在后台解析

        var mc = Minecraft.getInstance();
        var modelSet = mc.getModelManager().getBlockStateModelSet();
        var renderer = new ModelBlockRenderer(true, true, mc.getBlockColors());

        OfflineWorldGetter getter = job.getter;
        int[][] top = job.top;
        int span = job.span;
        var entries = mcaEntries;
        final int[] counter = { mcaQuads };

        BlockQuadOutput out = (float bx, float by, float bz, BakedQuad quad,
                               com.mojang.blaze3d.vertex.QuadInstance inst) -> {
            if (counter[0] >= WORLD_MAX_QUADS) return;
            counter[0]++;
            addBlockQuad(entries, quad, bx, by, bz, inst);
        };

        /* 按「暴露壳」挑要 tesselate 的方块：每列从最低相邻列顶 +1 到本列顶。
           单列最多 WORLD_SHELL=6 个方块，微秒级，所以每列查一次时钟就够了。 */
        long deadline = System.nanoTime() + MCA_TESS_SLICE_NS;
        boolean truncated = false;

        outer:
        for (int txi = mcaCursorX; txi < span; txi++)
        {
            for (int tzi = mcaCursorZ; tzi < span; tzi++)
            {
                if ((txi != mcaCursorX || tzi != mcaCursorZ) && System.nanoTime() >= deadline)
                {
                    mcaCursorX = txi;
                    mcaCursorZ = tzi;
                    break outer;
                }

                int t = top[txi][tzi];
                if (t <= job.minY) continue;

                int minN = t;
                int[] dx = { -1, 1, 0, 0 }, dz = { 0, 0, -1, 1 };
                for (int d = 0; d < 4; d++)
                {
                    int nx = txi + dx[d], nz = tzi + dz[d];
                    int nt = (nx < 0 || nx >= span || nz < 0 || nz >= span) ? t : top[nx][nz];
                    if (nt < minN) minN = nt;
                }
                int lo = Math.max(minN + 1, t - WORLD_SHELL);
                int wx = txi - job.radius * 16, wz = tzi - job.radius * 16;

                for (int y = lo; y < t; y++)
                {
                    if (counter[0] >= WORLD_MAX_QUADS) { truncated = true; break outer; }
                    BlockPos bp = new BlockPos(wx, y, wz);
                    BlockState st = getter.getBlockState(bp);
                    /* ⚠️ 这里**不能**用 !st.isSolid() 过滤。水 / 岩浆 / 玻璃 / 冰都是
                       非 solid 的，但它们恰恰是最该画出来的（2026-10-06 实测「水没有渲染」）。
                       真正的判据只有一个：模型是否为空（空气 / 结构空位）。
                       渲染层（SOLID/CUTOUT/TRANSLUCENT）由 tesselateBlock 自己从
                       materialInfo().layer() 读出来，addBlockQuad 会原样带给页面，
                       页面据此开混合与 alphaTest —— 所以这里不需要、也不该自己再归层。 */
                    if (st.isAir()) continue;
                    var model = modelSet.get(st);
                    /* 空模型（结构空位 / barrier 等）tesselateBlock 本来就吐 0 个 quad，
                       回调不触发，自然什么都不加 —— 所以这里只需挡 null，不用去比对
                       「缺失模型」的单例，那玩意各版本类名/字段都变，猜不得。 */
                    if (model == null) continue;
                    long seed = st.getSeed(bp);
                    renderer.tesselateBlock(out, bp.getX(), bp.getY(), bp.getZ(), getter, bp, st, model, seed);
                }
            }
            /* 整列扫完，游标落到下一列的第 0 行 */
            mcaCursorX = txi + 1;
            mcaCursorZ = 0;
        }

        mcaQuads = counter[0];

        if (!truncated && mcaCursorX < span) return;   // 还有活，下个 tick 接着编

        /* 收尾：分批推给页面（一次塞几 MB JSON 是卡顿源） */
        var list = new java.util.ArrayList<JsonObject>(entries.values());
        BBSMod.LOGGER.info("[EditorBridge] mca world: region={} radius={} files={} chunks={} readFail={} unsup={} sections={} paletteFail={} putBlocks={} blocks={} quads={} entries={}{}",
            job.regionDir, job.radius, job.files, job.chunks, job.readFail, job.unsup, job.sections,
            job.paletteFail, job.putBlocks, getter.size(), counter[0], list.size(),
            truncated ? " TRUNCATED(quad cap " + WORLD_MAX_QUADS + " hit)" : "");
        for (int i = 0; i < list.size(); i += WORLD_BATCH)
        {
            JsonArray batch = new JsonArray();
            for (int j = i; j < Math.min(i + WORLD_BATCH, list.size()); j++) batch.add(list.get(j));
            MCEFUI.injectScript("window.bbsGlAddWorld && window.bbsGlAddWorld(" + batch + ");");
        }
        MCEFUI.injectScript("window.bbsGlEndWorld && window.bbsGlEndWorld();");
        MCEFUI.injectScript("window.bbsGlWorldLoading && window.bbsGlWorldLoading(false);");

        mcaActive = null;
        mcaEntries = null;
    }

    /** 存档 region 目录：26.2 布局 <saves>/<world>/dimensions/minecraft/overworld/region，
     *  兼容旧布局 <saves>/<world>/region。 */
    private static java.nio.file.Path findRegionDir(String world)
    {
        java.nio.file.Path base = Minecraft.getInstance().getLevelSource().getBaseDir().resolve(world);
        java.nio.file.Path modern = base.resolve("dimensions/minecraft/overworld/region");
        if (java.nio.file.Files.isDirectory(modern)) return modern;
        java.nio.file.Path legacy = base.resolve("region");
        return java.nio.file.Files.isDirectory(legacy) ? legacy : null;
    }

    /** palette 里一个方块状态（Name + Properties）→ BlockState。
     *  属性逐个 trySetValue —— 单个属性解析不了不影响其它（模型会退到 default 变体）。 */
    private static BlockState paletteState(CompoundTag pm)
    {
        String name = pm.getString("Name").orElse("");
        if (isAirName(name)) return null;

        BlockState st = parseBlockState(name);
        if (st == null) return null;

        CompoundTag props = pm.getCompound("Properties").orElse(null);
        if (props == null) return st;

        for (String key : props.keySet())
        {
            String value = props.getString(key).orElse(null);
            if (value == null) continue;
            for (var prop : st.getBlock().getStateDefinition().getProperties())
            {
                if (prop.getName().equals(key))
                {
                    st = setPropValueUnchecked(st, prop, value);
                    break;
                }
            }
        }

        return st;
    }

    /** Property<?> 通配符无法直接 trySetValue，这里收窄到泛型 T。 */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static BlockState setPropValueUnchecked(BlockState state,
        net.minecraft.world.level.block.state.properties.Property prop, String valueName)
    {
        return setPropValue(state, prop, valueName);
    }


    /** 读 section 的基面 Y（单位：区块内section 序号，不是方块）。
     *  <p>26.2 的 Anvil 把 {@code Y} 写成 **TAG_Int**；更早的存档可能是 TAG_Byte，
     *  1.13 之前的旧格式键名还叫 {@code YPos}。四种组合都认。
     *  <p>全都读不到时返回 {@link Integer#MIN_VALUE} 表示「这个 section 跳过」——
     *  绝不能退化成 0：那会把 Y=-4 的地下 section 错算到 y=[0,16)，
     *  整个地形只剩地表一层，甚至因列顶全部塌到 MIN_Y 而一个方块都推不出去。 */
    private static int sectionY(CompoundTag sec)
    {
        // 26.2：TAG_Int
        java.util.Optional<Integer> yi = sec.getInt("Y");
        if (yi.isPresent()) return yi.get();

        // 旧存档：TAG_Byte
        java.util.Optional<Byte> yb = sec.getByte("Y");
        if (yb.isPresent()) return (int) yb.get();

        // 1.13 之前：键名是 YPos（两种数值类型）
        java.util.Optional<Integer> pi = sec.getInt("YPos");
        if (pi.isPresent()) return pi.get();

        java.util.Optional<Byte> pb = sec.getByte("YPos");
        if (pb.isPresent()) return (int) pb.get();

        return Integer.MIN_VALUE;
    }

    /** biome 名归一化：{@code minecraft:savanna} → {@code savanna}。
     *  染色表按短名查，省得每处都拼前缀。 */
    private static String biomeId(String name)
    {
        if (name == null || name.isEmpty()) return null;
        int c = name.indexOf(':');
        return c < 0 ? name : name.substring(c + 1);
    }

    /** Anvil 打包位解码（1.16+ 位打包，最短 4 位）。 */
    private static int decodePalette(long[] data, int bits, int index)
    {
        if (bits == 0 || data.length == 0) return 0;
        int perLong = 64 / bits;
        int longIdx = index / perLong;
        if (longIdx < 0 || longIdx >= data.length) return 0;
        int shift = (index % perLong) * bits;
        return (int) ((data[longIdx] >>> shift) & ((1L << bits) - 1));
    }

    private static boolean isAirName(String name)
    {
        return name == null || name.isEmpty() || name.equals("minecraft:air")
            || name.equals("minecraft:cave_air") || name.equals("minecraft:void_air");
    }

    /** 把一个 BakedQuad 加进 entries：按 sprite + 渲染层分组，顶点烘焙成绝对网页坐标。
     *  <p>逐顶点的光照与颜色也一并推出（MC 已在烘焙期算好）：
     *  <ul>
     *    <li>{@code inst.getLightCoords(vi)} = {@code (sky<<20)|(block<<4)}，已含平滑光照（相邻四格平均）
     *        与 AO 对亮度的折算；压成 {@code block*16+sky}（0..255）一个 float 带走。</li>
     *    <li>{@code inst.getColor(vi)} = ARGB，RGB 里含生物群系染色 × AO（AO 就在这里）。
     *        四个顶点全等于纯白时说明既没染色也没 AO，直接不推这个数组，省掉大部分体积。</li>
     *  </ul>
     *  页面端 glr3.js 按 MC 的 {@code pow(0.8, 15-level)} 曲线 + 固定面明暗还原。 */
    private static void addBlockQuad(java.util.Map<String, JsonObject> entries, BakedQuad quad, float bx, float by, float bz,
                                     com.mojang.blaze3d.vertex.QuadInstance inst)
    {
        var sprite = quad.materialInfo().sprite();
        String name = sprite.contents().name().toString();
        String layer = quad.materialInfo().layer().label();
        String key = name + "|" + layer;
        JsonObject e = entries.get(key);
        if (e == null)
        {
            e = new JsonObject();
            e.add("quads", new JsonArray());
            JsonArray pos = new JsonArray();
            pos.add(0f); pos.add(0f); pos.add(0f);
            e.add("pos", pos);
            e.addProperty("layer", layer);
            String tex = textureDataUrl(name, ACTIVE_PACKS);
            if (tex != null && !tex.isEmpty()) e.addProperty("texture", tex);
            entries.put(key, e);
        }
        JsonArray q = e.getAsJsonArray("quads");
        JsonArray lights = e.getAsJsonArray("lights");
        if (lights == null) { lights = new JsonArray(); e.add("lights", lights); }
        /* colors 必须与 quads 逐 quad 严格对齐（每 quad 4 组 RGB = 12 float）。
           错位会让页面端用 C[ci] 索引到缺位顶点 → NaN → aCol=NaN → base*=NaN →
           整块方块渲染成黑色（远处看起来就是「屏幕周边一圈黑雾」）。对齐策略：
           · 本 quad 任一顶点染色 → 建/补 colors 数组（首次建时把前面所有 quad 回填纯白），本 quad 推真实色；
           · 本 quad 全白但 colors 已存在（前面有染色 quad）→ 必须补 4 组白占坑；
           · inst==null（无逐顶点数据）→ 不推 colors，页面端默认纯白、lights=255。 */
        JsonArray colors = e.getAsJsonArray("colors");
        Direction dir = quad.direction();
        int[] argbs = new int[4];
        boolean quadHasColor = false;
        for (int vi = 0; vi < 4; vi++)
        {
            var p = quad.position(vi);
            float lx = p.x(), ly = p.y(), lz = p.z();
            float X = lx + bx, Y = ly + by, Z = lz + bz;
            float wx = X * WORLD_HSCALE;
            float wy = (Y - WORLD_SEA) * WORLD_VSCALE + WORLD_VBASE;
            float wz = Z * WORLD_HSCALE;
            float u, v;
            switch (dir)
            {
                case UP:    u = lx; v = lz; break;
                case DOWN:  u = lx; v = 1f - lz; break;
                case NORTH:
                case SOUTH: u = lx; v = ly; break;
                case EAST:
                case WEST:  u = lz; v = ly; break;
                default:    u = lx; v = ly; break;
            }
            q.add(r3(wx)); q.add(r3(wy)); q.add(r3(wz)); q.add(u); q.add(v);

            if (inst == null) { lights.add(255f); argbs[vi] = 0xFFFFFFFF; continue; }
            int lc = inst.getLightCoords(vi);
            int block = (lc >> 4) & 0xF, sky = (lc >> 20) & 0xF;
            lights.add((float) (block * 16 + sky));
            int a = inst.getColor(vi);
            argbs[vi] = a;
            if ((a & 0x00FFFFFF) != 0x00FFFFFF) quadHasColor = true;
        }
        if (inst != null)
        {
            if (quadHasColor)
            {
                if (colors == null)
                {
                    /* 本 entry 首个染色 quad：把前面所有 quad 回填纯白，保证逐 quad 对齐 */
                    colors = new JsonArray();
                    int priorQuads = (q.size() / 20) - 1;
                    for (int k = 0; k < priorQuads; k++)
                        for (int t = 0; t < 4; t++) { colors.add(255f); colors.add(255f); colors.add(255f); }
                    e.add("colors", colors);
                }
                for (int vi = 0; vi < 4; vi++)
                {
                    colors.add((float) ((argbs[vi] >> 16) & 0xFF));
                    colors.add((float) ((argbs[vi] >> 8) & 0xFF));
                    colors.add((float) (argbs[vi] & 0xFF));
                }
            }
            else if (colors != null)
            {
                /* entry 已有染色 quad，本 quad 全白也得占坑，否则后面索引整体错位 */
                for (int vi = 0; vi < 4; vi++) { colors.add(255f); colors.add(255f); colors.add(255f); }
            }
        }
    }

    /* ===== 面纹理：从方块模型 json 解析（走 parent 链 + 材质包栈） ===== */

    private static final java.util.HashMap<String, String[]> MODEL_FACE_CACHE = new java.util.HashMap<>();
    private static final java.util.HashMap<String, String> TEX_URL_CACHE = new java.util.HashMap<>();

    /** 当前场景激活的材质包栈（顺序 = 优先级，空 = 跟随游戏全局激活包，经 getResourceManager 回退）。
     *  地形/云图纹理读取按此栈解析，使网页预览"还原"游戏当前材质包。 */
    private static final java.util.ArrayList<String> ACTIVE_PACKS = new java.util.ArrayList<>();

    /** 切换材质包栈：内容变化才清纹理缓存（避免每次推世界都重读几千张图）。 */
    private static void setActivePacks(java.util.List<String> packs)
    {
        java.util.List<String> np = (packs == null) ? java.util.Collections.emptyList() : packs;
        boolean changed = np.size() != ACTIVE_PACKS.size();
        if (!changed)
        {
            for (int i = 0; i < np.size(); i++)
            {
                if (!java.util.Objects.equals(np.get(i), ACTIVE_PACKS.get(i))) { changed = true; break; }
            }
        }
        ACTIVE_PACKS.clear();
        ACTIVE_PACKS.addAll(np);
        if (changed)
        {
            TEX_URL_CACHE.clear();
            MODEL_FACE_CACHE.clear();
        }
    }

    /** 面纹理引用 → PNG dataURL；找不到返回 ""（网页端会退回方块颜色）。 */
    private static String textureDataUrl(String ref, java.util.List<String> packs)
    {
        if (ref == null || ref.isEmpty() || ref.startsWith("#"))
        {
            return "";
        }

        String cacheKey = ref + "|" + (packs == null ? "" : String.join(",", packs));
        String hit = TEX_URL_CACHE.get(cacheKey);

        if (hit != null)
        {
            return hit;
        }

        String ns = "minecraft", path = ref;
        int c = ref.indexOf(':');

        if (c >= 0)
        {
            ns = ref.substring(0, c);
            path = ref.substring(c + 1);
        }

        byte[] data = readResourceBytes(ns, "textures/" + path + ".png", packs);
        String out = (data == null || data.length == 0)
            ? ""
            : "data:image/png;base64," + java.util.Base64.getEncoder().encodeToString(data);

        TEX_URL_CACHE.put(cacheKey, out);

        return out;
    }

    /** 方块这一面该用哪张纹理的 dataURL。face = "top" / "side"。 */
    private static String blockFaceTexture(String blockId, String face, java.util.List<String> packs)
    {
        String[] faces = blockFaceTextures(blockId, packs);
        String ref = faces == null ? null : ("top".equals(face) ? faces[0] : faces[1]);

        if (ref != null)
        {
            String url = textureDataUrl(ref, packs);

            if (!url.isEmpty())
            {
                return url;
            }
        }

        /* 模型里没写清 → 按原版命名约定兜底 */
        String ns = "minecraft";
        int c = blockId.indexOf(':');

        if (c >= 0)
        {
            ns = blockId.substring(0, c);
        }

        String path = simpleName(blockId);
        String[] tries = "top".equals(face)
            ? new String[] { path + "_top", path }
            : new String[] { path + "_side", path };

        for (String t : tries)
        {
            String url = textureDataUrl(ns + ":block/" + t, packs);

            if (!url.isEmpty())
            {
                return url;
            }
        }

        return "";
    }

    /** 方块模型 json 的 textures → [上, 侧] 纹理引用；解析不到返回 null。 */
    private static String[] blockFaceTextures(String blockId, java.util.List<String> packs)
    {
        String cacheKey = blockId + "|" + (packs == null ? "" : String.join(",", packs));
        String[] hit = MODEL_FACE_CACHE.get(cacheKey);

        if (hit != null)
        {
            return (hit[0] == null && hit[1] == null) ? null : hit;
        }

        String ns = "minecraft";
        int c = blockId.indexOf(':');

        if (c >= 0)
        {
            ns = blockId.substring(0, c);
        }

        java.util.HashMap<String, String> tex = new java.util.HashMap<>();
        String cur = ns + ":block/" + simpleName(blockId);

        for (int depth = 0; depth < 8 && cur != null; depth++)
        {
            String cns = "minecraft", cp = cur;
            int cc = cur.indexOf(':');

            if (cc >= 0)
            {
                cns = cur.substring(0, cc);
                cp = cur.substring(cc + 1);
            }

            JsonObject model = readModelJson(cns, cp, packs);

            if (model == null)
            {
                break;
            }

            if (model.has("textures") && model.get("textures").isJsonObject())
            {
                for (java.util.Map.Entry<String, com.google.gson.JsonElement> e : model.getAsJsonObject("textures").entrySet())
                {
                    if (e.getValue().isJsonPrimitive())
                    {
                        /* 子模型优先：先放进来的不被父模型覆盖 */
                        tex.putIfAbsent(e.getKey(), e.getValue().getAsString());
                    }
                }
            }

            cur = (model.has("parent") && model.get("parent").isJsonPrimitive())
                ? model.get("parent").getAsString()
                : null;

            if (cur != null && cur.indexOf(':') < 0)
            {
                cur = cns + ":" + cur;
            }
        }

        String[] out = {
            resolveTexRef(tex, "up", "top", "all", "side", "particle"),
            resolveTexRef(tex, "north", "side", "all", "particle", "top", "up")
        };

        MODEL_FACE_CACHE.put(cacheKey, out);

        return (out[0] == null && out[1] == null) ? null : out;
    }

    /** 取第一个存在的纹理变量，并解开 "#xxx" 这种模型内部引用。 */
    private static String resolveTexRef(java.util.Map<String, String> tex, String... keys)
    {
        for (String k : keys)
        {
            String v = tex.get(k);

            for (int i = 0; i < 4 && v != null && v.startsWith("#"); i++)
            {
                v = tex.get(v.substring(1));
            }

            if (v != null && !v.startsWith("#"))
            {
                return v;
            }
        }

        return null;
    }

    private static JsonObject readModelJson(String ns, String path, java.util.List<String> packs)
    {
        try
        {
            byte[] data = readResourceBytes(ns, "models/" + path + ".json", packs);

            if (data == null || data.length == 0)
            {
                return null;
            }

            return com.google.gson.JsonParser
                .parseString(new String(data, java.nio.charset.StandardCharsets.UTF_8))
                .getAsJsonObject();
        }
        catch (Throwable ignored)
        {
            return null;
        }
    }

    /** 先按材质包栈找（目录 / zip 都支持，靠前的优先），再回落到 MC 已合并的资源。 */
    private static byte[] readResourceBytes(String ns, String rel, java.util.List<String> packs)
    {
        String full = "assets/" + ns + "/" + rel;

        if (packs != null && !packs.isEmpty())
        {
            java.io.File dir = new java.io.File(Minecraft.getInstance().gameDirectory, "resourcepacks");

            for (String pk : packs)
            {
                if (pk == null || pk.isEmpty() || "vanilla".equalsIgnoreCase(pk))
                {
                    continue;
                }

                byte[] data = readFromPack(new java.io.File(dir, pk), full);

                if (data != null && data.length > 0)
                {
                    return data;
                }
            }
        }

        try
        {
            var res = Minecraft.getInstance().getResourceManager()
                .getResource(net.minecraft.resources.Identifier.fromNamespaceAndPath(ns, rel))
                .orElse(null);

            if (res == null)
            {
                return null;
            }

            try (java.io.InputStream in = res.open())
            {
                return in.readAllBytes();
            }
        }
        catch (Throwable ignored)
        {
            return null;
        }
    }

    /* ===== 生物群系染色（草 / 树叶 / 水，MC 的 vanilla 取值） ===== */

    private static final String[][] GRASS_TINTS = {
        {"swamp", "6A7039"}, {"jungle", "59C93C"}, {"desert", "BFB755"}, {"savanna", "BFB755"},
        {"badlands", "90814D"}, {"snow", "80B497"}, {"frozen", "80B497"}, {"grove", "86B783"},
        {"taiga", "86B783"}, {"dark_forest", "507A32"}, {"birch", "88BB67"}, {"forest", "79C05A"},
        {"mushroom", "55C93F"}, {"ocean", "8EB971"}, {"river", "8EB971"}, {"beach", "8EB971"},
        {"stony_shore", "8EB971"}, {"plains", "91BD59"}
    };

    private static final String[][] FOLIAGE_TINTS = {
        {"swamp", "6A7039"}, {"jungle", "30BB0B"}, {"desert", "AEA42A"}, {"savanna", "AEA42A"},
        {"badlands", "9E814D"}, {"snow", "60A17B"}, {"frozen", "60A17B"}, {"grove", "68A464"},
        {"taiga", "68A464"}, {"dark_forest", "507A32"}, {"birch", "6BA941"}, {"forest", "59AE30"}
    };

    private static final String[][] WATER_TINTS = {
        {"swamp", "617B64"}, {"warm", "43D5EE"}, {"lukewarm", "45ADF2"}, {"frozen", "3938C9"},
        {"cold", "3D57D6"}, {"mangrove", "3A7A6A"}
    };

    private static String simpleName(String id)
    {
        if (id == null)
        {
            return "";
        }

        int c = id.indexOf(':');

        return c >= 0 ? id.substring(c + 1) : id;
    }

    private static String tintLookup(String[][] table, String biome, String fallback)
    {
        if (biome != null && !biome.isEmpty())
        {
            String b = simpleName(biome);

            for (String[] row : table)
            {
                if (b.contains(row[0]))
                {
                    return row[1];
                }
            }
        }

        return fallback;
    }

    /** 这个方块的这一面该不该染色（返回 6 位 hex，null = 不染）。
     *  草方块只染顶面 —— 侧面的 grass_block_side 纹理本身已经带草边了。 */

    private static boolean isWaterBlock(String name)
    {
        return "water".equals(name) || "flowing_water".equals(name);
    }

    private static boolean isFoliageBlock(String name)
    {
        return name.endsWith("_leaves") || "leaves".equals(name) || "vine".equals(name);
    }

    /** 原版用"草色"染的那些方块（BlockColors 里注册 grass color 的那批）。 */
    private static boolean isGrassBlock(String name)
    {
        return "grass_block".equals(name) || "grass".equals(name) || "short_grass".equals(name)
            || "tall_grass".equals(name) || "fern".equals(name) || "large_fern".equals(name)
            || "sugar_cane".equals(name) || "potted_fern".equals(name);
    }

    /** 从区块 section 的 biome 调色板里取某方块位置的生物群系名（取不到返回 null）。 */

    /** biome 调色板元素：新版是字符串，老版是 {Name: "..."} 的 compound，两种都兼容。 */
    private static String paletteName(ListTag palette, int index)
    {
        if (index < 0 || index >= palette.size())
        {
            return null;
        }

        try
        {
            String s = palette.getString(index).orElse("");

            if (s != null && s.indexOf(':') > 0)
            {
                return s;
            }
        }
        catch (Throwable ignored)
        {}

        try
        {
            CompoundTag t = palette.getCompound(index).orElse(null);
            String s = t == null ? "" : t.getString("Name").orElse("");

            if (s != null && s.indexOf(':') > 0)
            {
                return s;
            }
        }
        catch (Throwable ignored)
        {}

        return null;
    }

    /** MC 的亮度曲线（0→15：每级 80%），来自 vanilla 的光照表。 */

    /** 从区块 section 的 4bit 光照数组里取一个方块的光照等级（0-15）。
     *  vanilla 的 nibble 索引 = (y<<8)|(z<<4)|x，偶数低位、奇数高位。 */

    /** MC 方块的原版地图色（defaultMapColor）—— 让网页世界看上去像 MC，
     *  而不是一片硬编码的绿。失败时回落草地色。 */

    /** 取方块纹理并编码成 PNG data URL。
     *  先在**场景绑定的材质包栈**里按优先级找（靠前的赢），都没命中再回落
     *  到 MC 已合并的资源视图（即玩家全局启用的包 + 原版）。 */
    private static String blockTextureDataUrl(String name, java.util.List<String> packs)
    {
        try
        {
            net.minecraft.resources.Identifier id = net.minecraft.resources.Identifier.parse(name);
            String rel = "assets/" + id.getNamespace() + "/textures/block/" + id.getPath() + ".png";

            if (packs != null && !packs.isEmpty())
            {
                java.io.File dir = new java.io.File(Minecraft.getInstance().gameDirectory, "resourcepacks");

                for (String pk : packs)
                {
                    if (pk == null || pk.isEmpty() || "vanilla".equalsIgnoreCase(pk))
                    {
                        continue;
                    }

                    byte[] data = readFromPack(new java.io.File(dir, pk), rel);

                    if (data != null && data.length > 0)
                    {
                        return "data:image/png;base64," + java.util.Base64.getEncoder().encodeToString(data);
                    }
                }
            }

            net.minecraft.resources.Identifier tex = net.minecraft.resources.Identifier.fromNamespaceAndPath(
                id.getNamespace(), "textures/block/" + id.getPath() + ".png");
            var res = Minecraft.getInstance().getResourceManager().getResource(tex).orElse(null);

            if (res == null)
            {
                return "";
            }

            try (java.io.InputStream in = res.open())
            {
                return "data:image/png;base64," + java.util.Base64.getEncoder().encodeToString(in.readAllBytes());
            }
        }
        catch (Throwable ignored)
        {}

        return "";
    }

    /** 从一个材质包（目录或 .zip）里读出相对路径的文件，读不到返回 null。 */
    private static byte[] readFromPack(java.io.File pack, String rel)
    {
        try
        {
            if (pack.isDirectory())
            {
                java.io.File f = new java.io.File(pack, rel);

                return f.isFile() ? java.nio.file.Files.readAllBytes(f.toPath()) : null;
            }

            if (pack.isFile())
            {
                try (java.util.zip.ZipFile zf = new java.util.zip.ZipFile(pack))
                {
                    java.util.zip.ZipEntry e = zf.getEntry(rel);

                    if (e == null)
                    {
                        return null;
                    }

                    try (java.io.InputStream in = zf.getInputStream(e))
                    {
                        return in.readAllBytes();
                    }
                }
            }
        }
        catch (Throwable ignored)
        {}

        return null;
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
            if (req.has("bindSpec") && !req.get("bindSpec").isJsonNull()) group.bindSpec.set(req.get("bindSpec").getAsString());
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

    private static JsonObject resultOf(boolean ok, String message)
    {
        JsonObject out = new JsonObject();
        out.addProperty("ok", ok);
        out.addProperty("message", message == null ? "" : message);
        return out;
    }

    /** .eval 资产的二级分派：列表 / 读取 / 保存 / 删除 / 即时求值。 */
    private static JsonObject evalAction(UIFilmPanel panel, String action, JsonObject req)
    {
        try
        {
            switch (action)
            {
                case "evalList":
                {
                    String kind = req.has("kind") ? req.get("kind").getAsString() : null;
                    JsonArray arr = new JsonArray();
                    for (lingfeng.bbsnext.eval.EvalAsset a : lingfeng.bbsnext.eval.EvalAsset.list(kind))
                    {
                        JsonObject o = a.toJson();
                        /* 列表只给摘要，源码/图不塞进状态，避免每次 renderAll 传大对象。 */
                        o.addProperty("code", "");
                        o.remove("graph");
                        arr.add(o);
                    }
                    JsonObject out = resultOf(true, "ok");
                    out.add("assets", arr);
                    return out;
                }
                case "evalRead":
                {
                    String id = req.has("id") ? req.get("id").getAsString() : "";
                    lingfeng.bbsnext.eval.EvalAsset a = lingfeng.bbsnext.eval.EvalAsset.find(id);
                    if (a == null) return resultOf(false, "资产不存在: " + id);
                    JsonObject out = resultOf(true, "ok");
                    out.add("asset", a.toJson());
                    return out;
                }
                case "evalSave":
                {
                    if (!req.has("asset") || !req.get("asset").isJsonObject())
                    {
                        return resultOf(false, "缺少 asset 对象");
                    }
                    lingfeng.bbsnext.eval.EvalAsset a = lingfeng.bbsnext.eval.EvalAsset.fromJson(req.getAsJsonObject("asset"));
                    lingfeng.bbsnext.eval.EvalAsset.save(a);
                    return resultOf(true, "已保存 .eval：" + a.name);
                }
                case "evalDelete":
                {
                    String id = req.has("id") ? req.get("id").getAsString() : "";
                    return resultOf(lingfeng.bbsnext.eval.EvalAsset.delete(id), "已删除 .eval：" + id);
                }
                case "evalEval":
                {
                    /* 即时求值：把脚本+上下文跑一帧，返回 FrameState（曲线预览/状态检查器用）。 */
                    String code = req.has("code") ? req.get("code").getAsString() : "";
                    int tick = req.has("tick") ? req.get("tick").getAsInt() : 0;
                    int duration = req.has("duration") ? req.get("duration").getAsInt() : 120;
                    String assetHash = req.has("assetHash") ? req.get("assetHash").getAsString() : "";
                    lingfeng.bbsnext.eval.EvalContext ctx = new lingfeng.bbsnext.eval.EvalContext(tick, tick, duration);
                    ctx.assetHash = assetHash;
                    lingfeng.bbsnext.eval.PartialState part = lingfeng.bbsnext.eval.EvalScriptRuntime.eval(code, ctx);
                    lingfeng.bbsnext.eval.FrameState frame = new lingfeng.bbsnext.eval.FrameState(tick);
                    part.mergeInto(frame);
                    JsonObject out = resultOf(true, "ok");
                    out.add("frame", frame.toJson());
                    return out;
                }
                default:
                    return resultOf(false, "未知 eval 操作: " + action);
            }
        }
        catch (Throwable t)
        {
            BBSMod.LOGGER.error("[EditorBridge] evalAction failed: " + action, t);
            return resultOf(false, "eval 操作失败: " + t.getMessage());
        }
    }

    /**
     * 从当前 Film 在指定 tick 构造真实 FrameState —— 控制台读帧状态用它，
     * 保证 ctx.actor / stateInspect 看到的是工程里的真数据，不是空壳。
     */
    private static lingfeng.bbsnext.eval.FrameState consoleFrameState(UIFilmPanel panel, int tick)
    {
        lingfeng.bbsnext.eval.FrameState frame = new lingfeng.bbsnext.eval.FrameState(tick);
        Film film = panel == null ? null : panel.getData();
        if (film == null) return frame;

        int ri = 0;
        for (Replay r : film.replays.getList())
        {
            String id = String.valueOf(ri++);
            lingfeng.bbsnext.eval.FrameState.ActorFrame af = frame.actor(id);
            if (!r.keyframes.x.isEmpty())
            {
                af.x = r.keyframes.x.interpolate(tick, 0D).floatValue();
                af.y = r.keyframes.y.interpolate(tick, 0D).floatValue();
                af.z = r.keyframes.z.interpolate(tick, 0D).floatValue();
                af.yaw = r.keyframes.yaw.interpolate(tick, 0D).floatValue();
                af.pitch = r.keyframes.pitch.interpolate(tick, 0D).floatValue();
            }
            af.visible = r.enabled.get();
            af.masked = r.masked.get();
            af.actionName = r.getName();
        }
        Scene scene = SceneManager.get() == null ? null : SceneManager.get().getCurrent();
        if (scene != null)
        {
            Scene.LightSettings ls = scene.lightAt(tick);
            if (ls != null)
            {
                frame.scene.light = ls.sun;
                frame.scene.amb = ls.amb;
                frame.scene.fog = ls.fog;
                frame.scene.time = ls.time;
                frame.scene.fogOn = ls.fogOn;
                frame.scene.shadow = ls.shadow;
                frame.scene.tone = ls.tone;
                frame.scene.bloom = ls.bloom;
            }
        }
        return frame;
    }

    /** 动画控制台二级分派：即时求值 / 存为 .eval 函数 / 列出函数库。 */
    private static JsonObject consoleAction(UIFilmPanel panel, String action, JsonObject req)
    {
        try
        {
            switch (action)
            {
                case "consoleEval":
                {
                    String code = req.has("code") ? req.get("code").getAsString() : "";
                    int tick = req.has("tick") ? req.get("tick").getAsInt() : 0;
                    int duration = req.has("duration") ? req.get("duration").getAsInt()
                        : (panel != null && panel.getData() != null ? panel.getData().camera.calculateDuration() : 120);
                    int ri = editorReplayIndex();
                    String replayId = req.has("replayId") ? req.get("replayId").getAsString()
                        : (ri >= 0 ? String.valueOf(ri) : "0");

                    final lingfeng.bbsnext.eval.FrameState frame = consoleFrameState(panel, tick);
                    lingfeng.bbsnext.eval.EvalContext ctx = new lingfeng.bbsnext.eval.EvalContext(tick, tick, duration);
                    ctx.replayId = replayId;
                    ctx.state = frame;
                    if (frame.actors.containsKey(replayId) && frame.actors.get(replayId).props != null)
                    {
                        for (java.util.Map.Entry<String, Float> e : frame.actors.get(replayId).props.entrySet())
                        {
                            ctx.params.put(e.getKey(), e.getValue());
                        }
                    }

                    final String finalCode = code;
                    final int finalDuration = duration;
                    lingfeng.bbsnext.eval.EvalScriptRuntime.ConsoleHooks hooks =
                        new lingfeng.bbsnext.eval.EvalScriptRuntime.ConsoleHooks()
                    {
                        @Override
                        public Object fn(String id, Object args)
                        {
                            lingfeng.bbsnext.eval.EvalAsset a = lingfeng.bbsnext.eval.EvalAsset.find(id);
                            if (a == null) return null;
                            if (args instanceof com.google.gson.JsonObject jo)
                            {
                                jo.entrySet().forEach(e ->
                                {
                                    if (e.getValue().isJsonPrimitive() && e.getValue().getAsJsonPrimitive().isNumber())
                                    {
                                        ctx.params.put(e.getKey(), e.getValue().getAsFloat());
                                    }
                                });
                            }
                            return lingfeng.bbsnext.eval.EvalScriptRuntime.callFunction(id, a.code, ctx);
                        }

                        @Override
                        public Object component(String id, Object args)
                        {
                            lingfeng.bbsnext.eval.EvalAsset a = lingfeng.bbsnext.eval.EvalAsset.find(id);
                            if (a == null || a.code == null || a.code.isBlank()) return null;
                            return lingfeng.bbsnext.eval.EvalScriptRuntime.eval(a.code, ctx);
                        }

                        @Override
                        public Object graph(String id)
                        {
                            lingfeng.bbsnext.eval.EvalAsset a = lingfeng.bbsnext.eval.EvalAsset.find(id);
                            if (a == null) return null;
                            return a.graph == null ? "{}" : a.graph.toString();
                        }

                        @Override
                        public Object evalAt(int t)
                        {
                            lingfeng.bbsnext.eval.EvalContext sub = new lingfeng.bbsnext.eval.EvalContext(t, t, finalDuration);
                            sub.replayId = replayId;
                            sub.state = frame;
                            lingfeng.bbsnext.eval.PartialState p = lingfeng.bbsnext.eval.EvalScriptRuntime.eval(finalCode, sub);
                            return p.actor.y;
                        }

                        @Override
                        public Object stateInspect(int t)
                        {
                            return consoleFrameState(panel, t).toJson().toString();
                        }
                    };

                    lingfeng.bbsnext.eval.ConsoleResult res =
                        lingfeng.bbsnext.eval.EvalScriptRuntime.evalDetailed(code, ctx, hooks);
                    JsonObject out = res.toJson();
                    out.addProperty("ok", res.ok());

                    /* 同一帧再过一遍五步求值管线：控制台是 EvaluationPipeline 的真实调用方。
                     * 单候选 + 当前 tick 区间，结果与上面的直接求值可交叉验证确定性。 */
                    try
                    {
                        final lingfeng.bbsnext.eval.Evaluator scriptEval =
                            new lingfeng.bbsnext.eval.Evaluator()
                            {
                                @Override
                                public lingfeng.bbsnext.eval.PartialState evaluate(
                                    lingfeng.bbsnext.eval.EvalContext c)
                                {
                                    return lingfeng.bbsnext.eval.EvalScriptRuntime.eval(finalCode, c);
                                }

                                @Override
                                public String id()
                                {
                                    return "console:" + finalCode.hashCode();
                                }
                            };
                        lingfeng.bbsnext.eval.EvaluationPipeline.Candidate cand =
                            new lingfeng.bbsnext.eval.EvaluationPipeline.Candidate(scriptEval, 0, 0);
                        cand.startTick = tick;
                        cand.endTick = tick;
                        cand.params.putAll(ctx.params);
                        lingfeng.bbsnext.eval.FrameState piped =
                            lingfeng.bbsnext.eval.EvaluationPipeline.evaluate(
                                tick, finalDuration, java.util.Collections.singletonList(cand));
                        out.add("pipelineFrame", piped.toJson());
                    }
                    catch (Throwable pipeError)
                    {
                        BBSMod.LOGGER.warn("[EditorBridge] console pipeline pass failed: "
                            + pipeError.getMessage());
                    }
                    return out;
                }
                case "consoleSave":
                {
                    String name = req.has("name") && req.get("name").getAsString().length() > 0
                        ? req.get("name").getAsString() : "console_fn";
                    String code = req.has("code") ? req.get("code").getAsString() : "";
                    if (code.isBlank()) return resultOf(false, "代码为空，未保存");
                    lingfeng.bbsnext.eval.EvalAsset a = new lingfeng.bbsnext.eval.EvalAsset();
                    a.kind = lingfeng.bbsnext.eval.EvalAsset.KIND_FUNC;
                    a.name = name;
                    a.id = "fn_" + name.replaceAll("[^A-Za-z0-9_\\-]", "_");
                    a.code = code;
                    /* 作者身份等社区身份层（批次二 §8）落地后改为签名身份，当前留空。 */
                    a.author = "";
                    lingfeng.bbsnext.eval.EvalAsset.save(a);
                    return resultOf(true, "已保存函数：" + name);
                }
                case "consoleList":
                {
                    JsonArray arr = new JsonArray();
                    for (lingfeng.bbsnext.eval.EvalAsset a :
                        lingfeng.bbsnext.eval.EvalAsset.list(lingfeng.bbsnext.eval.EvalAsset.KIND_FUNC))
                    {
                        JsonObject o = new JsonObject();
                        o.addProperty("id", a.id);
                        o.addProperty("name", a.name);
                        o.addProperty("desc", a.desc);
                        arr.add(o);
                    }
                    JsonObject out = resultOf(true, "ok");
                    out.add("functions", arr);
                    return out;
                }
                default:
                    return resultOf(false, "未知控制台操作: " + action);
            }
        }
        catch (Throwable t)
        {
            BBSMod.LOGGER.error("[EditorBridge] consoleAction failed: " + action, t);
            return resultOf(false, "控制台操作失败: " + t.getMessage());
        }
    }

    /**
     * 定位动作组：优先用 groupId（clip id），否则用当前选中角色的 selected 索引。
     * 找不到返回 null，调用方按"未选中动作组"处理，不抛。
     */
    private static lingfeng.bbsnext.film.replays.ActionGroup findActionGroup(UIFilmPanel panel, JsonObject req)
    {
        Film film = panel == null ? null : panel.getData();
        if (film == null) return null;
        int ri = editorReplayIndex();
        if (ri < 0 || ri >= film.replays.getList().size()) return null;
        Replay replay = film.replays.getList().get(ri);
        String groupId = req.has("groupId") ? req.get("groupId").getAsString() : null;
        for (Clip c : replay.actions.get())
        {
            if (c instanceof lingfeng.bbsnext.film.replays.ActionGroup g)
            {
                if (groupId != null ? groupId.equals(c.id.get()) : true) return g;
            }
        }
        return null;
    }

    /** 动作组状态机二级分派：转出规则 / 条件 / 变量 / 单帧求值。 */
    private static JsonObject agAction(UIFilmPanel panel, String action, JsonObject req)
    {
        try
        {
            lingfeng.bbsnext.film.replays.ActionGroup group = findActionGroup(panel, req);
            if (group == null) return resultOf(false, "当前角色没有动作组");

            boolean smOnly = "agEvaluate".equals(action);
            lingfeng.bbsnext.film.replays.StateMachineDef def =
                lingfeng.bbsnext.film.replays.StateMachineDef.fromJson(group.stateMachineJson.get());

            if (smOnly)
            {
                int tick = req.has("tick") ? req.get("tick").getAsInt() : 0;
                java.util.Map<String, Float> prev = new java.util.LinkedHashMap<>();
                if (req.has("prev") && req.get("prev").isJsonObject())
                {
                    for (java.util.Map.Entry<String, com.google.gson.JsonElement> e : req.getAsJsonObject("prev").entrySet())
                    {
                        if (e.getValue().isJsonPrimitive() && e.getValue().getAsJsonPrimitive().isNumber())
                            prev.put(e.getKey(), e.getValue().getAsFloat());
                    }
                }
                java.util.Map<String, Float> params = new java.util.LinkedHashMap<>();
                if (req.has("params") && req.get("params").isJsonObject())
                {
                    for (java.util.Map.Entry<String, com.google.gson.JsonElement> e : req.getAsJsonObject("params").entrySet())
                    {
                        if (e.getValue().isJsonPrimitive() && e.getValue().getAsJsonPrimitive().isNumber())
                            params.put(e.getKey(), e.getValue().getAsFloat());
                    }
                }
                lingfeng.bbsnext.film.replays.StateMachineRuntime.Result r =
                    lingfeng.bbsnext.film.replays.StateMachineRuntime.evaluate(def, tick, prev, params, null);
                JsonObject out = resultOf(true, "ok");
                out.addProperty("activeClipId", r.activeClipId);
                out.addProperty("blend", r.blend);
                JsonObject vars = new JsonObject();
                for (java.util.Map.Entry<String, Float> e : r.vars.entrySet()) vars.addProperty(e.getKey(), e.getValue());
                out.add("vars", vars);
                return out;
            }

            String clipId = req.has("clipId") ? req.get("clipId").getAsString() : "";
            lingfeng.bbsnext.film.replays.StateMachineDef.State st = def.find(clipId);
            if (st == null)
            {
                st = new lingfeng.bbsnext.film.replays.StateMachineDef.State();
                st.clipId = clipId;
                st.name = clipId;
                def.states.add(st);
            }

            switch (action)
            {
                case "agSetTransition":
                {
                    String to = req.has("to") ? req.get("to").getAsString() : "";
                    String when = req.has("when") ? req.get("when").getAsString() : "";
                    float blend = req.has("blend") ? req.get("blend").getAsFloat() : 1F;
                    lingfeng.bbsnext.film.replays.StateMachineDef.Transition t =
                        new lingfeng.bbsnext.film.replays.StateMachineDef.Transition();
                    t.to = to; t.when = when; t.blend = Math.max(0F, Math.min(1F, blend));
                    st.transitionOut.add(t);
                    break;
                }
                case "agSetCondition":
                {
                    String kind = req.has("kind") ? req.get("kind").getAsString() : "entry";
                    String code = req.has("code") ? req.get("code").getAsString() : "";
                    if ("exit".equals(kind)) st.exitConditions = code; else st.entryConditions = code;
                    break;
                }
                case "agSetVar":
                {
                    String key = req.has("key") ? req.get("key").getAsString() : "";
                    float value = req.has("value") ? req.get("value").getAsFloat() : 0F;
                    if (!key.isBlank()) st.vars.put(key, value);
                    break;
                }
                default:
                    return resultOf(false, "未知状态机操作: " + action);
            }

            /* ValueString.set 直接改内存模型；落盘沿用编辑器既有的 save 链路，
               这里不额外写盘，避免绕过 dirty 标记。 */
            group.stateMachineJson.set(def.toJson().toString());
            refreshHtml();
            return resultOf(true, "已更新状态机");
        }
        catch (Throwable t)
        {
            BBSMod.LOGGER.error("[EditorBridge] agAction failed: " + action, t);
            return resultOf(false, "状态机操作失败: " + t.getMessage());
        }
    }

    /** 把工作台模型套到当前模型角色上；非模型角色不强行换 Form 类型。 */
    private static JsonObject studioApply(UIFilmPanel panel, String id, int ri)
    {
        Film film = panel == null ? null : panel.getData();
        String modelId = "custom/" + id;

        if (film == null) return resultOf(false, "没有打开的序列");

        List<Replay> replays = film.replays.getList();
        if (replays.isEmpty()) return resultOf(false, "当前没有角色");
        final int target = (ri < 0 || ri >= replays.size()) ? 0 : ri;
        if (!(replays.get(target).form.get() instanceof ModelForm))
        {
            return resultOf(false, "当前角色不是模型类型，请新建「模型」角色后再套用");
        }

        BaseValue.edit(film, f ->
        {
            ModelForm mf = (ModelForm) f.replays.getList().get(target).form.get();
            mf.model.set(modelId);
        });
        refreshHtml();
        pushWebglModels(panel);
        return resultOf(true, "已套用模型 " + modelId);
    }

    /**
     * 模块工作台 action。模块自描述自己的可调参数（values），编辑器据此生成面板；
     * 玩家鼠标调整后写回 config.module.<id>.<key>，模块脚本通过 bbs.getModuleValue 读取。
     */
    private static JsonObject moduleAction(UIFilmPanel panel, String action, JsonObject req)
    {
        try
        {
            switch (action)
            {
                case "moduleList":
                {
                    JsonObject out = resultOf(true, "ok");
                    com.google.gson.JsonArray arr = new com.google.gson.JsonArray();
                    for (lingfeng.bbsnext.actors.ModuleDefinition def : ModuleRegistry.getAll())
                    {
                        JsonObject o = new JsonObject();
                        o.addProperty("id", def.id);
                        o.addProperty("name", def.name);
                        o.addProperty("author", def.author);
                        o.addProperty("values", def.values.size());
                        arr.add(o);
                    }
                    out.add("modules", arr);
                    return out;
                }
                case "moduleRead":
                {
                    String id = req.has("id") ? req.get("id").getAsString() : "";
                    lingfeng.bbsnext.actors.ModuleDefinition def = ModuleRegistry.find(id);
                    if (def == null) return resultOf(false, "模块不存在: " + id);
                    JsonObject out = resultOf(true, "ok");
                    out.add("module", com.google.gson.JsonParser.parseString(def.toJson().toString()).getAsJsonObject());
                    return out;
                }
                case "moduleSave":
                {
                    JsonObject raw = req.getAsJsonObject("module");
                    lingfeng.bbsnext.actors.ModuleDefinition def =
                        lingfeng.bbsnext.actors.ModuleDefinition.fromJson(raw);
                    ModuleRegistry.save(def);
                    ModuleRegistry.registerSpecs();
                    pushProperties();
                    return resultOf(true, "已保存模块 " + def.name + "，参数已进检视面板");
                }
                case "moduleDelete":
                {
                    String id = req.has("id") ? req.get("id").getAsString() : "";
                    ModuleRegistry.remove(id);
                    ModuleRegistry.registerSpecs();
                    pushProperties();
                    return resultOf(true, "已删除模块");
                }
                case "moduleAttach":
                case "moduleDetach":
                {
                    String actorId = req.has("actorId") ? req.get("actorId").getAsString() : "";
                    String moduleId = req.has("moduleId") ? req.get("moduleId").getAsString() : "";
                    ActorDefinition def = ActorLibrary.find(actorId);
                    if (def == null) return resultOf(false, "角色不存在: " + actorId);
                    if ("moduleAttach".equals(action))
                    {
                        if (!def.modules.contains(moduleId)) def.modules.add(moduleId);
                        ModuleRegistry.resolveInto(def);
                    }
                    else
                    {
                        def.modules.remove(moduleId);
                        def.config.getMap("module").remove(moduleId);
                    }
                    ActorLibrary.save(def);
                    refreshHtml();
                    return resultOf(true, "moduleAttach".equals(action) ? "已挂载模块" : "已卸载模块");
                }
                default:
                    return resultOf(false, "未知模块操作: " + action);
            }
        }
        catch (Throwable t)
        {
            BBSMod.LOGGER.error("[EditorBridge] moduleAction failed: " + action, t);
            return resultOf(false, "模块操作失败: " + t.getMessage());
        }
    }

    /** 把当前属性注册表推给页面重渲染检视面板。 */
    private static void pushProperties()
    {
        MCEFUI.injectScript("window.bbsGlSetProperties && window.bbsGlSetProperties(" + PropertyRegistry.toJson() + ");");
    }

    /**
     * 录制转动作：把角色轨道里已记录的行走轨迹（x/y/z/yaw 关键帧）抽成
     * RecordedPathActionClip，放进同一条角色轨的动作列表，落点由 tick 指定。
     * 轨迹数据内嵌进 clip，随作品存档，可被 QuickKit 捕获成可复用流程。
     */
    private static JsonObject recordToAction(UIFilmPanel panel, int ri, int tick)
    {
        Film film = panel == null ? null : panel.getData();

        if (film == null) return resultOf(false, "没有打开的序列");

        java.util.List<Replay> replays = film.replays.getList();
        if (replays.isEmpty()) return resultOf(false, "当前没有角色");

        final int target = (ri < 0 || ri >= replays.size()) ? editorReplayIndex() : ri;
        if (target < 0 || target >= replays.size()) return resultOf(false, "没有选中角色");

        Replay replay = replays.get(target);
        ReplayKeyframes kf = replay.keyframes;

        if (kf.x.isEmpty() && kf.y.isEmpty() && kf.z.isEmpty())
        {
            return resultOf(false, "该角色还没有录制轨迹，请先在角色轨道上记录位置关键帧");
        }

        final int[] duration = {0};
        BaseValue.edit(film, f ->
        {
            Replay r = f.replays.getList().get(target);
            RecordedPathActionClip clip = new RecordedPathActionClip();
            clip.copyFrom(r.keyframes);
            int d = Math.max(1, clip.pathDuration());
            duration[0] = d;
            clip.title.set("录制轨迹");
            clip.tick.set(Math.max(0, tick));
            clip.duration.set(Math.max(1, d));
            clip.layer.set(r.actions.findFreeLayer(clip));
            r.actions.addClip(clip);
        });
        refreshHtml();

        JsonObject out = resultOf(true, "已把录制轨迹转成动作片段（" + duration[0] + " 帧）");
        out.addProperty("duration", duration[0]);
        out.addProperty("ri", target);
        return out;
    }

    /** 把当前角色录下来的位置轨迹写进选中的轨迹动作关键点，并把类型切到 keys。
     *  这样"轨迹可以用录制拿到"落在真实数据上，写入后可继续用检查器微调。 */
    private static void aeRecordToPath(UIFilmPanel panel, int ai)
    {
        Film film = panel == null ? null : panel.getData();
        if (film == null)
        {
            MCEFUI.injectScript("toast('没有打开的序列', true)");
            return;
        }

        final int ri = editorReplayIndex();
        final int idx = ai;
        java.util.List<Replay> replays = film.replays.getList();

        if (ri < 0 || ri >= replays.size() || idx < 0 || idx >= replays.get(ri).actions.get().size())
        {
            MCEFUI.injectScript("toast('请先选中角色轨道里的轨迹动作', true)");
            return;
        }

        Clip clip = replays.get(ri).actions.get(idx);
        if (!(clip instanceof PathActionClip))
        {
            MCEFUI.injectScript("toast('选中的不是轨迹动作', true)");
            return;
        }

        ReplayKeyframes kf = replays.get(ri).keyframes;
        if (kf.x.isEmpty() && kf.y.isEmpty() && kf.z.isEmpty())
        {
            MCEFUI.injectScript("toast('该角色还没有录制轨迹，请先记录位置关键帧', true)");
            return;
        }

        java.util.TreeSet<Integer> ticks = new java.util.TreeSet<>();
        for (lingfeng.bbsnext.utils.keyframes.KeyframeChannel<Double> ch : java.util.Arrays.asList(kf.x, kf.y, kf.z, kf.yaw))
        {
            for (lingfeng.bbsnext.utils.keyframes.Keyframe<Double> key : ch.getKeyframes())
            {
                ticks.add((int) Math.round(key.getTick()));
            }
        }

        com.google.gson.JsonArray keys = new com.google.gson.JsonArray();
        for (int t : ticks)
        {
            com.google.gson.JsonObject k = new com.google.gson.JsonObject();
            k.addProperty("tick", t);
            k.addProperty("x", kf.x.interpolate(t));
            k.addProperty("y", kf.y.interpolate(t));
            k.addProperty("z", kf.z.interpolate(t));
            k.addProperty("yaw", kf.yaw.interpolate(t));
            keys.add(k);
        }

        final com.google.gson.JsonArray recorded = keys;
        final int count = ticks.size();
        final int maxTick = ticks.isEmpty() ? 20 : ticks.last();

        BaseValue.edit(film, f ->
        {
            PathActionClip path = (PathActionClip) f.replays.getList().get(ri).actions.get(idx);
            path.keysJson.set(recorded.toString());
            path.pathType.set("keys");
            path.duration.set(Math.max(1, maxTick));
        });
        refreshHtml();
        MCEFUI.injectScript("toast('已把录制轨迹写入动作（" + count + " 个关键点），可继续微调', false)");
    }

    /**
     * 快速创作包 action：CRUD + 应用 + 录制片段捕获 + 代码组件关键帧写入。
     *
     * <p>「应用」两种模式：append = 按顺序铺步；replace = 先清掉目标角色轨上的动作，
     * 再整套铺入（用户说的"角色片段直接由通用流程代替"）。</p>
     *
     * <p>「捕获」把当前角色轨上的动作片段整体抽成一条可复用流程，id 用库里的绝对 id；
     * 捕获后立刻落盘，这就是"快速录制转通用动作自定义流程"。</p>
     */
    private static JsonObject quickKitAction(UIFilmPanel panel, EditorBridge bridge, String action, JsonObject req)
    {
        JsonObject res = new JsonObject();
        try
        {
            switch (action)
            {
                case "quickKitList":
                {
                    String kind = req.has("kind") && !req.get("kind").isJsonNull() ? req.get("kind").getAsString() : null;
                    java.util.List<lingfeng.bbsnext.quickkit.QuickKit> list = lingfeng.bbsnext.quickkit.QuickKit.list(kind);
                    com.google.gson.JsonArray arr = new com.google.gson.JsonArray();
                    for (lingfeng.bbsnext.quickkit.QuickKit kit : list)
                    {
                        com.google.gson.JsonObject o = new com.google.gson.JsonObject();
                        o.addProperty("id", kit.id);
                        o.addProperty("kind", kit.kind);
                        o.addProperty("name", kit.name);
                        o.addProperty("desc", kit.desc);
                        o.addProperty("steps", kit.steps.size());
                        arr.add(o);
                    }
                    res.addProperty("ok", true);
                    res.add("list", arr);
                    break;
                }
                case "quickKitRead":
                {
                    lingfeng.bbsnext.quickkit.QuickKit kit = lingfeng.bbsnext.quickkit.QuickKit.find(str(req, "id"));
                    if (kit == null) { res.addProperty("ok", false); res.addProperty("error", "未找到该创作包"); }
                    else
                    {
                        res.addProperty("ok", true);
                        res.add("kit", GSON.toJsonTree(kit.toJson()));
                    }
                    break;
                }
                case "quickKitSave":
                {
                    if (!req.has("kit") || req.get("kit").isJsonNull())
                    {
                        res.addProperty("ok", false); res.addProperty("error", "内容缺失");
                        break;
                    }
                    lingfeng.bbsnext.quickkit.QuickKit kit = lingfeng.bbsnext.quickkit.QuickKit.fromJson(
                        req.get("kit").getAsJsonObject());
                    kit.ensureId();
                    lingfeng.bbsnext.quickkit.QuickKit.save(kit);
                    res.addProperty("ok", true);
                    res.addProperty("id", kit.id);
                    break;
                }
                case "quickKitDelete":
                {
                    res.addProperty("ok", lingfeng.bbsnext.quickkit.QuickKit.delete(str(req, "id")));
                    break;
                }
                case "quickKitCapture":
                {
                    /* 录制片段 → 通用动作流程：抽当前角色轨所有 ActionClip 的库 id + tick。 */
                    Film film = panel == null ? null : panel.getData();
                    int ri = editorReplayIndex();
                    if (film == null || ri < 0 || ri >= film.replays.getList().size())
                    {
                        res.addProperty("ok", false); res.addProperty("error", "请先选择角色");
                        break;
                    }
                    Replay replay = film.replays.getList().get(ri);
                    lingfeng.bbsnext.quickkit.QuickKit kit = new lingfeng.bbsnext.quickkit.QuickKit();
                    boolean asSeq = req.has("asSeq") && req.get("asSeq").getAsBoolean();
                    kit.kind = asSeq ? lingfeng.bbsnext.quickkit.QuickKit.KIND_SEQ
                        : lingfeng.bbsnext.quickkit.QuickKit.KIND_FLOW;
                    kit.name = str(req, "name");
                    if (kit.name.isEmpty()) kit.name = replay.getName() + (asSeq ? " · 动作序列" : " · 通用流程");
                    kit.desc = "从角色片段捕获：" + replay.getName();
                    kit.author = str(req, "author");
                    int end = 0;
                    for (Clip c : replay.actions.get())
                    {
                        if (!(c instanceof ActionClip ac)) continue;
                        lingfeng.bbsnext.quickkit.QuickKit.Step s = new lingfeng.bbsnext.quickkit.QuickKit.Step();
                        s.type = "action";
                        s.id = ac.id.get();
                        if (s.id == null || s.id.isEmpty()) s.id = ac.getClass().getSimpleName();
                        s.tick = Math.max(0, ac.tick.get());
                        s.slot = ri;
                        kit.steps.add(s);
                        end = Math.max(end, ac.tick.get() + ac.duration.get());
                    }
                    kit.duration = Math.max(1, end);
                    if (kit.steps.isEmpty())
                    {
                        res.addProperty("ok", false); res.addProperty("error", "角色轨上没有可捕获的动作片段");
                        break;
                    }
                    kit.ensureId();
                    lingfeng.bbsnext.quickkit.QuickKit.save(kit);
                    res.addProperty("ok", true);
                    res.addProperty("id", kit.id);
                    res.addProperty("steps", kit.steps.size());
                    break;
                }
                case "quickKitApply":
                {
                    lingfeng.bbsnext.quickkit.QuickKit kit = lingfeng.bbsnext.quickkit.QuickKit.find(str(req, "id"));
                    if (kit == null) { res.addProperty("ok", false); res.addProperty("error", "未找到该创作包"); break; }

                    /* 环境调节组件：把整组光照快照写成场景属性轨上的一帧。
                       走 Scene.ensurePropTracks + LightSettings，不另造存储域。 */
                    if (lingfeng.bbsnext.quickkit.QuickKit.KIND_ENV.equals(kit.kind))
                    {
                        SceneManager sm = SceneManager.get();
                        Scene sc = sm == null ? null : sm.getCurrent();
                        if (sc == null) { res.addProperty("ok", false); res.addProperty("error", "没有打开的场景"); break; }
                        int at = req.has("tick") && !req.get("tick").isJsonNull() ? Math.max(0, req.get("tick").getAsInt()) : 0;
                        Scene.LightSettings ls = new Scene.LightSettings();
                        lingfeng.bbsnext.quickkit.QuickKit.Env e = kit.env == null
                            ? new lingfeng.bbsnext.quickkit.QuickKit.Env() : kit.env;
                        ls.time = e.time; ls.sun = e.sun; ls.amb = e.amb; ls.fog = e.fog;
                        ls.fogOn = e.fogOn; ls.shadow = e.shadow; ls.tone = e.tone; ls.bloom = e.bloom;
                        ls.pack = e.pack == null ? "vanilla" : e.pack;
                        sc.ensurePropTracks();
                        Scene.PropTrack pt = sc.propTrack(0);
                        if (pt != null)
                        {
                            Scene.LightKeyframe key = null;
                            for (Scene.LightKeyframe k : pt.keys)
                            {
                                if (k.tick == at) { key = k; break; }
                            }
                            if (key == null)
                            {
                                key = new Scene.LightKeyframe();
                                key.tick = at;
                                pt.keys.add(key);
                            }
                            key.light = ls;
                            key.easing = "linear";
                        }
                        sc.light = ls;
                        sm.saveIndex();
                        refreshHtml();
                        res.addProperty("ok", true);
                        res.addProperty("env", true);
                        break;
                    }

                    Film film = panel == null ? null : panel.getData();
                    if (film == null) { res.addProperty("ok", false); res.addProperty("error", "没有打开的作品"); break; }
                    boolean replace = req.has("replace") && req.get("replace").getAsBoolean();
                    int base = req.has("tick") && !req.get("tick").isJsonNull() ? Math.max(0, req.get("tick").getAsInt()) : 0;

                    /* resolve target replay: explicit id > index > selected */
                    int ri = editorReplayIndex();
                    if (req.has("replayId") && !req.get("replayId").isJsonNull())
                    {
                        String rid = req.get("replayId").getAsString();
                        List<Replay> replays = film.replays.getList();
                        for (int i = 0; i < replays.size(); i++)
                        {
                            if (rid.equals(replays.get(i).getId())) { ri = i; break; }
                        }
                    }
                    else if (req.has("replayIndex") && !req.get("replayIndex").isJsonNull())
                    {
                        int idx = req.get("replayIndex").getAsInt();
                        if (idx >= 0 && idx < film.replays.getList().size()) ri = idx;
                    }
                    if (ri < 0 || ri >= film.replays.getList().size())
                    {
                        res.addProperty("ok", false); res.addProperty("error", "请先选择角色");
                        break;
                    }

                    final int target = ri;
                    int applied = 0;
                    for (lingfeng.bbsnext.quickkit.QuickKit.Step s : kit.steps)
                    {
                        if ("action".equals(s.type))
                        {
                            ActionClip src = ActionGroupLibrary.findAction(s.id);
                            if (src == null) continue;
                            final int at = base + Math.max(0, s.tick);
                            BaseValue.edit(film, f ->
                            {
                                Replay r = f.replays.getList().get(target);
                                ActionClip copy = (ActionClip) src.copy();
                                copy.tick.set(at);
                                copy.layer.set(r.actions.findFreeLayer(copy));
                                r.actions.addClip(copy);
                            });
                            applied++;
                        }
                        else if ("actor".equals(s.type))
                        {
                            addToCurrent(bridge, "character", s.id);
                        }
                        else if ("camera".equals(s.type))
                        {
                            addToCurrent(bridge, Backpack.TYPE_CAMERA, s.id);
                        }
                    }
                    if (replace && applied > 0)
                    {
                        /* 替换语义：清掉目标轨此前所有动作，只留流程铺入的那批。 */
                        BaseValue.edit(film, f ->
                        {
                            Replay r = f.replays.getList().get(target);
                            List<Clip> keep = new ArrayList<>();
                            for (Clip c : r.actions.get())
                            {
                                if (c instanceof ActionClip && c.tick.get() >= base) keep.add(c);
                            }
                            for (Clip c : new ArrayList<>(r.actions.get()))
                            {
                                if (!(c instanceof ActionClip && c.tick.get() >= base)) r.actions.remove(c);
                            }
                        });
                    }
                    refreshHtml();
                    res.addProperty("ok", true);
                    res.addProperty("applied", applied);
                    break;
                }
                case "quickKitKeys":
                {
                    /* 代码控制组件：页面 JS 算出的关键帧批量写进 Scene.actorPropTracks。 */
                    SceneManager sm = SceneManager.get();
                    Scene sc = sm == null ? null : sm.getCurrent();
                    if (sc == null) { res.addProperty("ok", false); res.addProperty("error", "没有打开的场景"); break; }
                    if (!req.has("keys") || !req.get("keys").isJsonArray())
                    {
                        res.addProperty("ok", false); res.addProperty("error", "关键帧缺失");
                        break;
                    }
                    int n = 0;
                    for (com.google.gson.JsonElement e : req.getAsJsonArray("keys"))
                    {
                        if (!e.isJsonObject()) continue;
                        com.google.gson.JsonObject k = e.getAsJsonObject();
                        int ri = k.has("ri") ? k.get("ri").getAsInt() : -1;
                        String key = k.has("key") ? k.get("key").getAsString() : "";
                        if (ri < 0 || key.isEmpty()) continue;
                        sc.setActorPropKeyframe(ri, key,
                            k.has("tick") ? k.get("tick").getAsInt() : 0,
                            k.has("value") ? k.get("value").getAsFloat() : 0F);
                        n++;
                    }
                    sm.saveIndex();
                    pushActorProps(sc);
                    refreshHtml();
                    res.addProperty("ok", true);
                    res.addProperty("written", n);
                    break;
                }
                default:
                    res.addProperty("ok", false);
                    res.addProperty("error", "未知 action: " + action);
            }
        }
        catch (Throwable t)
        {
            BBSMod.LOGGER.error("[QuickKit] action failed: " + action, t);
            res.addProperty("ok", false);
            res.addProperty("error", String.valueOf(t.getMessage() == null ? t : t.getMessage()));
        }
        return res;
    }

    private static String str(JsonObject req, String key)
    {
        if (req == null || !req.has(key) || req.get(key).isJsonNull()) return "";
        return req.get(key).getAsString();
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

        if (req.has("bindSpec") && !req.get("bindSpec").isJsonNull())
        {
            group.bindSpec.set(req.get("bindSpec").getAsString());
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

        /* 只改设置不推状态，页面永远收不到新的 lang/strings —— 表现就是"切了没反应"。
           refreshHtml 会把 root.lang + root.strings（EditorStrings.stringsFor(lang)）
           重新推给页面，renderAll 按新字典重画。 */
        refreshHtml();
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

    /** 原版注册表物品 id 全表 —— equip 材质 clip 的物品选择器数据源（前端懒加载，要一次推一次）。 */
    private static void sendVanillaItems()
    {
        List<String> ids = new ArrayList<>();

        for (Identifier id : BuiltInRegistries.ITEM.keySet())
        {
            String key = id.getNamespace() + ":" + id.getPath();

            if (!key.equals("minecraft:air"))
            {
                ids.add(key);
            }
        }

        ids.sort(String.CASE_INSENSITIVE_ORDER);

        MCEFUI.injectScript("window.__vanillaItems=" + new Gson().toJson(ids)
            + ";if(window.__vanillaItemsLoaded){window.__vanillaItemsLoaded();}");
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
     * 设置某变换通道指定关键帧的缓动类型（引擎原生 Interpolation，非另起一套）。
     *
     * interp 取 Interpolations.MAP 的 key（linear / cubic_in / exp_out / bezier ...）；
     * v1..v4 是缓动自带参数（step 的步数、bezier 的四控制点等），不传即置 0。
     */
    private static void aeSetKeyInterp(UIFilmPanel panel, String channel, int index, String interpKey, double v1, double v2, double v3, double v4)
    {
        Film film = panel.getData();
        int ri = editorReplayIndex();
        if (film == null || ri < 0 || ri >= film.replays.getList().size()) return;
        Replay replay = film.replays.getList().get(ri);
        KeyframeChannel<Double> ch = findDoubleChannel(replay, channel);
        if (ch == null) return;
        List<Keyframe<Double>> kfs = ch.getKeyframes();
        if (index < 0 || index >= kfs.size()) return;

        Interpolation interp = kfs.get(index).getInterpolation();

        BaseValue.edit(film, f ->
        {
            interp.setInterp(Interpolations.get(interpKey));
            interp.setV1(v1);
            interp.setV2(v2);
            interp.setV3(v3);
            interp.setV4(v4);
        });

        actionEditorSelectedChannel = channel;
        refreshHtml();
    }

    /**
     * 设置某变换通道指定关键帧的贝塞尔切线（lx/ly 左切线、rx/ry 右切线，单位分别是 tick 与值偏移）。
     *
     * 切线只有在缓动为 bezier 时才被 DoubleKeyframeFactory 消费，这里一并切换，
     * 免得用户先选 bezier 再拖线两步走。
     */
    private static void aeSetKeyBezier(UIFilmPanel panel, String channel, int index, float lx, float ly, float rx, float ry)
    {
        Film film = panel.getData();
        int ri = editorReplayIndex();
        if (film == null || ri < 0 || ri >= film.replays.getList().size()) return;
        Replay replay = film.replays.getList().get(ri);
        KeyframeChannel<Double> ch = findDoubleChannel(replay, channel);
        if (ch == null) return;
        List<Keyframe<Double>> kfs = ch.getKeyframes();
        if (index < 0 || index >= kfs.size()) return;

        Keyframe<Double> kf = kfs.get(index);
        Interpolation interp = kf.getInterpolation();

        BaseValue.edit(film, f ->
        {
            if (!interp.has(Interpolations.BEZIER))
            {
                interp.setInterp(Interpolations.BEZIER);
            }

            kf.lx = lx;
            kf.ly = ly;
            kf.rx = rx;
            kf.ry = ry;
        });

        actionEditorSelectedChannel = channel;
        refreshHtml();
    }

    /**
     * Drop an asset into the active (or first) sequence. Characters use the
     * native "mcpr" ref type; scenes/sequences map to their own types;
     * entity/particle/item use a custom type string (persisted, visualized by
     * the editor's ref list).
     */
    /**
     * 把 .bsa 角色定义实例化进当前场景 —— 定义文件只声明"长什么样 + 挂点在哪"，
     * 实例化仍走原有的建角色路径，所以行为跟手动新建一个角色完全一致。
     */
    private static void useActorDef(UIFilmPanel panel, String id)
    {
        ActorDefinition def = ActorLibrary.find(id);

        if (def == null)
        {
            MCEFUI.injectScript("toast('找不到角色定义: " + id + "', true)");

            return;
        }

        createCharacter(panel, def.name, "MOB", "action", def.model, true, true, false);
        MCEFUI.injectScript("toast('已按角色定义创建: " + def.name + "')");
    }

    /** 自定义物品：加进当前序列。「绑在哪条手」属于项目的配置，不在 .bsi 文件里 —— 那是为了复用。 */
    private static void useItemDef(EditorBridge bridge, UIFilmPanel panel, String id)
    {
        ItemDefinition def = ItemLibrary.find(id);

        if (def == null)
        {
            MCEFUI.injectScript("toast('找不到物品定义: " + id + "', true)");

            return;
        }

        addToCurrent(bridge, "item", def.id);
        MCEFUI.injectScript("toast('已加入物品: " + def.name + "')");
    }

    /**
     * 给一个 .bsa 角色定义加挂点 —— 挂点声明在角色文件里（骨骼名 + 位置 + 角度）。
     * {@code items_main} 是**数组**：第 1 条主手、第 2 条副手、第 3 条就是"第三手"，想加多少加多少。
     */
    private static void addActorSlot(JsonObject req)
    {
        String id = req.has("id") ? req.get("id").getAsString() : "";
        ActorDefinition def = ActorLibrary.find(id);

        if (def == null)
        {
            MCEFUI.injectScript("toast('找不到角色定义: " + id + "', true)");

            return;
        }

        String group = req.has("group") ? req.get("group").getAsString() : "";

        if (group.trim().isEmpty())
        {
            MCEFUI.injectScript("toast('骨骼名不能为空', true)");

            return;
        }

        MapType slot = new MapType();

        slot.put("group", new StringType(group.trim()));

        MapType transform = new MapType();

        transform.put("t", DataStorageUtils.vector3fToData(new Vector3f(
            number(req, "x"), number(req, "y"), number(req, "z"))));
        transform.put("r", DataStorageUtils.vector3fToData(new Vector3f(
            number(req, "rx"), number(req, "ry"), number(req, "rz"))));
        transform.put("s", DataStorageUtils.vector3fToData(new Vector3f(1F, 1F, 1F)));

        slot.put("transform", transform);

        var existing = def.config.get("items_main");
        ListType list = existing != null && existing.isList() ? existing.asList() : new ListType();

        list.add(slot);
        def.config.put("items_main", list);

        ActorLibrary.save(def);
        ActorLibrary.reload();
        refreshHtml();
        MCEFUI.injectScript("toast('已加挂点: " + group.trim() + "')");
    }

    private static float number(JsonObject req, String key)
    {
        try
        {
            return req.has(key) ? Float.parseFloat(req.get(key).getAsString()) : 0F;
        }
        catch (Throwable ignored)
        {
            return 0F;
        }
    }

    /** 新建一个 .bsa 角色定义 —— 一个角色一个文件，挂点表留在文件里由用户/插件继续声明。 */
    private static void createActorDef(String name, String model, String author, String appearanceType)
    {
        ActorDefinition def = new ActorDefinition();

        def.name = name == null || name.trim().isEmpty()
            ? ("角色" + (ActorLibrary.getAll().size() + 1)) : name.trim();
        def.kind = ActorDefinition.KIND_BBSACTOR;
        def.model = model == null ? "" : model.trim();
        def.author = author == null ? "" : author.trim();
        if (ActorDefinition.APPEARANCE_FRAME.equals(appearanceType) || ActorDefinition.APPEARANCE_TEXTURED.equals(appearanceType))
        {
            def.appearanceType = appearanceType;
        }
        def.ensureId();

        ActorLibrary.save(def);
        ActorLibrary.reload();
        refreshHtml();
        MCEFUI.injectScript("toast('已创建角色定义: " + def.name + "')");
    }

    /** 「自动扒原版」：给一个原版物品 id，扒出模型 + 贴图（跟随当前材质包），落成 .bsi 并刷新素材箱。 */
    private static void importVanillaItem(String itemId)
    {
        ItemDefinition def = ItemImporter.importVanilla(itemId);

        if (def == null)
        {
            MCEFUI.injectScript("toast('扒取失败: " + itemId + "（没有这个物品？）', true)");

            return;
        }

        ItemLibrary.reload();
        refreshHtml();
        MCEFUI.injectScript("toast('已扒出: " + def.name + "')");
    }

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

    private static String moveClip(UIFilmPanel panel, String id, int tick, String targetReplayId)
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

            if (c == null)
            {
                return;
            }

            /* 拖到别的轨道上 = 换轨（之前只改 tick，条子留在原轨 —— "拖进去找不到条子" 的根因） */
            if (targetReplayId != null && !targetReplayId.isEmpty()
                && (owner == null || !targetReplayId.equals(owner.getId())))
            {
                Replay target = null;

                for (Replay r : film.replays.getList())
                {
                    if (r.getId().equals(targetReplayId))
                    {
                        target = r;
                        break;
                    }
                }

                if (target != null && owner != null && target != owner)
                {
                    owner.actions.get().remove(c);
                    target.actions.get().add(c);
                }
            }

            c.tick.set(Math.max(0, tick));
        });

        refreshHtml();

        return "{\"ok\":true}";
    }

    /** 批量移动（框选 / 对齐播放头）：一次 edit 里设好全部 tick，跳过锁定轨。 */
    private static void moveClips(UIFilmPanel panel, java.util.List<String> ids, java.util.List<Integer> ticks)
    {
        Film film = panel.getData();

        if (film == null || ids == null || ids.isEmpty())
        {
            return;
        }

        BaseValue.edit(film, f ->
        {
            for (int i = 0; i < ids.size(); i++)
            {
                String id = ids.get(i);

                if (id == null || id.isEmpty() || i >= ticks.size())
                {
                    continue;
                }

                Clip c = findClipById(f, id);

                if (c == null)
                {
                    continue;
                }

                Replay owner = findReplayOwningClip(film, id);

                if (owner != null && owner.locked.get())
                {
                    continue;
                }

                c.tick.set(Math.max(0, ticks.get(i)));
            }
        });
    }

    /** Inspector 小窗的属性回写：title / tick / duration 。 */
    private static String patchClip(UIFilmPanel panel, String id, String key, com.google.gson.JsonElement value)
    {
        Film film = panel.getData();

        if (film == null || id.isEmpty() || key.isEmpty())
        {
            return "{\"ok\":false}";
        }

        BaseValue.edit(film, f ->
        {
            Clip c = findClipById(f, id);

            if (c == null)
            {
                return;
            }

            switch (key)
            {
                case "title" -> c.title.set(value.getAsString());
                case "tick" -> c.tick.set(Math.max(0, value.getAsInt()));
                case "duration" -> c.duration.set(Math.max(1, value.getAsInt()));
                case "enabled" -> c.enabled.set(value.getAsInt() != 0);
            }
        });

        refreshHtml();

        return "{\"ok\":true}";
    }

    /** Inspector 的批量删除：支持多选片段一次删。 */
    private static void deleteClips(UIFilmPanel panel, java.util.List<String> ids)
    {
        Film film = panel.getData();

        if (film == null || ids == null || ids.isEmpty())
        {
            return;
        }

        BaseValue.edit(film, f ->
        {
            for (String id : ids)
            {
                Clip c = findClipById(f, id);

                if (c == null)
                {
                    continue;
                }

                Replay owner = findReplayOwningClip(film, id);

                if (owner != null)
                {
                    owner.actions.get().remove(c);
                }
            }
        });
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
                /* 换了场景，旧的 replay 索引已经无意义；动作编辑器顺手收起，
                 * 否则它会以全屏遮罩的姿态停在编辑器上面（见 clearActionEditorState）。 */
                clearActionEditorState();

                /* B: the Java side changed the current scene + active sequence,
                 * but the HTML asset tree is only repainted when we push state.
                 * Without this the left-sidebar highlight never moves and the
                 * user sees "clicked a scene, nothing switched". */
                refreshHtml();
                pushWebglModels(panel);
                pushSceneLight(scene);

                /* 泠沨定稿：主预览 = 本地无世界 PiP 渲染，选中场景**不再进世界**。 */

                return;
            }
        }
    }

    /**
     * Drop the transient action-editor state.
     *
     * These live in static fields and used to survive across editor sessions: leave
     * the editor with the action editor open, come back, and the state push reports
     * actionEditorOpen=true — that full-screen overlay then sits on top of the whole
     * editor, so everything behind it looks frozen (buttons don't react, inputs can't
     * be typed into, "new scene" never opens). Clearing it on the way out and on every
     * scene switch keeps "the action editor is open" an explicit user choice.
     */
    private static void clearActionEditorState()
    {
        actionEditorReplay = -1;
        actionEditorReplayId = null;
        actionEditorSelected = -1;
        actionEditorSelectedChannel = null;
    }

    private static void closeEditor(UIFilmPanel panel)
    {
        UIDashboard dashboard = panel.dashboard;

        clearActionEditorState();

        /* 视口状态是**静态字段，会跨页面残留**：返回 Dashboard 后旧的预览矩形还在，
           mainPreviewCameraUsable 会把落在旧矩形里的左键全部吞掉 ——
           Dashboard 的创建按钮正好在那片区域，表现就是"返回仪表页面无法创建任何东西"。
           回 Dashboard = 没有 3D 预览，这里的视口状态全部作废。 */
        vpValid = false;
        vpW = 0;
        vpH = 0;
        pagePointerOwner = true;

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

        /* 角色属性轨按 replay 下标绑定，删角色后必须重映射，否则别人的关键帧
         * 会静默错位到相邻角色身上（ri 是数组下标，不是稳定 id）。 */
        SceneManager sm = SceneManager.get();
        Scene sc = sm == null ? null : sm.getCurrent();

        if (sc != null)
        {
            sc.onReplayRemoved(removedIndex);
            sm.saveIndex();
        }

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

        /* 与 applyDeleteReplay 的 onReplayRemoved 对称：撤销删除时把 ri 复原。 */
        SceneManager sm = SceneManager.get();
        Scene sc = sm == null ? null : sm.getCurrent();

        if (sc != null)
        {
            sc.onReplayRestored(insertAt);
            sm.saveIndex();
        }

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
            LeashStore.removeForReplay(filmId, replayId);
            LeashBoneStore.removeForReplay(filmId, replayId);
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
    private static lingfeng.bbsnext.forms.entities.IEntity formEntityFor(ActorEntity actor)
    {
        net.minecraft.world.level.Level lvl = actor.level();
        if (lvl == null) lvl = Minecraft.getInstance().level;
        lingfeng.bbsnext.forms.entities.StubEntity e = new lingfeng.bbsnext.forms.entities.StubEntity(lvl);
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
