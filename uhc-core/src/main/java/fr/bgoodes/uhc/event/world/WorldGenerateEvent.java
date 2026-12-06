package fr.bgoodes.uhc.event.world;

import com.hypixel.hytale.event.ICancellable;
import com.hypixel.hytale.event.IEvent;
import org.jetbrains.annotations.NotNull;

public class WorldGenerateEvent implements IEvent<Void>, ICancellable {

    private final String id;

    private boolean cancelled;

    public WorldGenerateEvent(@NotNull String id) {
        this.id = id;
        this.cancelled = false;
    }

    public @NotNull String getId() {
        return id;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }
}
