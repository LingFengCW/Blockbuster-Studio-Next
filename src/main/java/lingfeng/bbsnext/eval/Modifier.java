package lingfeng.bbsnext.eval;

/**
 * 轨道修饰器：对 localTick 重映射、区间裁剪、混合权重。
 *
 * <p>kind 与任务书一致：loop / pingpong / mask / blend / offset / timeWarp。
 * range 是生效区间（含端点）；params 存各 kind 需要的参数：</p>
 * <ul>
 *   <li>loop：count（-1 无限）、length</li>
 *   <li>pingpong：length</li>
 *   <li>mask：weight（区间外为 0）</li>
 *   <li>blend：weight</li>
 *   <li>offset：dt</li>
 *   <li>timeWarp：fnId（函数库里的曲线 id）</li>
 * </ul>
 */
public class Modifier
{
    public String kind = "mask";
    public int startTick;
    public int endTick;
    public int count;
    public float length;
    public float weight = 1F;
    public int dt;
    public String fnId = "";

    /** 把输入的局部 tick 按修饰器重映射；返回 -1 表示该帧被裁掉。 */
    public int mapTick(int localTick, int duration)
    {
        if (localTick < this.startTick || localTick > this.endTick) return -1;

        int rela = localTick - this.startTick;
        int len = this.length > 0 ? Math.round(this.length) : Math.max(1, duration);

        switch (this.kind)
        {
            case "loop":
            {
                if (this.count == 0) return rela;
                int period = this.count > 0 ? Math.max(1, len / this.count) : Math.max(1, len / 8);
                return rela % period;
            }
            case "pingpong":
            {
                int period = Math.max(1, len * 2);
                int p = rela % period;
                return p <= len ? p : period - p;
            }
            case "offset":
                return Math.max(0, rela + this.dt);
            case "timeWarp":
            {
                /* fnId 由 EvalScriptRuntime 解析；这里只保底线性，避免修饰器层依赖脚本层。 */
                return rela;
            }
            case "mask":
            case "blend":
            default:
                return rela;
        }
    }

    /** 修饰器对权重的乘算；mask 区间外由 mapTick 拦截，这里只处理区间内的淡入淡出。 */
    public float mapWeight(float base)
    {
        switch (this.kind)
        {
            case "mask":
            case "blend":
                return base * Math.max(0F, Math.min(1F, this.weight));
            default:
                return base;
        }
    }
}
