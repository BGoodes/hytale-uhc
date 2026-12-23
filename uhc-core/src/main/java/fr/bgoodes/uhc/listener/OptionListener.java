package fr.bgoodes.uhc.listener;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.event.EventPriority;
import com.hypixel.hytale.event.EventRegistry;
import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.event.option.OptionChangeEvent;
import fr.bgoodes.uhc.event.option.OptionChangedEvent;
import fr.bgoodes.uhc.page.host.OptionPage;
import fr.bgoodes.uhc.page.host.ScenarioPage;
import fr.bgoodes.uhc.service.config.model.Option;
import fr.bgoodes.uhc.service.flag.impl.UHCFlag;

public class OptionListener {

    public void register(EventRegistry eventRegistry) {
        eventRegistry.register(EventPriority.FIRST, OptionChangeEvent.class, this::checkOptionChange);
        eventRegistry.register(EventPriority.LAST, OptionChangeEvent.class, this::applyOptionChange);
        eventRegistry.register(OptionChangedEvent.class, this::onOptionChanged);
    }

    private void checkOptionChange(OptionChangeEvent event) {
        if (!UHC.get().getFlagService().isEnabled(UHCFlag.CONFIG) || !unchecked(event.getOption()).isValid(event.getNewValue())) {
            event.setCancelled(true);
        }
    }

    private void applyOptionChange(OptionChangeEvent event) {
        if (event.isCancelled()) {
            return;
        }

        Option<?> option = event.getOption();
        Object oldValue = option.get();

        if (unchecked(option).set(event.getNewValue())) {
            HytaleServer.get().getEventBus()
                    .dispatchFor(OptionChangedEvent.class)
                    .dispatch(new OptionChangedEvent(event.getSource(), option, oldValue));
        }
    }

    private void onOptionChanged(OptionChangedEvent event) {
        PlayerRef source = event.getSource();

        for (PlayerRef playerRef : Universe.get().getPlayers()) {
            if (source == null || !source.getUuid().equals(playerRef.getUuid())) {
                refreshHostPage(playerRef, event.getOption());
            }
        }
    }

    private static void refreshHostPage(PlayerRef playerRef, Option<?> option) {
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

    @SuppressWarnings("unchecked")
    private static Option<Object> unchecked(Option<?> option) {
        return (Option<Object>) option;
    }
}
