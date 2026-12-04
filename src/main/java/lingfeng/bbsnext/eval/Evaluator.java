package lingfeng.bbsnext.eval;

/**
 * 求值器：时间轴上的一切最终都实现这个接口。
 *
 * <p>曲线、路径、缓动、循环、蒙版、组合、用户函数、通用动作控制组件，都是这个
 * 接口的组合子。这样"拖一段曲线"和"写一段脚本"在数据层是同一种东西，才能
 * 存进 .eval、拖进素材箱、发到社区、发给 AI。</p>
 */
public interface Evaluator
{
    /**
     * 在给定帧求值，返回对帧状态的补丁。
     *
     * @param ctx   求值上下文（tick / localTick / 参数 / 上游状态）
     * @return 补丁，绝不为 null（无输出用空 PartialState）
     */
    PartialState evaluate(EvalContext ctx);

    /** 求值器的稳定 id，用于依赖解析与确定性求值的 seed 派生。 */
    default String id()
    {
        return getClass().getSimpleName();
    }
}
