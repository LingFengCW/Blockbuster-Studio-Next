package lingfeng.bbsnext.paths;

import net.minecraft.world.phys.Vec3;

/** 轨迹求值器：给 0..1 的片段进度，返回世界坐标与朝向。
 *  由 {@link PathRegistry} 按轨迹类型创建，贡献者可实现自己的轨迹类型。 */
public interface PathEvaluator
{
    Vec3 position(double t);

    /** 返回朝向角（度）；不关心朝向的类型返回 Float.NaN 表示"保持原样"。 */
    default float yaw(double t)
    {
        return Float.NaN;
    }
}
