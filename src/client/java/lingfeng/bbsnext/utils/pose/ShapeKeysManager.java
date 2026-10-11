package lingfeng.bbsnext.utils.pose;

import lingfeng.bbsnext.cubic.model.ModelManager;
import lingfeng.bbsnext.resources.Link;
import lingfeng.bbsnext.utils.presets.DataManager;

public class ShapeKeysManager extends DataManager
{
    public static final ShapeKeysManager INSTANCE = new ShapeKeysManager();

    @Override
    protected Link getFile(String group)
    {
        return Link.assets(ModelManager.MODELS_PREFIX + group + "/shape_keys.json");
    }
}
