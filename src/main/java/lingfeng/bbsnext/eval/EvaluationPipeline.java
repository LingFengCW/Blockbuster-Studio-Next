package lingfeng.bbsnext.eval;

import lingfeng.bbsnext.BBSMod;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * 五步求值管线：收集候选 → 各片段求值 → 应用修饰器 → 按优先级合成 → 输出 FrameState。
 *
 * <p>这是"一切皆求值器"的执行核心，也是确定性的关键：求值顺序固定（优先级 +
 * 稳定序号），不依赖 HashMap 遍历顺序；脚本的随机来自 EvalContext.rand(seed)，
 * 不读系统随机。同一 (tick, 图) 在任何机器都得到同样的 FrameState。</p>
 */
public class EvaluationPipeline
{
    /** 一个候选：求值器 + 它的轨道上下文（优先级、区间、修饰器）。 */
    public static class Candidate
    {
        public Evaluator evaluator;
        public int priority;
        public int order;
        public int startTick;
        public int endTick;
        public final List<Modifier> modifiers = new ArrayList<>();
        public final Map<String, Float> params = new java.util.LinkedHashMap<>();

        public Candidate(Evaluator evaluator, int priority, int order)
        {
            this.evaluator = evaluator;
            this.priority = priority;
            this.order = order;
        }
    }

    /**
     * 在给定 tick 求值全部候选，产出该帧状态。
     *
     * @param tick      绝对帧
     * @param duration  作品总长
     * @param candidates 候选列表（调用方已按"当前 tick 命中"粗筛，这里仍按区间再过滤）
     */
    public static FrameState evaluate(int tick, int duration, List<Candidate> candidates)
    {
        FrameState out = new FrameState(tick);

        if (candidates == null || candidates.isEmpty()) return out;

        /* 步骤 1：收集候选 —— 按 tick 命中区间过滤，再按 (优先级, 稳定序号) 固定排序。 */
        List<Candidate> picked = new ArrayList<>();

        for (Candidate c : candidates)
        {
            if (c == null || c.evaluator == null) continue;
            if (tick < c.startTick || tick > c.endTick) continue;
            picked.add(c);
        }

        picked.sort(Comparator.comparingInt((Candidate c) -> c.priority).thenComparingInt(c -> c.order));

        /* 步骤 2~4：逐个求值、应用修饰器、按序合成。 */
        int index = 0;

        for (Candidate c : picked)
        {
            try
            {
                int local = tick - c.startTick;
                float weight = 1F;

                /* 步骤 3：修饰器重映射 tick / 裁剪区间 / 混合权重。 */
                for (Modifier m : c.modifiers)
                {
                    int mapped = m.mapTick(local, Math.max(1, c.endTick - c.startTick + 1));

                    if (mapped < 0)
                    {
                        weight = 0F;
                        break;
                    }

                    local = mapped;
                    weight = m.mapWeight(weight);
                }

                if (weight <= 0F) continue;

                EvalContext ctx = new EvalContext(tick, local, Math.max(1, c.endTick - c.startTick + 1));
                ctx.replayId = "";
                ctx.assetHash = c.evaluator.id();
                ctx.params.putAll(c.params);
                ctx.state = out;   /* 让后续候选能读到前面已合成的状态（过渡脚本的 prev/next） */

                /* 步骤 2：各片段求值。 */
                PartialState part = c.evaluator.evaluate(ctx);

                if (part == null) continue;

                part.weight *= weight;

                /* 步骤 4：按优先级合成（后序覆盖前序，null 字段不覆盖）。 */
                part.mergeInto(out);
                index++;
            }
            catch (Exception e)
            {
                /* 单个求值器出错不打断整帧 —— 社区脚本质量参差，必须容错。 */
                BBSMod.LOGGER.error("[eval] candidate {} failed at tick {}: {}", index, tick, e.getMessage(), e);
            }
        }

        /* 步骤 5：输出 FrameState（tick 已在构造时写入）。 */
        return out;
    }

    /** 便捷方法：只求值一个求值器。 */
    public static FrameState one(Evaluator eval, int tick, int duration, String replayId)
    {
        Candidate c = new Candidate(eval, 0, 0);
        c.startTick = 0;
        c.endTick = Math.max(0, duration);
        c.params.put("replayId", (float) 0);   /* 占位，具体 id 通过 evaluator 自身携带 */

        FrameState out = evaluate(tick, duration, java.util.Collections.singletonList(c));

        if (replayId != null && !replayId.isEmpty() && !out.actors.containsKey(replayId))
        {
            /* 求值器没带 id 时，把结果挪到调用方指定的角色上。 */
            if (!out.actors.isEmpty())
            {
                FrameState.ActorFrame only = out.actors.values().iterator().next();
                out.actors.clear();
                out.actors.put(replayId, only);
            }
        }

        return out;
    }
}
