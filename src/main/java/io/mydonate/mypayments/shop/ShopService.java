package io.mydonate.mypayments.shop;

import io.mydonate.mypayments.announcement.AnnouncementService;
import io.mydonate.mypayments.api.event.PurchaseApproveEvent;
import io.mydonate.mypayments.cart.CartService;
import io.mydonate.mypayments.configuration.CartFile;
import io.mydonate.mypayments.configuration.ConfigFile;
import io.mydonate.mypayments.configuration.ConfigurationService;
import io.mydonate.mypayments.debug.Debugger;
import io.mydonate.mypayments.log.LogsService;
import io.mydonate.mypayments.messenger.MessengerService;
import io.mydonate.mypayments.service.Service;
import io.mydonate.mypayments.shop.request.GetPurchasesRequest;
import io.mydonate.mypayments.shop.request.PostPurchasesRequest;
import io.mydonate.mypayments.shop.request.PostUpgradeRequest;
import io.mydonate.mypayments.upgrade.UpgradeService;
import io.mydonate.mypayments.util.JsonUtil;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ShopService implements Service {

    private static final String GET_URL = "https://api.mydonate.io/api/v1/shops/{shopId}/purchases/pending?server_id={serverId}";
    private static final String POST_URL = "https://api.mydonate.io/api/v1/shops/{shopId}/purchases/{purchaseId}/approve";
    private static final String UPGRADE_POST_URL = "https://api.mydonate.io/api/v1/shops/{shopId}/upgrade?server_id={serverId}";

    private final UUID uniqueId = UUID.randomUUID();
    private final Plugin plugin;
    private final ConfigFile configFile;
    private final CartFile cartFile;

    private final AnnouncementService announcementService;
    private final CartService cartService;
    private final MessengerService messengerService;
    private final LogsService logsService;
    private final UpgradeService upgradeService;

    private ShopSettings shopSettings;
    private BukkitTask task;

    public ShopService(Plugin plugin, ConfigurationService configurationService,
                       AnnouncementService announcementService, CartService cartService,
                       MessengerService messengerService, LogsService logsService,
                       UpgradeService upgradeService) {
        this.plugin = plugin;
        this.configFile = configurationService.getConfigFile();
        this.cartFile = configurationService.getCartFile();

        this.announcementService = announcementService;
        this.cartService = cartService;
        this.messengerService = messengerService;
        this.logsService = logsService;
        this.upgradeService = upgradeService;
    }

    @Override
    public void enable() {
        reload();
        task = plugin.getServer().getScheduler().runTaskTimerAsynchronously(plugin, new Runnable() {
            private int timePassed = 0;

            @Override
            public void run() {
                if (timePassed >= configFile.getSettingsRequestDelay()) {
                    requests();
                    timePassed = 0;
                } else {
                    timePassed++;
                }
            }
        }, 20, 20);
    }

    @Override
    public void reload() {
        shopSettings = new ShopSettings(configFile.getSettingsShopShopId(), configFile.getSettingsShopShopKey(), configFile.getSettingsShopServerId());
    }

    @Override
    public void disable() {
        if (task != null) {
            task.cancel();
            task = null;
        }
    }

    private void requests() {
        try {
            applyPurchases();
            applyUpgrades();
        } catch (Exception e) {
            Debugger.warning("Request to donate site is failed.", e);
        }
    }

    private void applyUpgrades() throws Exception {
        upgradeService.calculateChanges();
        Map<String, Map<String, Integer>> changes = upgradeService.getChanges();
        if (changes.isEmpty()) return;
        String json = JsonUtil.serialize(changes);
        new PostUpgradeRequest(UPGRADE_POST_URL, shopSettings).request(json);
        upgradeService.clearChanges();
    }

    private void applyPurchases() throws Exception {
        GetPurchasesRequest.Result[] results = new GetPurchasesRequest(GET_URL, uniqueId, shopSettings).request();
        if (results == null) return;
        Debugger.info("GET return " + results.length + " results");

        List<GetPurchasesRequest.Result> resultsRemaining = new ArrayList<>();
        for (GetPurchasesRequest.Result result : results) {
            if (new PostPurchasesRequest(POST_URL, uniqueId, shopSettings).request(result.getId())) {
                sendMessageToMessenger(result);
                logToStorage(result);

                boolean toCart = false;
                if (cartFile.isEnabled() && !cartFile.getExcludeProducts().contains(result.getProduct_id())) {
                    Player player = plugin.getServer().getPlayer(result.getNickname());
                    if (!cartFile.isOnlyForOffline()) toCart = true;
                    if (player == null) toCart = true;
                }
                if (toCart) addToCart(result);
                else resultsRemaining.add(result);
                PurchaseApproveEvent event = new PurchaseApproveEvent(result);
                plugin.getServer().getPluginManager().callEvent(event);
            }
        }

        if (!resultsRemaining.isEmpty()) {
            plugin.getServer().getScheduler().runTask(plugin, () -> {
                ConsoleCommandSender sender = plugin.getServer().getConsoleSender();
                for (GetPurchasesRequest.Result result : resultsRemaining) {
                    for (String command : result.getCommands()) {
                        Debugger.info("Executing command: " + command);
                        plugin.getServer().dispatchCommand(sender, command
                                .replace("{user}", result.getNickname())
                                .replace("{amount}", result.getAmount() + ""));
                    }
                    sendAnnouncements(result);
                }
            });
        }
    }

    private void addToCart(@NotNull GetPurchasesRequest.Result result) {
        List<String> commands = new ArrayList<>();
        for (String cmd : result.getCommands()) {
            commands.add(cmd.replace("{user}", result.getNickname())
                    .replace("{amount}", result.getAmount() + ""));
        }
        cartService.addToCart(result.getNickname(), result.getProduct_id(), result.getName(), result.getPrice(), result.getAmount(), commands);
    }

    private void sendMessageToMessenger(@NotNull GetPurchasesRequest.Result result) {
        messengerService.sendMessage("✅ Пришёл платёж: ID " + result.getId() + "\n\n"
                + "❓ Информация:\n👤 Никнейм: " + result.getNickname() + "\n"
                + "🛒 Товар: " + result.getName() + " (кол-во: x" + result.getAmount() + ")\n"
                + "🔥 Пришло с учётом комиссии сервиса: " + result.getPrice() + " рублей\n\n"
                + "❤️ Благодарим за использование MyDonate!");
    }

    private void logToStorage(@NotNull GetPurchasesRequest.Result result) {
        logsService.addPayment(result.getName(), result.getNickname(), result.getAmount(), result.getPrice(), result.getId());
    }

    private void sendAnnouncements(@NotNull GetPurchasesRequest.Result result) {
        announcementService.handle(result.getProduct_id(), result.getName(), result.getNickname(), result.getPrice(), result.getAmount());
    }


}
