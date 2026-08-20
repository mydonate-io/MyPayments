package io.mydonate.mypayments.animation.util;

import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;

public final class AnimationMath {

    private static final double GOLDEN_ANGLE = Math.PI * (3 - Math.sqrt(5));

    private AnimationMath() {
    }

    public static @NotNull Location circlePoint(@NotNull Location center, double radius, double angleRadians, double height) {
        double x = center.getX() + radius * Math.cos(angleRadians);
        double z = center.getZ() + radius * Math.sin(angleRadians);
        return new Location(center.getWorld(), x, center.getY() + height, z);
    }

    public static @NotNull Location spherePoint(@NotNull Location center, double radius, int index, int total) {
        double y = 1 - (index / (double) (total - 1)) * 2;
        double radiusAtY = Math.sqrt(1 - y * y);
        double theta = GOLDEN_ANGLE * index;

        double x = Math.cos(theta) * radiusAtY;
        double z = Math.sin(theta) * radiusAtY;

        return center.clone().add(x * radius, y * radius, z * radius);
    }

}
