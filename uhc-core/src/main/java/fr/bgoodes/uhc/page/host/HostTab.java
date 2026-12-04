package fr.bgoodes.uhc.page.host;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.packets.interface_.CustomUIEventBindingType;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.pages.CustomUIPage;
import com.hypixel.hytale.server.core.permissions.PermissionsModule;
import com.hypixel.hytale.server.core.ui.builder.EventData;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import fr.bgoodes.uhc.service.PermissionService;
import fr.bgoodes.uhc.util.UHCMessageUtil;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;

enum HostTab {

    GAME("uhc.page.host.tab.game", HostPage::new, null),
    SCENARIOS("uhc.page.host.tab.scenarios", ScenarioPage::new, null),
    CO_HOSTS("uhc.page.host.tab.cohosts", CoHostPage::new, PermissionService.CO_HOST_PERMISSION);

    private static final String TAB_BUTTON = "Host/TabButton.ui";

    private final String key;
    private final Function<PlayerRef, CustomUIPage> page;
    private final @Nullable String permission;

    HostTab(String key, Function<PlayerRef, CustomUIPage> page, @Nullable String permission) {
        this.key = key;
        this.page = page;
        this.permission = permission;
    }

    boolean isVisible(PlayerRef playerRef) {
        return permission == null || PermissionsModule.get().hasPermission(playerRef.getUuid(), permission);
    }

    void open(PlayerRef playerRef, Ref<EntityStore> ref, Store<EntityStore> store) {
        Player player = store.getComponent(ref, Player.getComponentType());

        if (player != null && isVisible(playerRef)) {
            player.getPageManager().openCustomPage(ref, store, page.apply(playerRef));
        }
    }

    static void append(HostTab selected, PlayerRef playerRef, UICommandBuilder ui, UIEventBuilder events) {
        int index = 0;

        for (HostTab tab : values()) {
            if (!tab.isVisible(playerRef)) {
                continue;
            }

            String button = "#TabButtons[" + index++ + "]";

            ui.append("#TabButtons", TAB_BUTTON);
            ui.set(button + ".TextSpans", UHCMessageUtil.tr(tab.key));
            ui.set(button + ".Disabled", tab == selected);

            events.addEventBinding(CustomUIEventBindingType.Activating, button,
                    new EventData().append("Action", "Tab").append("Id", tab.name()));
        }
    }
}
