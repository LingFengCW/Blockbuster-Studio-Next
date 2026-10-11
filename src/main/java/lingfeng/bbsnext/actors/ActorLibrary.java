package lingfeng.bbsnext.actors;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import lingfeng.bbsnext.BBSMod;
import lingfeng.bbsnext.actors.ModuleRegistry;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * 角色库：扫 {@code <game>/bbs-n/act/*.bsa}，一个角色一个文件。
 *
 * <p>写入是原子的（临时文件 + ATOMIC_MOVE），坏文件只记日志跳过，绝不往上抛。
 * 目录由插件启动时创建（见 BBSModClient 的 create-folders 段）。</p>
 */
public class ActorLibrary
{
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private static List<ActorDefinition> cache;

    public static List<ActorDefinition> getAll()
    {
        if (cache == null)
        {
            reload();
        }

        return cache;
    }

    public static void reload()
    {
        List<ActorDefinition> list = new ArrayList<>();
        File folder = BBSMod.getActFolder();
        File[] files = folder.isDirectory() ? folder.listFiles() : null;

        if (files != null)
        {
            for (File file : files)
            {
                if (!file.isFile() || !file.getName().endsWith(ActorDefinition.EXTENSION))
                {
                    continue;
                }

                ActorDefinition def = read(file);

                if (def != null)
                {
                    list.add(def);
                }
            }
        }

        cache = list;
    }

    public static ActorDefinition find(String id)
    {
        if (id == null || id.isEmpty())
        {
            return null;
        }

        for (ActorDefinition def : getAll())
        {
            if (id.equals(def.id))
            {
                return def;
            }
        }

        return null;
    }

    public static String fileNameFor(ActorDefinition def)
    {
        String name = def.name;

        if (name == null || name.isEmpty())
        {
            name = def.id;
        }

        if (name == null || name.isEmpty())
        {
            name = "actor";
        }

        return name.replaceAll("[^\\w\\-一-龥]", "_") + ActorDefinition.EXTENSION;
    }

    public static File fileOf(ActorDefinition def)
    {
        return new File(BBSMod.getActFolder(), fileNameFor(def));
    }

    /** 写盘（新增或覆盖）。改过名字的话，旧文件名的那个会被清掉。 */
    public static void save(ActorDefinition def)
    {
        if (def == null)
        {
            return;
        }

        def.ensureId();

        try
        {
            File folder = BBSMod.getActFolder();

            if (!folder.isDirectory() && !folder.mkdirs())
            {
                BBSMod.LOGGER.warn("[ActorLibrary] 无法创建角色目录: {}", folder);
                return;
            }

            removeStaleFiles(def);

            File target = fileOf(def);
            Path tmp = target.toPath().resolveSibling(target.getName() + ".tmp");

            Files.write(tmp, GSON.toJson(def.toJson()).getBytes(StandardCharsets.UTF_8));
            Files.move(tmp, target.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);

            if (cache != null)
            {
                cache.removeIf(existing -> existing.id != null && existing.id.equals(def.id));

                if (!cache.contains(def))
                {
                    cache.add(def);
                }
            }
        }
        catch (Throwable t)
        {
            BBSMod.LOGGER.error("[ActorLibrary] 保存角色失败", t);
        }
    }

    public static void remove(String id)
    {
        ActorDefinition def = find(id);

        if (def == null)
        {
            return;
        }

        File file = fileOf(def);

        if (file.isFile() && !file.delete())
        {
            BBSMod.LOGGER.warn("[ActorLibrary] 删除角色文件失败: {}", file.getName());
        }

        if (cache != null)
        {
            cache.removeIf(existing -> existing.id != null && existing.id.equals(id));
        }
    }

    private static ActorDefinition read(File file)
    {
        try
        {
            JsonObject root = JsonParser.parseString(
                new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8)).getAsJsonObject();

            ActorDefinition def = ActorDefinition.fromJson(root);

            /* 运行期合并：把角色引用的模块值注入 config 的 module.<id>.<key> 命名空间，
             * 下游 ModelInstance.applyConfig / 检视面板 / 关键帧都自动可见。 */
            ModuleRegistry.resolveInto(def);

            return def;
        }
        catch (Throwable t)
        {
            BBSMod.LOGGER.warn("[ActorLibrary] 角色文件读取失败，已跳过: {}", file.getName(), t);

            return null;
        }
    }

    /** 同一个 id 但文件名不同的旧文件（改过名字）→ 删掉，不留孤儿。 */
    private static void removeStaleFiles(ActorDefinition def)
    {
        if (def.id == null || def.id.isEmpty())
        {
            return;
        }

        File keep = fileOf(def);
        File[] files = keep.getParentFile() == null ? null : keep.getParentFile().listFiles();

        if (files == null)
        {
            return;
        }

        for (File file : files)
        {
            if (!file.isFile() || !file.getName().endsWith(ActorDefinition.EXTENSION) || file.equals(keep))
            {
                continue;
            }

            try
            {
                JsonObject root = JsonParser.parseString(
                    new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8)).getAsJsonObject();
                ActorDefinition existing = ActorDefinition.fromJson(root);

                if (def.id.equals(existing.id))
                {
                    Files.deleteIfExists(file.toPath());
                }
            }
            catch (Throwable ignored)
            {
                /* 坏文件不动 */
            }
        }
    }
}
