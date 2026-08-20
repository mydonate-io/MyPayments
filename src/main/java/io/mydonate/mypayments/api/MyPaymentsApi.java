package io.mydonate.mypayments.api;

import io.mydonate.mypayments.MyPaymentsPlugin;
import io.mydonate.mypayments.animation.AnimationService;
import io.mydonate.mypayments.announcement.AnnouncementService;
import io.mydonate.mypayments.cart.CartService;
import io.mydonate.mypayments.configuration.ConfigurationService;
import io.mydonate.mypayments.debug.Debugger;
import io.mydonate.mypayments.log.LogsService;
import io.mydonate.mypayments.messenger.MessengerService;
import org.jetbrains.annotations.NotNull;

public class MyPaymentsApi {

    private static MyPaymentsPlugin plugin;

    public static void setPlugin(@NotNull MyPaymentsPlugin plugin) {
        if(MyPaymentsApi.plugin != null) {
            Debugger.error("MyPaymentsPlugin has been already initialized");
        } else {
            MyPaymentsApi.plugin = plugin;
        }
    }

    public static @NotNull AnnouncementService getAnnouncementService() {
        return plugin.getAnnouncementService();
    }

    public static @NotNull ConfigurationService getConfigurationService() {
        return plugin.getConfigurationService();
    }

    public static @NotNull MessengerService getMessengerService() {
        return plugin.getMessengerService();
    }

    public static @NotNull LogsService getLocalStorageService() {
        return plugin.getLogsService();
    }

    public static @NotNull CartService getCartService() {
        return plugin.getCartService();
    }

    public static @NotNull AnimationService getAnimationService() {
        return plugin.getAnimationService();
    }

}
