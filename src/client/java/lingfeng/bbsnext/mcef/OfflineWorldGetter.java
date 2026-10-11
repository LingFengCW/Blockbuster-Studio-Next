package lingfeng.bbsnext.mcef;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

import java.util.HashMap;

/**
 * 离线世界快照：把存档 .mca 里解出来的方块状态装进一张稀疏表，包成一个能自喂的
 * {@link BlockAndTintGetter}，让 {@code ModelBlockRenderer.tesselateBlock} 照常工作。
 *
 * <p>动机：标题屏 / Dashboard 打开编辑器时 {@code Minecraft.getInstance().level == null}，
 * 拿不到 {@code ClientLevel}，而 {@code tesselateBlock} 的面剔除、AO、朝向、multipart
 * 变体、随机旋转全都要问邻居「这里是什么方块」。这里自己当这个邻居：
 * {@link #getBlockState} 查表，查不到就是空气。几何因此仍由 MC 自己算，
 * 而不是手搓「顶面 + 侧壁」。
 *
 * <p><b>光照是可插拔的</b>（{@link VoxelLightProvider}）：存档里没有光照数据，
 * 1.18+ MC 把逐格光照搬进了独立的 light engine 存储，所以离线光照一定是「算」的。
 * 默认用 {@link VoxelLightProvider#FULL_BRIGHTNESS}（恒 15，露天地表够用）；
 * 换成 {@code BfsVoxelLight} 就有了洞穴暗部。见 {@link #setLightProvider}。
 *
 * <p><b>与页面端阴影层是两层独立的东西：</b>这里产出的是烘进顶点色的逐顶点
 * 0..15 直接光照；three.js {@code postScene} 的阴影贴图 / SSAO / 光柱是间接光与遮挡，
 * 在 three.js 里对着已推上去的几何另算一层，两者互不覆盖、互不依赖。
 *
 * <p><b>染色：</b>手写的小型 biome → ARGB 映射表（见 {@link #tint}），
 * 覆盖常见生物群系的草 / 树叶 / 水色。查不到就返回 0xFFFFFFFF（不染色）。
 */
final class OfflineWorldGetter implements BlockAndTintGetter, LevelHeightAccessor
{
    private final HashMap<Long, BlockState> states = new HashMap<>();
    private final HashMap<Long, Integer> biomes = new HashMap<>();
    private final int minY;
    private final int maxY;

    /** 光照来源；构造后由 {@link #setLightProvider} 换成 {@code BfsVoxelLight}。 */
    private VoxelLightProvider light = VoxelLightProvider.FULL_BRIGHTNESS;

    OfflineWorldGetter(int minY, int maxY)
    {
        this.minY = minY;
        this.maxY = maxY;
    }

    /** 稀疏表键：x/z 各 26 位，y 有符号 12 位（-2048..2047，够 26.2 的 -64..320）。 */
    private static long key(int x, int y, int z)
    {
        return ((long) (x & 0x3FFFFFF) << 38) | ((long) (z & 0x3FFFFFF) << 12) | (y & 0xFFF);
    }

    void put(int x, int y, int z, BlockState state)
    {
        states.put(key(x, y, z), state);
    }

    /** 记一个方块的 biome 短名（如 {@code savanna}）。整个渲染只在装入方块时调用，
     *  所以稀疏表的规模等于方块数，不会因为 4x4x4 的分格而爆内存。 */
    void putBiome(int x, int y, int z, String biomeName)
    {
        if (biomeName == null) return;
        Integer rgb = tint(biomeName, Channel.GRASS);
        if (rgb == null) return;
        // 只给三种通道都算不出来的（null）才不存；存的是名字，染色时再查。
        biomes.put(key(x, y, z), BIOME_IDS.get(biomeName));
    }

    /** 换光照实现。必须在方块全部装入之后调用（{@code BfsVoxelLight} 依赖完整方块集）。 */
    void setLightProvider(VoxelLightProvider provider)
    {
        this.light = provider == null ? VoxelLightProvider.FULL_BRIGHTNESS : provider;
    }

    /** 已装入的方块数（诊断用：0 = 存档没解出任何方块）。 */
    int size()
    {
        return states.size();
    }

