package fr.bgoodes.uhc.event.team;

import com.hypixel.hytale.event.IEvent;
import fr.bgoodes.uhc.service.team.Team;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class TeamChangedEvent implements IEvent<Void> {

    private final UUID uuid;
    private final @Nullable Team from;
    private final @Nullable Team to;

    public TeamChangedEvent(@NotNull UUID uuid, @Nullable Team from, @Nullable Team to) {
        this.uuid = uuid;
        this.from = from;
        this.to = to;
    }

    public @NotNull UUID getUuid() {
        return uuid;
    }

    public @Nullable Team getFrom() {
        return from;
    }

    public @Nullable Team getTo() {
        return to;
    }
}
