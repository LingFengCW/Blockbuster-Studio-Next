package lingfeng.bbsnext.plugins;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import lingfeng.bbsnext.film.replays.ActionGroup;
import lingfeng.bbsnext.film.replays.ActionGroupLibrary;
import lingfeng.bbsnext.BBSMod;
import lingfeng.bbsnext.actors.ActorDefinition;
import lingfeng.bbsnext.actors.ActorLibrary;
import lingfeng.bbsnext.actors.ModuleDefinition;
import lingfeng.bbsnext.actors.ModuleRegistry;
import lingfeng.bbsnext.plugins.PropertyRegistry;
import lingfeng.bbsnext.events.EventBus;
import lingfeng.bbsnext.ids.AbsoluteId;
import lingfeng.bbsnext.projects.ProjectManager;
import lingfeng.bbsnext.utils.clips.Clip;
import org.mozilla.javascript.Context;
import org.mozilla.javascript.Function;
import org.mozilla.javascript.NativeJavaClass;
import org.mozilla.javascript.Scriptable;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * The {@code bbs} global object that gets injected into every script plugin's scope.
 *
 * <p>Scripts get full Java interop via Rhino's {@code Packages.*}, so this API is
 * mostly a set of convenience helpers on top of the mod's {@link EventBus} plus
 * some contextual info about the running plugin.</p>
 *
 * <p>Usage inside a plugin script:</p>
 * <pre>
 * bbs.log("Hello from " + bbs.getName());
 *
 * var RegisterSourcePacksEvent = Packages.lingfeng.bbsnext.events.register.RegisterSourcePacksEvent;
 *
 * bbs.subscribe(RegisterSourcePacksEvent, function (event) {
 *     bbs.log("source packs are being registered");
 * });
 * </pre>
 */
public class PluginAPI
{
    private static final Gson GSON = new Gson();
    /** Set from the client module at startup so plugins can surface a toast
     *  without this main-side class depending on client UI code. */
    private static Consumer<String> toastHandler;

    /** Client-side bridge: lets the main module push the property registry to the editor. */
    private static Consumer<String> propertyPushHandler;

    /** Client-side bridge: lets the main module push a script-defined page (definePage) to the editor. */
    private static Consumer<String> pagePushHandler;

    /** 已注册的脚本页（id -> layout schema JSON），供 getPageLayout 等回查。 */
    private static final java.util.Map<String, String> PAGE_REGISTRY = new java.util.concurrent.ConcurrentHashMap<>();

    private final PluginManifest manifest;
    private final File folder;
    private Scriptable scope;
    private JsonObject configCache;

    public PluginAPI(PluginManifest manifest, File folder)
    {
        this.manifest = manifest;
        this.folder = folder;
    }

    /** Client-side bridge: lets the main module raise a user-facing toast. */
    public static void setToastHandler(Consumer<String> handler)
    {
        toastHandler = handler;
    }

    /**
     * Package-private: called by {@link ScriptPlugin} after the standard scope is
     * created so callbacks can be invoked against the right scope later.
     */
    void setScope(Scriptable scope)
    {
        this.scope = scope;
    }

    /* ---- Contextual info exposed to scripts ---- */

    public String getId()
    {
        return this.manifest.id;
    }

    public String getName()
    {
        return this.manifest.name;
    }

    public String getVersion()
    {
        return this.manifest.version;
    }

    /**
     * The folder this plugin was loaded from (for zip plugins this is the extracted
     * temporary folder). Scripts can use it to load their own bundled files.
     */
    public File getDir()
    {
        return this.folder;
    }

    /**
     * The game directory ({@code .minecraft}), resolved at runtime. Never hardcoded.
     */
    public File getGameDir()
    {
        return BBSMod.getGameFolder();
    }

    /** Direct access to the mod's event bus, for advanced use. */
    public EventBus getEvents()
    {
        return BBSMod.events;
    }

    /* ---- Manifest accessors ---- */

    public String getAuthor()
    {
        return this.manifest.author;
    }

    public String getDescription()
    {
        return this.manifest.description;
    }

    public String getIcon()
    {
        return this.manifest.icon;
    }

    /* ---- High-level mod access (the stuff plugins actually want to touch) ---- */

    /** The project manager: list/create/select projects, read the current one. */
    public ProjectManager getProjectManager()
    {
        return ProjectManager.get();
    }

