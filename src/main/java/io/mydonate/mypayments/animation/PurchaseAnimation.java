package io.mydonate.mypayments.animation;

import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

public interface PurchaseAnimation {

    void play(@NotNull Plugin plugin, @NotNull Player player);

}
