package lingfeng.bbsnext.actors;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonElement;
import lingfeng.bbsnext.BBSMod;
import lingfeng.bbsnext.data.JsonStorage;
import lingfeng.bbsnext.plugins.PropertyRegistry;
import lingfeng.bbsnext.data.types.BaseType;
import lingfeng.bbsnext.data.types.ByteType;
import lingfeng.bbsnext.data.types.FloatType;
import lingfeng.bbsnext.data.types.IntType;
import lingfeng.bbsnext.data.types.ListType;
import lingfeng.bbsnext.data.types.MapType;
import lingfeng.bbsnext.data.types.StringType;

import java.io.File;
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
                    list.add(ModuleDefinition.read(file));
                }
                catch (Throwable e)
                {
                    BBSMod.LOGGER.warn("[ModuleRegistry] 模块文件读取失败，已跳过: {}", file.getName(), e);
                }
            }
        }

        cache = list;

        /* 模块自描述的参数必须自动进检视面板。此前只靠 PluginAPI.defineModule 注册，
         * 磁盘 .bsm 加载时漏注册 → 面板看不到模块可调项。此处统一重建模块 spec。 */
        registerSpecs();
    }

    /**
     * 把所有已加载模块的参数声明转成检视面板规格，注册进 {@link PropertyRegistry}。
     * 先清旧模块 spec 再重建，避免卸载/改名后残留；脚本直接注册的属性（无 module 字段）保留。
     */
    public static void registerSpecs()
    {
        PropertyRegistry.removeAllModules();

        for (ModuleDefinition def : getAll())
        {
            for (ModuleDefinition.ModuleValue v : def.values)
            {
                if (v.key == null || v.key.isEmpty())
                {
                    continue;
                }

                JsonObject p = new JsonObject();
                p.addProperty("key", v.key);
                p.addProperty("label", v.label == null || v.label.isEmpty() ? v.key : v.label);
                p.addProperty("type", v.type == null ? "float" : v.type);
                p.addProperty("module", def.id);
                p.addProperty("keyframeable", v.keyframeable);
                p.addProperty("min", v.min);
                p.addProperty("max", v.max);

                String group = (v.group == null || v.group.isEmpty()) ? def.name : v.group;
                if (group != null && !group.isEmpty()) p.addProperty("group", group);
                if (v.description != null && !v.description.isEmpty()) p.addProperty("description", v.description);

                if (v.def != null) p.add("default", v.def);
                if (!v.options.isEmpty())
                {
                    JsonArray opts = new JsonArray();
                    for (JsonElement o : v.options) opts.add(o);
                    p.add("options", opts);
                }

                PropertyRegistry.register(p);
            }
        }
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

            /* .bsm 的物理格式是 zip（module.json），写入必须与 read 端一致。
             * 旧实现在这写纯 JSON，而 reload 用 ZipFile 读 → 保存即坏，此处修正。 */
            def.writeToZip(tmp.toFile());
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
                ModuleDefinition existing = ModuleDefinition.read(file);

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