    /** All generic action groups currently in the shared library. */
    public List<ActionGroup> getActionGroups()
    {
        List<ActionGroup> out = new ArrayList<>();

        for (Clip clip : ActionGroupLibrary.get().get())
        {
            if (clip instanceof ActionGroup group)
            {
                out.add(group);
            }
        }

        return out;
    }

    /** Look up a single generic action group by its stable id. */
    public ActionGroup findActionGroup(String id)
    {
        return ActionGroupLibrary.find(id);
    }

    /** Persist a generic action group into the shared library. */
    public void addActionGroup(Object group)
    {
        if (group instanceof ActionGroup actionGroup)
        {
            ActionGroupLibrary.addGroup(actionGroup);
        }
        else
        {
            this.warn("addActionGroup() expected an ActionGroup, got " + (group == null ? "null" : group.getClass().getName()));
        }
    }

    /** Remove a generic action group from the shared library by id. */
    public void removeActionGroup(String id)
    {
        ActionGroupLibrary.removeGroup(id);
    }

    /* ---- Per-plugin persistent config ---- */

    private JsonObject config()
    {
        if (this.configCache == null)
        {
            this.configCache = this.loadConfig();
        }

        return this.configCache;
    }

    private JsonObject loadConfig()
    {
        Path path = new File(this.folder, "bbs_plugin_config.json").toPath();

        if (Files.exists(path))
        {
            try
            {
                return JsonParser.parseString(new String(Files.readAllBytes(path), StandardCharsets.UTF_8)).getAsJsonObject();
            }
            catch (Exception e)
            {
                this.warn("could not read config, starting fresh: " + e.getMessage());
            }
        }

        return new JsonObject();
    }

    private void saveConfig()
    {
        try
        {
            Path path = new File(this.folder, "bbs_plugin_config.json").toPath();
            Files.write(path, GSON.toJson(this.config()).getBytes(StandardCharsets.UTF_8));
        }
        catch (IOException e)
        {
            this.error("could not save config: " + e.getMessage());
        }
    }

    /**
     * 读角色上某个模块的可调值（玩家在检视面板用鼠标调整后写进 config.module.&lt;id&gt;.&lt;key&gt;）。
     * 模块脚本里用它拿到面板参数：{@code bbs.getModuleValue(actorId, moduleId, "speed")}。
     * actorId 传空串时取当前编辑角色（若有）。
     */
    public Object getModuleValue(String actorId, String moduleId, String key)
    {
        lingfeng.bbsnext.actors.ActorDefinition def = lingfeng.bbsnext.actors.ActorLibrary.find(actorId);

        if (def == null || def.config == null || moduleId == null || key == null)
        {
            return null;
        }

        lingfeng.bbsnext.data.types.BaseType v = def.config.getMap("module").getMap(moduleId).get(key);

        if (v == null)
        {
            return null;
        }

        if (v.isNumeric()) return v.asNumeric();
        if (v.isString()) return v.asString();
        return GSON.toJson(lingfeng.bbsnext.data.JsonStorage.toJson(v));
    }

    /** Read a previously stored config value (or null). */
    public Object getConfig(String key)
    {
        JsonObject cfg = this.config();

        return cfg.has(key) ? GSON.fromJson(cfg.get(key), Object.class) : null;
    }

    /** Store a config value (string/number/boolean) and persist it. */
    public void setConfig(String key, Object value)
    {
        this.config().add(key, GSON.toJsonTree(value));
        this.saveConfig();
    }

    /* ---- Bundled resource IO ---- */

    /** Read a file bundled inside the plugin folder as text. */
    public String readResource(String name)
    {
        try
        {
            Path path = new File(this.folder, name).toPath();

            return Files.readAllBytes(path).length == 0 ? "" : new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
        }
        catch (Exception e)
        {
            this.warn("readResource('" + name + "') failed: " + e.getMessage());

            return null;
        }
    }

    /** Write text to a file inside the plugin folder. */
    public void writeResource(String name, String content)
    {
        try
        {
            Path path = new File(this.folder, name).toPath();

            Files.write(path, (content == null ? "" : content).getBytes(StandardCharsets.UTF_8));
        }
        catch (IOException e)
        {
            this.error("writeResource('" + name + "') failed: " + e.getMessage());
        }
    }

