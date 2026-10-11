package lingfeng.bbsnext.film;

import lingfeng.bbsnext.data.types.MapType;
import lingfeng.bbsnext.utils.manager.BaseManager;
import lingfeng.bbsnext.utils.manager.storage.CompressedDataStorage;

import java.io.File;
import java.util.function.Supplier;

public class FilmManager extends BaseManager<Film>
{
    public FilmManager(Supplier<File> folder)
    {
        super(folder);

        this.backUps = true;
        this.storage = new CompressedDataStorage();
    }

    @Override
    protected Film createData(String id, MapType mapType)
    {
        Film film = new Film();

        if (mapType != null)
        {
            film.fromData(mapType);
        }

        return film;
    }

    @Override
    protected String getExtension()
    {
        return ".dat";
    }
}