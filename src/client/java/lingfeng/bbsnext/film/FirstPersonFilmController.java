package lingfeng.bbsnext.film;

import lingfeng.bbsnext.film.replays.Replay;
import lingfeng.bbsnext.forms.entities.IEntity;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;

public class FirstPersonFilmController extends WorldFilmController
{
    public FirstPersonFilmController(Film film)
    {
        super(film);
    }

    @Override
    protected void renderEntity(LevelRenderContext context, Replay replay, IEntity entity)
    {
        if (replay.fp.get())
        {
            return;
        }

        super.renderEntity(context, replay, entity);
    }
}
