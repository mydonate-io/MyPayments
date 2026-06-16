package io.mydonate.mypayments.upgrade.data;

import lombok.Getter;
import ru.basher.configuration.CommentConfigurationSection;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Getter
public class CategoryData {

    private final List<ProductData> products = new ArrayList<>();

    public CategoryData(CommentConfigurationSection section) {
        for(String key : section.getMap().keySet()) {
            CommentConfigurationSection keySec = section.getConfigurationSection(key);
            if(keySec == null) continue;
            ProductData productData = new ProductData(keySec);
            products.add(productData);
        }
        products.sort(Comparator.comparingInt(ProductData::getPriority));
    }

}
