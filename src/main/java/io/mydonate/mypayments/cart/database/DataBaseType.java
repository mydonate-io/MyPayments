package io.mydonate.mypayments.cart.database;

import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public enum DataBaseType {

    LOCAL,
    MYSQL;

    public static final Map<String, DataBaseType> BY_NAME = new HashMap<>();
    static {
        for(DataBaseType v : values()) {
            BY_NAME.put(v.name(), v);
        }
    }

    public static @Nullable DataBaseType getByName(@Nullable String name) {
        return getByNameOrDefault(name, null);
    }

    public static DataBaseType getByNameOrDefault(@Nullable String name, @Nullable DataBaseType defaultValue) {
        if(name == null) return defaultValue;
        DataBaseType inMap = BY_NAME.get(name.toUpperCase());
        return inMap == null ? defaultValue : inMap;
    }

}
