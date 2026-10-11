package lingfeng.bbsnext.utils.manager;

import lingfeng.bbsnext.BBSSettings;
import lingfeng.bbsnext.data.types.MapType;
import lingfeng.bbsnext.settings.values.core.ValueGroup;
import lingfeng.bbsnext.utils.StringUtils;
import lingfeng.bbsnext.utils.manager.storage.IDataStorage;
import lingfeng.bbsnext.utils.manager.storage.JSONLikeStorage;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.function.Supplier;
import lingfeng.bbsnext.BBSMod;

/**
 * Base JSON manager which loads and saves different data
 * structures based upon Data API
 */
public abstract class BaseManager <T extends ValueGroup> extends FolderManager<T>
{
    protected IDataStorage storage = new JSONLikeStorage();
    protected boolean backUps;

    public BaseManager(Supplier<File> folder)
    {
        super(folder);
    }

    @Override
    public final T create(String id, MapType data)
    {
        T object = this.createData(id, data);

        object.setId(id);

        return object;
    }

    protected abstract T createData(String id, MapType mapType);

    @Override
    public T load(String id)
    {
        try
        {
            MapType mapType = this.storage.load(this.getFile(id));
            T data = this.create(id, mapType);

            return data;
        }
        catch (Exception e)
        {
            BBSMod.LOGGER.error("Exception", e);
        }

        return null;
    }

    @Override
    public boolean save(String id, MapType data)
    {
        File file = this.getFile(id);

        try
        {
            if (this.backUps)
            {
                String path = file.getParentFile().getAbsolutePath();
                Date date = new Date();
                String backupFileName = new SimpleDateFormat("yyyy_MM_dd_HH").format(date);

                if (BBSSettings.editorMinutesBackup.get())
                {
                    String minutes = new SimpleDateFormat("mm").format(date);
                    int m = (int) Math.floor(Integer.parseInt(minutes) / 10F);

                    backupFileName += "_" + m + "0";
                }

                String filename = StringUtils.fileName(id);
                File backupFile = new File(path, "_" + filename + "/" + filename + "." + backupFileName + this.getExtension());

                backupFile.getParentFile().mkdirs();

                if (file.exists())
                {
                    Files.copy(file.toPath(), backupFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
        catch (Exception e)
        {
            BBSMod.LOGGER.error("Exception", e);
        }

        try
        {
            this.storage.save(file, data);

            return true;
        }
        catch (Exception e)
        {
            BBSMod.LOGGER.error("Exception", e);
        }

        return false;
    }
}