package lingfeng.bbsnext.actions.types;

import com.google.gson.JsonElement;
import lingfeng.bbsnext.actions.SuperFakePlayer;
import lingfeng.bbsnext.film.Film;
import lingfeng.bbsnext.film.replays.Replay;
import lingfeng.bbsnext.paths.PathEvaluator;
import lingfeng.bbsnext.paths.PathRegistry;
import lingfeng.bbsnext.settings.values.core.ValueString;
import lingfeng.bbsnext.settings.values.numeric.ValueFloat;
import lingfeng.bbsnext.utils.clips.Clip;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * 轨迹动作：放进角色内部轨道的动作片段，描述"从哪走到哪、怎么走"。
 *
 * <p>轨迹形状由 {@link PathRegistry} 里的类型决定（内置直线 / 关键点(录制) / 脚本，
 * 贡献者可注册新类型）；进度的缓动由 {@code ActionClip.easeScript} 决定。
 * 可以把起点终点塞进去，也可以把录制结果写进关键点，然后拖到角色轨里调位置。</p>
 */
public class PathActionClip extends ActionClip
{
    public final ValueString pathType = new ValueString("pathType", "straight");
    public final ValueFloat fromX = new ValueFloat("fromX", 0F, -100000F, 100000F);
    public final ValueFloat fromY = new ValueFloat("fromY", 0F, -100000F, 100000F);
    public final ValueFloat fromZ = new ValueFloat("fromZ", 0F, -100000F, 100000F);
    public final ValueFloat toX = new ValueFloat("toX", 0F, -100000F, 100000F);
    public final ValueFloat toY = new ValueFloat("toY", 0F, -100000F, 100000F);
    public final ValueFloat toZ = new ValueFloat("toZ", 0F, -100000F, 100000F);
    public final ValueFloat yawFrom = new ValueFloat("yawFrom", 0F, -3600F, 3600F);
    public final ValueFloat yawTo = new ValueFloat("yawTo", 0F, -3600F, 3600F);

    /** 关键点轨迹：JSON 数组 [{tick,x,y,z,yaw}, ...]。录制写入的就是这个字段。 */
    public final ValueString keysJson = new ValueString("keysJson", "");

    /** 脚本轨迹源码：可用 t / duration / path / clip；path.set(x,y,z,yaw)。 */
    public final ValueString pathScript = new ValueString("pathScript", "");

    /** 旋转轴心来源：none=不绕轴 / anchor=锚点 / replay=另一角色 / custom=自定义坐标。 */
    public final ValueString pivotMode = new ValueString("pivotMode", "none");
    public final ValueString pivotTarget = new ValueString("pivotTarget", "");
    public final ValueFloat pivotX = new ValueFloat("pivotX", 0F, -100000F, 100000F);
    public final ValueFloat pivotY = new ValueFloat("pivotY", 0F, -100000F, 100000F);
    public final ValueFloat pivotZ = new ValueFloat("pivotZ", 0F, -100000F, 100000F);

    /** 锚点：pivotMode=anchor 时，起点贴到这里，终点绕它按 yaw 旋转。 */
    public final ValueFloat anchorX = new ValueFloat("anchorX", 0F, -100000F, 100000F);
    public final ValueFloat anchorY = new ValueFloat("anchorY", 0F, -100000F, 100000F);
    public final ValueFloat anchorZ = new ValueFloat("anchorZ", 0F, -100000F, 100000F);

    public PathActionClip()
    {
        this.add(this.pathType);
        this.add(this.fromX); this.add(this.fromY); this.add(this.fromZ);
        this.add(this.toX); this.add(this.toY); this.add(this.toZ);
        this.add(this.yawFrom); this.add(this.yawTo);
        this.add(this.keysJson);
        this.add(this.pathScript);
        this.add(this.pivotMode); this.add(this.pivotTarget);
        this.add(this.pivotX); this.add(this.pivotY); this.add(this.pivotZ);
        this.add(this.anchorX); this.add(this.anchorY); this.add(this.anchorZ);
    }

    public Vec3 fromVec()
    {
        return new Vec3(this.fromX.get(), this.fromY.get(), this.fromZ.get());
    }

    public Vec3 toVec()
    {
        return new Vec3(this.toX.get(), this.toY.get(), this.toZ.get());
    }