    /* ---- Helpers ---- */

    public void log(Object message)
    {
        BBSMod.LOGGER.info("[plugin:{}] {}", this.manifest.id, String.valueOf(message));
    }

    public void warn(Object message)
    {
        BBSMod.LOGGER.warn("[plugin:{}] {}", this.manifest.id, String.valueOf(message));
    }

    public void error(Object message)
    {
        BBSMod.LOGGER.error("[plugin:{}] {}", this.manifest.id, String.valueOf(message));
    }

    /**
     * Surface a short message to the user. If a client toast handler is
     * registered it is used; otherwise the message is logged so it is never
     * silently lost.
     */
    public void toast(Object message)
    {
        String text = String.valueOf(message);

        if (toastHandler != null)
        {
            toastHandler.accept(text);
        }
        else
        {
            this.log(text);
        }
    }

    /**
     * Subscribes a JS function to a BBS event type. The event type can be passed as
     * a Java class reference from the script (e.g.
     * {@code Packages.lingfeng.bbsnext.events.register.RegisterSourcePacksEvent})
     * or as a fully-qualified class name string.
     *
     * <p>The callback is invoked with the event object whenever it is posted. Rhino
     * contexts are entered per-invocation so this is safe across threads.</p>
     */
    /** 注册（或覆盖）一个编辑器页面 —— 插件自己的界面走这里。
     *
     *  <p>编辑器顶部会多一个能切过去的页签（id 自动带上插件前缀，避免撞名），
     *  {@code body} 是页面内容：HTML 或 JS 片段，跑在编辑器页面的沙箱里，
     *  可以调页面已有的 {@code window.send(...)} 把动作发回 Java。</p>
     *
     *  <pre>bbs.registerPage("panel", "我的面板", "&lt;div&gt;你好&lt;/div&gt;");</pre> */
    public void registerPage(String id, String title, String body)
    {
        PluginRegistry.registerPage(this.getId() + "/" + id, title, body);
    }

    /** 撤销一个已注册的页面。 */
    public void removePage(String id)
    {
        PluginRegistry.removePage(this.getId() + "/" + id);
    }

    /* ---------------- 子时间轴泳道（插件自定义轨） ---------------- */

    /**
     * 注册一条**子时间轴泳道**：显示在每个角色轨下方展开的子时间轴里，
     * 与"基本状态 / 材质 / 药水"并列。泳道里的块可以被用户横向拖动改时间，
     * 改动会直接写回注册时的 {@code items}（下一拍状态推送就能看到）。
     *
     * <p>{@code spec} 传 JSON 字符串（原因同 {@link #registerEffect}）：
     * {@code {"id":"hits","title":"打击点","items":[{"tick":10,"duration":4,"label":"拳","color":"ff8844"}]}}。</p>
     */
    public void registerSubLane(Object spec)
    {
        if (spec == null)
        {
            return;
        }

        try
        {
            JsonObject object = com.google.gson.JsonParser.parseString(String.valueOf(spec).trim()).getAsJsonObject();

            if (!object.has("id"))
            {
                this.warn("registerSubLane: missing id");
                return;
            }

            PluginRegistry.registerSubLane(this.getId() + "/" + object.get("id").getAsString(),
                object.has("title") ? object.get("title").getAsString() : "",
                object.has("items") && object.get("items").isJsonArray() ? object.getAsJsonArray("items") : new com.google.gson.JsonArray());
        }
        catch (Exception e)
        {
            this.warn("registerSubLane: " + e.getMessage());
        }
    }

    /** 撤销一条子时间轴泳道。 */
    public void removeSubLane(String id)
    {
        PluginRegistry.removeSubLane(this.getId() + "/" + id);
    }

    /* ---------------- 模块系统（规范 §4，bbs.* 收口） ---------------- */

    /** 客户端桥启动时注入真正的发布实现（需要编辑器 DOM 注入）；主侧不直接依赖 MC 客户端类。 */
    public static void setPropertyPushHandler(Consumer<String> handler)
    {
        propertyPushHandler = handler;
    }

    /** 客户端桥启动时注入页面推送实现（definePage 注册新操作页）；主侧不直接依赖 MC 客户端类。 */
    public static void setPagePushHandler(Consumer<String> handler)
    {
        pagePushHandler = handler;
    }

