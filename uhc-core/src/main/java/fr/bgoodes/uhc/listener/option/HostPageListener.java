package fr.bgoodes.uhc.listener.option;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.event.EventPriority;
import com.hypixel.hytale.event.EventRegistry;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import fr.bgoodes.uhc.event.option.OptionChangedEvent;
import fr.bgoodes.uhc.page.host.OptionPage;
import fr.bgoodes.uhc.page.host.ScenarioPage;
import fr.bgoodes.uhc.service.config.model.Option;

public class HostPageListener {

    public void register(EventRegistry eventRegistry) {
        eventRegistry.register(EventPriority.LAST, OptionChangedEvent.class, this::onChanged);
    }

    private void onChanged(OptionChangedEvent event) {
        PlayerRef source = event.getSource();

        for (PlayerRef playerRef : Universe.get().getPlayers()) {
            if (source == null || !source.getUuid().equals(playerRef.getUuid())) {
                refresh(playerRef, event.getOption());
            }
        }
    }

    private static void refresh(PlayerRef playerRef, Option<?> option) {
        Ref<EntityStore> ref = playerRef.getReference();

        if (ref == null || !ref.isValid()) {
            return;
        }

        Store<EntityStore> store = ref.getStore();

        store.getExternalData().getWorld().execute(() -> {
            Player player = ref.isValid() ? store.getComponent(ref, Player.getComponentType()) : null;

            if (player == null) {
                return;
            }

            switch (player.getPageManager().getCustomPage()) {
                case OptionPage page -> page.refresh(option);
                case ScenarioPage page -> page.refresh(option);
                case null, default -> {}
            }
        });
    }
}
