package fr.bgoodes.uhc.page.host;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.packets.interface_.CustomUIEventBindingType;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.pages.CustomUIPage;
import com.hypixel.hytale.server.core.ui.builder.EventData;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import fr.bgoodes.uhc.util.UHCMessageUtil;

import java.util.function.Function;

enum HostTab {

    GAME("uhc.page.host.tab.game", HostPage::new),
    SCENARIOS("uhc.page.host.tab.scenarios", ScenarioPage::new);

    private static final String TAB_BUTTON = "Host/TabButton.ui";

    private final String key;
    private final Function<PlayerRef, CustomUIPage> page;

    HostTab(String key, Function<PlayerRef, CustomUIPage> page) {
        this.key = key;
        this.page = page;
    }

    void open(PlayerRef playerRef, Ref<EntityStore> ref, Store<EntityStore> store) {
        Player player = store.getComponent(ref, Player.getComponentType());

        if (player != null) {
            player.getPageManager().openCustomPage(ref, store, page.apply(playerRef));
        }
    }

    static void append(HostTab selected, UICommandBuilder ui, UIEventBuilder events) {
        for (HostTab tab : values()) {
            String button = "#TabButtons[" + tab.ordinal() + "]";

            ui.append("#TabButtons", TAB_BUTTON);
            ui.set(button + ".TextSpans", UHCMessageUtil.tr(tab.key));
            ui.set(button + ".Disabled", tab == selected);

            events.addEventBinding(CustomUIEventBindingType.Activating, button,
                    new EventData().append("Action", "Tab").append("Id", tab.name()));
        }
    }
}
