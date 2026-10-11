package lingfeng.bbsnext.audio;

import lingfeng.bbsnext.audio.ogg.VorbisReader;
import lingfeng.bbsnext.audio.wav.WaveReader;
import lingfeng.bbsnext.resources.AssetProvider;
import lingfeng.bbsnext.resources.Link;

import java.io.InputStream;
import lingfeng.bbsnext.BBSMod;

public class AudioReader
{
    public static Wave read(AssetProvider provider, Link link) throws Exception
    {
        String pathLower = link.path.toLowerCase();

        if (!pathLower.endsWith(".wav") && !pathLower.endsWith(".ogg"))
        {
            return null;
        }

        /* BBSMod.LOGGER.info("Reading: " + link); */

        try (InputStream asset = provider.getAsset(link))
        {
            if (pathLower.endsWith(".wav"))
            {
                return new WaveReader().read(asset);
            }
            else if (pathLower.endsWith(".ogg"))
            {
                return VorbisReader.read(link, asset);
            }
        }

        throw new IllegalStateException("Given link " + link + " isn't a Wave or a Vorbis file!");
    }
}