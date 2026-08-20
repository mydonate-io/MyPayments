package io.mydonate.mypayments.animation.impl;

import io.mydonate.mypayments.animation.AbstractPurchaseAnimation;
import io.mydonate.mypayments.animation.util.AnimationMath;
import io.mydonate.mypayments.animation.util.SoundEffect;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class VortexImplosionAnimation extends AbstractPurchaseAnimation {

    private static final int DURATION_TICKS = 45;
    private static final long PERIOD_TICKS = 1L;
    private static final int POINTS = 26;
    private static final double MAX_RADIUS = 2.6;

    public VortexImplosionAnimation() {
        super(DURATION_TICKS, PERIOD_TICKS);
    }

    @Override
    protected void onTick(@NotNull Player player, int tick) {
        double progress = tick / (double) DURATION_TICKS;
        double radius = MAX_RADIUS * (1 - progress);
        Location center = player.getEyeLocation().subtract(0, 0.3, 0);

        for (int i = 0; i < POINTS; i++) {
            Location point = AnimationMath.spherePoint(center, radius, i, POINTS);
            player.getWorld().spawnParticle(Particle.PORTAL, point, 1, 0, 0, 0, 0);
        }

        if (tick == 0) {
            SoundEffect.play(player.getWorld(), center, 0.6f, 1.3f, "BLOCK_PORTAL_AMBIENT", "PORTAL_TRIGGER");
        }
    }

    @Override
    protected void onFinish(@NotNull Player player) {
        Location center = player.getEyeLocation();
        player.getWorld().spawnParticle(Particle.END_ROD, center, 30, 0.4, 0.4, 0.4, 0.08);
        SoundEffect.play(player.getWorld(), center, 0.9f, 0.8f, "ENTITY_ENDERMAN_TELEPORT", "ENTITY_ENDERMEN_TELEPORT");
    }

}
