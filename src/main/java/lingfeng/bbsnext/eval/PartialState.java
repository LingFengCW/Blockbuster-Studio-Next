package lingfeng.bbsnext.eval;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 单个求值器的输出：对 FrameState 的"补丁"。
 *
 * <p>所有字段是 nullable —— {@code null} 表示"这个求值器不关心该字段"，合并时
 * 不覆盖下游。这与项目硬规则"缺省即清空是错的，只有显式 [] 才清"完全一致：
 * 想清空就显式写 0 / false / 空集合，不写就是不动。</p>
 *
 * <p>{@code weight} 是混合权重（0..1）：{@code 1} 完全覆盖，{@code 0} 完全无效，
 * 中间值对数值字段做线性混合。这是"区间混合 / 动作过渡曲线"的底座。</p>
 */
public class PartialState
{
    public float weight = 1F;
    public String replayId;
    public String cameraId;

    public final FrameState.ActorFrame actor = new FrameState.ActorFrame();
    public final FrameState.CameraFrame camera = new FrameState.CameraFrame();
    public final FrameState.SceneFrame scene = new FrameState.SceneFrame();

    public static PartialState of(String replayId)
    {
        PartialState p = new PartialState();
        p.replayId = replayId;
        return p;
    }

    public static PartialState camera(String cameraId)
    {
        PartialState p = new PartialState();
        p.cameraId = cameraId;
        return p;
    }

    /** 把一个补丁按 weight 合并进帧状态。 */
    public void mergeInto(FrameState target)
    {
        if (this.weight <= 0F) return;

        if (this.replayId != null && !this.replayId.isEmpty())
        {
            mergeActor(target.actor(this.replayId), this.actor, this.weight);
        }

        if (this.cameraId != null && !this.cameraId.isEmpty())
        {
            mergeCamera(target.camera(this.cameraId), this.camera, this.weight);
        }

        mergeScene(target.scene, this.scene, this.weight);
    }

    private static void mergeActor(FrameState.ActorFrame dst, FrameState.ActorFrame src, float w)
    {
        dst.x = blend(dst.x, src.x, w); dst.y = blend(dst.y, src.y, w); dst.z = blend(dst.z, src.z, w);
        dst.yaw = blend(dst.yaw, src.yaw, w); dst.pitch = blend(dst.pitch, src.pitch, w);
        dst.scale = blend(dst.scale, src.scale, w);
        dst.blendWeight = blend(dst.blendWeight, src.blendWeight, w);

        if (src.visible != null) dst.visible = src.visible;
        if (src.masked != null) dst.masked = src.masked;
        if (src.actionFrame != null) dst.actionFrame = src.actionFrame;
        if (src.actionName != null) dst.actionName = src.actionName;

        if (!src.materials.isEmpty())
        {
            /* 集合语义：补丁带来的是"这一帧的完整集合"，显式空集合表示清空。 */
            dst.materials.clear();
            dst.materials.addAll(src.materials);
        }

        for (Map.Entry<String, Float> e : src.props.entrySet()) dst.props.put(e.getKey(), e.getValue());
        for (Map.Entry<String, Float> e : src.modules.entrySet()) dst.modules.put(e.getKey(), e.getValue());
    }

    private static void mergeCamera(FrameState.CameraFrame dst, FrameState.CameraFrame src, float w)
    {
        dst.x = blend(dst.x, src.x, w); dst.y = blend(dst.y, src.y, w); dst.z = blend(dst.z, src.z, w);
        dst.lookX = blend(dst.lookX, src.lookX, w); dst.lookY = blend(dst.lookY, src.lookY, w);
        dst.lookZ = blend(dst.lookZ, src.lookZ, w);
        dst.fov = blend(dst.fov, src.fov, w); dst.roll = blend(dst.roll, src.roll, w);
    }

    private static void mergeScene(FrameState.SceneFrame dst, FrameState.SceneFrame src, float w)
    {
        dst.light = blend(dst.light, src.light, w); dst.fog = blend(dst.fog, src.fog, w);
        dst.amb = blend(dst.amb, src.amb, w); dst.time = blend(dst.time, src.time, w);
        if (src.fogOn != null) dst.fogOn = src.fogOn;
        if (src.shadow != null) dst.shadow = src.shadow;
        if (src.tone != null) dst.tone = src.tone;
        if (src.bloom != null) dst.bloom = src.bloom;
        for (Map.Entry<String, Float> e : src.props.entrySet()) dst.props.put(e.getKey(), e.getValue());
    }

    private static Float blend(Float base, Float patch, float w)
    {
        if (patch == null) return base;
        if (w >= 0.9999F) return patch;
        if (base == null) return patch * w;
        return base * (1F - w) + patch * w;
    }

    /** 供脚本调用：往角色属性写值。 */
    public void setProp(String key, float value)
    {
        this.actor.props.put(key, value);
    }

    /** 供脚本调用：往模块值写值。 */
    public void setModule(String key, float value)
    {
        this.actor.modules.put(key, value);
    }
}
