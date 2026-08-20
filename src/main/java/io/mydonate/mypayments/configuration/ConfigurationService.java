package io.mydonate.mypayments.configuration;

import com.google.common.base.Charsets;
import io.mydonate.mypayments.debug.Debugger;
import io.mydonate.mypayments.service.Service;
import lombok.Getter;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import ru.basher.configuration.CommentFileConfiguration;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

@Getter
public class ConfigurationService implements Service {

    private final Plugin plugin;
    private final int version;

    private final ConfigFile configFile;
    private final MessagesFile messagesFile;
    private final CartFile cartFile;
    private final AnimationFile animationFile;

    public ConfigurationService(Plugin plugin) {
        this.plugin = plugin;
        version = getCurrentVersion();

        configFile = new ConfigFile(plugin);
        messagesFile = new MessagesFile();
        cartFile = new CartFile();
        animationFile = new AnimationFile();
    }

    private int getCurrentVersion() {
        try {
            CommentFileConfiguration cfg = new CommentFileConfiguration();
            URL url = getClass().getClassLoader().getResource("config.yml");
            if(url != null) {
                URLConnection connection = url.openConnection();
                connection.setUseCaches(false);
                try (InputStream inputStream = connection.getInputStream()) {
                    cfg.load(new InputStreamReader(inputStream, Charsets.UTF_8));
                }
            }
            return cfg.getInt("configVersion", 1);
        } catch (Exception e) {
            Debugger.warning("Failed configs migration", e);
            return 1;
        }
    }

    @Override
    public void enable() {
        File configFile = new File(plugin.getDataFolder(), "config.yml");
        if(configFile.exists()) {
            CommentFileConfiguration cfg = new CommentFileConfiguration();
            cfg.load(configFile);
            int fsVersion = cfg.getInt("configVersion", 1);

            if(fsVersion != version) {
                File[] files = plugin.getDataFolder().listFiles();
                if(files != null) {
                    for(File file : files) {
                        if(file.getName().endsWith(".yml")) {

                            File copyFile = new File(plugin.getDataFolder(), file.getName() + "old-v" + fsVersion);
                            try {
                                Files.copy(file.toPath(), copyFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                                Files.delete(file.toPath());
                            } catch (IOException ignored) {
                            }
                        }
                    }
                }
            }
        }

        reload();
    }

    @Override
    public void reload() {
        saveAndLoadResource(configFile);
        saveAndLoadResource(messagesFile);
        saveAndLoadResource(cartFile);
        saveAndLoadResource(animationFile);
    }

    private void saveAndLoadResource(@NotNull ConfigurationFile configurationFile) {
        try {
            File file = new File(plugin.getDataFolder(), configurationFile.fileName());
            if(!file.exists()) plugin.saveResource(configurationFile.fileName(), false);

            CommentFileConfiguration config = new CommentFileConfiguration();
            config.load(file);
            configurationFile.load(config);
        } catch (Exception ignored) {
        }
    }

}
