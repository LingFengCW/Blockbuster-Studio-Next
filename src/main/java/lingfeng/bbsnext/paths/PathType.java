package lingfeng.bbsnext.paths;

import lingfeng.bbsnext.actions.types.PathActionClip;

/** 轨迹类型：一个 id + 显示名 + 工厂。贡献者实现本接口并 {@link PathRegistry#register} 即可
 *  在编辑器的轨迹类型下拉里多一个选项，无需改前端。 */
public interface PathType
{
    String id();

    String label();

    /** 简短说明，显示在编辑器轨迹类型旁（可为空字符串）。 */
    default String description()
    {
        return "";
    }

    PathEvaluator create(PathActionClip clip);
}
