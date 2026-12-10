package fr.bgoodes.uhc.service;

import com.hypixel.hytale.server.core.HytaleServer;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.event.ClockEvent;

import java.util.concurrent.TimeUnit;

public class ClockService {

    public ClockService() {
        UHC.get().getTaskRegistry().scheduleAtFixedRate(this::dispatchClockEvent, 1, 1, TimeUnit.SECONDS);
    }

    private void dispatchClockEvent() {
        try {
            HytaleServer.get().getEventBus().dispatchFor(ClockEvent.class).dispatch(new ClockEvent());
        } catch (Exception e) {
            UHC.LOGGER.atSevere().withCause(e).log("Failed to dispatch ClockEvent.");
        }
    }
}
