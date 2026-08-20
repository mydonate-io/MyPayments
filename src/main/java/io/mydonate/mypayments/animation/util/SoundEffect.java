package io.mydonate.mypayments.animation.util;

import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;

public final class SoundEffect {

    private SoundEffect() {
    }

    public static void play(@NotNull World world, @NotNull Location location, float volume, float pitch, @NotNull String... candidateNames) {
        for (String candidateName : candidateNames) {
            try {
                world.playSound(location, Sound.valueOf(candidateName), volume, pitch);
                return;
            } catch (IllegalArgumentException ignored) {
            }
        }
    }

}
