package lingfeng.bbsnext.film.replays;

import lingfeng.bbsnext.BBSMod;
import lingfeng.bbsnext.actions.SuperFakePlayer;
import lingfeng.bbsnext.actions.types.ActionClip;
import lingfeng.bbsnext.film.Film;
import lingfeng.bbsnext.utils.clips.Clip;
import net.minecraft.world.entity.LivingEntity;
import org.mozilla.javascript.Context;
import org.mozilla.javascript.ImporterTopLevel;
import org.mozilla.javascript.Scriptable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 动作组的过渡脚本运行时：在相邻子动作之间的间隙里执行脚本，让组内的动作
 * 自己决定"怎么过渡、怎么协作"。脚本拿到 prev/next/gap，能直接改 actor/player，
 * 也能用 bbs.* API（与 ScriptActionAPI 同一套注入入口由调用方提供）。
 */
public final class GroupTransitionRuntime
{
    /** 相邻子动作的间隙信息。 */
    public static class Gap
    {
        public final Clip prev;
        public final Clip next;
        public final int gap;

        Gap(Clip prev, Clip next, int gap)
        {
            this.prev = prev;
            this.next = next;
            this.gap = gap;
        }
    }

    /** 找 relative tick 落在哪对子动作的间隙里；不在间隙返回 null。 */
    public static Gap findGap(List<Clip> subs, int relative)
    {
        List<Clip> sorted = new ArrayList<>(subs);
        sorted.sort(Comparator.comparingInt(c -> c.tick.get()));

        for (int i = 0; i + 1 < sorted.size(); i++)
        {
            Clip a = sorted.get(i), b = sorted.get(i + 1);
            int aEnd = a.tick.get() + a.duration.get();
            int bStart = b.tick.get();
            int gap = bStart - aEnd;

            /* gap > 0 才是空隙；gap <= 0 是重叠/紧贴，交给不同策略（脚本自行判断）。 */
            if (gap > 0 && relative >= aEnd && relative < bStart)
            {
                return new Gap(a, b, gap);
            }
        }

        return null;
    }

    /**
     * 执行过渡脚本。gap 为 null 时不执行（子动作自身覆盖）。
     * onGap 回调由调用方注入 bbs API；这里只负责搭 Rhino 作用域。
     */
    public static void run(String src, Gap gap, int relative, int durationTotal,
                           LivingEntity actor, SuperFakePlayer player, Replay replay, Film film,
                           Object bbsApi)
    {
        if (src == null || src.isBlank() || gap == null)
        {
            return;
        }

        Context cx = Context.enter();

        try
        {
            cx.setOptimizationLevel(-1);
            cx.setLanguageVersion(Context.VERSION_ES6);

            Scriptable scope = new ImporterTopLevel(cx);
            scope.put("tick", scope, relative);
            scope.put("duration", scope, durationTotal);
            scope.put("gap", scope, gap.gap);
            scope.put("prev", scope, info(cx, scope, gap.prev));
            scope.put("next", scope, info(cx, scope, gap.next));
            if (actor != null) scope.put("actor", scope, Context.javaToJS(actor, scope));
            if (player != null) scope.put("player", scope, Context.javaToJS(player, scope));
            if (replay != null) scope.put("replay", scope, Context.javaToJS(replay, scope));
            if (film != null) scope.put("film", scope, Context.javaToJS(film, scope));
            if (bbsApi != null) scope.put("bbs", scope, Context.javaToJS(bbsApi, scope));

            cx.evaluateString(scope, src, "action-group <transition>", 1, null);
        }
        catch (Exception e)
        {
            BBSMod.LOGGER.error("[action-group] transition script error: {}", e.getMessage(), e);
        }
        finally
        {
            Context.exit();
        }
    }

    private static Scriptable info(Context cx, Scriptable scope, Clip c)
    {
        Scriptable o = cx.newObject(scope);
        o.put("title", o, c.title.get());
        o.put("tick", o, c.tick.get());
        o.put("duration", o, c.duration.get());
        o.put("id", o, c.id.get());
        return o;
    }
}
