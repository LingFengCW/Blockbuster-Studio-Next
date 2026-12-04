package lingfeng.bbsnext.film.replays;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 动作组状态机定义：把"顺序片段"升级为"可读前态、可决策、可定义转换"的状态机。
 *
 * <p>每个状态对应组内的一个子动作（按 clip id 关联）。状态可读前一个动作的完整信息、
 * 写自定义变量供后续动作读取，并用 transitionOut 决定下一个动作和混合权重。
 * 存成 JSON（ValueString），与节点图 kind=transition 共用同一份数据。</p>
 */
public class StateMachineDef
{
    private static final Gson GSON = new Gson();

    /** 一个状态（= 组内一个子动作）。 */
    public static class State
    {
        public String clipId = "";
        public String name = "";
        /** 进入条件脚本，返回 true/false；空 = 无条件。 */
        public String entryConditions = "";
        /** 退出条件脚本，返回 true/false；空 = 由 duration 决定。 */
        public String exitConditions = "";
        /** 进入时执行，可写 vars。 */
        public String onEnter = "";
        /** 退出时执行，可写 vars。 */
        public String onExit = "";
        /** 状态自定义变量：key → 数值，跨状态可读。 */
        public final Map<String, Float> vars = new LinkedHashMap<>();
        /** 转出规则列表。 */
        public final List<Transition> transitionOut = new ArrayList<>();
    }

    /** 一条转出规则：when 为真时转到 to，blend 为混合权重（0..1）。 */
    public static class Transition
    {
        public String to = "";
        public String when = "";
        public float blend = 1F;
    }

    public String initialState = "";
    public final List<State> states = new ArrayList<>();

    public State find(String clipId)
    {
        if (clipId == null) return null;
        for (State s : states)
        {
            if (clipId.equals(s.clipId)) return s;
        }
        return null;
    }

    public JsonObject toJson()
    {
        JsonObject o = new JsonObject();
        o.addProperty("initialState", this.initialState == null ? "" : this.initialState);
        JsonArray arr = new JsonArray();
        for (State s : states)
        {
            JsonObject so = new JsonObject();
            so.addProperty("clipId", s.clipId); so.addProperty("name", s.name);
            so.addProperty("entryConditions", s.entryConditions);
            so.addProperty("exitConditions", s.exitConditions);
            so.addProperty("onEnter", s.onEnter); so.addProperty("onExit", s.onExit);
            JsonObject vars = new JsonObject();
            for (Map.Entry<String, Float> e : s.vars.entrySet()) vars.addProperty(e.getKey(), e.getValue());
            so.add("vars", vars);
            JsonArray ts = new JsonArray();
            for (Transition t : s.transitionOut)
            {
                JsonObject to = new JsonObject();
                to.addProperty("to", t.to); to.addProperty("when", t.when); to.addProperty("blend", t.blend);
                ts.add(to);
            }
            so.add("transitionOut", ts);
            arr.add(so);
        }
        o.add("states", arr);
        return o;
    }

    /** 解析失败返回空定义（不抛），与项目"坏数据不炸整帧"一致。 */
    public static StateMachineDef fromJson(String json)
    {
        StateMachineDef d = new StateMachineDef();
        if (json == null || json.isBlank()) return d;
        try
        {
            JsonObject o = GSON.fromJson(json, JsonObject.class);
            if (o == null) return d;
            if (o.has("initialState")) d.initialState = o.get("initialState").getAsString();
            if (o.has("states") && o.get("states").isJsonArray())
            {
                for (com.google.gson.JsonElement e : o.getAsJsonArray("states"))
                {
                    if (!e.isJsonObject()) continue;
                    JsonObject so = e.getAsJsonObject();
                    State s = new State();
                    s.clipId = str(so, "clipId"); s.name = str(so, "name");
                    s.entryConditions = str(so, "entryConditions");
                    s.exitConditions = str(so, "exitConditions");
                    s.onEnter = str(so, "onEnter"); s.onExit = str(so, "onExit");
                    if (so.has("vars") && so.get("vars").isJsonObject())
                    {
                        for (Map.Entry<String, com.google.gson.JsonElement> ve : so.getAsJsonObject("vars").entrySet())
                        {
                            if (ve.getValue().isJsonPrimitive() && ve.getValue().getAsJsonPrimitive().isNumber())
                            {
                                s.vars.put(ve.getKey(), ve.getValue().getAsFloat());
                            }
                        }
                    }
                    if (so.has("transitionOut") && so.get("transitionOut").isJsonArray())
                    {
                        for (com.google.gson.JsonElement te : so.getAsJsonArray("transitionOut"))
                        {
                            if (!te.isJsonObject()) continue;
                            JsonObject to = te.getAsJsonObject();
                            Transition t = new Transition();
                            t.to = str(to, "to"); t.when = str(to, "when");
                            t.blend = to.has("blend") && to.get("blend").isJsonPrimitive()
                                ? to.get("blend").getAsFloat() : 1F;
                            s.transitionOut.add(t);
                        }
                    }
                    d.states.add(s);
                }
            }
        }
        catch (Throwable t)
        {
            return new StateMachineDef();
        }
        return d;
    }

    private static String str(JsonObject o, String k)
    {
        return o.has(k) && o.get(k).isJsonPrimitive() ? o.get(k).getAsString() : "";
    }
}
