package lingfeng.bbsnext.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import lingfeng.bbsnext.data.types.BaseType;
import lingfeng.bbsnext.data.types.ByteArrayType;
import lingfeng.bbsnext.data.types.ByteType;
import lingfeng.bbsnext.data.types.DoubleType;
import lingfeng.bbsnext.data.types.FloatType;
import lingfeng.bbsnext.data.types.IntArrayType;
import lingfeng.bbsnext.data.types.IntType;
import lingfeng.bbsnext.data.types.ListType;
import lingfeng.bbsnext.data.types.LongType;
import lingfeng.bbsnext.data.types.MapType;
import lingfeng.bbsnext.data.types.ShortArrayType;
import lingfeng.bbsnext.data.types.ShortType;
import lingfeng.bbsnext.data.types.StringType;

import java.util.Map;

/**
 * BaseType 与 JSON 的互转 —— 给「一个动作一个文件」这类人类可读的独立文件用。
 *
 * <p>为什么不直接把数字写进 JSON：JSON 只有一种 number（double），而 BBS 的数据层有
 * byte / short / int / long / float / double 六种标量。裸写数字后读回来只剩 double，
 * {@code ValueInt} / {@code ValueFloat} 拿到 DoubleType 会拒收 —— 数据静默丢失。
 * 所以标量统一包成带类型标签的对象：</p>
 *
 * <pre>
 *   {"#i": 0}     int        {"#f": 1.5}   float      {"#d": 0.0}   double
 *   {"#b": 1}     byte       {"#s": 0}     short      {"#l": 0}     long
 *   {"#ia": [..]} int[]      {"#sa": [..]} short[]    {"#ba": [..]} byte[]
 * </pre>
 *
 * <p>字符串、对象（{@link MapType}）、列表（{@link ListType}）保持原生 JSON 形态，
 * 于是文件既好读、可手改，来回一圈又不丢类型。</p>
 */
public final class JsonStorage
{
    private JsonStorage() {}

    /* -------- BaseType -> JSON -------- */

    public static JsonElement toJson(BaseType type)
    {
        if (type == null)
        {
            return JsonNull.INSTANCE;
        }

        if (type instanceof MapType map)
        {
            JsonObject out = new JsonObject();

            for (Map.Entry<String, BaseType> entry : map.elements.entrySet())
            {
                out.add(entry.getKey(), toJson(entry.getValue()));
            }

            return out;
        }

        if (type instanceof ListType list)
        {
            JsonArray out = new JsonArray();

            for (BaseType element : list.elements)
            {
                out.add(toJson(element));
            }

            return out;
        }

        if (type instanceof StringType str)
        {
            return new JsonPrimitive(str.value == null ? "" : str.value);
        }

        if (type instanceof IntType value)    { return tagged("i", new JsonPrimitive(value.value)); }
        if (type instanceof LongType value)   { return tagged("l", new JsonPrimitive(value.value)); }
        if (type instanceof ShortType value)  { return tagged("s", new JsonPrimitive(value.value)); }
        if (type instanceof ByteType value)   { return tagged("b", new JsonPrimitive(value.value)); }
        if (type instanceof FloatType value)  { return tagged("f", new JsonPrimitive(value.value)); }
        if (type instanceof DoubleType value) { return tagged("d", new JsonPrimitive(value.value)); }

        if (type instanceof IntArrayType value)
        {
            JsonArray out = new JsonArray();

            if (value.value != null)
            {
                for (int element : value.value)
                {
                    out.add(element);
                }
            }

            return tagged("ia", out);
        }

        if (type instanceof ShortArrayType value)
        {
            JsonArray out = new JsonArray();

            if (value.value != null)
            {
                for (short element : value.value)
                {
                    out.add(element);
                }
            }

            return tagged("sa", out);
        }

        if (type instanceof ByteArrayType value)
        {
            JsonArray out = new JsonArray();

            if (value.value != null)
            {
                for (byte element : value.value)
                {
                    out.add(element);
                }
            }

            return tagged("ba", out);
        }

        return JsonNull.INSTANCE;
    }

    /* -------- JSON -> BaseType -------- */

    public static BaseType fromJson(JsonElement element)
    {
        if (element == null || element.isJsonNull())
        {
            return null;
        }

        if (element.isJsonObject())
        {
            JsonObject object = element.getAsJsonObject();

            /* 单键且键以 # 开头 —— 这是上面写的类型标签形式，不是真正的 Map */
            if (object.size() == 1)
            {
                for (String key : object.keySet())
                {
                    if (key.length() > 1 && key.charAt(0) == '#')
                    {
                        BaseType taggedValue = fromTagged(key.substring(1), object.get(key));

                        if (taggedValue != null)
                        {
                            return taggedValue;
                        }
                    }
                }
            }

            MapType map = new MapType();

            for (Map.Entry<String, JsonElement> entry : object.entrySet())
            {
                BaseType value = fromJson(entry.getValue());

                if (value != null)
                {
                    map.put(entry.getKey(), value);
                }
            }

            return map;
        }

        if (element.isJsonArray())
        {
            ListType list = new ListType();

            for (JsonElement child : element.getAsJsonArray())
            {
                BaseType value = fromJson(child);

                if (value != null)
                {
                    list.add(value);
                }
            }

            return list;
        }

        if (element.isJsonPrimitive())
        {
            return new StringType(element.getAsString());
        }

        return null;
    }

    /* -------- helpers -------- */

    private static JsonObject tagged(String tag, JsonElement value)
    {
        JsonObject out = new JsonObject();

        out.add("#" + tag, value);

        return out;
    }

    private static BaseType fromTagged(String tag, JsonElement value)
    {
        try
        {
            switch (tag)
            {
                case "i": return new IntType(value.getAsInt());
                case "l": return new LongType(value.getAsLong());
                case "s": return new ShortType(value.getAsShort());
                case "b": return new ByteType(value.getAsByte());
                case "f": return new FloatType(value.getAsFloat());
                case "d": return new DoubleType(value.getAsDouble());

                case "ia":
                {
                    JsonArray array = value.getAsJsonArray();
                    int[] out = new int[array.size()];

                    for (int i = 0; i < out.length; i++)
                    {
                        out[i] = array.get(i).getAsInt();
                    }

                    return new IntArrayType(out);
                }

                case "sa":
                {
                    JsonArray array = value.getAsJsonArray();
                    short[] out = new short[array.size()];

                    for (int i = 0; i < out.length; i++)
                    {
                        out[i] = array.get(i).getAsShort();
                    }

                    return new ShortArrayType(out);
                }

                case "ba":
                {
                    JsonArray array = value.getAsJsonArray();
                    byte[] out = new byte[array.size()];

                    for (int i = 0; i < out.length; i++)
                    {
                        out[i] = array.get(i).getAsByte();
                    }

                    return new ByteArrayType(out);
                }

                default: return null;
            }
        }
        catch (Throwable ignored)
        {
            return null;
        }
    }
}