    /** 检查器统一写入口：key 是前端字段名，value 是 JSON 值。 */
    public void setField(String key, JsonElement value)
    {
        if (value == null || value.isJsonNull()) return;

        switch (key)
        {
            case "pathType" -> this.pathType.set(value.getAsString());
            case "fromX" -> this.fromX.set(value.getAsFloat());
            case "fromY" -> this.fromY.set(value.getAsFloat());
            case "fromZ" -> this.fromZ.set(value.getAsFloat());
            case "toX" -> this.toX.set(value.getAsFloat());
            case "toY" -> this.toY.set(value.getAsFloat());
            case "toZ" -> this.toZ.set(value.getAsFloat());
            case "yawFrom" -> this.yawFrom.set(value.getAsFloat());
            case "yawTo" -> this.yawTo.set(value.getAsFloat());
            case "keysJson" -> this.keysJson.set(value.getAsString());
            case "pathScript" -> this.pathScript.set(value.getAsString());
            case "pivotMode" -> this.pivotMode.set(value.getAsString());
            case "pivotTarget" -> this.pivotTarget.set(value.getAsString());
            case "pivotX" -> this.pivotX.set(value.getAsFloat());
            case "pivotY" -> this.pivotY.set(value.getAsFloat());
            case "pivotZ" -> this.pivotZ.set(value.getAsFloat());
            case "anchorX" -> this.anchorX.set(value.getAsFloat());
            case "anchorY" -> this.anchorY.set(value.getAsFloat());
            case "anchorZ" -> this.anchorZ.set(value.getAsFloat());
            case "easeScript" -> this.easeScript.set(value.getAsString());
            default -> { /* 未知字段忽略，避免旧前端发来的新字段打断播放 */ }
        }
    }

    /** 求轴心：锚点 / 另一角色当前位置 / 自定义坐标。 */
    private Vec3 pivot(Film film, Replay replay, int tick)
    {
        String mode = this.pivotMode.get();

        if ("anchor".equals(mode))
        {
            return new Vec3(this.anchorX.get(), this.anchorY.get(), this.anchorZ.get());
        }

        if ("custom".equals(mode))
        {
            return new Vec3(this.pivotX.get(), this.pivotY.get(), this.pivotZ.get());
        }

        if ("replay".equals(mode) && film != null)
        {
            String target = this.pivotTarget.get();
            for (Replay r : film.replays.getList())
            {
                if (r.getName().equals(target))
                {
                    return new Vec3(r.keyframes.x.interpolate(tick), r.keyframes.y.interpolate(tick), r.keyframes.z.interpolate(tick));
                }
            }
        }

        return null;
    }

    @Override
    public void applyAction(LivingEntity actor, SuperFakePlayer player, Film film, Replay replay, int tick)
    {
        int duration = Math.max(1, this.duration.get());
        /* 外层 ActionClip.apply 已经把 loopCount/ease/easeScript 重映射进传入的 tick，
         * 这里必须直接用它算进度；再调一次 localTick 会造成二次缓动。 */
        double t = Math.max(0D, Math.min(1D, (double) (tick - this.tick.get()) / Math.max(1, duration - 1)));

        PathEvaluator evaluator = PathRegistry.create(this.pathType.get(), this);
        Vec3 pos = evaluator.position(t);
        float yaw = evaluator.yaw(t);
        if (Float.isNaN(yaw))
        {
            yaw = replay == null ? 0F : replay.keyframes.yaw.interpolate(tick).floatValue();
        }

        /* 绕轴心旋转：起点贴到轴心，相对起点的位移按 yaw 转过去。
         * 这样"锚点 + 终点朝向"就能真实把角色摆到旋转后的位置。 */
        Vec3 p = pivot(film, replay, tick);
        if (p != null)
        {
            Vec3 base = fromVec();
            double dx = pos.x - base.x, dy = pos.y - base.y, dz = pos.z - base.z;
            double rad = Math.toRadians(yaw);
            double c = Math.cos(rad), s = Math.sin(rad);
            pos = new Vec3(p.x + dx * c - dz * s, p.y + dy, p.z + dx * s + dz * c);
        }

        if (actor != null)
        {
            actor.setPos(pos);
            actor.setYRot(yaw);
            actor.setYHeadRot(yaw);
            actor.setYBodyRot(yaw);
        }
        if (player != null)
        {
            player.setPos(pos);
            player.setYRot(yaw);
            player.setYHeadRot(yaw);
            player.setYBodyRot(yaw);
        }
    }

    @Override
    protected Clip create()
    {
        return new PathActionClip();
    }
}
