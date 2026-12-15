package fr.bgoodes.uhc.listener.game;

import com.hypixel.hytale.event.EventPriority;
import com.hypixel.hytale.event.EventRegistry;
import com.hypixel.hytale.server.core.Message;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.event.AnnouncementEvent;
import fr.bgoodes.uhc.event.game.*;
import fr.bgoodes.uhc.service.flag.impl.UHCFlag;
import fr.bgoodes.uhc.service.hud.model.Title;
import fr.bgoodes.uhc.service.state.impl.EndingState;
import fr.bgoodes.uhc.util.UHCMessageUtil;
import fr.bgoodes.uhc.util.UHCSoundUtil;
import fr.bgoodes.uhc.util.UHCTitleUtil;

public class GameListener {

    public void register(EventRegistry eventRegistry) {
        eventRegistry.register(EventPriority.LAST, GameStartedEvent.class, this::applyGameStarted);
        eventRegistry.register(EventPriority.LAST, InvincibilityEndEvent.class, this::applyInvincibilityEnd);
        eventRegistry.register(EventPriority.LAST, PvpEnableEvent.class, this::applyPvpEnable);
        eventRegistry.register(EventPriority.LAST, BorderShrinkEvent.class, this::applyBorderShrink);
        eventRegistry.register(EventPriority.LAST, BorderShrunkEvent.class, this::applyBorderShrunk);
        eventRegistry.register(EventPriority.LAST, GameEndEvent.class, this::applyGameEnd);
    }

    private void applyGameStarted(GameStartedEvent event) {
        announce(event);
    }

    private void applyInvincibilityEnd(InvincibilityEndEvent event) {
        UHC.get().getFlagService().setEnabled(UHCFlag.DAMAGE, true);
        announce(event);
    }

    private void applyPvpEnable(PvpEnableEvent event) {
        UHC.get().getFlagService().setEnabled(UHCFlag.PVP, true);
        announce(event);
    }

    private void applyBorderShrink(BorderShrinkEvent event) {
        UHC.get().getWorldBorderService().shrinkTo(event.getTargetRadius(), event.getSpeed());
        announce(event);
    }

    private void applyBorderShrunk(BorderShrunkEvent event) {
        announce(event);
    }

    private void applyGameEnd(GameEndEvent event) {
        if (event.isCancelled()) {
            return;
        }

        announce(event);
        UHC.get().getStateService().changeGameState(EndingState.STATE_ID);
    }

    private void announce(AnnouncementEvent event) {
        Message message = event.getMessage();
        Title title = event.getTitle();
        String sound = event.getSound();

        if (message != null) {
            UHCMessageUtil.broadcast(message);
        }

        if (title != null) {
            UHCTitleUtil.broadcast(title);
        }

        if (sound != null) {
            UHCSoundUtil.broadcast(sound);
        }
    }
}
