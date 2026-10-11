package lingfeng.bbsnext.ids;

import java.util.UUID;

/**
 * 绝对 ID —— 跨工程、跨机器都可稳定引用的资源标识。
 *
 * <p>格式 {@code bbsn:&lt;type&gt;:&lt;uuid32&gt;}，例如 {@code bbsn:actor:7f3a9c2e...}。
 * 它<b>不是</b>数组下标、<b>不是</b>文件路径、也<b>不是</b>用户随手改得动的显示名 ——
 * 创建资源时一次性生成、写进落盘文件，之后一切引用（动作绑角色、作品包导出导入）
 * 都用它，所以重命名显示名不会影响任何引用。</p>
 *
 * <p>四类资源统一用这一套：角色 / 模型 / 物品在这里生成；动作沿用
 * {@code Clip.id}（同样是生成而非手填的稳定 id，格式由 Clip 自己定）。</p>
 */
public final class AbsoluteId
{
    public static final String PREFIX = "bbsn";

    private AbsoluteId() {}

    /** 生成一个指定类型的绝对 ID。type 只允许字母数字下划线，其它字符会被替换。 */
    public static String generate(String type)
    {
        String t = sanitize(type);
        String uuid = UUID.randomUUID().toString().replace("-", "");

        return PREFIX + ":" + t + ":" + uuid;
    }

    /** 取类型段；不是合法绝对 ID 时返回空串。 */
    public static String typeOf(String id)
    {
        if (!isValid(id))
        {
            return "";
        }

        return id.split(":", 3)[1];
    }

    /** 取 UUID 段（不含类型）；不是合法绝对 ID 时原样返回。 */
    public static String raw(String id)
    {
        if (!isValid(id))
        {
            return id == null ? "" : id;
        }

        return id.split(":", 3)[2];
    }

    /** 是否合法（前缀对、type 非空、uuid 是 32 位 hex）。 */
    public static boolean isValid(String id)
    {
        if (id == null)
        {
            return false;
        }

        String[] parts = id.split(":", 3);

        return parts.length == 3
            && PREFIX.equals(parts[0])
            && !parts[1].isEmpty()
            && parts[2].matches("[0-9a-fA-F]{32}");
    }

    private static String sanitize(String type)
    {
        if (type == null || type.isEmpty())
        {
            return "asset";
        }

        String clean = type.replaceAll("[^\\w]", "_");

        return clean.isEmpty() ? "asset" : clean;
    }
}
