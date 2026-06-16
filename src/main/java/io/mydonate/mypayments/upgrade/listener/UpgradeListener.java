package io.mydonate.mypayments.upgrade.listener;

import io.mydonate.mypayments.upgrade.UpgradeService;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.Plugin;

@RequiredArgsConstructor
public class UpgradeListener implements Listener {

    private final Plugin plugin;
    private final UpgradeService upgradeService;

    public void register() {
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    public void unregister() {
        PlayerJoinEvent.getHandlerList().unregister(this);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        upgradeService.onJoin(player);
    }

}
