package lingfeng.bbsnext.actors;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * 动作的绑定声明 —— 一个动作能绑到「哪些角色 / 哪些部位」。
 *
 * <p>三种模式（对应「绑定在所有 / 部分……声明哪、或者排斥」）：</p>
 * <ul>
 *   <li>{@link Mode#ALL}       —— 全部角色 / 全部部位都能绑（默认）。</li>
 *   <li>{@link Mode#WHITELIST} —— 只绑到 {@code actorIds} / {@code partIds} 里声明的。</li>
 *   <li>{@link Mode#BLACKLIST} —— 绑到除 {@code actorIds} / {@code partIds} 声明之外的。</li>
 * </ul>
 *
 * <p>落盘形态是 {@link lingfeng.bbsnext.film.replays.ActionGroup} 上的
 * {@code bindSpec} 字段（一个 JSON 字符串，走 {@code ValueString}，随动作一起序列化）。
 * 本类负责把它在「内存结构」和「JSON」之间转换，并提供唯一的校验入口
 * {@link #allows(ActorDefinition)} / {@link #allowsPart(String)}。</p>
 */
public class ActionBinding
{
    /** 动作绑定字段在 ActionGroup 上的 key（ValueString 的 id）。 */
    public static final String FIELD = "bindSpec";

    public enum Mode
    {
        ALL, WHITELIST, BLACKLIST
    }

    public static final String MODE_ALL = "all";
    public static final String MODE_WHITELIST = "whitelist";
    public static final String MODE_BLACKLIST = "blacklist";

    public Mode mode = Mode.ALL;
    /** 角色绝对 ID 集合（白 / 黑名单用）。 */
    public final Set<String> actorIds = new LinkedHashSet<>();
    /** 部位（骨骼）ID 集合（白 / 黑名单用）。 */
    public final Set<String> partIds = new LinkedHashSet<>();

    /** 校验入口（一）：给定角色，该动作能否绑上去。 */
    public boolean allows(ActorDefinition actor)
    {
        if (actor == null)
        {
            return false;
        }

        return allowsId(actor.id, this.actorIds);
    }

    /** 校验入口（二）：给定部位 ID，该动作能否绑到这个部位。 */
    public boolean allowsPart(String partId)
    {
        if (partId == null)
        {
            return false;
        }

        return allowsId(partId, this.partIds);
    }

    /** 整体判断：角色 + 部位都通过才算能绑（部位可空 = 只看角色）。 */
    public boolean allows(ActorDefinition actor, String partId)
    {
        return allows(actor) && (partId == null || allowsPart(partId));
    }

    private boolean allowsId(String id, Set<String> list)
    {
        switch (this.mode)
        {
            case ALL:
                return true;
            case WHITELIST:
                return list.contains(id);
            case BLACKLIST:
                return !list.contains(id);
            default:
                return true;
        }
    }

    public JsonObject toJson()
    {
        JsonObject root = new JsonObject();

        root.addProperty("mode", name(this.mode));
        root.add("actors", toArray(this.actorIds));
        root.add("parts", toArray(this.partIds));

        return root;
    }

    public String toJsonString()
    {
        return toJson().toString();
    }

    /** 从 ActionGroup.bindSpec 的 JSON 字符串还原；空 / 非法 → 默认 ALL。 */
    public static ActionBinding parse(String json)
    {
        if (json == null || json.trim().isEmpty())
        {
            return new ActionBinding();
        }

        try
        {
            return fromJson(JsonParser.parseString(json.trim()).getAsJsonObject());
        }
        catch (Throwable t)
        {
            return new ActionBinding();
        }
    }

    public static ActionBinding fromJson(JsonObject root)
    {
        ActionBinding b = new ActionBinding();

        if (root == null)
        {
            return b;
        }

        b.mode = mode(root.has("mode") ? root.get("mode").getAsString() : MODE_ALL);
        b.actorIds.addAll(fromArray(root.get("actors")));
        b.partIds.addAll(fromArray(root.get("parts")));

        return b;
    }

    private static Mode mode(String s)
    {
        if (MODE_WHITELIST.equals(s))
        {
            return Mode.WHITELIST;
        }

        if (MODE_BLACKLIST.equals(s))
        {
            return Mode.BLACKLIST;
        }

        return Mode.ALL;
    }

    private static String name(Mode m)
    {
        switch (m)
        {
            case WHITELIST:
                return MODE_WHITELIST;
            case BLACKLIST:
                return MODE_BLACKLIST;
            default:
                return MODE_ALL;
        }
    }

    private static JsonArray toArray(Set<String> set)
    {
        JsonArray arr = new JsonArray();

        for (String s : set)
        {
            arr.add(s);
        }

        return arr;
    }

    private static Set<String> fromArray(JsonElement el)
    {
        Set<String> set = new LinkedHashSet<>();

        if (el != null && el.isJsonArray())
        {
            for (JsonElement e : el.getAsJsonArray())
            {
                if (e != null && !e.isJsonNull())
                {
                    set.add(e.getAsString());
                }
            }
        }

        return set;
    }
}
