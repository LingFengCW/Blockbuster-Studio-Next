package lingfeng.bbsnext.mcef;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LightLayer;

/**
 * 离线体素光照来源：给 {@link OfflineWorldGetter} 提供「某个坐标在某个光照层上是几级亮度」。
 *
 * <p><b>为什么要抽出来：</b>存档里没有光照数据（1.18+ MC 把逐格光照搬到了独立的
 * light engine 存储，chunk NBT 里基本不存了），所以离线预览的光照一定是「算」出来的
 * 而不是「读」出来的。既然是算的，那算法就一定会演进——今天体素 BFS，明天可能换
 * 更便宜的高度图近似，或者接上 three.js 侧的阴影。所以这里只抽一个最小接口，
 * 换实现不动 {@link OfflineWorldGetter}。
 *
 * <p><b>与页面端阴影层是两层独立的东西，别混：</b>
 * <ul>
 *   <li>本接口产出的是<b>逐方块/逐顶点的 0..15 体素亮度</b>，烘进quad 的顶点色里，
 *       用来表现「洞口暗、露天地亮」这种<b>直接光照</b>。</li>
 *   <li>three.js {@code postScene} 里的阴影贴图 / SSAO / 光柱属于<b>间接光与遮挡</b>，
 *       是在 three.js 里对着已经推上去的几何做的，与本接口完全无关，不会互相覆盖。</li>
 * </ul>
 */
@FunctionalInterface
interface VoxelLightProvider
{
    /** 恒15：地表本来就是露天，当前的保底实现，保证任何时候都能看见东西。 */
    VoxelLightProvider FULL_BRIGHTNESS = (layer, pos) -> 15;

    /**
     * @param layer SKY 或 BLOCK
     * @param pos   世界坐标
     * @return 亮度0..15
     */
    int getBrightness(LightLayer layer, BlockPos pos);
}