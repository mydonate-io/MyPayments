package io.mydonate.mypayments.upgrade.data;

import lombok.Getter;
import ru.basher.configuration.CommentConfigurationSection;

@Getter
public class ProductData {

    private final int id;
    private final int priority;
    private final ProductRequirement requirement;

    public ProductData(CommentConfigurationSection section) {
        id = Integer.parseInt(section.getName());
        priority = section.getInt("priority", 0);
        CommentConfigurationSection requirementSec = section.getConfigurationSection("requirement");
        if(requirementSec == null) requirement = new ProductRequirement(section);
        else requirement = new ProductRequirement(requirementSec);
    }

}
