package lingfeng.bbsnext.importers.types;

import lingfeng.bbsnext.importers.ImporterContext;
import lingfeng.bbsnext.importers.ImporterUtils;
import lingfeng.bbsnext.l10n.keys.IKey;
import lingfeng.bbsnext.utils.FFMpegUtils;
import lingfeng.bbsnext.utils.StringUtils;

import java.io.File;

public class ToPNGImporter implements IImporter
{
    private final IKey name;
    private final String[] extensions;

    public ToPNGImporter(IKey name, String... extensions)
    {
        this.name = name;
        this.extensions = extensions;
    }

    @Override
    public IKey getName()
    {
        return this.name;
    }

    @Override
    public boolean canImport(ImporterContext context)
    {
        return ImporterUtils.checkFileExtension(context.files, this.extensions);
    }

    @Override
    public void importFiles(ImporterContext context)
    {
        for (File file : context.files)
        {
            String name = StringUtils.removeExtension(file.getName()) + ".png";
            File destination = context.getDestination(this);

            FFMpegUtils.execute(destination, "-y", "-i", file.getAbsolutePath(), ImporterUtils.getName(destination, name));
        }
    }
}
