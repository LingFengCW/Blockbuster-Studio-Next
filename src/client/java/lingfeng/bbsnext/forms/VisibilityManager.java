package lingfeng.bbsnext.forms;

import lingfeng.bbsnext.BBSMod;
import lingfeng.bbsnext.data.DataToString;
import lingfeng.bbsnext.data.types.BaseType;
import lingfeng.bbsnext.data.types.MapType;
import lingfeng.bbsnext.settings.values.numeric.ValueBoolean;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import lingfeng.bbsnext.BBSModClient;

public class VisibilityManager
{
    private final List<ValueBoolean> visibility = new ArrayList<>();

    public ValueBoolean get(String id)
    {
        return this.get(id, true);
    }

    public ValueBoolean get(String id, boolean defaultValue)
    {
        for (ValueBoolean visibility : this.visibility)
        {
            if (visibility.getId().equals(id))
            {
                return visibility;
            }
        }

        ValueBoolean value = new ValueBoolean(id, defaultValue);

        value.postCallback((v, f) ->
        {
            if (f != 1) this.write();
        });
        this.visibility.add(value);

        return value;
    }

    public void remove(String id)
    {
        this.visibility.removeIf(visibility -> visibility.getId().equals(id));

        this.write();
    }

    public void read()
    {
        File file = BBSMod.getSettingsPath("categories.json");

        /* 首次运行 / 新建项目本来就没有这个文件 —— 那是正常状态，用默认值即可，
           不是异常。原先把 FileNotFoundException 打进 ERROR，每开一个新项目都刷一条
           十几行的栈（写文件时自然会创建它）。 */
        if (file == null || !file.isFile())
        {
            return;
        }

        try
        {
            BaseType data = DataToString.read(file);

            if (data instanceof MapType map)
            {
                for (String key : map.keys())
                {
                    this.get(key, map.getBool(key)).set(map.getBool(key), 1);
                }
            }
        }
        catch (IOException e)
        {
            BBSModClient.LOGGER.error("Exception", e);
        }
    }

    public void write()
    {
        MapType type = new MapType();

        for (ValueBoolean value : this.visibility)
        {
            type.putBool(value.getId(), value.get());
        }

        DataToString.writeSilently(BBSMod.getSettingsPath("categories.json"), type, true);
    }
}
