package lingfeng.bbsnext.settings;

import lingfeng.bbsnext.data.DataToString;
import lingfeng.bbsnext.data.types.BaseType;
import lingfeng.bbsnext.data.types.MapType;
import lingfeng.bbsnext.settings.values.core.ValueGroup;
import lingfeng.bbsnext.settings.values.base.BaseValue;
import lingfeng.bbsnext.ui.utils.icons.Icon;
import lingfeng.bbsnext.utils.IOUtils;

import java.io.File;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import lingfeng.bbsnext.BBSMod;

public class Settings extends BaseValue
{
    public final Icon icon;
    public final File file;

    public final Map<String, ValueGroup> categories = new LinkedHashMap<>();

    public Settings(Icon icon, String id, File file)
    {
        super(id);

        this.icon = icon;
        this.file = file;
    }

    @Override
    public void postNotify(BaseValue value, int flag)
    {
        this.saveLater();
    }

    /**
     * Get a value from category by their ids
     */
    public BaseValue get(String category, String value)
    {
        ValueGroup cat = this.categories.get(category);

        if (cat != null)
        {
            return cat.get(value);
        }

        return null;
    }

    /**
     * Save later in a separate thread
     */
    public void saveLater()
    {
        SettingsThread.add(this);
    }

    /**
     * Save config to default location
     */
    public void save()
    {
        this.save(this.file);
    }

    /**
     * Save config to given file
     */
    public boolean save(File file)
    {
        try
        {
            if (file != null)
            {
                if (!file.getParentFile().isDirectory())
                {
                    file.getParentFile().mkdirs();
                }

                IOUtils.writeText(file, this.toJson());
            }

            return true;
        }
        catch (IOException e)
        {
            BBSMod.LOGGER.error("Exception", e);
        }

        return false;
    }

    /**
     * Convert this config into JSON string
     */
    public String toJson()
    {
        return DataToString.toString(this.toData(), true);
    }

    @Override
    public BaseType toData()
    {
        MapType root = new MapType();

        for (Map.Entry<String, ValueGroup> entry : this.categories.entrySet())
        {
            root.put(entry.getKey(), entry.getValue().toData());
        }

        return root;
    }

    @Override
    public void fromData(BaseType data)
    {
        if (!data.isMap())
        {
            return;
        }

        MapType map = data.asMap();

        for (Map.Entry<String, ValueGroup> entry : this.categories.entrySet())
        {
            entry.getValue().fromData(map.getMap(entry.getKey()));
        }
    }
}