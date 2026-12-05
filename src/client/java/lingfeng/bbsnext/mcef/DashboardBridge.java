package lingfeng.bbsnext.mcef;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lingfeng.bbsnext.update.UpdateChecker;
import lingfeng.bbsnext.update.UpdateConfig;
import lingfeng.bbsnext.update.LiveUi;
import lingfeng.bbsnext.BBSMod;
import lingfeng.bbsnext.BBSModClient;
import lingfeng.bbsnext.BBSSettings;
import lingfeng.bbsnext.data.DataToString;
import lingfeng.bbsnext.data.types.MapType;
import lingfeng.bbsnext.l10n.L10n;
import lingfeng.bbsnext.l10n.keys.IKey;
import lingfeng.bbsnext.projects.BBSProject;
import lingfeng.bbsnext.projects.ProjectManager;
import lingfeng.bbsnext.resources.Link;
import lingfeng.bbsnext.settings.Settings;
import lingfeng.bbsnext.settings.ui.UIValueFactory;
import lingfeng.bbsnext.settings.values.base.BaseValue;
import lingfeng.bbsnext.settings.values.base.BaseValueGroup;
import lingfeng.bbsnext.settings.values.core.ValueGroup;
import lingfeng.bbsnext.settings.values.core.ValueLink;
import lingfeng.bbsnext.settings.values.core.ValueString;
import lingfeng.bbsnext.settings.values.numeric.ValueBoolean;
import lingfeng.bbsnext.settings.values.numeric.ValueDouble;
import lingfeng.bbsnext.settings.values.numeric.ValueFloat;
import lingfeng.bbsnext.settings.values.numeric.ValueInt;
import lingfeng.bbsnext.settings.values.ui.ValueLanguage;
import lingfeng.bbsnext.ui.dashboard.UIDashboard;
import lingfeng.bbsnext.ui.supporters.Supporter;
import lingfeng.bbsnext.ui.supporters.Supporters;
import lingfeng.bbsnext.ui.utils.Label;
import lingfeng.bbsnext.ui.utils.UIUtils;
import lingfeng.bbsnext.ui.dashboard.panels.UIProjectsPanel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Java <-> JavaScript bridge for the HTML dashboard (作品库 / project picker).
 *
 * <p>The page reads {@code window.bbsState} ({@link #getStateJson()}) and sends
 * actions back through the same {@code BBS_ACTION:} console channel the editor
 * uses ({@link #handle(String)}). Unlike the editor, every action stays inside
 * the dashboard - creating / opening / deleting / renaming projects, switching
 * to another dashboard panel, or returning to the title screen.</p>
 */
public class DashboardBridge implements IHtmlBridge
{
    private final UIProjectsPanel panel;
    private static final Gson GSON = new Gson();

    public DashboardBridge(UIProjectsPanel panel)
    {
        this.panel = panel;
    }

    /* -------- state (JSON) -------- */

    @Override
    public String getStateJson()
    {
        JsonObject root = new JsonObject();

        JsonArray projects = new JsonArray();

        for (BBSProject project : ProjectManager.get().getProjects())
        {
            JsonObject o = new JsonObject();

            o.addProperty("id", project.id);
            o.addProperty("name", project.name);
            o.addProperty("createdAt", project.createdAt);
            projects.add(o);
        }

        root.add("projects", projects);

        /* World list for the "new project" dialog (singleplayer saves). */
        JsonArray worlds = new JsonArray();
        Path saves = Minecraft.getInstance().gameDirectory.toPath().resolve("saves");

        if (Files.isDirectory(saves))
        {
            try (var stream = Files.list(saves))
            {
                stream.filter(Files::isDirectory)
                    .map(p -> p.getFileName().toString())
                    .sorted()
                    .forEach(worlds::add);
            }
            catch (Exception ignored)
            {
            }
        }

        root.add("worlds", worlds);

        /* Trigger (throttled) background checks for version + live UI the
         * first time the dashboard is shown; results surface via bbsState. */
        UpdateChecker.ensureChecked();
        LiveUi.ensureChecked();

        /* Update preferences + any available update. */
        UpdateConfig cfg = UpdateConfig.get();
        JsonObject settings = new JsonObject();

        settings.addProperty("autoUpdate", cfg.autoUpdate);
        settings.addProperty("updatePush", cfg.updatePush);
        settings.addProperty("liveUi", cfg.liveUi);
        root.add("settings", settings);
        root.addProperty("localVersion", UpdateChecker.localVersion());

        UpdateChecker.UpdateInfo info = UpdateChecker.current;

        if (info != null && (cfg.updatePush || cfg.autoUpdate))
        {
            JsonObject update = new JsonObject();

            update.addProperty("version", info.version);
            update.addProperty("releaseName", info.releaseName);
            update.addProperty("size", info.size);
            update.addProperty("staged", info.stagedJar != null && Files.exists(info.stagedJar));
            root.add("update", update);
        }

        /* Supporters: pulled live from the content repo (supporters.json), with
         * the bundled list as the offline fallback. ensureChecked() only kicks
         * off a throttled background fetch - this frame renders whatever is
         * cached right now, and a fresh fetch re-pushes the state when it lands. */
        lingfeng.bbsnext.update.RemoteSupporters.ensureChecked();
        root.add("supporters", buildSupporters());

        /* The real BBS settings tree plus the shipped languages, so the settings
         * tab can render the actual options (including the language picker)
         * instead of only the updater switches. */
        root.add("settingsModules", this.buildSettingsModules());
        root.add("languages", this.buildLanguages());

        return GSON.toJson(root);
    }

    /** Every settings module (BBS and any mod that registered one) described as
     *  module -> category -> value, mirroring what the native settings overlay
     *  walks. Values that cannot be edited inline (texture links, keybinds,
     *  sub-panels) are exported too, so nothing silently disappears from the
     *  page: the HTML renders those rows read only. */
    private JsonArray buildSettingsModules()
    {
        JsonArray modules = new JsonArray();

        for (Settings settings : BBSMod.getSettings().modules.values())
        {
            JsonObject module = new JsonObject();

            module.addProperty("id", settings.getId());
            module.addProperty("title", L10n.lang(UIValueFactory.getTitleKey(settings)).get());

            JsonArray categories = new JsonArray();

            for (ValueGroup category : settings.categories.values())
            {
                if (!category.isVisible())
                {
                    continue;
                }

                JsonObject cat = new JsonObject();
                JsonArray values = new JsonArray();

                cat.addProperty("id", category.getId());
                cat.addProperty("title", L10n.lang(UIValueFactory.getCategoryTitleKey(category)).get());
                cat.addProperty("tooltip", L10n.lang(UIValueFactory.getCategoryTooltipKey(category)).get());

                for (BaseValue value : category.getAll())
                {
                    this.addSettingValue(values, value, "");
                }

                cat.add("values", values);
                categories.add(cat);
            }

            module.add("categories", categories);
            modules.add(module);
        }

        return modules;
    }

    /** Add one setting to the list. Composite values (`ValueGroup`, e.g. the video
     *  export settings and the onion skin settings) are expanded **recursively**
     *  into their children, so every individual field becomes an editable row in
     *  the page instead of collapsing into one read-only line. */
    private void addSettingValue(JsonArray out, BaseValue value, String prefix)
    {
        if (!value.isVisible())
        {
            return;
        }

        if (value instanceof BaseValueGroup group)
        {
            String label = L10n.lang(UIValueFactory.getValueLabelKey(value)).get();

            for (BaseValue child : group.getAll())
            {
                this.addSettingValue(out, child, prefix + label + " › ");
            }

            return;
        }

        JsonObject o = this.serializeSetting(value);

        if (!prefix.isEmpty())
        {
            String title = o.has("title") ? o.get("title").getAsString() : value.getId();

            o.addProperty("title", prefix + title);
        }

        out.add(o);
    }

    /** Describe one setting for the HTML controls: kind, localized label and
     *  tooltip, current value, and the bounds / mode labels the native widget
     *  would have offered. */
    private JsonObject serializeSetting(BaseValue value)
    {
        JsonObject o = new JsonObject();

        o.addProperty("id", value.getId());
        o.addProperty("title", L10n.lang(UIValueFactory.getValueLabelKey(value)).get());
        o.addProperty("tooltip", L10n.lang(UIValueFactory.getValueCommentKey(value)).get());

        /* ValueLanguage extends ValueString, so it has to be tested first. */
        if (value instanceof ValueLanguage language)
        {
            o.addProperty("type", "language");
            o.addProperty("value", language.get());
        }
        else if (value instanceof ValueBoolean bool)
        {
            o.addProperty("type", "bool");
            o.addProperty("value", bool.get());
        }
        else if (value instanceof ValueInt integer)
        {
            ValueInt.Subtype subtype = integer.getSubtype();
            int packed = integer.get();

            if (subtype == ValueInt.Subtype.COLOR || subtype == ValueInt.Subtype.COLOR_ALPHA)
            {
                o.addProperty("type", "color");
                o.addProperty("hasAlpha", subtype == ValueInt.Subtype.COLOR_ALPHA);
                /* Browser hex inputs are #rrggbb, while BBS packs ARGB, so the
                 * alpha channel travels as its own field. */
                o.addProperty("value", String.format("#%06X", packed & 0xFFFFFF));
                /* Named "alpha" and not "a": the request object already uses
                 * "a" for the action name. */
                o.addProperty("alpha", (packed >>> 24) & 0xFF);
            }
            else if (subtype == ValueInt.Subtype.MODES)
            {
                JsonArray labels = new JsonArray();

                for (IKey label : integer.getLabels())
                {
                    labels.add(label.get());
                }

                o.addProperty("type", "modes");
                o.addProperty("value", integer.get());
                o.add("labels", labels);
            }
            else
            {
                o.addProperty("type", "int");
                o.addProperty("value", integer.get());
                o.addProperty("min", integer.getMin());
                o.addProperty("max", integer.getMax());
            }
        }
        else if (value instanceof ValueFloat number)
        {
            o.addProperty("type", "number");
            o.addProperty("value", number.get());
            o.addProperty("min", number.getMin());
            o.addProperty("max", number.getMax());
        }
        else if (value instanceof ValueDouble number)
        {
            o.addProperty("type", "number");
            o.addProperty("value", number.get());
            o.addProperty("min", number.getMin());
            o.addProperty("max", number.getMax());
        }
        else if (value instanceof ValueString string)
        {
            o.addProperty("type", "string");
            o.addProperty("value", string.get());
        }
        else if (value instanceof ValueLink link)
        {
            o.addProperty("type", "readonly");
            o.addProperty("value", String.valueOf(link.get()));
        }
        else
        {
            o.addProperty("type", "readonly");
            o.addProperty("value", String.valueOf(value));
        }

        return o;
    }

    /** Languages the mod ships, for the language picker in the settings tab. */
    private JsonArray buildLanguages()
    {
        JsonArray languages = new JsonArray();

        try
        {
            for (Label<String> label : BBSModClient.getL10n().getSupportedLanguageLabels())
            {
                JsonObject o = new JsonObject();

                o.addProperty("value", label.value);
                o.addProperty("title", label.title.get());
                languages.add(o);
            }
        }
        catch (Throwable t)
        {
            BBSMod.LOGGER.warn("[Dashboard] could not list the supported languages", t);
        }

        return languages;
    }

    /* ---------------- 语言编辑器（网页版） ----------------
     * 原生 UILanguageEditorOverlayPanel / L10nUtils 已随原生 UI 一并删除，且不再需要：
     * L10n.reload() 本身就会读 assets/lang_editor/<lang>/*.json 覆盖当前语言，这就是官方覆盖通道。
     * 所以这里只做三件事 —— 推全表、写 JSON、管标记，不依赖任何原生工具类。
     * 「已标记完成」另存 assets/lang_editor_marks/，**绝不能和语言 json 同目录**：
     * reload 会把该目录下所有 *.json 当译文加载，标记文件会被当成键注进去（原版的老坑）。 */

    private static String langEditRef = L10n.DEFAULT_LANGUAGE;

    /** 读某个语言**自己文件里**的原文（绕开 L10n 的 en_gb 兜底合并，用来判断"这键翻译了没"）。 */
    private static Map<String, String> readLanguageRaw(String code)
    {
        Map<String, String> out = new LinkedHashMap<>();

        if (code == null || code.isEmpty())
        {
            return out;
        }

        try
        {
            for (Link link : BBSModClient.getL10n().getAllLinks(code))
            {
                try (InputStream stream = BBSMod.getProvider().getAsset(link))
                {
                    if (stream == null)
                    {
                        continue;
                    }

                    MapType map = DataToString.mapFromString(lingfeng.bbsnext.utils.IOUtils.readText(stream));

                    if (map == null)
                    {
                        continue;
                    }

                    for (String key : map.keys())
                    {
                        out.put(key, map.getString(key));
                    }
                }
            }
        }
        catch (Throwable t)
        {
            BBSMod.LOGGER.warn("[Dashboard] could not read language {}: {}", code, t.getMessage());
        }

        return out;
    }

    /** 语言编辑器的输出目录（L10n.reload 会读它）。 */
    private static File langEditFolder(String lang)
    {
        return BBSMod.getAssetsPath("lang_editor/" + lang);
    }

    /** 标记文件刻意放在**另一个**目录，避免被 reload 当成译文加载。 */
    private static File marksFile(String lang)
    {
        return BBSMod.getAssetsPath("lang_editor_marks/" + lang + ".json");
    }

    private static Set<String> readMarks(String lang)
    {
        Set<String> out = new HashSet<>();
        File file = marksFile(lang);

        if (file.isFile())
        {
            try
            {
                MapType map = DataToString.mapFromString(lingfeng.bbsnext.utils.IOUtils.readText(file));

                if (map != null)
                {
                    out.addAll(map.keys());
                }
            }
            catch (Throwable t)
            {
                BBSMod.LOGGER.warn("[Dashboard] could not read language marks: {}", t.getMessage());
            }
        }

        return out;
    }

    private static void writeMarks(String lang, Set<String> marks)
    {
        try
        {
            MapType map = new MapType(false);

            for (String key : marks)
            {
                map.putString(key, "1");
            }

            File file = marksFile(lang);

            file.getParentFile().mkdirs();
            DataToString.writeSilently(file, map, true);
        }
        catch (Throwable t)
        {
            BBSMod.LOGGER.error("[Dashboard] could not write language marks", t);
        }
    }

    /** 把整张语言表推给网页。只在打开/刷新编辑器时调用 —— 上千个键不能塞进每 150ms 的状态推送。 */
    private void pushLangEditorData()
    {
        JsonObject root = new JsonObject();

        try
        {
            String lang = BBSSettings.language.get();

            if (lang == null || lang.isEmpty())
            {
                lang = BBSModClient.getLanguageKey();
            }

            Map<String, String> raw = readLanguageRaw(lang);
            Map<String, String> ref = readLanguageRaw(langEditRef);
            Set<String> marks = readMarks(lang);

            List<String> allKeys = new ArrayList<>(BBSModClient.getL10n().getStrings().keySet());
            allKeys.sort(String::compareTo);

            JsonArray keys = new JsonArray();
            int done = 0;

            for (String key : allKeys)
            {
                /* text = 当前生效的译文（含 en_gb 兜底与已保存的覆盖）；orig = 当前语言文件里到底有没有 */
                String text = BBSModClient.getL10n().getStrings().get(key).content;
                String orig = raw.get(key);
                String reference = ref.get(key);

                if (orig != null && !orig.isEmpty())
                {
                    done++;
                }

                JsonObject o = new JsonObject();

                o.addProperty("k", key);
                o.addProperty("text", text == null ? "" : text);
                o.addProperty("orig", orig == null ? "" : orig);
                o.addProperty("ref", reference == null ? "" : reference);
                o.addProperty("marked", marks.contains(key));
                keys.add(o);
            }

            root.addProperty("lang", lang);
            root.addProperty("ref", langEditRef);
            root.addProperty("total", allKeys.size());
            root.addProperty("done", done);
            root.add("keys", keys);
            root.add("languages", this.buildLanguages());
        }
        catch (Throwable t)
        {
            BBSMod.LOGGER.error("[Dashboard] could not build the language editor data", t);
            root.addProperty("error", String.valueOf(t.getMessage()));
        }

        MCEFUI.injectScript("window.bbsLangData && window.bbsLangData(" + GSON.toJson(root) + ");");
    }

    /** 保存译文：与磁盘上已有文件**合并**后写回，避免第二次保存把上一次的条目冲掉。 */
    private void saveLangEditor(JsonObject req)
    {
        try
        {
            String lang = BBSSettings.language.get();

            if (lang == null || lang.isEmpty())
            {
                lang = BBSModClient.getLanguageKey();
            }

            File dir = langEditFolder(lang);
            File file = new File(dir, lang + ".json");
            MapType out = new MapType(false);

            if (file.isFile())
            {
                MapType existing = DataToString.mapFromString(lingfeng.bbsnext.utils.IOUtils.readText(file));

                if (existing != null)
                {
                    for (String key : existing.keys())
                    {
                        out.putString(key, existing.getString(key));
                    }
                }
            }

            int n = 0;

            if (req.has("entries") && req.get("entries").isJsonObject())
            {
                for (Map.Entry<String, com.google.gson.JsonElement> e : req.getAsJsonObject("entries").entrySet())
                {
                    out.putString(e.getKey(), e.getValue().getAsString());
                    n++;
                }
            }

            dir.mkdirs();
            DataToString.writeSilently(file, out, true);

            /* 立刻让改动生效（reload 会把该目录的 json 覆盖进来） */
            BBSModClient.getL10n().reload();
            MCEFUI.pushState();

            BBSMod.LOGGER.info("[Dashboard] language {} saved: {} entries sent, {} total in {}", lang, n, out.keys().size(), file);
        }
        catch (Throwable t)
        {
            BBSMod.LOGGER.error("[Dashboard] could not save the language", t);
        }
    }

    private void markLangKey(JsonObject req)
    {
        try
        {
            String lang = BBSSettings.language.get();
            String key = req.has("key") ? req.get("key").getAsString() : "";

            if (key.isEmpty())
            {
                return;
            }

            Set<String> marks = readMarks(lang);

            if (req.has("marked") && req.get("marked").getAsBoolean())
            {
                marks.add(key);
            }
            else
            {
                marks.remove(key);
            }

            writeMarks(lang, marks);
        }
        catch (Throwable t)
        {
            BBSMod.LOGGER.error("[Dashboard] could not mark the language key", t);
        }
    }

    private JsonObject buildSupporters()
    {
        /* Live roster first (see RemoteSupporters); the bundled data below is
         * only the fallback so the page is never empty while offline. */
        String remote = lingfeng.bbsnext.update.RemoteSupporters.getJson();

        if (remote != null)
        {
            try
            {
                JsonObject r = com.google.gson.JsonParser.parseString(remote).getAsJsonObject();

                if (r != null && r.size() > 0)
                {
                    return r;
                }
            }
            catch (Exception ignored)
            {
                /* Malformed payload - keep serving the bundled roster. */
            }
        }

        JsonObject groups = new JsonObject();

        Supporters supporters = new Supporters();

        supporters.setup();

        groups.add("developers", toArray(supporters.getDevelopers()));
        groups.add("cc", toArray(supporters.getCCSupporters()));
        groups.add("super", toArray(supporters.getSuperSupporters()));
        groups.add("early", toArray(supporters.getBBSEarlyAccessSupporters()));

        return groups;
    }

    private JsonArray toArray(List<Supporter> list)
    {
        JsonArray arr = new JsonArray();

        for (Supporter s : list)
        {
            JsonObject o = new JsonObject();

            o.addProperty("name", s.name);
            o.addProperty("link", s.link == null ? "" : s.link);

            /* Banner avatars are extracted next to the HTML (bbs_editor/banners/)
             * by MCEFUI.extractPages; expose the relative URL for <img>. The
             * legacy panel treats a "..." banner as "no banner" (gradient
             * placeholder), so skip those too. */
            if (s.banner != null && !s.banner.path.equals("..."))
            {
                String path = s.banner.path;
                String file = path.substring(path.lastIndexOf('/') + 1);

                if (!file.isEmpty())
                {
                    o.addProperty("banner", "banners/" + file);
                }
            }

            arr.add(o);
        }

        return arr;
    }

    /* -------- actions -------- */

    @Override
    public String handle(String request)
    {
        try
        {
            JsonObject req = GSON.fromJson(request, JsonObject.class);
            String action = req.has("a") ? req.get("a").getAsString() : "";

            switch (action)
            {
                case "createProject":
                {
                    String name = req.has("name") ? req.get("name").getAsString().trim() : "";
                    String world = req.has("world") ? req.get("world").getAsString() : "";

                    if (!name.isEmpty())
                    {
                        BBSProject created = ProjectManager.get().create(name, world);

                        if (created != null)
                        {
                            this.panel.openProject(created);
                        }
                    }

                    break;
                }
                case "openProject":
                {
                    BBSProject p = this.find(req.get("id").getAsString());

                    if (p != null)
                    {
                        this.panel.openProject(p);
                    }

                    break;
                }
                case "deleteProject":
                {
                    BBSProject p = this.find(req.get("id").getAsString());

                    if (p != null)
                    {
                        ProjectManager.get().delete(p);
                    }

                    break;
                }
                case "renameProject":
                {
                    BBSProject p = this.find(req.get("id").getAsString());

                    if (p != null && req.has("name"))
                    {
                        ProjectManager.get().rename(p, req.get("name").getAsString().trim());
                    }

                    break;
                }
                case "backToTitle":
                {
                    Minecraft.getInstance().gui.setScreen(new TitleScreen());

                    break;
                }
                case "setSetting":
                {
                    UpdateConfig cfg = UpdateConfig.get();
                    String key = req.has("key") ? req.get("key").getAsString() : "";
                    boolean val = req.has("value") && req.get("value").getAsBoolean();

                    if ("autoUpdate".equals(key))
                    {
                        cfg.autoUpdate = val;
                    }
                    else if ("updatePush".equals(key))
                    {
                        cfg.updatePush = val;
                    }
                    else if ("liveUi".equals(key))
                    {
                        cfg.liveUi = val;
                    }

                    cfg.save();

                    break;
                }
                case "setBbsValue":
                {
                    String module = req.has("module") ? req.get("module").getAsString() : "bbs";
                    String id = req.has("id") ? req.get("id").getAsString() : "";

                    this.setBbsValue(module, id, req);

                    break;
                }
                case "checkUpdate":
                {
                    UpdateChecker.checkAsync();

                    break;
                }
                case "updateNow":
                {
                    UpdateChecker.applyUpdate();

                    break;
                }
                case "dismissUpdate":
                {
                    UpdateChecker.dismiss();

                    break;
                }
                case "openLink":
                {
                    String url = req.has("url") ? req.get("url").getAsString() : "";

                    if (!url.isEmpty() && !url.equals("..."))
                    {
                        UIUtils.openWebLink(url);
                    }

                    break;
                }
                case "langEditOpen":
                {
                    this.pushLangEditorData();

                    break;
                }
                case "langEditRef":
                {
                    langEditRef = req.has("code") && !req.get("code").getAsString().isEmpty()
                        ? req.get("code").getAsString() : L10n.DEFAULT_LANGUAGE;

                    this.pushLangEditorData();

                    break;
                }
                case "langEditSave":
                {
                    this.saveLangEditor(req);
                    this.pushLangEditorData();

                    break;
                }
                case "langEditMark":
                {
                    this.markLangKey(req);

                    break;
                }
                case "langEditFolder":
                {
                    String lang = BBSSettings.language.get();

                    UIUtils.openFolder(langEditFolder(lang == null || lang.isEmpty() ? BBSModClient.getLanguageKey() : lang));

                    break;
                }
                default:
                    BBSMod.LOGGER.warn("[Dashboard] unknown action: {}", action);
            }
        }
        catch (Exception e)
        {
            BBSMod.LOGGER.error("[Dashboard] handle failed: {}", request, e);
        }

        return "{\"ok\":true}";
    }

    @Override
    public String pageUrl()
    {
        return MCEFUI.pageFileUrl("dashboard_ui.html");
    }

    /* -------- settings writeback -------- */

    /** Write one setting coming from the HTML settings tab. The value is looked
     *  up by its global id inside the given module, written through the setter
     *  that matches its concrete type, and the module is saved straight away
     *  (the settings thread batches writes otherwise, which would drop the
     *  change if the game is closed right after). */
    private void setBbsValue(String moduleId, String id, JsonObject req)
    {
        Settings settings = BBSMod.getSettings().modules.get(moduleId);

        if (settings == null || !req.has("value"))
        {
            return;
        }

        for (ValueGroup category : settings.categories.values())
        {
            for (BaseValue value : category.getAll())
            {
                if (!value.getId().equals(id))
                {
                    continue;
                }

                try
                {
                    /* ValueLanguage extends ValueString, so it goes first. */
                    if (value instanceof ValueLanguage language)
                    {
                        language.set(req.get("value").getAsString());
                    }
                    else if (value instanceof ValueBoolean bool)
                    {
                        bool.set(req.get("value").getAsBoolean());
                    }
                    else if (value instanceof ValueInt integer)
                    {
                        ValueInt.Subtype subtype = integer.getSubtype();

                        if (subtype == ValueInt.Subtype.COLOR || subtype == ValueInt.Subtype.COLOR_ALPHA)
                        {
                            int alpha = req.has("alpha") ? req.get("alpha").getAsInt() : 255;

                            integer.set((alpha << 24) | (parseColor(req.get("value").getAsString()) & 0xFFFFFF));
                        }
                        else
                        {
                            integer.set(req.get("value").getAsInt());
                        }
                    }
                    else if (value instanceof ValueFloat number)
                    {
                        number.set(req.get("value").getAsFloat());
                    }
                    else if (value instanceof ValueDouble number)
                    {
                        number.set(req.get("value").getAsDouble());
                    }
                    else if (value instanceof ValueString string)
                    {
                        string.set(req.get("value").getAsString());
                    }
                    else
                    {
                        BBSMod.LOGGER.warn("[Dashboard] setting {} is not editable from the HTML page", id);
                    }

                    settings.save();
                }
                catch (Exception e)
                {
                    BBSMod.LOGGER.error("[Dashboard] could not write setting {}", id, e);
                }

                return;
            }
        }
    }

    /** Parse a "#rrggbb" hex colour into a packed rgb int. */
    private static int parseColor(String hex)
    {
        String clean = hex.startsWith("#") ? hex.substring(1) : hex;

        try
        {
            return (int) Long.parseLong(clean, 16);
        }
        catch (NumberFormatException e)
        {
            return 0;
        }
    }

    private BBSProject find(String id)
    {
        if (id == null)
        {
            return null;
        }

        List<BBSProject> projects = ProjectManager.get().getProjects();

        for (BBSProject p : projects)
        {
            if (id.equals(p.id))
            {
                return p;
            }
        }

        return null;
    }
}
