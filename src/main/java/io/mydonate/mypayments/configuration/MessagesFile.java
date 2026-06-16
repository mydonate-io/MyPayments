package io.mydonate.mypayments.configuration;

import io.mydonate.mypayments.util.TextUtil;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import ru.basher.configuration.CommentConfigurationSection;

import java.util.ArrayList;
import java.util.List;

@Getter
public class MessagesFile implements ConfigurationFile {

    private final List<String> noPerms = new ArrayList<>();

    private final List<String> mypaymentsUsage = new ArrayList<>();
    private final List<String> mypaymentsReload = new ArrayList<>();
    private final List<String> mypaymentsStatus = new ArrayList<>();
    private final List<String> mypaymentsDebugOn = new ArrayList<>();
    private final List<String> mypaymentsDebugOff = new ArrayList<>();

    private final List<String> cartDisabled = new ArrayList<>();
    private final List<String> cartNotify = new ArrayList<>();


    @Override
    public @NotNull String fileName() {
        return "messages.yml";
    }

    @Override
    public void load(@NotNull CommentConfigurationSection config) {
        TextUtil.putAndColor(config, noPerms, "noPerms");

        TextUtil.putAndColor(config, mypaymentsUsage, "mypayments.usage");
        TextUtil.putAndColor(config, mypaymentsReload, "mypayments.reload");
        TextUtil.putAndColor(config, mypaymentsStatus, "mypayments.status");
        TextUtil.putAndColor(config, mypaymentsDebugOn, "mypayments.debugOn");
        TextUtil.putAndColor(config, mypaymentsDebugOff, "mypayments.debugOff");

        TextUtil.putAndColor(config, cartDisabled, "cart.disabled");
        TextUtil.putAndColor(config, cartNotify, "cart.notify");
    }

//    @Override
//    public boolean commonRelocate() {
//        return false;
//    }
//
//    @Override
//    public void migrate(@NotNull MigrationContext ctx, int fromVersion, int toVersion) throws Exception {
//        MigrationChanges v1 = new FileChanges(1, "config.yml", fileName());
//        v1.setChangesTask((from, to) -> {
//            to.set("noPerms", Collections.singletonList(from.getString("messages.noPermission", "")));
//            to.set("cloudpayments.reload", Collections.singletonList(from.getString("messages.reload", "").replace("{took}", "{time}") ));
//            to.set("cloudpayments.debugOn", Collections.singletonList(from.getString("messages.debug-enabled", "")));
//            to.set("cloudpayments.debugOff", Collections.singletonList(from.getString("messages.debug-disabled", "")));
//        });
//        v1.setCommonRelocate(true);
//        ctx.addChanges(v1);
//    }

}