    @Override
    public BlockState getBlockState(BlockPos pos)
    {
        BlockState st = states.get(key(pos.getX(), pos.getY(), pos.getZ()));

        return st == null ? Blocks.AIR.defaultBlockState() : st;
    }

    @Override
    public FluidState getFluidState(BlockPos pos)
    {
        return Fluids.EMPTY.defaultFluidState();
    }

    @Override
    public BlockEntity getBlockEntity(BlockPos pos)
    {
        return null;
    }

    /* ---- 光照：委托给可插拔的 VoxelLightProvider ---- */

    @Override
    public int getBrightness(LightLayer layer, BlockPos pos)
    {
        return light.getBrightness(layer, pos);
    }

    @Override
    public int getRawBrightness(BlockPos pos, int darkening)
    {
        return Math.max(0, getBrightness(LightLayer.SKY, pos) - darkening);
    }

    /** 真的算：从 pos 往上扫到 maxY，途中没有不透明方块才认为看得见天。
     *  这样洞穴内部自然变暗、地表自然变亮，「洞穴暗部」就出来了。
     *  表里没有的格子当空气（存档里绝大多数空气格根本没存）。 */
    @Override
    public boolean canSeeSky(BlockPos pos)
    {
        for (int y = pos.getY() + 1; y < maxY; y++)
        {
            BlockState st = states.get(key(pos.getX(), y, pos.getZ()));
            if (st != null && st.isSolid()) return false;
        }

        return true;
    }

    @Override
    public LevelLightEngine getLightEngine()
    {
        // MC 内部某些路径会问它，但 tesselateBlock 的光照走 getBrightness / canSeeSky，
        // 所以这里继续用 EMPTY——离线没有 level，也不要试图造真的 light engine。
        return LevelLightEngine.EMPTY;
    }

    /* ---- 染色：手写 biome → ARGB 小映射表 ----
       26.2 的 tesselateBlock 会调 BlockColors.getColor(state, level, pos)，后者转问
       level.getBlockTint(pos, resolver)。离线没有 biome registry，所以查这张手写表。
       ⚠️ alpha 必须是 0xFF：ARGB 的 alpha 位在这个用法下是 opaque 标志，
       返回 0 会被当成全黑，页面端 `base *= vCol` 把整个方块乘成纯黑，
       看上去就是「什么都没渲染」（2.1.323 全黑的成因）。 */
    private enum Channel { GRASS, FOLIAGE, WATER }

    @Override
    public int getBlockTint(BlockPos pos, ColorResolver color)
    {
        Integer id = biomes.get(key(pos.getX(), pos.getY(), pos.getZ()));
        if (id == null) return 0xFFFFFFFF;

        String name = BIOME_NAMES.get(id);
        if (name == null) return 0xFFFFFFFF;

        return tint(name, channelOf(color));
    }

    /** 用 {@link ColorResolver} 的名字区分草 / 树叶 / 水三个通道；拿不准就当草色。 */
    private static Channel channelOf(ColorResolver color)
    {
        if (color == null) return Channel.GRASS;

        String n = String.valueOf(color).toLowerCase(java.util.Locale.ROOT);
        if (n.contains("water")) return Channel.WATER;
        if (n.contains("foliage")) return Channel.FOLIAGE;

        return Channel.GRASS;
    }

