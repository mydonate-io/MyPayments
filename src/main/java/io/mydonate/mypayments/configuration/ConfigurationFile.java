package io.mydonate.mypayments.configuration;

import org.jetbrains.annotations.NotNull;
import ru.basher.configuration.CommentConfigurationSection;

public interface ConfigurationFile {

    void load(@NotNull CommentConfigurationSection config);

    @NotNull String fileName();

}
