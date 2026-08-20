package io.mydonate.mypayments;

import io.mydonate.mypayments.animation.AnimationService;
import io.mydonate.mypayments.announcement.AnnouncementService;
import io.mydonate.mypayments.cart.CartService;
import io.mydonate.mypayments.command.CommandService;
import io.mydonate.mypayments.configuration.ConfigurationService;
import io.mydonate.mypayments.debug.Debugger;
import io.mydonate.mypayments.log.LogsService;
import io.mydonate.mypayments.menu.MenuService;
import io.mydonate.mypayments.messenger.MessengerService;
import io.mydonate.mypayments.metric.Metrics;
import io.mydonate.mypayments.shop.ShopService;
import io.mydonate.mypayments.upgrade.UpgradeService;
import lombok.Getter;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

@Getter
public final class MyPaymentsPlugin extends JavaPlugin {

    public static final int METRICS_SERVICE_ID = 29637;

    @Getter
    private static MyPaymentsPlugin plugin;
    @Getter
    private static LuckPerms luckPerms = null;

    private ConfigurationService configurationService;
    private UpgradeService upgradeService;
    private AnnouncementService announcementService;
    private CartService cartService;
    private MenuService menuService;
    private MessengerService messengerService;
    private LogsService logsService;
    private ShopService shopService;
    private AnimationService animationService;
    private CommandService commandService;

    private Metrics metrics;

    @Override
    public void onEnable() {
        plugin = this;
        if (!createDirs()) {
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        if(getServer().getPluginManager().isPluginEnabled("LuckPerms")) {
            luckPerms = LuckPermsProvider.get();
        }

        configurationService = new ConfigurationService(this);
        configurationService.enable();

        new Debugger(this, configurationService);

        upgradeService = new UpgradeService(this, configurationService);
        upgradeService.enable();
        announcementService = new AnnouncementService(this, configurationService);
        announcementService.enable();
        cartService = new CartService(this, configurationService);
        cartService.enable();
        menuService = new MenuService(this);
        menuService.enable();
        messengerService = new MessengerService(this, configurationService);
        messengerService.enable();
        logsService = new LogsService(this, configurationService);
        logsService.enable();
        shopService = new ShopService(this, configurationService, announcementService, cartService,
                messengerService, logsService, upgradeService);
        shopService.enable();
        animationService = new AnimationService(this, configurationService);
        animationService.enable();
        commandService = new CommandService(this, configurationService, cartService, announcementService);
        commandService.enable();

        metrics = new Metrics(this, METRICS_SERVICE_ID);
    }

    private boolean createDirs() {
        if (!getDataFolder().exists() && !getDataFolder().mkdirs()) return false;
        File localStorageDir = new File(getDataFolder(), "local");
        if (!localStorageDir.exists() && !localStorageDir.mkdirs()) return false;
        return true;
    }

    public void reload() {
        configurationService.reload();
        upgradeService.reload();
        announcementService.reload();
        cartService.reload();
        menuService.reload();
        messengerService.reload();
        logsService.reload();
        shopService.reload();
        animationService.reload();
        commandService.reload();
    }

    @Override
    public void onDisable() {
        if (metrics != null) metrics.shutdown();

        if (commandService != null) commandService.disable();
        if (animationService != null) animationService.disable();
        if (shopService != null) shopService.disable();
        if (logsService != null) logsService.disable();
        if (messengerService != null) messengerService.disable();
        if (menuService != null) menuService.disable();
        if (cartService != null) cartService.disable();
        if (announcementService != null) announcementService.disable();
        if (upgradeService != null) upgradeService.disable();
        if (configurationService != null) configurationService.disable();
    }

}
