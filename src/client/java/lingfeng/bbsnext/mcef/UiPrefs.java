package lingfeng.bbsnext.mcef;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Small persistent UI preferences that must survive a CEF cache wipe.
 *
 * <p>The MCEF browser profile (and with it {@code localStorage}) is deleted
 * whenever the page files are re-extracted, so anything remembered there is
 * unreliable: a flag like "the onboarding tour was already shown" would be
 * reset by a cache wipe and the tour would pop up again every time. Keeping it
 * here instead makes "shown exactly once" actually true.</p>
 *
 * <p>Stored in {@code <gameDir>/bbs/ui.json}.</p>
 */
public class UiPrefs
{
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static UiPrefs instance;

    /** True once the in-editor onboarding tour has actually been displayed. */
    public boolean tourSeen = false;

    public static UiPrefs get()
    {
        if (instance == null)
        {
            instance = load();
        }

        return instance;
    }

    private static Path file()
    {
        return FabricLoader.getInstance().getGameDir().resolve("bbs").resolve("ui.json");
    }

    private static UiPrefs load()
    {
        try
        {
            Path f = file();

            if (Files.exists(f))
            {
                UiPrefs u = GSON.fromJson(Files.readString(f), UiPrefs.class);

                if (u != null)
                {
                    return u;
                }
            }
        }
        catch (Exception ignored)
        {
            /* Corrupt or unreadable: fall back to defaults rather than failing. */
        }

        return new UiPrefs();
    }

    public void save()
    {
        try
        {
            Path f = file();

            Files.createDirectories(f.getParent());
            Files.writeString(f, GSON.toJson(this));
        }
        catch (Exception ignored)
        {
        }
    }
}
