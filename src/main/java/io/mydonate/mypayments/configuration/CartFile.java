package io.mydonate.mypayments.configuration;

import io.mydonate.mypayments.cart.database.DataBaseType;
import io.mydonate.mypayments.cart.database.MysqlSettings;
import io.mydonate.mypayments.util.TextUtil;
import io.mydonate.mypayments.util.inventory.ItemStackGenerator;
import io.mydonate.mypayments.util.inventory.MenuItem;
import io.mydonate.mypayments.util.inventory.MenuItemStack;
import lombok.Getter;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import ru.basher.configuration.CommentConfigurationSection;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
public class CartFile implements ConfigurationFile {

    private boolean enabled;

    private DataBaseType dataBaseType;
    private MysqlSettings dataBaseMysql;

    private boolean onlyForOffline;
    private final List<Integer> excludeProducts = new ArrayList<>();

    private String menuName;
    private int menuSize;
    private final List<Integer> menuSlots = new ArrayList<>();

    private ItemStackGenerator menuProductItem;
    private MenuItem menuPageItem;
    private MenuItemStack menuPagePrevItem;
    private MenuItemStack menuPageNextItem;

    private final Map<Integer, ItemStack> menuDecor = new HashMap<>();

    @Override
    public @NotNull String fileName() {
        return "cart.yml";
    }

    @Override
    public void load(@NotNull CommentConfigurationSection config) {
        enabled = config.getBoolean("enabled", false);

        dataBaseType = DataBaseType.getByNameOrDefault(config.getString("dataBase.type"), DataBaseType.LOCAL);
        CommentConfigurationSection dataBaseMysqlSec = config.getConfigurationSection("dataBase.mysql");
        if(dataBaseMysqlSec == null) dataBaseMysql = new MysqlSettings();
        else dataBaseMysql = new MysqlSettings(dataBaseMysqlSec);

        onlyForOffline = config.getBoolean("onlyForOffline", false);
        excludeProducts.clear();
        excludeProducts.addAll(config.getIntegerList("excludeProducts"));

        menuName = TextUtil.toColor(config.getString("menu.name"));
        menuSize = config.getInt("menu.size", 54);

        menuSlots.clear();
        menuSlots.addAll(config.getIntegerList("menu.slots"));

        CommentConfigurationSection menuProductItemSec = config.getConfigurationSection("menu.productItem");
        if (menuProductItemSec == null) menuProductItem = new ItemStackGenerator();
        else menuProductItem = new ItemStackGenerator(menuProductItemSec);

        CommentConfigurationSection menuPageItemSec = config.getConfigurationSection("menu.pageItem");
        if (menuPageItemSec == null) menuPageItem = new MenuItem();
        else menuPageItem = new MenuItem(menuPageItemSec);

        CommentConfigurationSection menuPagePrevItemSec = config.getConfigurationSection("menu.pagePrevItem");
        if (menuPagePrevItemSec == null) menuPagePrevItem = new MenuItemStack();
        else menuPagePrevItem = new MenuItemStack(menuPagePrevItemSec);

        CommentConfigurationSection menuPageNextItemSec = config.getConfigurationSection("menu.pageNextItem");
        if (menuPageNextItemSec == null) menuPageNextItem = new MenuItemStack();
        else menuPageNextItem = new MenuItemStack(menuPageNextItemSec);

        menuDecor.clear();
        CommentConfigurationSection menuDecorSec = config.getConfigurationSection("menu.decor");
        if (menuDecorSec != null) {
            for(String key : menuDecorSec.getMap().keySet()) {
                CommentConfigurationSection keySec = menuDecorSec.getConfigurationSection(key);
                if(keySec == null) continue;
                MenuItemStack menuItemStack = new MenuItemStack(keySec);
                for (int slot : menuItemStack.getSlots()) menuDecor.put(slot, menuItemStack.getItemStackCopy());
            }
        }
    }
//
//    @Override
//    public boolean commonRelocate() {
//        return true;
//    }
//
//    @Override
//    public void migrate(@NotNull MigrationContext ctx, int fromVersion, int toVersion) throws Exception {
//    }


}
