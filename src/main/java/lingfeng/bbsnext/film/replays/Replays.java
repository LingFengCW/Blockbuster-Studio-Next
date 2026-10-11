package lingfeng.bbsnext.film.replays;

import lingfeng.bbsnext.settings.values.core.ValueList;
import lingfeng.bbsnext.utils.CollectionUtils;

public class Replays extends ValueList<Replay>
{
    public Replays(String id)
    {
        super(id);
    }

    public Replay addReplay()
    {
        Replay replay = new Replay(String.valueOf(this.list.size()));

        this.preNotify();
        this.add(replay);
        this.postNotify();

        return replay;
    }

    public void remove(Replay replay)
    {
        int index = CollectionUtils.getIndex(this.list, replay);

        if (CollectionUtils.inRange(this.list, index))
        {
            this.preNotify();
            this.list.remove(index);
            this.sync();
            this.postNotify();
        }
    }

    @Override
    protected Replay create(String id)
    {
        return new Replay(id);
    }
}