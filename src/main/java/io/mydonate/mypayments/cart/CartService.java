package io.mydonate.mypayments.cart;

import io.mydonate.mypayments.cart.database.DataBase;
import io.mydonate.mypayments.cart.database.DataBaseType;
import io.mydonate.mypayments.cart.database.impl.MySQLDataBase;
import io.mydonate.mypayments.cart.database.impl.SQLiteDataBase;
import io.mydonate.mypayments.cart.listener.CartListener;
import io.mydonate.mypayments.cart.model.PlayerCart;
import io.mydonate.mypayments.cart.model.Product;
import io.mydonate.mypayments.configuration.CartFile;
import io.mydonate.mypayments.configuration.ConfigurationService;
import io.mydonate.mypayments.service.Service;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class CartService implements Service {

    private final DataBase dataBase;
    private final CartListener cartListener;

    public CartService(Plugin plugin, ConfigurationService configurationService) {
        CartFile cartFile = configurationService.getCartFile();
        dataBase = cartFile.getDataBaseType() == DataBaseType.LOCAL ?
                new SQLiteDataBase(plugin, this)
                : new MySQLDataBase(plugin, this, cartFile.getDataBaseMysql());
        cartListener = new CartListener(plugin, this, configurationService.getMessagesFile());
    }

    @Override
    public void enable() {
        dataBase.connect();
        cartListener.register();
    }

    @Override
    public void disable() {
        cartListener.unregister();
        dataBase.disconnect();
    }

    public void save(@NotNull PlayerCart playerData) {
        dataBase.save(playerData);
    }

    public void addToCart(@NotNull String playerName, int productId, @NotNull String productName, int price,
                          int amount, @NotNull List<String> commands) {
        PlayerCart cart = getCart(playerName);
        if (cart == null) cart = new PlayerCart(this, playerName);
        cart.getProducts().add(new Product(productId, productName, price, amount, commands));
        save(cart);
    }

    public @Nullable PlayerCart getCart(@NotNull String playerName) {
        try {
            return dataBase.get(playerName).get();
        } catch (Exception e) {
            return null;
        }
    }

    public @NotNull PlayerCart getCartOrGenerate(@NotNull String playerName) {
        PlayerCart cart = getCart(playerName);
        if (cart == null) cart = new PlayerCart(this, playerName);
        return cart;
    }

    public boolean hasProductsInCart(@NotNull String playerName) {
        PlayerCart cart = getCart(playerName);
        return cart != null && !cart.getProducts().isEmpty();
    }

}
