package lingfeng.bbsnext.utils.manager.storage;

import lingfeng.bbsnext.data.DataToString;
import lingfeng.bbsnext.data.types.MapType;

import java.io.File;
import java.io.IOException;

public class JSONLikeStorage implements IDataStorage
{
    private boolean json;

    public JSONLikeStorage json()
    {
        this.json = true;

        return this;
    }

    @Override
    public MapType load(File file) throws IOException
    {
        return (MapType) DataToString.read(file);
    }

    @Override
    public void save(File file, MapType data) throws IOException
    {
        DataToString.write(file, data, this.json);
    }
}