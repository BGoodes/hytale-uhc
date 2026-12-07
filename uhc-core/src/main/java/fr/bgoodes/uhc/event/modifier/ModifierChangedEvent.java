package fr.bgoodes.uhc.event.modifier;

import com.hypixel.hytale.event.IEvent;
import fr.bgoodes.uhc.service.modifier.model.IStat;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class ModifierChangedEvent implements IEvent<Void> {

    private final UUID player;
    private final IStat stat;

    public ModifierChangedEvent(@NotNull UUID player, @NotNull IStat stat) {
        this.player = player;
        this.stat = stat;
    }

    public @NotNull UUID getPlayer() {
        return player;
    }

    public @NotNull IStat getStat() {
        return stat;
    }
}
