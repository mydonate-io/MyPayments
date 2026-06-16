package io.mydonate.mypayments.upgrade;

import io.mydonate.mypayments.configuration.ConfigFile;
import io.mydonate.mypayments.configuration.ConfigurationService;
import io.mydonate.mypayments.service.Service;
import io.mydonate.mypayments.upgrade.data.CategoryData;
import io.mydonate.mypayments.upgrade.data.ProductData;
import io.mydonate.mypayments.upgrade.listener.UpgradeListener;
import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class UpgradeService implements Service {

    private final Plugin plugin;
    private final ConfigFile configFile;

    private final UpgradeListener upgradeListener;

    @Getter
    private final Map<String, Map<String, Integer>> changes = new ConcurrentHashMap<>();

    public UpgradeService(Plugin plugin, ConfigurationService configurationService) {
        this.plugin = plugin;
        configFile = configurationService.getConfigFile();

        upgradeListener = new UpgradeListener(plugin, this);
    }

    @Override
    public void enable() {
        reload();
        upgradeListener.register();
    }

    @Override
    public void reload() {
        changes.clear();
        calculateChanges();
    }

    @Override
    public void disable() {
        upgradeListener.unregister();
    }

    private void calcPlayer(@NotNull Player player) {
        Map<String, Integer> stats = new ConcurrentHashMap<>();
        for (Map.Entry<String, CategoryData> categoryEntry : configFile.getSmartUpgrade().getCategories().entrySet()) {
            boolean found = false;
            for (ProductData productData : categoryEntry.getValue().getProducts()) {
                if(productData.getRequirement().check(player)) {
                    stats.put(categoryEntry.getKey(), productData.getId());
                    found = true;
                    break;
                }
            }
            if(!found) stats.put(categoryEntry.getKey(), 0);
        }
        changes.put(player.getName(), stats);
    }

    public void onJoin(@NotNull Player player) {
        calcPlayer(player);
    }

    public void calculateChanges() {
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            if (player == null) continue;
            calcPlayer(player);
        }
    }

    public void clearChanges() {
        changes.clear();
    }

}
