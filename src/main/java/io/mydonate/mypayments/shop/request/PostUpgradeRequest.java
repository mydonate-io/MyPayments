package io.mydonate.mypayments.shop.request;

import io.mydonate.mypayments.debug.Debugger;
import io.mydonate.mypayments.monitoring.StatusMonitoring;
import io.mydonate.mypayments.shop.ShopSettings;
import org.jetbrains.annotations.NotNull;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class PostUpgradeRequest extends Request {

    private final ShopSettings settings;

    public PostUpgradeRequest(String url, ShopSettings settings) {
        super(url);
        this.settings = settings;
    }

    public void request(@NotNull String json) throws Exception {
        String urlStr = url.replace("{shopId}", settings.getShopId()).replace("{serverId}", settings.getServerId());
        HttpURLConnection connection = createConnection(urlStr);
        try (OutputStream os = connection.getOutputStream()) {
            byte[] input = json.getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
        }
        int code = connection.getResponseCode();
        if(code != 200) {
            Debugger.warning("Please, verify configuration at smart upgrade section");
            StatusMonitoring.pushError();
        }
    }

    private @NotNull HttpURLConnection createConnection(@NotNull String urlStr) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(urlStr).openConnection();
        connection.setRequestMethod("POST");
        connection.setRequestProperty("X-Shop-Key", settings.getShopKey());
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setDoOutput(true);
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(5000);
        return connection;
    }

}
