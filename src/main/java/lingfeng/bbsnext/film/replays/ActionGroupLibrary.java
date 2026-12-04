package lingfeng.bbsnext.film.replays;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import lingfeng.bbsnext.BBSMod;
import lingfeng.bbsnext.actions.types.ActionClip;
import lingfeng.bbsnext.data.DataStorageUtils;
import lingfeng.bbsnext.data.FormatHeader;
import lingfeng.bbsnext.data.JsonStorage;
import lingfeng.bbsnext.data.types.BaseType;
import lingfeng.bbsnext.utils.clips.Clip;
import lingfeng.bbsnext.utils.clips.Clips;

import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * 动作库：**一个动作 = 一个独立文件**。
 *
 * <p>落盘 {@code <game>/bbs-n/action/<标题>.bsac}（UTF-8 JSON，带 format/version/id 头）。
 * 库里装的是**任意 {@link ActionClip}** —— 动作组（{@link ActionGroup}）只是其中一种，
 * 单个动作（走、攻击、脚本…）同样能存成文件、被拖进任何角色的动作轨。</p>
 *
 * <p>类型还原交给 {@link JsonStorage}（BaseType ↔ JSON，标量带类型标签，来回一圈不丢类型），
 * 序列化仍走项目原有的 {@code IFactory.toData/fromData} 管线，不另造数据格式。</p>
 *
 * <p>内存视图是 {@link Clips}（{@link #get()}），编辑器下拉与拖拽落位的调用方式不变。</p>
 */
public class ActionGroupLibrary
{
    public static final String FORMAT = "bbs-action";
    public static final int VERSION = 1;
    public static final String EXTENSION = ".bsac";

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private static Clips actions;

    public static Clips get()
    {
        if (actions == null)
        {
            loadAll();
        }

        return actions;
    }

    /** 任意动作（含动作组）。 */
    public static ActionClip findAction(String id)
    {
        if (id == null)
        {
            return null;
        }

        for (Clip clip : get().get())
        {
            if (clip instanceof ActionClip action && id.equals(clip.id.get()))
            {
                return action;
            }
        }

        return null;
    }

    /** 只要动作组（旧的调用方用的就是这个）。 */
    public static ActionGroup find(String id)
    {
        ActionClip action = findAction(id);

        return action instanceof ActionGroup group ? group : null;
    }

    /** 写盘（新增或覆盖）。标题改过的话，旧文件名的那个会被清掉，不留孤儿。 */
    public static void addGroup(Clip clip)
    {
        if (!(clip instanceof ActionClip action))
        {
            return;
        }

        Clips list = get();

        if (!list.get().contains(clip))
        {
            list.addClip(clip);
        }

        saveAction(action);
    }

    public static void removeGroup(String id)
    {
        ActionClip action = findAction(id);

        if (action == null)
        {
            return;
        }

        get().remove(action);

        File file = fileOf(action);

        if (file.isFile() && !file.delete())
        {
            BBSMod.LOGGER.warn("[ActionLibrary] 删除动作文件失败: {}", file.getName());
        }
    }

    /* -------- 文件层 -------- */

    public static File getFolder()
    {
        return BBSMod.getActionFolder();
    }

    /** 标题 → 合法文件名（规则与脚本动作导出保持一致）。 */
    public static String fileNameFor(ActionClip action)
    {
        String name = action.title.get();

        if (name == null || name.isEmpty())
        {
            name = action.id.get();
        }

        if (name == null || name.isEmpty())
        {
            name = "action";
        }

        return name.replaceAll("[^\\w\\-一-龥]", "_") + EXTENSION;
    }

    public static File fileOf(ActionClip action)
    {
        return new File(getFolder(), fileNameFor(action));
    }

    public static void saveAction(ActionClip action)
    {
        try
        {
            File folder = getFolder();

            if (!folder.isDirectory() && !folder.mkdirs())
            {
                BBSMod.LOGGER.warn("[ActionLibrary] 无法创建动作目录: {}", folder);
                return;
            }

            JsonObject root = new JsonObject();
            root.addProperty("format", FORMAT);
            root.addProperty("version", VERSION);
            root.addProperty("id", action.id.get());
            root.addProperty("clip", action.getClass().getSimpleName());
            root.add("action", JsonStorage.toJson(BBSMod.getFactoryActionClips().toData(action)));

            File target = fileOf(action);

            removeStaleFiles(target, action.id.get());

            Path tmp = target.toPath().resolveSibling(target.getName() + ".tmp");

            Files.write(tmp, GSON.toJson(root).getBytes(StandardCharsets.UTF_8));
            Files.move(tmp, target.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        }
        catch (Throwable t)
        {
            BBSMod.LOGGER.error("[ActionLibrary] 保存动作失败", t);
        }
    }

    /** 同一个 id 但文件名不同的旧文件（标题被改过）→ 删掉。 */
    private static void removeStaleFiles(File keep, String id)
    {
        if (id == null || id.isEmpty())
        {
            return;
        }

        File[] files = keep == null || keep.getParentFile() == null ? null : keep.getParentFile().listFiles();

        if (files == null)
        {
            return;
        }

        for (File file : files)
        {
            if (!file.isFile() || !file.getName().endsWith(EXTENSION) || file.equals(keep))
            {
                continue;
            }

            try
            {
                JsonObject root = JsonParser.parseString(
                    new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8)).getAsJsonObject();
                JsonElement storedId = root.get("id");

                if (storedId != null && !storedId.isJsonNull() && id.equals(storedId.getAsString()))
                {
                    Files.deleteIfExists(file.toPath());
                }
            }
            catch (Throwable ignored)
            {
                /* 坏文件不动它，读的时候会跳过 */
            }
        }
    }

    /** 扫目录重建内存视图。坏文件只记日志、跳过，不往上抛。 */
    public static void loadAll()
    {
        Clips list = new Clips("actions", BBSMod.getFactoryActionClips());

        File folder = getFolder();
        File[] files = folder.isDirectory() ? folder.listFiles() : null;

        if (files != null)
        {
            for (File file : files)
            {
                if (!file.isFile() || !file.getName().endsWith(EXTENSION))
                {
                    continue;
                }

                ActionClip action = readAction(file);

                if (action != null)
                {
                    list.addClip(action);
                }
            }
        }

        actions = list;

        migrateLegacy();
    }

    private static ActionClip readAction(File file)
    {
        try
        {
            JsonObject root = JsonParser.parseString(
                new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8)).getAsJsonObject();
            FormatHeader.validate(root, FORMAT, VERSION);
            JsonElement data = root.get("action");

            if (data == null)
            {
                return null;
            }

            BaseType parsed = JsonStorage.fromJson(data);

            if (parsed == null || !parsed.isMap())
            {
                return null;
            }

            Clip clip = BBSMod.getFactoryActionClips().fromData(parsed.asMap());

            return clip instanceof ActionClip action ? action : null;
        }
        catch (Throwable t)
        {
            BBSMod.LOGGER.warn("[ActionLibrary] 动作文件读取失败，已跳过: {}", file.getName(), t);

            return null;
        }
    }

    /**
     * 旧版把所有动作组塞在一个 {@code <configDir>/bbs/action_groups.json} 里。
     * 这里拆成独立文件，并把旧文件改名留存（不直接删，万一还有没预料到的东西）。
     */
    private static void migrateLegacy()
    {
        Path legacy = FabricLoader.getInstance().getConfigDir().resolve("bbs").resolve("action_groups.json");

        if (!Files.exists(legacy))
        {
            return;
        }

        try
        {
            Clips old = new Clips("actions", BBSMod.getFactoryActionClips());

            old.fromData(DataStorageUtils.readFromBytes(Files.readAllBytes(legacy)));

            int count = 0;

            for (Clip clip : old.get())
            {
                if (clip instanceof ActionClip action)
                {
                    if (findAction(action.id.get()) == null)
                    {
                        actions.addClip(action);
                    }

                    saveAction(action);
                    count++;
                }
            }

            Files.move(legacy, legacy.resolveSibling("action_groups.json.migrated"),
                StandardCopyOption.REPLACE_EXISTING);

            BBSMod.LOGGER.info("[ActionLibrary] 旧动作库集合已拆成 {} 个独立文件", count);
        }
        catch (Throwable t)
        {
            BBSMod.LOGGER.error("[ActionLibrary] 旧动作库迁移失败（原文件保留）", t);
        }
    }
}
