package fr.bgoodes.uhc.service;

import com.hypixel.hytale.event.IEventBus;
import com.hypixel.hytale.server.core.HytaleServer;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.event.ClockEvent;
import fr.bgoodes.uhc.event.TickEvent;

import java.util.concurrent.TimeUnit;

public class ClockService {

    public static final int TICKS_PER_SECOND = 10;

    private long tick;

    public ClockService() {
        int interval = 1000 / TICKS_PER_SECOND;
        UHC.get().getTaskRegistry().scheduleAtFixedRate(this::onTick, interval, interval, TimeUnit.MILLISECONDS);
    }

    private void onTick() {
        try {
            IEventBus eventBus = HytaleServer.get().getEventBus();
            tick++;

            eventBus.dispatchFor(TickEvent.class).dispatch(new TickEvent(tick));

            if (tick % TICKS_PER_SECOND == 0) {
                eventBus.dispatchFor(ClockEvent.class).dispatch(new ClockEvent());
            }
        } catch (Exception e) {
            UHC.LOGGER.atSevere().withCause(e).log("Failed to dispatch clock events.");
        }
    }
}
