package io.mydonate.mypayments.cart.database;

import io.mydonate.mypayments.cart.CartService;
import io.mydonate.mypayments.cart.model.PlayerCart;
import lombok.RequiredArgsConstructor;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.logging.Level;

@RequiredArgsConstructor
public abstract class DataBase {

    protected final Plugin plugin;
    protected final CartService cartService;

    protected final String tableName = "carts";
    protected final ExecutorService executor = Executors.newSingleThreadExecutor();

    protected Connection connection;


    public abstract void connect();

    public void disconnect() {
        Future<?> future = executor.submit(() -> {
            try {
                if (connection != null) connection.close();
            } catch (SQLException e) {
                plugin.getLogger().log(Level.SEVERE, "Ошибка закрытия соединения", e);
            }
        });
        try {
            future.get();
        } catch (InterruptedException | ExecutionException e) {
            plugin.getLogger().log(Level.SEVERE, "Ошибка при завершении работы базы данных: ", e);
        } finally {
            executor.shutdown();
        }
    }

    public abstract @NotNull Future<@Nullable PlayerCart> get(@NotNull String playerName);

    public abstract @NotNull Future<@NotNull List<@NotNull PlayerCart>> getAll();

    public abstract void save(@NotNull PlayerCart object);

}
