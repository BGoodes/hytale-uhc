package fr.bgoodes.uhc.event.modifier;

import com.hypixel.hytale.event.ICancellable;
import com.hypixel.hytale.event.IEvent;
import fr.bgoodes.uhc.service.modifier.model.IStat;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class ModifierChangeEvent implements IEvent<Void>, ICancellable {

    private final UUID player;
    private final IStat stat;
    private final String source;
    private final float value;

    private boolean cancelled;

    public ModifierChangeEvent(@NotNull UUID player, @NotNull IStat stat, @NotNull String source, float value) {
        this.player = player;
        this.stat = stat;
        this.source = source;
        this.value = value;
        this.cancelled = false;
    }

    public @NotNull UUID getPlayer() {
        return player;
    }

    public @NotNull IStat getStat() {
        return stat;
    }

    public @NotNull String getSource() {
        return source;
    }

    public float getValue() {
        return value;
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
