package io.mydonate.mypayments.cart.listener;

import io.mydonate.mypayments.cart.CartService;
import io.mydonate.mypayments.configuration.MessagesFile;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.Plugin;

@RequiredArgsConstructor
public class CartListener implements Listener {

    private final Plugin plugin;
    private final CartService cartService;
    private final MessagesFile messagesFile;

    public void register() {
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    public void unregister() {
        PlayerJoinEvent.getHandlerList().unregister(this);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if(cartService.hasProductsInCart(player.getName())) {
            for(String msg : messagesFile.getCartNotify()) player.sendMessage(msg);
        }
    }

}