    /**
     * 声明一个模块（manifest + values + 可选 parts/scripts/assets）。
     * {@code spec} 传 JSON 字符串（Rhino 的 JS 对象不好直接序列化，字符串最稳），
     * 形态对齐 {@link ModuleDefinition#fromJson}：{@code {id?,name,author?,depends?,appliesTo?,values:[...]}}。
     *
     * <pre>bbs.defineModule('{"name":"夜光涂装","appliesTo":{"mode":"ALL"},"values":[{"key":"glow","label":"自发光","type":"float","default":1.0,"min":0,"max":4,"keyframeable":true}]}');</pre>
     *
     * @return 生成的模块绝对 ID（{@code bbsn:module:uuid32}），失败返回空串。
     */
    public String defineModule(Object spec)
    {
        if (spec == null)
        {
            return "";
        }

        try
        {
            JsonObject object = com.google.gson.JsonParser.parseString(String.valueOf(spec).trim()).getAsJsonObject();
            ModuleDefinition def = ModuleDefinition.fromJson(object);

            /* 模块自带的附加内容（parts/scripts/assets）按规范 §4.3 走 extra 命名空间，
             * 不让它们渗透进主解析路径（§1.4 不搞三分天下）。 */
            if (object.has("assets")) def.extra.add("assets", object.get("assets"));
            if (object.has("scripts")) def.extra.add("scripts", object.get("scripts"));
            if (object.has("parts")) def.extra.add("parts", object.get("parts"));

            def.ensureId();
            ModuleRegistry.save(def);

            /* 模块的自定义值自动进属性注册表（带 module 命名空间标），检视面板据此渲染、
             * setActorProp 据此知道值该写回 module.<id>.<key>。统一走 ModuleRegistry.registerSpecs()
             * 与磁盘 .bsm 加载共用一份映射，不重复维护（规范 §1.4 不搞三分天下）。 */
            ModuleRegistry.registerSpecs();

            if (propertyPushHandler != null)
            {
                propertyPushHandler.accept(PropertyRegistry.toJson());
            }

            return def.id;
        }
        catch (Exception e)
        {
            this.warn("defineModule: " + e.getMessage());

            return "";
        }
    }

    /** 把模块挂到某角色（写 {@code ActorDefinition.modules} 并重新合并进 config）。 */
    public void attachModule(String actorId, String moduleId)
    {
        ActorDefinition def = ActorLibrary.find(actorId);

        if (def == null)
        {
            this.warn("attachModule: 角色不存在: " + actorId);

            return;
        }

        if (moduleId == null || moduleId.isEmpty())
        {
            this.warn("attachModule: moduleId 为空");

            return;
        }

        if (!def.modules.contains(moduleId))
        {
            def.modules.add(moduleId);
        }

        ModuleRegistry.resolveInto(def);
        ActorLibrary.save(def);
    }

    /** 卸下角色身上的模块（清掉 config 里对应的 module.<id>.* 命名空间，并回写）。 */
    public void detachModule(String actorId, String moduleId)
    {
        ActorDefinition def = ActorLibrary.find(actorId);

        if (def == null)
        {
            return;
        }

        def.modules.remove(moduleId);

        lingfeng.bbsnext.data.types.MapType bag = def.config.getMap("module");

        if (bag.has(moduleId))
        {
            bag.remove(moduleId);
        }

        ActorLibrary.save(def);
    }

    /** 生成一个指定类型的绝对 ID（{@code bbsn:&lt;type&gt;:uuid32}）。脚本里随用随取。 */
    public String genId(Object type)
    {
        return AbsoluteId.generate(type == null ? "asset" : String.valueOf(type));
    }

    /**
     * 向<b>属性注册表</b>注入（或更新）一项属性（规范 §3.6）。
     * spec 至少要含 {@code key}，可带 {@code label}/{@code type}/{@code keyframeable}/
     * {@code group}/{@code default}/{@code min}/{@code max}。核心代码零改动即可获得
     * 新的可关键帧属性。注入后会把整张注册表推给编辑器 JS 重渲染检视面板。
     *
     * <pre>bbs.registerProperty('{"key":"aurora","label":"极光强度","type":"float","keyframeable":true,"group":"fx","default":0}');</pre>
     */
    public void registerProperty(Object spec)
    {
        if (spec == null)
        {
            return;
        }

        try
        {
            JsonObject object = com.google.gson.JsonParser.parseString(String.valueOf(spec).trim()).getAsJsonObject();

            if (!object.has("key"))
            {
                this.warn("registerProperty: 缺少 key");

                return;
            }

            PropertyRegistry.register(object);

            if (propertyPushHandler != null)
            {
                propertyPushHandler.accept(PropertyRegistry.toJson());
            }
        }
        catch (Exception e)
        {
            this.warn("registerProperty: " + e.getMessage());
        }
    }

