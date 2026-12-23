package fr.bgoodes.uhc.listener;

import com.hypixel.hytale.event.EventPriority;
import com.hypixel.hytale.event.EventRegistry;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.event.game.GameEndEvent;
import fr.bgoodes.uhc.event.game.GameStartedEvent;
import fr.bgoodes.uhc.event.game.InvincibilityEndEvent;
import fr.bgoodes.uhc.event.game.PvpEnableEvent;
import fr.bgoodes.uhc.service.flag.impl.UHCFlag;
import fr.bgoodes.uhc.service.state.impl.EndingState;
import fr.bgoodes.uhc.util.UHCMessageUtil;

public class GameListener {

    public void register(EventRegistry eventRegistry) {
        eventRegistry.register(EventPriority.LAST, GameStartedEvent.class, this::applyGameStarted);
        eventRegistry.register(EventPriority.LAST, InvincibilityEndEvent.class, this::applyInvincibilityEnd);
        eventRegistry.register(EventPriority.LAST, PvpEnableEvent.class, this::applyPvpEnable);
        eventRegistry.register(EventPriority.LAST, GameEndEvent.class, this::applyGameEnd);
    }

    private void applyGameStarted(GameStartedEvent event) {
        UHCMessageUtil.announce(event);
    }

    private void applyInvincibilityEnd(InvincibilityEndEvent event) {
        UHC.get().getFlagService().setEnabled(UHCFlag.DAMAGE, true);
        UHCMessageUtil.announce(event);
    }

    private void applyPvpEnable(PvpEnableEvent event) {
        UHC.get().getFlagService().setEnabled(UHCFlag.PVP, true);
        UHCMessageUtil.announce(event);
    }

    private void applyGameEnd(GameEndEvent event) {
        if (event.isCancelled()) {
            return;
        }

        UHCMessageUtil.announce(event);
        UHC.get().getStateService().changeGameState(EndingState.STATE_ID);
    }
}
