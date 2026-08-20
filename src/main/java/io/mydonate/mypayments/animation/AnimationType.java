package io.mydonate.mypayments.animation;

import io.mydonate.mypayments.animation.impl.FireworkCrownAnimation;
import io.mydonate.mypayments.animation.impl.VortexImplosionAnimation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;

public enum AnimationType {

    FIREWORK_CROWN(FireworkCrownAnimation::new),
    VORTEX_IMPLOSION(VortexImplosionAnimation::new);

    private static final Map<String, AnimationType> BY_NAME = new HashMap<>();

    static {
        for (AnimationType type : values()) {
            BY_NAME.put(type.name(), type);
        }
    }

    private final Supplier<PurchaseAnimation> factory;

    AnimationType(@NotNull Supplier<PurchaseAnimation> factory) {
        this.factory = factory;
    }

    public @NotNull PurchaseAnimation newAnimation() {
        return factory.get();
    }

    public static @Nullable AnimationType getByName(@Nullable String name) {
        return getByNameOrDefault(name, null);
    }

    public static @Nullable AnimationType getByNameOrDefault(@Nullable String name, @Nullable AnimationType defaultValue) {
        if (name == null) return defaultValue;
        AnimationType inMap = BY_NAME.get(name.toUpperCase());
        return inMap == null ? defaultValue : inMap;
    }

    public static @NotNull AnimationType random() {
        AnimationType[] values = values();
        return values[ThreadLocalRandom.current().nextInt(values.length)];
    }

}
