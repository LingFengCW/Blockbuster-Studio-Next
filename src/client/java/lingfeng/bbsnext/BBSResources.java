package lingfeng.bbsnext;

import lingfeng.bbsnext.utils.watchdog.WatchDog;
import net.minecraft.client.Minecraft;

import java.io.File;

public class BBSResources
{
    private static WatchDog watchDog;

    public static void init()
    {
        setupWatchdog();

        BBSModClient.getFormCategories().setup();
    }

    public static void setupWatchdog()
    {
        /* Stop any previous watchdog thread before creating a new one (retry guard). */
        stopWatchdog();

        File assetsFolder = BBSMod.getAssetsFolder();

        watchDog = new WatchDog(assetsFolder, false, (runnable) -> Minecraft.getInstance().execute(runnable));
        watchDog.getProxy().register(BBSModClient.getTextures());
        watchDog.getProxy().register(BBSModClient.getModels());
        watchDog.getProxy().register(BBSModClient.getSounds());
        watchDog.getProxy().register(BBSModClient.getFormCategories());

        watchDog.start();
    }

    public static void stopWatchdog()
    {
        if (watchDog != null)
        {
            watchDog.stop();
            watchDog = null;
        }
    }

    public static void tick()
    {
        if (watchDog != null)
        {
            watchDog.getProxy().tick();
        }
    }
}


