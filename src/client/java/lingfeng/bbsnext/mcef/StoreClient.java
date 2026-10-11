package lingfeng.bbsnext.mcef;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import net.minecraft.client.Minecraft;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

/**
 * 社区商店客户端：插件经 {@code PluginAPI.publishStoreItem} 上架模板。
 *
 * <p>① 用游戏内正版会话 token 向商店 {@code /api/auth/verify} 换会话（服务端向 Mojang
 * entitlements 求证拥有 Java 版）→ ② {@code POST /api/templates} 上架。</p>
 *
 * <p>商店地址读 {@code config/bbs-n/store.json} 的 {@code {"url":"http://[host]:port"}}，
 * 缺省 {@code http://localhost:8080}。</p>
 */
public final class StoreClient
{
    private StoreClient() {}

    private static final HttpClient HTTP = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(8))
        .build();

    private static String sessionToken;

    /** 返回商店模板 id（成功）或错误文本。 */
    public static String publish(JsonObject item)
    {
        try
        {
            String base = baseUrl();
            if (base == null) return "store-not-configured";

            if (sessionToken == null)
            {
                String accessToken = Minecraft.getInstance().getUser().getAccessToken();
                if (accessToken == null || accessToken.isEmpty()) return "no-mc-session";

                JsonObject body = new JsonObject();
                body.addProperty("accessToken", accessToken);
                JsonObject resp = post(base + "/api/auth/verify", body, null);
                if (resp == null || !resp.has("token")) return "verify-failed";
                sessionToken = resp.get("token").getAsString();
            }

            JsonObject resp = post(base + "/api/templates", item, sessionToken);
            return resp == null ? "publish-failed" : (resp.has("id") ? resp.get("id").getAsString() : "publish-failed");
        }
        catch (Exception e)
        {
            return "publish-error: " + e.getMessage();
        }
    }

    private static String baseUrl()
    {
        try
        {
            Path p = Minecraft.getInstance().gameDirectory.toPath()
                .resolve("config").resolve("bbs-n").resolve("store.json");
            if (!Files.exists(p)) return "http://localhost:8080";
            JsonObject o = new Gson().fromJson(Files.readString(p), JsonObject.class);
            return o != null && o.has("url") ? o.get("url").getAsString() : "http://localhost:8080";
        }
        catch (Exception e)
        {
            return "http://localhost:8080";
        }
    }

    private static JsonObject post(String url, JsonObject body, String token) throws Exception
    {
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(url))
            .header("Content-Type", "application/json")
            .timeout(Duration.ofSeconds(20))
            .POST(HttpRequest.BodyPublishers.ofString(body.toString()));
        if (token != null) b.header("Cookie", "bbs_store_session=" + token);
        HttpResponse<String> r = HTTP.send(b.build(), HttpResponse.BodyHandlers.ofString());
        if (r.statusCode() / 100 != 2) return null;
        return new Gson().fromJson(r.body(), JsonObject.class);
    }
}
