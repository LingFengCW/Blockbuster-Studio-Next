package lingfeng.bbsnext.utils.manager.storage;

import lingfeng.bbsnext.data.storage.DataFileStorage;
import lingfeng.bbsnext.data.storage.DataGzipStorage;
import lingfeng.bbsnext.data.types.MapType;

import java.io.File;
import java.io.IOException;

public class CompressedDataStorage implements IDataStorage
{
    @Override
    public MapType load(File file) throws IOException
    {
        return (MapType) createStorage(file).read();
    }

    @Override
    public void save(File file, MapType data) throws IOException
    {
        this.createStorage(file).write(data);
    }

    private DataGzipStorage createStorage(File file)
    {
        return new DataGzipStorage(new DataFileStorage(file));
    }
}