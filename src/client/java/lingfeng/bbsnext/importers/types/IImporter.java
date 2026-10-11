package lingfeng.bbsnext.importers.types;

import lingfeng.bbsnext.BBSMod;
import lingfeng.bbsnext.importers.ImporterContext;
import lingfeng.bbsnext.l10n.keys.IKey;

import java.io.File;

public interface IImporter
{
    public IKey getName();

    public default File getDefaultFolder()
    {
        return BBSMod.getAssetsFolder();
    }

    public boolean canImport(ImporterContext context);

    public void importFiles(ImporterContext context);
}
