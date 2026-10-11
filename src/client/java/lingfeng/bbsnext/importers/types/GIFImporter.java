package lingfeng.bbsnext.importers.types;

import lingfeng.bbsnext.importers.ImporterContext;
import lingfeng.bbsnext.importers.ImporterUtils;
import lingfeng.bbsnext.l10n.keys.IKey;
import lingfeng.bbsnext.ui.UIKeys;
import lingfeng.bbsnext.utils.FFMpegUtils;
import lingfeng.bbsnext.utils.StringUtils;

import java.io.File;

public class GIFImporter implements IImporter
{
    @Override
    public IKey getName()
    {
        return UIKeys.IMPORTER_GIF;
    }

    @Override
    public boolean canImport(ImporterContext context)
    {
        return ImporterUtils.checkFileExtension(context.files, ".gif");
    }

    @Override
    public void importFiles(ImporterContext context)
    {
        for (File file : context.files)
        {
            String name = StringUtils.removeExtension(file.getName()) + "_%d.png";
            File destination = context.getDestination(this);

            FFMpegUtils.execute(destination, "-y", "-i", file.getAbsolutePath(), ImporterUtils.getName(destination, name));
        }
    }
}
