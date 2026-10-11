package lingfeng.bbsnext.importers.types;

import lingfeng.bbsnext.BBSMod;
import lingfeng.bbsnext.importers.ImporterContext;
import lingfeng.bbsnext.importers.ImporterUtils;
import lingfeng.bbsnext.l10n.keys.IKey;
import lingfeng.bbsnext.utils.FFMpegUtils;
import lingfeng.bbsnext.utils.StringUtils;

import java.io.File;

public class ToWAVImporter implements IImporter
{
    private final IKey name;
    private final String[] extensions;

    public ToWAVImporter(IKey name, String... extensions)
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
    public File getDefaultFolder()
    {
        return BBSMod.getAudioFolder();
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
            String name = StringUtils.removeExtension(file.getName()) + ".wav";
            File destination = context.getDestination(this);

            /* Force the audio to be mono */
            FFMpegUtils.execute(destination, "-y", "-i", file.getAbsolutePath(), "-ac", "1", ImporterUtils.getName(destination, name));
        }
    }
}
