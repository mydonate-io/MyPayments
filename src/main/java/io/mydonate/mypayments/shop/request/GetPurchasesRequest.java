package io.mydonate.mypayments.shop.request;

import io.mydonate.mypayments.debug.Debugger;
import io.mydonate.mypayments.monitoring.StatusMonitoring;
import io.mydonate.mypayments.shop.ShopSettings;
import io.mydonate.mypayments.util.JsonUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

public class GetPurchasesRequest extends Request {

    private final UUID pluginUniqueId;
    private final ShopSettings settings;

    public GetPurchasesRequest(String url, UUID pluginUniqueId, ShopSettings settings) {
        super(url);
        this.pluginUniqueId = pluginUniqueId;
        this.settings = settings;
    }

    public @Nullable Result[] request() throws Exception {
        String urlStr = url.replace("{shopId}", settings.getShopId())
                .replace("{serverId}", settings.getServerId());
        HttpURLConnection connection = createConnection(urlStr);
        int responseCode = connection.getResponseCode();

        Result[] result = null;
        if (responseCode == 200) {
            StringBuilder response = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) {
                    response.append(line);
                }
            }
            result = JsonUtil.deserialize(response.toString(), Result[].class);
            if (result == null) {
                StatusMonitoring.pushError();
                Debugger.warning("Not correct GET result format (null)");
            }
        } else {
            switch (responseCode) {
                case 401: {
                    StatusMonitoring.pushError();
                    Debugger.warning("Failed get purchases. Authentication required. Response code: " + responseCode);
                    break;
                }
                case 403: {
                    StatusMonitoring.pushError();
                    Debugger.warning("Failed get purchases. Server does not belong to this shop. Response code: " + responseCode);
                    break;
                }
                case 404: {
                    StatusMonitoring.pushError();
                    Debugger.warning("Failed get purchases. Shop not found. Response code: " + responseCode);
                    break;
                }
                case 500: {
                    StatusMonitoring.pushError();
                    Debugger.warning("Failed get purchases. Internal Server Error. Response code: " + responseCode);
                    break;
                }
            }
        }
        connection.disconnect();
        return result;
    }

    private @NotNull HttpURLConnection createConnection(@NotNull String urlStr) throws Exception {
        URL url = new URL(urlStr);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        connection.setRequestProperty("X-Shop-Key", settings.getShopKey());
        connection.setRequestProperty("Plugin-UUID", pluginUniqueId.toString());
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(5000);
        return connection;
    }

    @Getter
    @AllArgsConstructor
    public static class Result {
        private final int id;
        private final int product_id;
        private final String name;
        private final int price;
        private final int amount;
        private final String nickname;
        private final String[] commands;
    }

}
