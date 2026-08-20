package io.mydonate.mypayments.animation;

import io.mydonate.mypayments.animation.listener.AnimationListener;
import io.mydonate.mypayments.configuration.AnimationFile;
import io.mydonate.mypayments.configuration.ConfigurationService;
import io.mydonate.mypayments.service.Service;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class AnimationService implements Service {

    private final Plugin plugin;
    private final ConfigurationService configurationService;

    private final AnimationListener animationListener;

    private AnimationFile animationFile;

    public AnimationService(Plugin plugin, ConfigurationService configurationService) {
        this.plugin = plugin;
        this.configurationService = configurationService;

        animationListener = new AnimationListener(plugin, this);
    }

    @Override
    public void enable() {
        reload();
        animationListener.register();
    }

    @Override
    public void reload() {
        animationFile = configurationService.getAnimationFile();
    }

    @Override
    public void disable() {
        animationListener.unregister();
    }

    public boolean isEnabled() {
        return animationFile.isEnabled();
    }

    public void playForProduct(@NotNull Player player, int productId) {
        if (!isEnabled()) return;

        AnimationType type = resolveType(productId);
        if (type != null) play(player, type);
    }

    public void play(@NotNull Player player, @NotNull AnimationType type) {
        type.newAnimation().play(plugin, player);
    }

    private @Nullable AnimationType resolveType(int productId) {
        AnimationType mapped = animationFile.getProductAnimations().get(productId);
        if (mapped != null) return mapped;

        return animationFile.isRandomWhenUnmapped() ? AnimationType.random() : animationFile.getDefaultAnimation();
    }

}
