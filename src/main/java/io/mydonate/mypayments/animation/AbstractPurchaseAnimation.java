package io.mydonate.mypayments.animation;

import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.jetbrains.annotations.NotNull;

public abstract class AbstractPurchaseAnimation implements PurchaseAnimation {

    private final int durationTicks;
    private final long periodTicks;

    protected AbstractPurchaseAnimation(int durationTicks, long periodTicks) {
        this.durationTicks = durationTicks;
        this.periodTicks = periodTicks;
    }

    @Override
    public final void play(@NotNull Plugin plugin, @NotNull Player player) {
        new BukkitRunnable() {
            private int tick = 0;

            @Override
            public void run() {
                if (tick >= durationTicks || !player.isOnline()) {
                    cancel();
                    onFinish(player);
                    return;
                }
                onTick(player, tick);
                tick++;
            }
        }.runTaskTimer(plugin, 0L, periodTicks);
    }

    protected abstract void onTick(@NotNull Player player, int tick);

    protected void onFinish(@NotNull Player player) {
    }

}
