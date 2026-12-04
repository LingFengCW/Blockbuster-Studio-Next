package lingfeng.bbsnext.film.replays;

import lingfeng.bbsnext.BBSMod;
import lingfeng.bbsnext.actions.SuperFakePlayer;
import lingfeng.bbsnext.actions.types.ActionClip;
import lingfeng.bbsnext.actors.ActionBinding;
import lingfeng.bbsnext.actors.ActorDefinition;
import lingfeng.bbsnext.film.Film;
import lingfeng.bbsnext.film.replays.Replay;
import lingfeng.bbsnext.forms.entities.IEntity;
import lingfeng.bbsnext.settings.values.base.BaseValueGroup;
import lingfeng.bbsnext.settings.values.core.ValueString;
import lingfeng.bbsnext.utils.clips.Clip;
import lingfeng.bbsnext.utils.clips.Clips;

import net.minecraft.world.entity.LivingEntity;

/**
 * An ordered composition of sub-actions played as a single bindable unit.
 *
 * Each sub-action is a normal {@link ActionClip} (e.g. a locomotion step or a
 * script action) placed at a relative start tick inside the group via its own
 * {@code tick}/{@code duration}. Reusing {@link Clips} + the existing action
 * factory means groups nest inside {@link Replay#actions} exactly like any
 * other action clip and serialize through the same pipeline.
 *
 * Playback delegates every tick (frequency forced to 1) to each sub-action at
 * its relative position, so a group such as "leg forward / leg back / leg
 * forward / leg back" reproduces the whole sequence, and a separate "jump"
 * group can be bound onto any character's action timeline independently.
 */
public class ActionGroup extends ActionClip
{
    public final Clips subActions = new Clips("subActions", BBSMod.getFactoryActionClips());

    /** Who authored this generic action (for the shareable library). */
    public final ValueString author = new ValueString("author", "");

    /** Comma-separated entity/custom-group ids this action is meant for.
     *  Empty means "applies to any character". @deprecated 用 {@link #bindSpec} 代替。 */
    @Deprecated
    public final ValueString appliesTo = new ValueString("appliesTo", "");

    /**
     * 绑定声明（绝对 ID 维度）：动作能绑到哪些角色 / 哪些部位。
     * 存的是 {@link ActionBinding#toJsonString()} 的 JSON 字符串，随动作一起序列化。
     * 校验走 {@link #getBinding()} → {@link ActionBinding#allows(ActorDefinition)}。
     */
    public final ValueString bindSpec = new ValueString(ActionBinding.FIELD, "");

    /**
     * 组内过渡脚本：在相邻子动作之间执行，自己决定过渡与协作。
     * 作用域注入 tick / relative / duration / durationTotal / prev / next / gap / actor / player / replay / film / bbs。
     * prev/next 是相邻子动作的 {title,tick,duration}，gap 是两者间距（tick，负数表示重叠）。
     * 脚本可直接改 actor/player 的位置朝向，或用 bbs.* API，实现"两个动作之间怎么过渡"。
     */
    public final ValueString transitionScript = new ValueString("transitionScript", "");

    /**
     * 状态机定义（JSON，{@link StateMachineDef}）。非空时组升级为状态机：
     * 每帧按 entry/exit/transitionOut 决策播哪个子动作；空时走原来的顺序播放。
     * 与节点图 kind=transition 共用这份数据。
     */
    public final ValueString stateMachineJson = new ValueString("stateMachineJson", "");

    /** 状态机 vars 的当帧缓存（不落盘，只用于跨帧传递脚本变量）。 */
    private transient java.util.Map<String, Float> runtimeVars = new java.util.LinkedHashMap<>();

    public ActionGroup()
    {
        super();

        this.frequency.set(1);
        this.add(this.subActions);
        this.add(this.author);
        this.add(this.appliesTo);
        this.add(this.bindSpec);
        this.add(this.transitionScript);
        this.add(this.stateMachineJson);
    }

    /** 还原绑定声明；空 / 非法 → 默认 ALL（什么都能绑）。 */
    public ActionBinding getBinding()
    {
        return ActionBinding.parse(this.bindSpec.get());
    }

    /** 给定角色，本动作能否绑上去（校验入口）。 */
    public boolean canBind(ActorDefinition actor)
    {
        return getBinding().allows(actor);
    }

    @Override
    protected Clip create()
    {
        return new ActionGroup();
    }

    @Override
    public void copy(BaseValueGroup group)
    {
        super.copy(group);

        if (group instanceof ActionGroup source)
        {
            for (Clip sub : source.subActions.get())
            {
                this.subActions.addClip(sub.copy());
            }
        }
    }

    @Override
    public boolean isClient()
    {
        for (Clip sub : this.subActions.get())
        {
            if (sub instanceof ActionClip action && !action.isClient())
            {
                return false;
            }
        }

        return true;
    }

    @Override
    public void applyAction(LivingEntity actor, SuperFakePlayer player, Film film, Replay replay, int tick)
    {
        int relative = tick - this.tick.get();
        int duration = this.duration.get();

        if (relative < 0 || relative >= duration)
        {
            return;
        }

        /* 组内过渡脚本：相邻子动作之间有空隙时执行，让组自己决定如何过渡/协作。 */
        String script = this.transitionScript.get();
        if (script != null && !script.isBlank())
        {
            GroupTransitionRuntime.Gap gap = GroupTransitionRuntime.findGap(this.subActions.get(), relative);
            GroupTransitionRuntime.run(script, gap, relative, duration,
                actor, player, replay, film, null);
        }

        /* 状态机：读前态、决策下一动作、vars 跨动作传递。定义为空时保持原来的顺序播放。 */
        StateMachineDef smDef = StateMachineDef.fromJson(this.stateMachineJson.get());
        if (!smDef.states.isEmpty())
        {
            StateMachineRuntime.Result r = StateMachineRuntime.evaluate(smDef, relative, null, null, this.runtimeVars);
            this.runtimeVars = r.vars;
            for (Clip sub : this.subActions.get())
            {
                if (sub instanceof ActionClip action && r.activeClipId.equals(sub.id.get()))
                {
                    action.apply(actor, player, film, replay, relative);
                }
            }
            return;
        }

        for (Clip sub : this.subActions.get())
        {
            if (sub instanceof ActionClip action)
            {
                action.apply(actor, player, film, replay, relative);
            }
        }
    }

    @Override
    protected void applyClientAction(IEntity entity, Film film, Replay replay, int tick)
    {
        int relative = tick - this.tick.get();
        int duration = this.duration.get();

        if (relative < 0 || relative >= duration)
        {
            return;
        }

        StateMachineDef smDef = StateMachineDef.fromJson(this.stateMachineJson.get());
        if (!smDef.states.isEmpty())
        {
            StateMachineRuntime.Result r = StateMachineRuntime.evaluate(smDef, relative, null, null, this.runtimeVars);
            this.runtimeVars = r.vars;
            for (Clip sub : this.subActions.get())
            {
                if (sub instanceof ActionClip action && action.isClient() && r.activeClipId.equals(sub.id.get()))
                {
                    action.applyClient(entity, film, replay, relative);
                }
            }
            return;
        }

        for (Clip sub : this.subActions.get())
        {
            if (sub instanceof ActionClip action && action.isClient())
            {
                action.applyClient(entity, film, replay, relative);
            }
        }
    }
}
