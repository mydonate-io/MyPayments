package io.mydonate.mypayments.upgrade.data;

import lombok.Getter;
import ru.basher.configuration.CommentConfigurationSection;

import java.util.HashMap;
import java.util.Map;

@Getter
public class SmartUpgradeData {

    private final Map<String, CategoryData> categories = new HashMap<>();

    public SmartUpgradeData(CommentConfigurationSection section) {
        for(String key : section.getMap().keySet()) {
            CommentConfigurationSection keySec = section.getConfigurationSection(key);
            if(keySec == null) continue;
            CategoryData categoryData = new CategoryData(keySec);
            categories.put(key, categoryData);
        }
    }

}