    /** biome 短名 → 该通道的 ARGB（不透明）。未收录返回 null = 不染色。 */
    private static Integer tint(String biome, Channel ch)
    {
        return switch (biome)
        {
            case "plains", "sunflower_plains", "meadow", "flower_forest", "forest", "birch_forest",
                 "old_growth_birch_forest", "dark_forest", "taiga", "old_growth_pine_taiga",
                 "old_growth_spruce_taiga", "savanna", "savanna_plateau",
                 "windswept_savanna", "jungle", "sparse_jungle", "bamboo_jungle" ->
                switch (ch)
                {
                    case WATER -> 0xFF3F76E4;
                    case FOLIAGE -> 0xFF71A74D;
                    default -> 0xFF91BD59;
                };
            case "swamp", "mangrove_swamp" ->
                switch (ch)
                {
                    case WATER -> 0xFF617B64;
                    case FOLIAGE -> 0xFF6A7039;
                    default -> 0xFF6A7039;
                };
            case "desert", "badlands", "eroded_badlands", "wooded_badlands", "savanna_badlands",
                 "windswept_hills" ->
                switch (ch)
                {
                    case WATER -> 0xFF32A598;
                    case FOLIAGE -> 0xFFB1A033;
                    default -> 0xFFBFB755;
                };
            case "snowy_slopes", "snowy_plains", "snowy_taiga", "frozen_peaks", "jagged_peaks",
                 "frozen_river", "frozen_ocean", "ice_spikes", "snowy_mountains", "grove" ->
                switch (ch)
                {
                    case WATER -> 0xFF3D57D6;
                    case FOLIAGE -> 0xFF7FB4A2;
                    default -> 0xFF80B497;
                };
            case "desert_lakes", "warm_ocean", "lush_caves", "mushroom_fields" ->
                switch (ch)
                {
                    case WATER -> 0xFF43D5EE;
                    case FOLIAGE -> 0xFF83BB6D;
                    default -> 0xFF8AB689;
                };
            // 无调色板维度 / 不该染色的：恒不染色
            case "deep_dark", "the_end", "nether_wastes", "crimson_forest", "warped_forest",
                 "soul_sand_valley", "basalt_deltas" -> null;
            default -> null;
        };
    }

    /* biome 短名 → 小整数 id（稀疏表只存 Integer 省内存；名字放静态表里）。 */
    private static final java.util.Map<String, Integer> BIOME_IDS = new java.util.HashMap<>();
    private static final java.util.List<String> BIOME_NAMES = new java.util.ArrayList<>();

    static
    {
        for (String b : new String[]{
            "plains", "sunflower_plains", "meadow", "flower_forest", "forest", "birch_forest",
            "old_growth_birch_forest", "dark_forest", "taiga", "old_growth_pine_taiga",
            "old_growth_spruce_taiga", "snowy_taiga", "savanna", "savanna_plateau",
            "windswept_savanna", "jungle", "sparse_jungle", "bamboo_jungle", "swamp",
            "mangrove_swamp", "desert", "badlands", "eroded_badlands", "wooded_badlands",
            "savanna_badlands", "windswept_hills", "snowy_slopes", "snowy_plains",
            "frozen_peaks", "jagged_peaks", "frozen_river", "frozen_ocean", "ice_spikes",
            "snowy_mountains", "grove", "desert_lakes", "warm_ocean", "lush_caves",
            "mushroom_fields", "deep_dark", "the_end", "nether_wastes", "crimson_forest",
            "warped_forest", "soul_sand_valley", "basalt_deltas" })
        {
            BIOME_IDS.put(b, BIOME_NAMES.size());
            BIOME_NAMES.add(b);
        }
    }

    @Override
    public CardinalLighting cardinalLighting()
    {
        return CardinalLighting.DEFAULT;
    }

    /* ---- 高度 ---- */

    @Override
    public int getMinY()
    {
        return minY;
    }

    @Override
    public int getMaxY()
    {
        return maxY;
    }

    @Override
    public int getHeight()
    {
        return maxY - minY;
    }

    @Override
    public boolean isOutsideBuildHeight(int y)
    {
        return y < minY || y >= maxY;
    }

