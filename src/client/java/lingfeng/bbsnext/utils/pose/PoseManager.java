package lingfeng.bbsnext.utils.pose;

import lingfeng.bbsnext.cubic.model.ModelManager;
import lingfeng.bbsnext.resources.Link;
import lingfeng.bbsnext.utils.presets.DataManager;

public class PoseManager extends DataManager
{
    public static final PoseManager INSTANCE = new PoseManager();

    @Override
    protected Link getFile(String group)
    {
        return Link.assets(ModelManager.MODELS_PREFIX + group + "/poses.json");
    }
}
