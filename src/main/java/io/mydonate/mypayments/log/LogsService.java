package io.mydonate.mypayments.log;

import io.mydonate.mypayments.configuration.ConfigFile;
import io.mydonate.mypayments.configuration.ConfigurationService;
import io.mydonate.mypayments.service.Service;
import io.mydonate.mypayments.util.FileUtil;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class LogsService implements Service {

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
    private final Plugin plugin;
    private final ConfigFile configFile;

    public LogsService(Plugin plugin, ConfigurationService configurationService) {
        this.plugin = plugin;
        this.configFile = configurationService.getConfigFile();
    }

    public void addPayment(@NotNull String productName, @NotNull String playerName, int amount, int price, int paymentId) {
        if (configFile.isLogsPaymentsEnabled()) {
            String time = Instant.ofEpochMilli(System.currentTimeMillis())
                    .atZone(ZoneId.systemDefault())
                    .format(formatter);
            String text = configFile.getLogsPaymentsFormat()
                    .replace("{date}", LocalDate.now().format(DateTimeFormatter.ISO_DATE))
                    .replace("{time}", time)
                    .replace("{playerName}", playerName)
                    .replace("{product}", productName)
                    .replace("{amount}", amount + "")
                    .replace("{price}", price + "")
                    .replace("{paymentId}", paymentId + "");
            FileUtil.appendToFile(plugin.getDataFolder() + "/local/payments.txt", text);
        }
    }

}
