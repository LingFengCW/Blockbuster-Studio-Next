package lingfeng.bbsnext.actors;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import lingfeng.bbsnext.BBSMod;
import lingfeng.bbsnext.data.JsonStorage;
import lingfeng.bbsnext.data.types.BaseType;
import lingfeng.bbsnext.data.types.ByteType;
import lingfeng.bbsnext.data.types.FloatType;
import lingfeng.bbsnext.data.types.IntType;
import lingfeng.bbsnext.data.types.ListType;
import lingfeng.bbsnext.data.types.MapType;
import lingfeng.bbsnext.data.types.StringType;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * 模块库：扫 {@code <game>/bbs-n/mod/*.bsm}，一个模块一个文件。
 *
 * <p>模块是挂在角色身上的「能力包」（规范 §4）。角色只持有模块绝对 ID 列表
 * （{@link ActorDefinition#modules}），运行期由 {@link #resolveInto(ActorDefinition)}
 * 把模块自带的类型化值（{@link ModuleDefinition.ModuleValue}）合并进角色 config 的
 * {@code module.<id>.<key>} 命名空间 —— 下游 {@code ModelInstance.applyConfig} 自动可见，
 * 无需改动大量调用点。</p>
 *
 * <p>写入是原子的（临时文件 + ATOMIC_MOVE），坏文件只记日志跳过。目录约定与
 * {@code getActFolder} 并列（{@code bbs-n/mod}），由插件启动时自动创建。</p>
 */
public class ModuleRegistry
{
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private static List<ModuleDefinition> cache;

    public static List<ModuleDefinition> getAll()
    {
        if (cache == null)
        {
            reload();
        }

        return cache;
    }

    public static void reload()
    {
        List<ModuleDefinition> list = new ArrayList<>();
        File folder = BBSMod.getModuleFolder();

        if (!folder.isDirectory())
        {
            folder.mkdirs();
        }

        File[] files = folder.isDirectory() ? folder.listFiles() : null;

        if (files != null)
        {
            for (File file : files)
            {
                if (!file.isFile() || !file.getName().endsWith(ModuleDefinition.EXTENSION))
                {
                    continue;
                }

                try
                {
                    list.add(ModuleDefinition.readFromZip(file));
                }
                catch (IOException e)
                {
                    BBSMod.LOGGER.warn("[ModuleRegistry] 模块文件读取失败，已跳过: {}", file.getName(), e);
                }
            }
        }

        cache = list;
    }

    public static ModuleDefinition find(String id)
    {
        if (id == null || id.isEmpty())
        {
            return null;
        }

        for (ModuleDefinition def : getAll())
        {
            if (id.equals(def.id))
            {
                return def;
            }
        }

        return null;
    }

    public static String fileNameFor(ModuleDefinition def)
    {
        String name = def.name;

        if (name == null || name.isEmpty())
        {
            name = def.id;
        }

        if (name == null || name.isEmpty())
        {
            name = "module";
        }

        return name.replaceAll("[^\\w\\-一-龥]", "_") + ModuleDefinition.EXTENSION;
    }

    public static File fileOf(ModuleDefinition def)
    {
        return new File(BBSMod.getModuleFolder(), fileNameFor(def));
    }

    /** 写盘（新增或覆盖）。改过名字的旧文件名会被清掉。 */
    public static void save(ModuleDefinition def)
    {
        if (def == null)
        {
            return;
        }

        def.ensureId();

        try
        {
            File folder = BBSMod.getModuleFolder();

            if (!folder.isDirectory() && !folder.mkdirs())
            {
                BBSMod.LOGGER.warn("[ModuleRegistry] 无法创建模块目录: {}", folder);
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
            BBSMod.LOGGER.error("[ModuleRegistry] 保存模块失败", t);
        }
    }

    public static void remove(String id)
    {
        ModuleDefinition def = find(id);

        if (def == null)
        {
            return;
        }

        File file = fileOf(def);

        if (file.isFile() && !file.delete())
        {
            BBSMod.LOGGER.warn("[ModuleRegistry] 删除模块文件失败: {}", file.getName());
        }

        if (cache != null)
        {
            cache.removeIf(existing -> existing.id != null && existing.id.equals(id));
        }
    }

    /**
     * 把角色引用的所有模块的值合并进角色 config 的 {@code module.<id>.<key>} 命名空间。
     *
     * <p>只「播种」缺失项、绝不覆盖已存在的项 —— 这样角色在检视面板/关键帧里改过的
     * 值（已持久化进 config）不会被模块默认值冲掉。卸载模块（detach）时调用方负责
     * 清掉对应命名空间，这里只管补种。</p>
     */
    public static void resolveInto(ActorDefinition def)
    {
        if (def == null || def.modules == null || def.modules.isEmpty())
        {
            return;
        }

        MapType moduleBag = def.config.getMap("module");
        boolean mutated = false;

        for (String mid : def.modules)
        {
            ModuleDefinition mod = find(mid);

            if (mod == null)
            {
                continue;
            }

            MapType modMap = moduleBag.getMap(mid);
            boolean modMutated = false;

            for (ModuleDefinition.ModuleValue v : mod.values)
            {
                if (v.key == null || v.key.isEmpty())
                {
                    continue;
                }

                if (!modMap.has(v.key))
                {
                    BaseType value = v.def != null
                        ? JsonStorage.fromJson(v.def)
                        : typeDefault(v.type);

                    if (value != null)
                    {
                        modMap.put(v.key, value);
                        modMutated = true;
                    }
                }
            }

            if (modMutated)
            {
                moduleBag.put(mid, modMap);
                mutated = true;
            }
        }

        if (mutated)
        {
            def.config.put("module", moduleBag);
        }
    }

    /** 类型默认值（当模块值没给 default 时）：照规范 §4.4 的类型映射。 */
    private static BaseType typeDefault(String type)
    {
        if (type == null)
        {
            return new FloatType(0F);
        }

        switch (type)
        {
            case "int":
                return new IntType(0);
            case "bool":
                return new ByteType((byte) 0);
            case "color":
            case "string":
            case "enum":
                return new StringType("");
            case "vec3":
            {
                ListType list = new ListType();
                list.add(new FloatType(0F));
                list.add(new FloatType(0F));
                list.add(new FloatType(0F));
                return list;
            }
            default:
                return new FloatType(0F);
        }
    }

    /** 同一个 id 但文件名不同的旧文件（改过名字）→ 删掉，不留孤儿。 */
    private static void removeStaleFiles(ModuleDefinition def)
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
            if (!file.isFile() || !file.getName().endsWith(ModuleDefinition.EXTENSION) || file.equals(keep))
            {
                continue;
            }

            try
            {
                ModuleDefinition existing = ModuleDefinition.readFromZip(file);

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
