package io.mydonate.mypayments.animation.impl;

import io.mydonate.mypayments.animation.AbstractPurchaseAnimation;
import io.mydonate.mypayments.animation.util.AnimationMath;
import io.mydonate.mypayments.animation.util.SoundEffect;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.FireworkMeta;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.ThreadLocalRandom;

public class FireworkCrownAnimation extends AbstractPurchaseAnimation {

    private static final int DURATION_TICKS = 1;
    private static final long PERIOD_TICKS = 1L;
    private static final int FIREWORK_COUNT = 8;
    private static final double RADIUS = 1.4;
    private static final double HEIGHT = 2.2;

    private static final Color[] PALETTE = {
            Color.YELLOW, Color.ORANGE, Color.AQUA, Color.FUCHSIA, Color.LIME
    };

    public FireworkCrownAnimation() {
        super(DURATION_TICKS, PERIOD_TICKS);
    }

    @Override
    protected void onTick(@NotNull Player player, int tick) {
        Location center = player.getLocation();
        SoundEffect.play(player.getWorld(), center, 1f, 1.2f, "ENTITY_FIREWORK_ROCKET_LAUNCH", "ENTITY_FIREWORK_LAUNCH");

        for (int i = 0; i < FIREWORK_COUNT; i++) {
            double angle = (Math.PI * 2 / FIREWORK_COUNT) * i;
            Location point = AnimationMath.circlePoint(center, RADIUS, angle, HEIGHT);
            launch(point);
        }
    }

    private void launch(@NotNull Location location) {
        Firework firework = location.getWorld().spawn(location, Firework.class);
        FireworkMeta meta = firework.getFireworkMeta();
        meta.addEffect(randomEffect());
        meta.setPower(0);
        firework.setFireworkMeta(meta);
        firework.detonate();
    }

    private @NotNull FireworkEffect randomEffect() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        return FireworkEffect.builder()
                .with(FireworkEffect.Type.BURST)
                .withColor(PALETTE[random.nextInt(PALETTE.length)])
                .withFade(PALETTE[random.nextInt(PALETTE.length)])
                .flicker(true)
                .trail(false)
                .build();
    }

}
