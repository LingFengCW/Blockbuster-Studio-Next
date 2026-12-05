package lingfeng.bbsnext.update;

import lingfeng.bbsnext.mcef.MCEFUI;
import lingfeng.bbsnext.BBSMod;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Live supporters roster, pulled from the content repo
 * ({@code LingFengCW/Blockbuster-Studio-Next-Material}) instead of being baked
 * into the jar, so the list can change without shipping a new build.
 *
 * <p>Same transport as {@link LiveUi}: the raw file is resolved over DoH (which
 * sidesteps DNS poisoning) on a daemon thread, throttled to one fetch per five
 * minutes, and cached until the payload actually changes. The dashboard asks
 * {@link #getJson()} for the cached text; {@link #ensureChecked()} is the
 * throttled kick-off called from the bridge's state export.
 *
 * <p>The bundled {@code Supporters} data stays as the offline fallback, so the
 * page still renders a full roster while the repo (or the network) is down.
 */
public class RemoteSupporters
{
    /** Repo-relative path of the live supporters file. */
    public static final String FILE = "supporters.json";

    private static volatile String json;
    private static final AtomicBoolean checking = new AtomicBoolean(false);
    private static long lastCheckMs;

    /** Cached payload (raw JSON text), or null when nothing has been fetched. */
    public static String getJson()
    {
        return json;
    }

    /** Throttled kick-off; safe to call from every state export. */
    public static void ensureChecked()
    {
        long now = System.currentTimeMillis();

        if (now - lastCheckMs > 5 * 60 * 1000)
        {
            checkAsync();
        }
    }

    public static void checkAsync()
    {
        if (!checking.compareAndSet(false, true))
        {
            return;
        }

        Thread t = new Thread(() ->
        {
            try
            {
                lastCheckMs = System.currentTimeMillis();
                doCheck();
            }
            catch (Exception e)
            {
                BBSMod.LOGGER.warn("[RemoteSupporters] fetch failed: {}", e.getMessage());
            }
            finally
            {
                checking.set(false);
            }
        }, "bbs-supporters");

        /* Daemon: same rationale as UpdateChecker - never block JVM exit. */
        t.setDaemon(true);
        t.start();
    }

    private static void doCheck() throws Exception
    {
        String text = DoH.getText(UpdateConfig.supportersFileUrl()).trim();

        /* Only accept a JSON object, so a 404 page or an error body can never
         * replace the good roster with garbage. */
        if (text.isEmpty() || text.charAt(0) != '{')
        {
            return;
        }

        if (text.equals(json))
        {
            return; // unchanged since last fetch
        }

        json = text;

        /* Hand the fresh roster to whichever page is currently shown. */
        MCEFUI.pushState();
    }
}
