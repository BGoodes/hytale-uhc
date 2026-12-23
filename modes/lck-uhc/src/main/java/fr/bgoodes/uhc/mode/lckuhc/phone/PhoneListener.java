package fr.bgoodes.uhc.mode.lckuhc.phone;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.event.EventPriority;
import com.hypixel.hytale.event.EventRegistry;
import com.hypixel.hytale.server.core.event.events.player.PlayerInputActionEvent;
import com.hypixel.hytale.server.core.event.events.player.PlayerReadyEvent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.event.ClockEvent;
import fr.bgoodes.uhc.mode.lckuhc.LCKUHC;
import org.jetbrains.annotations.NotNull;

public class PhoneListener {

    public static final String ACTION_ID = "Phone";

    public void register(@NotNull EventRegistry eventRegistry) {
        eventRegistry.register(EventPriority.LAST, ClockEvent.class, _ -> PhonePage.refreshAll());
        eventRegistry.register(PlayerInputActionEvent.Started.class, ACTION_ID, this::onPhoneAction);
        eventRegistry.registerGlobal(PlayerReadyEvent.class, this::onPlayerReady);
    }

    private void onPlayerReady(PlayerReadyEvent event) {
        Ref<EntityStore> ref = event.getPlayerRef();
        PlayerRef playerRef = ref.getStore().getComponent(ref, PlayerRef.getComponentType());

        if (playerRef == null || event.getReadyId() > 0) {
            return;
        }

        UHC.get().getHudService().show(playerRef, new PhoneHud(playerRef));
    }

    private void onPhoneAction(PlayerInputActionEvent.Started event) {
        Ref<EntityStore> ref = event.getPlayerRef();
        PlayerRef playerRef = event.getPlayerRefComponent();

        event.getPlayer().getPageManager().openCustomPage(ref, ref.getStore(), new PhonePage(playerRef, LCKUHC.getRoleService().getRole(playerRef.getUuid())));
    }
}
