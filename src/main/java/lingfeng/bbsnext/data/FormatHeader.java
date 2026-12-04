package lingfeng.bbsnext.data;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/**
 * 自定义格式的头部校验（format + version）。
 *
 * <p>项目里四类定义文件（.bsa/.bsi/.bsac/.bsm）历史上都写了 {@code format}/{@code version}
 * 两个键，却没有任何一个读取端真正校验过——字段改名/结构升级时会静默读成默认值，
 * 数据丢失且无日志。本类把校验收敛到一个入口：</p>
 * <ul>
 *   <li><b>无头文件放行</b>：v1 之前的老文件没有这两个键，按当前版本读（兼容存量）；</li>
 *   <li><b>format 不符拒绝</b>：拿别的文件改后缀冒充，直接抛异常，由各 Library 的
 *       {@code catch(Throwable)} 记日志跳过；</li>
 *   <li><b>version 越界拒绝</b>：高于本版本能读的上限（未来格式）或低于 1，同样拒绝，
 *       避免用旧解析器硬读新文件造成字段错配。</li>
 * </ul>
 *
 * <p>抛异常而不是返回 boolean：调用方（XxxLibrary.reload）本来就统一 catch(Throwable)
 * 跳过坏文件，这里沿用同一条容错路径，不引入第二套错误处理。</p>
 */
public final class FormatHeader
{
    private FormatHeader() {}

    /**
     * 校验根对象的 format/version。
     *
     * @param root          定义文件的根 JsonObject
     * @param expectedFormat 该格式声明的 FORMAT 常量
     * @param maxVersion     本解析器能读懂的最高版本号
     * @throws IllegalStateException format 不符或 version 越界
     */
    public static void validate(JsonObject root, String expectedFormat, int maxVersion)
    {
        if (root == null)
        {
            throw new IllegalStateException("格式头校验失败：根对象为空");
        }

        JsonElement formatEl = root.get("format");
        JsonElement versionEl = root.get("version");

        /* 老文件没有头部 → v1 语义，放行。只在新文件里做严格校验。 */
        if (formatEl == null && versionEl == null)
        {
            return;
        }

        if (formatEl != null && !formatEl.isJsonNull())
        {
            String actual = formatEl.getAsString();
            if (!expectedFormat.equals(actual))
            {
                throw new IllegalStateException("格式不符：期望 " + expectedFormat + "，实得 " + actual);
            }
        }

        if (versionEl != null && !versionEl.isJsonNull())
        {
            int version;

            try
            {
                version = versionEl.getAsInt();
            }
            catch (RuntimeException e)
            {
                throw new IllegalStateException("version 不是整数: " + versionEl, e);
            }

            if (version < 1 || version > maxVersion)
            {
                throw new IllegalStateException("版本不支持：" + expectedFormat + " v" + version
                    + "，本解析器最高支持 v" + maxVersion);
            }
        }
    }
}
