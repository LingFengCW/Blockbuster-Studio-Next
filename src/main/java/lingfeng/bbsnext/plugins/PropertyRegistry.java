package lingfeng.bbsnext.plugins;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;

/**
 * 属性注册表（规范 §3.6）。检视面板<b>不从代码写死属性列表</b>，而是从本注册表渲染。
 *
 * <p>每一项规格（spec）至少含 {@code key} / {@code label} / {@code type} / {@code keyframeable}，
 * 可选 {@code group} / {@code default} / {@code min} / {@code max}。注册表被检视面板、时间轴、
 * 模块值三处共用同一份元数据（规范 §1.4「不搞三分天下」）。</p>
 *
 * <p>核心代码零改动即可获得新的可关键帧属性：社区模块 / 脚本通过
 * {@link PluginAPI#registerProperty(Object)} 注入新 spec。以 {@code key} 去重，
 * 重复注册视为更新。</p>
 */
public final class PropertyRegistry
{
    private static final List<JsonObject> REGISTRY = new ArrayList<>();

    private PropertyRegistry() {}

    /** 注册（或更新）一项属性。spec 必须含 key，否则忽略。 */
    public static void register(JsonObject spec)
    {
        if (spec == null || !spec.has("key"))
        {
            return;
        }

        String key = spec.get("key").getAsString();

        for (int i = 0; i < REGISTRY.size(); i++)
        {
            JsonObject existing = REGISTRY.get(i);

            if (existing.has("key") && key.equals(existing.get("key").getAsString()))
            {
                REGISTRY.set(i, spec);
                return;
            }
        }

        REGISTRY.add(spec);
    }

    /** 取全部已注册属性（只读视图）。 */
    public static List<JsonObject> all()
    {
        return new ArrayList<>(REGISTRY);
    }

    /** 清掉某个模块注册的全部 spec（模块重载/卸载时调用，避免残留）。 */
    public static void removeByModule(String moduleId)
    {
        if (moduleId == null || moduleId.isEmpty())
        {
            return;
        }

        REGISTRY.removeIf(spec -> spec.has("module") && moduleId.equals(spec.get("module").getAsString()));
    }

    /** 清掉所有来自模块文件的 spec，保留脚本直接注册的属性（无 module 字段）。 */
    public static void removeAllModules()
    {
        REGISTRY.removeIf(spec -> spec.has("module"));
    }

    /** 按 key 取一项属性的规格（找不到返回 null）。setActorProp 据此知道该写进哪个 module 命名空间。 */
    public static JsonObject specForKey(String key)
    {
        if (key == null || key.isEmpty())
        {
            return null;
        }

        for (JsonObject spec : REGISTRY)
        {
            if (spec.has("key") && key.equals(spec.get("key").getAsString()))
            {
                return spec;
            }
        }

        return null;
    }

    /** 序列化成 JSON 数组字符串，推给编辑器 JS 渲染检视面板用。 */
    public static String toJson()
    {
        JsonArray arr = new JsonArray();

        for (JsonObject spec : REGISTRY)
        {
            arr.add(spec);
        }

        return arr.toString();
    }
}
