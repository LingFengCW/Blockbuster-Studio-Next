package lingfeng.bbsnext.eval;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 求值上下文：注入脚本的固定字段 + 内置组合子。
 *
 * <p>确定性要求：rand(seed) 必须从 tick + assetHash 派生，不能读系统随机；
 * 这里默认 seed 由调用方给出，未提供时用 tick 的确定性散列。</p>
 */
public class EvalContext
{
    public int tick;
    public int localTick;
    public int duration;
    public String replayId = "";
    public String assetHash = "";
    public final Map<String, Float> params = new LinkedHashMap<>();
    public FrameState state;
    public PartialState prev;
    public PartialState next;

    public EvalContext()
    {}

    public EvalContext(int tick, int localTick, int duration)
    {
        this.tick = tick;
        this.localTick = localTick;
        this.duration = duration;
    }

    /** 确定性随机：同一 (seed, tick, assetHash) 永远返回同一值。 */
    public float rand(int seed)
    {
        long h = (long) seed * 6364136223846793005L + this.tick * 1442695040888963407L;
        for (int i = 0; i < this.assetHash.length(); i++)
        {
            h = h * 31L + this.assetHash.charAt(i);
        }
        h ^= h >>> 33;
        h *= 0xff51afd7ed558ccdL;
        h ^= h >>> 33;
        return (float) ((h >>> 11) / (double) (1L << 53));
    }

    public float param(String key, float fallback)
    {
        Float v = this.params.get(key);
        return v == null ? fallback : v;
    }

    /** 内置的 ease(name,t)，供求值器/脚本共用，避免四处各写一份曲线族。 */
    public static float ease(String name, float t)
    {
        if (t <= 0F) return 0F;
        if (t >= 1F) return 1F;

        switch (name)
        {
            case "constant": return 0F;
            case "sine_in": return 1F - (float) Math.cos(t * Math.PI / 2);
            case "sine_out": return (float) Math.sin(t * Math.PI / 2);
            case "quad_in": return t * t;
            case "quad_out": return 1F - (1F - t) * (1F - t);
            case "cubic_in": return t * t * t;
            case "cubic_out": return 1F - (float) Math.pow(1F - t, 3);
            case "quart_in": return t * t * t * t;
            case "quart_out": return 1F - (float) Math.pow(1F - t, 4);
            case "exp_in": return (float) Math.pow(2, 10 * (t - 1));
            case "exp_out": return 1F - (float) Math.pow(2, -10 * t);
            case "back_in":
            {
                float c = 1.70158F;
                return t * t * ((c + 1) * t - c);
            }
            case "back_out":
            {
                float c = 1.70158F;
                return 1F + (t - 1) * (t - 1) * ((c + 1) * (t - 1) + c);
            }
            case "bounce": return bounce(t);
            case "easeIn": return t * t;
            case "easeOut": return 1F - (1F - t) * (1F - t);
            case "easeInOut": return t < 0.5F ? 2F * t * t : 1F - (float) Math.pow(-2F * t + 2F, 2) / 2F;
            case "linear":
            default: return t;
        }
    }

    private static float bounce(float t)
    {
        float n = 7.5625F, d = 2.75F;
        if (t < 1F / d) return n * t * t;
        if (t < 2F / d) { t -= 1.5F / d; return n * t * t + 0.75F; }
        if (t < 2.5F / d) { t -= 2.25F / d; return n * t * t + 0.9375F; }
        t -= 2.625F / d; return n * t * t + 0.984375F;
    }

    public static float lerp(float a, float b, float t)
    {
        return a + (b - a) * t;
    }

    public static float clamp(float v, float lo, float hi)
    {
        return Math.max(lo, Math.min(hi, v));
    }

    public static float repeat(float t, float len)
    {
        return len <= 0 ? t : t % len;
    }

    public static float pingpong(float t, float len)
    {
        if (len <= 0) return t;
        float period = len * 2F;
        float p = t % period;
        return p <= len ? p : period - p;
    }

    /** 一维值噪声（确定性、无需外部表）：相邻整数格用 seed 散列取值再平滑。 */
    public static float noise1d(float x, int seed)
    {
        int i = (int) Math.floor(x);
        float f = x - i;
        float s = f * f * (3F - 2F * f);
        return lerp(hash01(i, seed), hash01(i + 1, seed), s) * 2F - 1F;
    }

    private static float hash01(int i, int seed)
    {
        long h = (long) i * 374761393L + (long) seed * 668265263L;
        h = (h ^ (h >>> 13)) * 1274126177L;
        return (float) ((h & 0x7fffffffL) / (double) 0x7fffffffL);
    }
}
