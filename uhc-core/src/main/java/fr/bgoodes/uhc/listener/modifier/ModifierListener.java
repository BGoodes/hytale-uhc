package fr.bgoodes.uhc.listener.modifier;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.event.EventPriority;
import com.hypixel.hytale.event.EventRegistry;
import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.event.events.player.PlayerReadyEvent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.event.modifier.ModifierChangeEvent;
import fr.bgoodes.uhc.event.modifier.ModifierChangedEvent;
import fr.bgoodes.uhc.service.modifier.ModifierService;
import fr.bgoodes.uhc.util.UHCModifierUtil;

public class ModifierListener {

    public void register(EventRegistry eventRegistry) {
        eventRegistry.register(EventPriority.FIRST, ModifierChangeEvent.class, this::checkModifierChange);
        eventRegistry.register(EventPriority.LAST, ModifierChangeEvent.class, this::applyModifierChange);
        eventRegistry.register(ModifierChangedEvent.class, this::onModifierChanged);
        eventRegistry.registerGlobal(PlayerReadyEvent.class, this::onPlayerReady);
    }

    private void checkModifierChange(ModifierChangeEvent event) {
        if (UHC.get().getModifierService().getValue(event.getPlayer(), event.getStat(), event.getSource()) == event.getValue()) {
            event.setCancelled(true);
        }
    }

    private void applyModifierChange(ModifierChangeEvent event) {
        if (event.isCancelled()) {
            return;
        }

        ModifierService modifierService = UHC.get().getModifierService();

        if (event.getValue() == 0) {
            modifierService.removeValue(event.getPlayer(), event.getStat(), event.getSource());
        } else {
            modifierService.setValue(event.getPlayer(), event.getStat(), event.getSource(), event.getValue());
        }

        HytaleServer.get().getEventBus()
                .dispatchFor(ModifierChangedEvent.class)
                .dispatch(new ModifierChangedEvent(event.getPlayer(), event.getStat()));
    }

    private void onModifierChanged(ModifierChangedEvent event) {
        PlayerRef playerRef = Universe.get().getPlayer(event.getPlayer());

        if (playerRef != null) {
            UHCModifierUtil.apply(playerRef);
        }
    }

    private void onPlayerReady(PlayerReadyEvent event) {
        Ref<EntityStore> ref = event.getPlayerRef();
        PlayerRef playerRef = ref.getStore().getComponent(ref, PlayerRef.getComponentType());

        if (playerRef != null) {
            UHCModifierUtil.apply(playerRef);
        }
    }
}
