package io.mydonate.mypayments.configuration;

import io.mydonate.mypayments.animation.AnimationType;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import ru.basher.configuration.CommentConfigurationSection;

import java.util.HashMap;
import java.util.Map;

@Getter
public class AnimationFile implements ConfigurationFile {

    private boolean enabled;
    private boolean randomWhenUnmapped;
    private AnimationType defaultAnimation;

    private final Map<Integer, AnimationType> productAnimations = new HashMap<>();

    @Override
    public @NotNull String fileName() {
        return "animations.yml";
    }

    @Override
    public void load(@NotNull CommentConfigurationSection config) {
        enabled = config.getBoolean("enabled", true);
        randomWhenUnmapped = config.getBoolean("randomWhenUnmapped", true);
        defaultAnimation = AnimationType.getByName(config.getString("defaultAnimation", ""));

        productAnimations.clear();
        CommentConfigurationSection productsSec = config.getConfigurationSection("products");
        if (productsSec != null) {
            for (String key : productsSec.getMap().keySet()) {
                int productId;
                try {
                    productId = Integer.parseInt(key);
                } catch (NumberFormatException e) {
                    continue;
                }
                AnimationType type = AnimationType.getByName(productsSec.getString(key));
                if (type != null) productAnimations.put(productId, type);
            }
        }
    }

}
