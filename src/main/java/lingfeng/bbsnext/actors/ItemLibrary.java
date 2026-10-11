package lingfeng.bbsnext.actors;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import lingfeng.bbsnext.BBSMod;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * 自定义物品库：扫 {@code <game>/bbs-n/actthing/*.bsi}，一个物品一个文件。
 *
 * <p>与 {@link ActorLibrary} 同一套规则：原子写、坏文件跳过、改过名字就清掉旧文件。</p>
 */
public class ItemLibrary
{
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private static List<ItemDefinition> cache;

    public static List<ItemDefinition> getAll()
    {
        if (cache == null)
        {
            reload();
        }

        return cache;
    }

    public static void reload()
    {
        List<ItemDefinition> list = new ArrayList<>();
        File folder = BBSMod.getActThingFolder();
        File[] files = folder.isDirectory() ? folder.listFiles() : null;

        if (files != null)
        {
            for (File file : files)
            {
                if (!file.isFile() || !file.getName().endsWith(ItemDefinition.EXTENSION))
                {
                    continue;
                }

                ItemDefinition def = read(file);

                if (def != null)
                {
                    list.add(def);
                }
            }
        }

        cache = list;
    }

    public static ItemDefinition find(String id)
    {
        if (id == null || id.isEmpty())
        {
            return null;
        }

        for (ItemDefinition def : getAll())
        {
            if (id.equals(def.id))
            {
                return def;
            }
        }

        return null;
    }

    public static String fileNameFor(ItemDefinition def)
    {
        String name = def.name;

        if (name == null || name.isEmpty())
        {
            name = def.id;
        }

        if (name == null || name.isEmpty())
        {
            name = "item";
        }

        return name.replaceAll("[^\\w\\-一-龥]", "_") + ItemDefinition.EXTENSION;
    }

    public static File fileOf(ItemDefinition def)
    {
        return new File(BBSMod.getActThingFolder(), fileNameFor(def));
    }

    public static void save(ItemDefinition def)
    {
        if (def == null)
        {
            return;
        }

        def.ensureId();

        try
        {
            File folder = BBSMod.getActThingFolder();

            if (!folder.isDirectory() && !folder.mkdirs())
            {
                BBSMod.LOGGER.warn("[ItemLibrary] 无法创建物品目录: {}", folder);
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
            BBSMod.LOGGER.error("[ItemLibrary] 保存物品失败", t);
        }
    }

    public static void remove(String id)
    {
        ItemDefinition def = find(id);

        if (def == null)
        {
            return;
        }

        File file = fileOf(def);

        if (file.isFile() && !file.delete())
        {
            BBSMod.LOGGER.warn("[ItemLibrary] 删除物品文件失败: {}", file.getName());
        }

        if (cache != null)
        {
            cache.removeIf(existing -> existing.id != null && existing.id.equals(id));
        }
    }

    private static ItemDefinition read(File file)
    {
        try
        {
            JsonObject root = JsonParser.parseString(
                new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8)).getAsJsonObject();

            return ItemDefinition.fromJson(root);
        }
        catch (Throwable t)
        {
            BBSMod.LOGGER.warn("[ItemLibrary] 物品文件读取失败，已跳过: {}", file.getName(), t);

            return null;
        }
    }

    private static void removeStaleFiles(ItemDefinition def)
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
            if (!file.isFile() || !file.getName().endsWith(ItemDefinition.EXTENSION) || file.equals(keep))
            {
                continue;
            }

            try
            {
                JsonObject root = JsonParser.parseString(
                    new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8)).getAsJsonObject();
                ItemDefinition existing = ItemDefinition.fromJson(root);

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
