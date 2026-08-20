package io.mydonate.mypayments.animation.listener;

import io.mydonate.mypayments.animation.AnimationService;
import io.mydonate.mypayments.api.event.PurchaseApproveEvent;
import io.mydonate.mypayments.shop.request.GetPurchasesRequest;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;

@RequiredArgsConstructor
public class AnimationListener implements Listener {

    private final Plugin plugin;
    private final AnimationService animationService;

    public void register() {
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    public void unregister() {
        PurchaseApproveEvent.getHandlerList().unregister(this);
    }

    @EventHandler
    public void onPurchaseApprove(PurchaseApproveEvent event) {
        GetPurchasesRequest.Result result = event.getResult();
        Player player = plugin.getServer().getPlayer(result.getNickname());
        if (player == null) return;

        animationService.playForProduct(player, result.getProduct_id());
    }

}
