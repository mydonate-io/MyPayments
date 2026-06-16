package io.mydonate.mypayments.debug;

import io.mydonate.mypayments.configuration.ConfigurationService;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

import java.util.logging.Level;
import java.util.logging.Logger;

@Getter
public class Debugger {

    private static Debugger instance = null;

    private final Plugin plugin;
    private final ConfigurationService configurationService;
    private final Logger logger;

    public Debugger(Plugin plugin, ConfigurationService configurationService) {
        instance = this;
        this.plugin = plugin;
        this.configurationService = configurationService;
        logger = plugin.getLogger();
    }

    public static void info(@NotNull String message) {
        if (instance == null || instance.getConfigurationService().getConfigFile().isSettingsDebugMode()) {
            infoForce(message);
        }
    }
    public static void infoForce(@NotNull String message) {
        if(instance == null) Bukkit.getLogger().info(message);
        else instance.getLogger().info(message);
    }
    public static void info(@NotNull Throwable throwable) {
        if (instance == null || instance.getConfigurationService().getConfigFile().isSettingsDebugMode()) {
            infoForce(throwable);
        }
    }
    public static void infoForce(@NotNull Throwable throwable) {
        if(instance == null) Bukkit.getLogger().log(Level.INFO, throwable.getMessage(), throwable);
        else instance.getLogger().log(Level.INFO, throwable.getMessage(), throwable);
    }
    public static void info(@NotNull String message, @NotNull Throwable throwable) {
        if (instance == null || instance.getConfigurationService().getConfigFile().isSettingsDebugMode()) {
            infoForce(message, throwable);
        }
    }
    public static void infoForce(@NotNull String message, @NotNull Throwable throwable) {
        if(instance == null) Bukkit.getLogger().log(Level.INFO, message, throwable);
        else instance.getLogger().log(Level.INFO, message, throwable);
    }



    public static void warning(@NotNull String message) {
        if (instance == null || instance.getConfigurationService().getConfigFile().isSettingsDebugMode()) {
            warningForce(message);
        }
    }
    public static void warningForce(@NotNull String message) {
        if(instance == null) Bukkit.getLogger().warning(message);
        else instance.getLogger().warning(message);
    }

    public static void warning(@NotNull Throwable throwable) {
        if (instance == null || instance.getConfigurationService().getConfigFile().isSettingsDebugMode()) {
            warningForce(throwable);
        }
    }
    public static void warningForce(@NotNull Throwable throwable) {
        if(instance == null) Bukkit.getLogger().log(Level.WARNING, throwable.getMessage(), throwable);
        else instance.getLogger().log(Level.WARNING, throwable.getMessage(), throwable);
    }

    public static void warning(@NotNull String message, @NotNull Throwable throwable) {
        if (instance == null || instance.getConfigurationService().getConfigFile().isSettingsDebugMode()) {
            warningForce(message, throwable);
        }
    }
    public static void warningForce(@NotNull String message, @NotNull Throwable throwable) {
        if(instance == null) Bukkit.getLogger().log(Level.WARNING, message, throwable);
        else instance.getLogger().log(Level.WARNING, message, throwable);
    }



    public static void error(@NotNull String message) {
        if (instance == null || instance.getConfigurationService().getConfigFile().isSettingsDebugMode()) {
            errorForce(message);
        }
    }
    public static void errorForce(@NotNull String message) {
        if(instance == null) Bukkit.getLogger().severe(message);
        else instance.getLogger().severe(message);
    }

    public static void error(@NotNull Throwable throwable) {
        if (instance == null || instance.getConfigurationService().getConfigFile().isSettingsDebugMode()) {
            errorForce(throwable);
        }
    }
    public static void errorForce(@NotNull Throwable throwable) {
        if(instance == null) Bukkit.getLogger().log(Level.SEVERE, throwable.getMessage(), throwable);
        else instance.getLogger().log(Level.SEVERE, throwable.getMessage(), throwable);
    }

    public static void error(@NotNull String message, @NotNull Throwable throwable) {
        if (instance == null || instance.getConfigurationService().getConfigFile().isSettingsDebugMode()) {
            errorForce(message, throwable);
        }
    }
    public static void errorForce(@NotNull String message, @NotNull Throwable throwable) {
        if(instance == null) Bukkit.getLogger().log(Level.SEVERE, message, throwable);
        else instance.getLogger().log(Level.SEVERE, message, throwable);
    }


}
