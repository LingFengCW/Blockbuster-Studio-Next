package lingfeng.bbsnext.film;

import lingfeng.bbsnext.BBSMod;
import lingfeng.bbsnext.film.replays.Inventory;
import lingfeng.bbsnext.film.replays.Replay;
import lingfeng.bbsnext.film.replays.Replays;
import lingfeng.bbsnext.film.replays.MaterialClips;
import lingfeng.bbsnext.settings.values.core.ValueGroup;
import lingfeng.bbsnext.settings.values.core.ValueString;
import lingfeng.bbsnext.settings.values.numeric.ValueFloat;
import lingfeng.bbsnext.settings.values.numeric.ValueInt;
import lingfeng.bbsnext.settings.values.numeric.ValueLong;
import lingfeng.bbsnext.utils.clips.Clips;

public class Film extends ValueGroup
{
    public final Clips camera = new Clips("camera", BBSMod.getFactoryCameraClips());
    public final Replays replays = new Replays("replays");
    public final CameraGroups cameraGroups = new CameraGroups("camera_groups");
    /* Multi-track material timeline carried by the camera replay: skin/model/
     * equipment clips applied to the first-person actor while the camera plays. */
    public final MaterialClips cameraMaterials = new MaterialClips("camera_materials");

    /* Timeline markers (tick positions dropped by the user). Persisted on the
     * film so they survive editor reloads and travel with the project file. */
    public final MarkerList markers = new MarkerList("markers");

    public final Inventory inventory = new Inventory("inventory");
    public final ValueFloat hp = new ValueFloat("hp", 20F);
    public final ValueFloat hunger = new ValueFloat("hunger", 20F);
    public final ValueInt xpLevel = new ValueInt("xp_level", 0);
    public final ValueFloat xpProgress = new ValueFloat("xp_progress", 0F);

    public final ValueString description = new ValueString("description", "");
    public final ValueLong timeSpent = new ValueLong("time_spent", 0L);

    public Film()
    {
        super("");

        this.add(this.camera);
        this.add(this.replays);
        this.add(this.cameraGroups);
        this.add(this.cameraMaterials);
        this.add(this.markers);

        this.add(this.inventory);
        this.add(this.hp);
        this.add(this.hunger);
        this.add(this.xpLevel);
        this.add(this.xpProgress);

        this.add(this.description);
        this.add(this.timeSpent);
    }

    public Replay getFirstPersonReplay()
    {
        for (Replay replay : this.replays.getList())
        {
            if (replay.fp.get())
            {
                return replay;
            }
        }

        return null;
    }

    public boolean hasFirstPerson()
    {
        return this.getFirstPersonReplay() != null;
    }
}