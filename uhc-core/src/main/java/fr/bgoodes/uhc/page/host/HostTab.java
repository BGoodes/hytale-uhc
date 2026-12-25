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
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.UHCMode;
import fr.bgoodes.uhc.service.PermissionService;
import fr.bgoodes.uhc.util.UHCMessageUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;

public enum HostTab {

    GAME("uhc.page.host.tab.game", HostPage::new, null),
    MODE("uhc.page.host.tab.mode", HostTab::createModePage, null),
    SCENARIOS("uhc.page.host.tab.scenarios", ScenarioPage::new, null),
    PRESETS("uhc.page.host.tab.presets", PresetPage::new, null),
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

    public boolean isVisible(@NotNull PlayerRef playerRef) {
        if (this == MODE && UHC.get().getMode() == null) {
            return false;
        }

        return permission == null || PermissionsModule.get().hasPermission(playerRef.getUuid(), permission);
    }

    public void open(@NotNull PlayerRef playerRef, @NotNull Ref<EntityStore> ref, @NotNull Store<EntityStore> store) {
        Player player = store.getComponent(ref, Player.getComponentType());

        if (player != null && isVisible(playerRef)) {
            player.getPageManager().openCustomPage(ref, store, page.apply(playerRef));
        }
    }

    public static void append(@NotNull HostTab selected, @NotNull PlayerRef playerRef, @NotNull UICommandBuilder ui, @NotNull UIEventBuilder events) {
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

    private static CustomUIPage createModePage(PlayerRef playerRef) {
        UHCMode mode = UHC.get().getMode();

        if (mode == null) {
            throw new IllegalStateException("No game mode registered");
        }

        return mode.createHostPage(playerRef);
    }
}
