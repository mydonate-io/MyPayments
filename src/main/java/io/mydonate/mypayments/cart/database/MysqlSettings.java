package io.mydonate.mypayments.cart.database;

import io.mydonate.mypayments.MyPaymentsPlugin;
import lombok.Getter;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import ru.basher.configuration.CommentConfigurationSection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

@Getter
public class MysqlSettings {

    private final String host;
    private final String name;
    private final String user;
    private final String password;

    public MysqlSettings(CommentConfigurationSection section) {
        host = section.getString("host", "localhost");
        name = section.getString("name", "exampledb");
        user = section.getString("user", "admin");
        password = section.getString("password", "admin");
    }

    public MysqlSettings() {
        host = "localhost";
        name = "exampledb";
        user = "admin";
        password = "admin";
    }

    public @NotNull Connection createConnection() throws SQLException {
        checkSettings();
        return DriverManager.getConnection(
                "jdbc:mysql://" + host + "/" + name + "?useUnicode=true&characterEncoding=utf8&autoReconnect=true",
                user, password
        );
    }

    private void checkSettings() {
        Plugin plugin = MyPaymentsPlugin.getPlugin();
        if (host.isEmpty() || name.isEmpty() || user.isEmpty() || password.isEmpty()) {
            plugin.getLogger().severe("        ");
            plugin.getLogger().severe("        ");
            plugin.getLogger().severe("Plugin disabled, because no correct db data");
            plugin.getLogger().severe("        ");
            plugin.getLogger().severe("        ");
            throw new RuntimeException("DataBase data is uncorrected.");
        }
    }

}
