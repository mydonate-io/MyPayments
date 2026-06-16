package io.mydonate.mypayments.shop.request;

import io.mydonate.mypayments.debug.Debugger;
import io.mydonate.mypayments.monitoring.StatusMonitoring;
import io.mydonate.mypayments.shop.ShopSettings;
import org.jetbrains.annotations.NotNull;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

public class PostPurchasesRequest extends Request {

    private final UUID pluginUniqueId;
    private final ShopSettings settings;

    public PostPurchasesRequest(String url, UUID pluginUniqueId, ShopSettings settings) {
        super(url);
        this.pluginUniqueId = pluginUniqueId;
        this.settings = settings;
    }

    public boolean request(int purchaseId) throws Exception {
        String urlStr = url.replace("{shopId}", settings.getShopId()).replace("{purchaseId}", purchaseId + "");
        HttpURLConnection connection = createConnection(urlStr);
        try (OutputStream os = connection.getOutputStream();) {
            byte[] input = "{}".getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
        }
        int responseCode = connection.getResponseCode();
        switch (responseCode) {
            case 204: {
                return true;
            }
            case 401: {
                StatusMonitoring.pushError();
                Debugger.warning("Failed to approve purchase with id " + purchaseId + ". Authentication required. Response code: " + responseCode);
                return false;
            }
            case 403: {
                StatusMonitoring.pushError();
                Debugger.warning("Failed to approve purchase with id " + purchaseId + ". Access denied. Response code: " + responseCode);
                return false;
            }
            case 404: {
                StatusMonitoring.pushError();
                Debugger.warning("Failed to approve purchase with id " + purchaseId + ". Shop not found. Response code: " + responseCode);
                return false;
            }
            case 500: {
                StatusMonitoring.pushError();
                Debugger.warning("Failed to approve purchase with id " + purchaseId + ". Internal Server Error. Response code: " + responseCode);
                return false;
            }
            default: {
                StatusMonitoring.pushError();
                return false;
            }
        }
    }

    private @NotNull HttpURLConnection createConnection(@NotNull String urlStr) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(urlStr).openConnection();
        connection.setRequestMethod("POST");
        connection.setRequestProperty("X-Shop-Key", settings.getShopKey());
        connection.setRequestProperty("Plugin-UUID", pluginUniqueId.toString());
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setDoOutput(true);
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(5000);
        return connection;
    }

}