    /**
     * 定义带 layout schema 的新操作页（规范 §3 P0 / §6）。与内置页走同一页面构建器。
     * spec 至少要含 {@code id} 与 {@code layout}，可带 {@code title}：
     *
     * <pre>bbs.definePage('{"id":"fxPage","title":"特效台","layout":{"type":"row","children":[{"type":"widget","widget":"viewport3d"},{"type":"widget","widget":"inspector"}]}}');</pre>
     *
     * 注册后会把整页 schema 推给编辑器 JS，由 {@code bbsRegisterPage} 加一个页签；切到该页即用同一构建器渲染。
     */
    public String definePage(Object spec)
    {
        if (spec == null)
        {
            return null;
        }

        try
        {
            JsonObject object = com.google.gson.JsonParser.parseString(String.valueOf(spec).trim()).getAsJsonObject();

            if (!object.has("id"))
            {
                this.warn("definePage: 缺少 id");

                return null;
            }

            if (!object.has("layout"))
            {
                this.warn("definePage: 缺少 layout");

                return null;
            }

            String id = object.get("id").getAsString();

            PAGE_REGISTRY.put(id, object.toString());

            if (pagePushHandler != null)
            {
                pagePushHandler.accept(object.toString());
            }

            return id;
        }
        catch (Exception e)
        {
            this.warn("definePage: " + e.getMessage());

            return null;
        }
    }

    /** 取已注册脚本页的 layout schema（JSON），没有返回 null。供 getPageLayout 回查。 */
    public static String getPageLayout(String id)
    {
        return PAGE_REGISTRY.get(id);
    }

    /* ---------------- 社区商店上架 ---------------- */

    private static java.util.function.Function<JsonObject, String> storePublishHandler;

    /** 客户端桥启动时注入真正的发布实现（需要正版会话与 HTTP）；主侧不直接依赖 MC 客户端类。 */
    public static void setStorePublishHandler(java.util.function.Function<JsonObject, String> handler)
    {
        storePublishHandler = handler;
    }

    /**
     * 插件上架一个模板到社区商店。{@code item} 传 JSON 字符串：
     * {@code {"type":"action","title":"打击组合","description":"...","tags":["动作"],"fileName":"hits.bsac","contentBase64":"...."}}。
     * 返回商店模板 id（成功）或错误文本（如 {@code store-unavailable} / {@code verify-failed}）。
     */
    public String publishStoreItem(Object spec)
    {
        if (storePublishHandler == null)
        {
            return "store-unavailable";
        }

        try
        {
            JsonObject object = com.google.gson.JsonParser.parseString(String.valueOf(spec).trim()).getAsJsonObject();
            return storePublishHandler.apply(object);
        }
        catch (Exception e)
        {
            return "publish-error: " + e.getMessage();
        }
    }

    /** 注册一个特效（**粒子特效 / 药水效果**）—— 编辑器里会出现在"特效"库里，可选用、可调参数。
     *
     *  <p>{@code spec} 传 JSON 字符串（Rhino 的 JS 对象不好直接序列化，字符串最稳）：</p>
     *
     *  <pre>bbs.registerEffect('{"id":"spark","kind":"particle","label":"火花","color":"ffcc00","count":20}');</pre>
     *
     *  <p>可用字段：{@code id} / {@code kind}（{@code particle} 或 {@code potion}）/ {@code label} /
     *  {@code labelEn} / {@code color}（hex）/ {@code life}（tick）/ {@code size} / {@code speed} /
     *  {@code gravity} / {@code count} / {@code spread} / {@code textureName}（粒子贴图名，
     *  对应 {@code assets/minecraft/textures/particle/<name>.png}；不给就用颜色画圆点）。</p> */
    public void registerEffect(Object spec)
    {
        if (spec == null)
        {
            return;
        }

        try
        {
            JsonObject object = com.google.gson.JsonParser.parseString(String.valueOf(spec).trim()).getAsJsonObject();

            if (!object.has("plugin"))
            {
                object.addProperty("plugin", this.getId());
            }

            PluginRegistry.registerEffect(object);
        }
        catch (Exception e)
        {
            this.warn("registerEffect: " + e.getMessage());
        }
    }

