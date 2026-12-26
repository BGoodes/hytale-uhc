package fr.bgoodes.uhc.event;

import com.hypixel.hytale.event.IEvent;

public class TickEvent implements IEvent<Void> {

    private final long tick;

    public TickEvent(long tick) {
        this.tick = tick;
    }

    public long getTick() {
        return tick;
    }
}
