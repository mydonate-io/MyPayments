package io.mydonate.mypayments.configuration;

import io.mydonate.mypayments.upgrade.data.SmartUpgradeData;
import io.mydonate.mypayments.util.TextUtil;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import ru.basher.configuration.CommentConfigurationSection;
import ru.basher.configuration.CommentFileConfiguration;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
@RequiredArgsConstructor
public class ConfigFile implements ConfigurationFile {

    private final Plugin plugin;

    private boolean settingsDebugMode;
    private int settingsRequestDelay;
    private boolean settingsEnableMetrics;

    private String settingsShopShopId;
    private String settingsShopShopKey;
    private String settingsShopServerId;

    private boolean logsPaymentsEnabled;
    private String logsPaymentsFormat;

    private boolean messengersTelegramEnabled;
    private String messengersTelegramApiToken;
    private final List<String> messengersTelegramIds = new ArrayList<>();

    private final Map<Integer, List<String>> inGameAnnouncements = new HashMap<>();

    private SmartUpgradeData smartUpgrade;

    @Override
    public @NotNull String fileName() {
        return "config.yml";
    }

    @Override
    public void load(@NotNull CommentConfigurationSection config) {
        settingsDebugMode = config.getBoolean("settings.debugMode", false);
        settingsRequestDelay = Math.max(config.getInt("settings.requestDelay", 0), 20);
        settingsEnableMetrics = config.getBoolean("settings.enableMetrics", true);

        settingsShopShopId = config.getString("settings.shop.shopId", "");
        settingsShopShopKey = config.getString("settings.shop.shopKey", "");
        settingsShopServerId = config.getString("settings.shop.serverId", "");

        logsPaymentsEnabled = config.getBoolean("logs.payments.enabled", false);
        logsPaymentsFormat = config.getString("logs.payments.format", "");

        messengersTelegramEnabled = config.getBoolean("messengers.telegram.enabled", false);
        messengersTelegramApiToken = config.getString("messengers.telegram.apiToken", "");
        messengersTelegramIds.clear();
        messengersTelegramIds.addAll(config.getStringList("messengers.telegram.ids"));

        inGameAnnouncements.clear();
        CommentConfigurationSection inGameAnnouncementsSec = config.getConfigurationSection("inGameAnnouncements");
        if (inGameAnnouncementsSec != null) {
            for (String key : inGameAnnouncementsSec.getMap().keySet()) {
                CommentConfigurationSection keySec = inGameAnnouncementsSec.getConfigurationSection(key);
                if (keySec == null) continue;
                int identifier;
                try {
                    identifier = Integer.parseInt(key);
                } catch (NumberFormatException e) {
                    continue;
                }
                List<String> actions = new ArrayList<>();
                for (String str : keySec.getStringList("actions")) {
                    actions.add(TextUtil.toColor(str));
                }
                inGameAnnouncements.put(identifier, actions);
            }
        }

        CommentConfigurationSection smartUpgradeSec = config.getConfigurationSection("smartUpgrade");
        if (smartUpgradeSec != null) {
            smartUpgrade = new SmartUpgradeData(smartUpgradeSec);
        }
    }

//    @Override
//    public boolean commonRelocate() {
//        return true;
//    }
//
//    @Override
//    public void migrate(@NotNull MigrationContext ctx, int fromVersion, int toVersion) throws Exception {
//        MigrationChanges v1 = new FileChanges(1, "config.yml", fileName());
//        v1.setChangesTask((from, to) -> {
//            to.set("settings.debugMode", from.getBoolean("settings.debug-mode", false));
//            to.set("settings.requestDelay", Math.max(from.getInt("settings.request-delay", 0), 20));
//
//            to.set("settings.shop.shopId", from.getString("settings.shop.shop-id", ""));
//            to.set("settings.shop.shopKey", from.getString("settings.shop.shop-key", ""));
//            to.set("settings.shop.serverId", from.getString("settings.shop.server-id", ""));
//
//            to.set("logs.payments.enabled", from.getBoolean("local-storage.payments.enabled", false));
//            to.set("logs.payments.format", from.getString("local-storage.payments.format", "")
//                    .replace("<date>", "{date}")
//                    .replace("<time>", "{time}")
//                    .replace("<nickname>", "{playerName}")
//                    .replace("<product_name>", "{product}")
//                    .replace("<count>", "{amount}")
//                    .replace("<price>", "{price}")
//                    .replace("<payment_id>", "{paymentId}")
//            );
//
//            to.set("messengers.telegram.enabled", from.getBoolean("messengers.telegram.enabled", false));
//            to.set("messengers.telegram.apiToken", from.getString("messengers.telegram.api-token", ""));
//
//            to.set("messengers.telegram.ids", from.getStringList("messengers.telegram.ids"));
//
//            CommentConfigurationSection inGameAnnouncementsSec = to.getConfigurationSection("inGameAnnouncements");
//            CommentConfigurationSection oldInGameAnnouncementsSec = from.getConfigurationSection("in-game-announcements");
//            if (inGameAnnouncementsSec != null && oldInGameAnnouncementsSec != null) {
//                int i = 12345;
//                for (String key : oldInGameAnnouncementsSec.getMap().keySet()) {
//                    List<String> actions = oldInGameAnnouncementsSec.getStringList(key);
//                    if(actions.isEmpty()) continue;
//                    actions.replaceAll(string -> {
//                        if (string.startsWith("{SOUND}")) {
//                            string = string.replace("{SOUND}", "SOUND:") + ";1.0;1.0";
//                        }
//                        if (string.startsWith("{TITLE_MESSAGE}")) {
//                            string = string.replace("{TITLE_MESSAGE}", "TITLE:").replace("::", ";");
//                        }
//                        return string
//                                .replace("{CHAT_MESSAGE}", "BROADCAST:")
//                                .replace("{ACTIONBAR_MESSAGE}", "ACTIONBAR:")
//                                .replace("{COMMAND}", "COMMAND:")
//                                .replace("<nickname>", "{playerName}")
//                                .replace("<price>", "{price}")
//                                .replace("<product>", "{product}")
//                                .replace("<count>", "{amount}");
//                    });
//                    inGameAnnouncementsSec.set(i + ".actions", actions);
//                    i++;
//                }
//            }
//        });
//        v1.setCommonRelocate(true);
//        ctx.addChanges(v1);
//
//    }

    public void setDebugMode(boolean enable) {
        settingsDebugMode = enable;
        File file = new File(plugin.getDataFolder(), fileName());
        if (!file.exists()) plugin.saveResource(fileName(), false);
        CommentFileConfiguration config = new CommentFileConfiguration();
        config.load(file);
        config.set("settings.debugMode", enable);
        config.save(file);
    }

}