    /**
     * 注册一张图片（图标 / 贴图）供编辑器按 key 取用。
     *
     * <p>图片内容用 <b>data URL</b> 编码（{@code data:image/png;base64,...}），
     * 和特效贴图最终推给浏览器的形态完全一致，所以页面里 {@code <img src=...>}
     * 或当贴图名都能直接用。也可以只给 {@code path}（相对于插件目录的相对路径），
     * 这里会读文件并转成 data URL 再存。</p>
     *
     * <pre>bbs.registerImage('{"key":"my_icon","label":"我的图标","path":"icon.png"}');</pre>
     * <pre>bbs.registerImage('{"key":"my_icon","data":"data:image/png;base64,...."}');</pre>
     *
     * <p>{@code spec} 传 JSON 字符串，原因同 {@link #registerEffect}（Rhino 的
     * JS 对象不好直接序列化，字符串最稳）。</p>
     */
    public void registerImage(Object spec)
    {
        if (spec == null)
        {
            return;
        }

        try
        {
            JsonObject object = com.google.gson.JsonParser.parseString(String.valueOf(spec).trim()).getAsJsonObject();

            if (!object.has("key") || object.get("key").getAsString().isEmpty())
            {
                this.warn("registerImage: 缺少 key");

                return;
            }

            /* 给了 path 但没给 data → 读插件目录下的文件，转成 data URL 再存。 */
            if (object.has("path") && !object.has("data"))
            {
                String path = object.get("path").getAsString();

                if (path != null && !path.isEmpty())
                {
                    File img = new File(this.folder, path);
                    byte[] bytes = java.nio.file.Files.readAllBytes(img.toPath());
                    String mime = mimeOf(path);

                    object.addProperty("data", "data:" + mime + ";base64," + java.util.Base64.getEncoder().encodeToString(bytes));
                }
            }

            if (!object.has("plugin"))
            {
                object.addProperty("plugin", this.getId());
            }

            PluginRegistry.registerImage(object);
        }
        catch (Exception e)
        {
            this.warn("registerImage: " + e.getMessage());
        }
    }

    private static String mimeOf(String path)
    {
        String p = path.toLowerCase();

        if (p.endsWith(".png"))
        {
            return "image/png";
        }

        if (p.endsWith(".jpg") || p.endsWith(".jpeg"))
        {
            return "image/jpeg";
        }

        if (p.endsWith(".gif"))
        {
            return "image/gif";
        }

        if (p.endsWith(".webp"))
        {
            return "image/webp";
        }

        if (p.endsWith(".svg"))
        {
            return "image/svg+xml";
        }

        return "application/octet-stream";
    }

    public void subscribe(Object type, final Function callback)
    {
        final Class<?> eventClass = this.resolveClass(type);

        if (eventClass == null)
        {
            this.warn("subscribe() could not resolve event type: " + type);

            return;
        }

        if (callback == null)
        {
            this.warn("subscribe() was given a null callback for " + eventClass.getName());

            return;
        }

        final Scriptable pluginScope = this.scope;

        Consumer<Object> handler = (event) ->
        {
            Context cx = Context.enter();

            try
            {
                callback.call(cx, pluginScope, pluginScope, new Object[]{Context.javaToJS(event, pluginScope)});
            }
            catch (Exception e)
            {
                this.error("error in event handler for " + eventClass.getSimpleName() + ": " + e.getMessage());
            }
            finally
            {
                Context.exit();
            }
        };

        BBSMod.events.subscribe((Class<Object>) eventClass, handler);
    }

    private Class<?> resolveClass(Object type)
    {
        if (type instanceof NativeJavaClass)
        {
            return ((NativeJavaClass) type).getClassObject();
        }

        if (type instanceof Class<?>)
        {
            return (Class<?>) type;
        }

        if (type instanceof CharSequence)
        {
            try
            {
                return Class.forName(type.toString());
            }
            catch (ClassNotFoundException e)
            {
                return null;
            }
        }

        return null;
    }
}
