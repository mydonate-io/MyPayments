package io.mydonate.mypayments.command;

import io.mydonate.mypayments.MyPaymentsPlugin;
import io.mydonate.mypayments.announcement.AnnouncementService;
import io.mydonate.mypayments.cart.CartService;
import io.mydonate.mypayments.configuration.ConfigurationService;
import io.mydonate.mypayments.service.Service;
import org.bukkit.plugin.java.JavaPlugin;

public class CommandService implements Service {

    private final JavaPlugin plugin;

    private final AdminCommand adminCommand;
    private final CartCommand cartCommand;

    public CommandService(MyPaymentsPlugin plugin, ConfigurationService configurationService,
                          CartService cartService, AnnouncementService announcementService) {
        this.plugin = plugin;

        adminCommand = new AdminCommand(plugin, configurationService);
        cartCommand = new CartCommand(configurationService, cartService, announcementService);
    }

    @Override
    public void enable() {
        adminCommand.register(plugin);
        cartCommand.register(plugin);
    }

}