    /**
     * 体素亮度 BFS 近似：MC 的 0..15 亮度规则（光源格15，每传播一格 -1，被遮挡不传播），
     * SKY / BLOCK 两个通道分开算。用来支持洞穴暗部——洞口亮、洞里黑。
     *
     * <p>天空光：{@link OfflineWorldGetter#canSeeSky} 为真的列，在该列最高不透明方块
     * 之上按 15 往下填；之下不再往下（被挡住），交给 BLOCK 通道。
     *
     * <p><b>已知限制（重要，不要误以为是完整世界光照）：</b>
     * 我们只装了「暴露壳」那几层方块（每列顶附近的 6 格），不是整个世界，
     * 所以 BFS 只能在已装入的方块集合内传播——光照穿不出装入范围，
     * 一个真实发光的洞壁若在壳外，它的光不会照进壳内。这会造成壳附近的亮度偏暗，
     * 是已知 approximation，不是 bug。
     *
     * <p>另外这里<b>不</b>算 MC 的 smooth lighting（相邻四格平均）与 AO，
     * 那部分仍由 {@code tesselateBlock} 在烘焙期自己按 {@code getBrightness}
     * 的返回值算，我们只需要给出正确的逐格值即可。
     */
    static final class BfsVoxelLight implements VoxelLightProvider
    {
        private final java.util.HashMap<Long, Integer> block = new HashMap<>();
        private final java.util.HashMap<Long, Integer> sky = new HashMap<>();
        private final OfflineWorldGetter world;
        private final java.util.ArrayDeque<long[]> queue = new java.util.ArrayDeque<>();
        private final java.util.HashSet<Long> queued = new java.util.HashSet<>();

        BfsVoxelLight(OfflineWorldGetter world)
        {
            this.world = world;
        }

        /** 遍历 world 全部已装入方块建种子，必须在 put() 全部完成后调一次。 */
        void build()
        {
            for (var e : world.states.entrySet())
            {
                BlockState st = e.getValue();
                if (st == null) continue;

                int emit = st.getLightEmission();
                if (emit > 0) seed(e.getKey(), emit, false);

                // 天空光：canSeeSky 会往上扫，壳很薄所以代价可忽略。
                BlockPos p = unKey(e.getKey());
                if (world.canSeeSky(p)) seed(e.getKey(), 15, true);
            }

            propagate();
        }

        private void seed(long k, int level, boolean isSky)
        {
            var m = isSky ? sky : block;
            Integer cur = m.get(k);
            if (cur == null || cur < level) m.put(k, level);

            if (queued.add(k))
            {
                queue.add(new long[] { k, level, isSky ? 1 : 0 });
            }
        }

        /** 标准 BFS：每格 -1，传播到 0 就停。 */
        private void propagate()
        {
            while (!queue.isEmpty())
            {
                long[] item = queue.poll();
                queued.remove(item[0]);

                int level = (int) item[1] - 1;
                if (level <= 0) continue;

                BlockPos p = unKey(item[0]);
                boolean isSky = item[2] != 0;
                var m = isSky ? sky : block;

                for (Direction d : Direction.Plane.HORIZONTAL)
                {
                    step(p, d, level, isSky, m);
                }
                step(p, Direction.UP, level, isSky, m);
                // 往下只在天空通道里继续（挖空的洞里天光要能往下灌）
                if (isSky) step(p, Direction.DOWN, level, isSky, m);
            }
        }

        private void step(BlockPos from, Direction d, int level, boolean isSky, java.util.Map<Long, Integer> m)
        {
            BlockPos q = from.relative(d);
            if (world.isOutsideBuildHeight(q.getY())) return;

            // 不透明方块挡住光照（DOWN 只在天空通道走，天光要能灌进挖空的洞）
            if (world.getBlockState(q).isSolid()) return;

            long k = key(q.getX(), q.getY(), q.getZ());
            Integer cur = m.get(k);
            if (cur != null && cur >= level) return;

            m.put(k, level);
            if (queued.add(k)) queue.add(new long[] { k, level, isSky ? 1 : 0 });
        }

        @Override
        public int getBrightness(LightLayer layer, BlockPos pos)
        {
            var m = layer == LightLayer.BLOCK ? block : sky;
            Integer v = m.get(key(pos.getX(), pos.getY(), pos.getZ()));
            if (v != null) return v;

            // 表里没有的格子：看得见天就 15（露天地表），看不见就 0（洞穴深处）。
            return world.canSeeSky(pos) ? 15 : 0;
        }

        /** 稀疏键还原成坐标。y 是 12 位有符号，取回来要还原符号。 */
        private static BlockPos unKey(long k)
        {
            int x = (int) (k << 26) >> 26;
            int z = (int) (k << 12) >> 38;
            int y = (int) (k << 52) >> 52;

            return new BlockPos(x, y, z);
        }
    }
}