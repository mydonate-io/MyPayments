package io.mydonate.mypayments.command;

import io.mydonate.mypayments.MyPaymentsPlugin;
import io.mydonate.mypayments.configuration.*;
import io.mydonate.mypayments.monitoring.StatusMonitoring;
import org.bukkit.command.*;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AdminCommand implements CommandExecutor, TabCompleter {

    private static final String COMMAND = "mypayments";
    private static final String PERMISSION = "mypayments.command.mypayments";

    private final MyPaymentsPlugin plugin;
    private final ConfigurationService configurationService;

    private final ConfigFile configFile;
    private final MessagesFile messagesFile;
    private final CartFile cartFile;

    public AdminCommand(MyPaymentsPlugin plugin, ConfigurationService configurationService) {
        this.plugin = plugin;
        this.configurationService = configurationService;

        configFile = configurationService.getConfigFile();
        messagesFile = configurationService.getMessagesFile();
        cartFile = configurationService.getCartFile();
    }

    public void register(@NotNull JavaPlugin plugin) {
        PluginCommand command = plugin.getServer().getPluginCommand(COMMAND);
        if (command == null) command = plugin.getCommand(COMMAND);
        if (command != null) {
            command.setExecutor(this);
            command.setTabCompleter(this);
        }
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command cmd, @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission(PERMISSION)) {
            for (String msg : messagesFile.getNoPerms()) sender.sendMessage(msg);
            return true;
        }
        if (args.length == 0) {
            for (String msg : messagesFile.getMypaymentsUsage()) sender.sendMessage(msg);
            return true;
        }
        if (args[0].equalsIgnoreCase("reload")) {
            long start = System.currentTimeMillis();
            plugin.reload();
            long diff = System.currentTimeMillis() - start;
            for (String msg : messagesFile.getMypaymentsReload())
                sender.sendMessage(
                        msg.replace("{time}", diff + "")
                );
        } else if(args[0].equalsIgnoreCase("status")) {
            int countErrors1 = StatusMonitoring.getErrorsCount(60);
            int countErrors5 = StatusMonitoring.getErrorsCount(5 * 60);
            int countErrors15 = StatusMonitoring.getErrorsCount(15 * 60);
            String shopStatus = "Ошибок за 1мин, 5мин, 15мин: "
                    + (countErrors1 > 0 ? "§c" : "§a") + countErrors1 + "§f, "
                    + (countErrors5 > 0 ? "§c" : "§a") + countErrors5 + "§f, "
                    + (countErrors15 > 0 ? "§c" : "§a") + countErrors15;
            for(String msg : messagesFile.getMypaymentsStatus()) sender.sendMessage(
                    msg.replace("{version}", configurationService.getVersion() + "")
                            .replace("{cart}", cartFile.isEnabled() ? "§aВключена" : "§cВыключена")
                            .replace("{debug}", configFile.isSettingsDebugMode() ? "§aВключена" : "§cВыключена")
                            .replace("{shopStatus}", shopStatus)
            );
        } else if (args[0].equalsIgnoreCase("debug")) {
            if (args.length < 2) {
                for (String msg : messagesFile.getMypaymentsUsage()) sender.sendMessage(msg);
                return true;
            }
            String toggle = args[1];
            if (toggle.equalsIgnoreCase("on")) {
                configFile.setDebugMode(true);
                for (String msg : messagesFile.getMypaymentsDebugOn()) sender.sendMessage(msg);
            } else if (toggle.equalsIgnoreCase("off")) {
                configFile.setDebugMode(false);
                for (String msg : messagesFile.getMypaymentsDebugOff()) sender.sendMessage(msg);
            } else {
                for (String msg : messagesFile.getMypaymentsUsage()) sender.sendMessage(msg);
            }
        } else {
            for (String msg : messagesFile.getMypaymentsUsage()) sender.sendMessage(msg);
        }
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command cmd, @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission(PERMISSION)) return new ArrayList<>();
        if (args.length < 2) return Arrays.asList("reload", "debug");

        if (args[0].equalsIgnoreCase("debug")) {
            if (args.length == 2) return Arrays.asList("on", "off");
        }
        return new ArrayList<>();
    }

}
