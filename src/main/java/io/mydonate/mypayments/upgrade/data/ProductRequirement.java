package io.mydonate.mypayments.upgrade.data;

import io.mydonate.mypayments.MyPaymentsPlugin;
import lombok.Getter;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.model.user.User;
import net.luckperms.api.node.NodeType;
import net.luckperms.api.node.types.InheritanceNode;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import ru.basher.configuration.CommentConfigurationSection;

import java.util.HashMap;
import java.util.Map;

@Getter
public class ProductRequirement {

    private final Type type;
    private final String value;

    public ProductRequirement(CommentConfigurationSection section) {
        type = Type.getByName(section.getString("type", "PERMISSION"));
        value = section.getString("value", "group.default");
    }

    public boolean check(@NotNull Player player) {
        switch (type) {
            case PERMISSION: {
                return player.hasPermission(value);
            }
            case GROUP: {
                if (player.hasPermission("group." + value)) {
                    LuckPerms luckPerms = MyPaymentsPlugin.getLuckPerms();
                    if (luckPerms == null) {
                        return true;
                    } else {
                        User user = luckPerms.getUserManager().getUser(player.getUniqueId());
                        if (user == null) return true;
                        for (InheritanceNode node : user.getNodes(NodeType.INHERITANCE)) {
                            if (node.getGroupName().equals(value)) {
                                if (node.hasExpiry()) {
                                    return !node.hasExpired();
                                } else {
                                    return true;
                                }
                            }
                        }
                        return false;
                    }
                } else {
                    return false;
                }
            }
            default: {
                return false;
            }
        }
    }

    public enum Type {
        PERMISSION,
        GROUP;

        private static final Map<String, Type> BY_NAME = new HashMap<>();

        static {
            for (Type type : Type.values()) {
                BY_NAME.put(type.name(), type);
            }
        }

        public static @Nullable Type getByName(@Nullable String name) {
            if (name == null) return null;
            return BY_NAME.get(name.toUpperCase());
        }
    }
}
