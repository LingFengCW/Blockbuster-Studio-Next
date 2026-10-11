package lingfeng.bbsnext.importers.types;

import com.google.common.io.Files;
import lingfeng.bbsnext.importers.ImporterContext;
import lingfeng.bbsnext.importers.ImporterUtils;
import lingfeng.bbsnext.l10n.keys.IKey;
import lingfeng.bbsnext.ui.UIKeys;

import java.io.File;
import java.io.IOException;
import lingfeng.bbsnext.BBSModClient;

public class PNGImporter implements IImporter
{
    @Override
    public IKey getName()
    {
        return UIKeys.IMPORTER_PNG;
    }

    @Override
    public boolean canImport(ImporterContext context)
    {
        return ImporterUtils.checkFileExtension(context.files, ".png");
    }

    @Override
    public void importFiles(ImporterContext context)
    {
        for (File file : context.files)
        {
            try
            {
                File destination = context.getDestination(this);

                Files.copy(file, new File(destination, file.getName()));
            }
            catch (IOException e)
            {
                BBSModClient.LOGGER.error("Exception", e);
            }
        }
    }
}
