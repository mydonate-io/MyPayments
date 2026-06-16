package io.mydonate.mypayments.cart.database.impl;

import io.mydonate.mypayments.cart.CartService;
import io.mydonate.mypayments.cart.database.DataBase;
import io.mydonate.mypayments.cart.database.MysqlSettings;
import io.mydonate.mypayments.cart.model.PlayerCart;
import io.mydonate.mypayments.cart.model.Product;
import io.mydonate.mypayments.debug.Debugger;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Future;

public class MySQLDataBase extends DataBase {

    private final MysqlSettings settings;

    private BukkitTask safeTask;

    public MySQLDataBase(Plugin plugin, CartService service, MysqlSettings settings) {
        super(plugin, service);
        this.settings = settings;
    }

    @Override
    public void connect() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Driver not found", e);
        }
        executor.submit(() -> {
            try {
                connection = settings.createConnection();
                plugin.getLogger().info("База данных успешно подключена");
            } catch (SQLException e) {
                Debugger.error("Не удалось подключиться к базе данных из-за непредвиденной ошибки", e);
                return;
            }
            String createSql = "CREATE TABLE IF NOT EXISTS " + tableName + " (playerName TEXT NOT NULL UNIQUE PRIMARY KEY, products TEXT NOT NULL);";
            try (PreparedStatement stat = connection.prepareStatement(createSql)) {
                stat.execute();
            } catch (SQLException e) {
                Debugger.error("Не удалось создать таблицу в базе данных", e);
            }
        });
        safeTask = plugin.getServer().getScheduler().runTaskTimerAsynchronously(plugin, () -> {
            executor.submit(() -> {
                try {
                    connection = settings.createConnection();
                } catch (SQLException e) {
                    Debugger.error("tryConnect error", e);
                }
            });
        }, 20L, 20L * 60L * 15L);
    }

    @Override
    public void disconnect() {
        if (safeTask != null) {
            safeTask.cancel();
            safeTask = null;
        }
        super.disconnect();
    }

    public @NotNull Future<@Nullable PlayerCart> get(@NotNull String playerName) {
        return executor.submit(() -> {
            String sql = "SELECT products FROM " + tableName + " WHERE playerName = ?;";
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, playerName);

                try (ResultSet set = ps.executeQuery()) {
                    if (!set.next()) return null;

                    List<Product> products = PlayerCart.deserializeProducts(set.getString("products"));
                    return new PlayerCart(cartService, playerName, products);
                }
            } catch (SQLException e) {
                Debugger.error("Ошибка работы базы данных get", e);
                return null;
            }
        });
    }

    @Override
    public @NotNull Future<@NotNull List<@NotNull PlayerCart>> getAll() {
        return executor.submit(() -> {
            List<PlayerCart> result = new ArrayList<>();

            String sql = "SELECT * FROM " + tableName + ";";
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                try (ResultSet set = ps.executeQuery()) {
                    while (set.next()) {
                        String playerName = set.getString("playerName");
                        List<Product> products = PlayerCart.deserializeProducts(set.getString("products"));
                        PlayerCart data = new PlayerCart(cartService, playerName, products);
                        result.add(data);
                    }
                }
            } catch (SQLException e) {
                Debugger.error("Ошибка работы базы данных getAll", e);
            }
            return result;
        });
    }

    public void save(@NotNull PlayerCart object) {
        executor.submit(() -> {
            String sql = "INSERT INTO " + tableName + " (playerName, products) "
                    + "VALUES (?, ?) "
                    + "ON DUPLICATE KEY UPDATE products = VALUES(products);";
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, object.getPlayerName());
                ps.setString(2, PlayerCart.serializeProducts(object.getProducts()));
                ps.executeUpdate();
            } catch (SQLException e) {
                Debugger.error("Ошибка работы базы данных save", e);
            }
        });
    }

}
