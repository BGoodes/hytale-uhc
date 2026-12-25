package fr.bgoodes.uhc.event.preset;

import com.hypixel.hytale.event.ICancellable;
import com.hypixel.hytale.event.IEvent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import org.bson.BsonDocument;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class PresetLoadEvent implements IEvent<Void>, ICancellable {

    private final @Nullable PlayerRef source;
    private final BsonDocument preset;

    private int refused;
    private boolean cancelled;

    public PresetLoadEvent(@Nullable PlayerRef source, @NotNull BsonDocument preset) {
        this.source = source;
        this.preset = preset;
        this.refused = 0;
        this.cancelled = false;
    }

    public @Nullable PlayerRef getSource() {
        return source;
    }

    public @NotNull BsonDocument getPreset() {
        return preset;
    }

    public int getRefused() {
        return refused;
    }

    public void setRefused(int refused) {
        this.refused = refused;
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
