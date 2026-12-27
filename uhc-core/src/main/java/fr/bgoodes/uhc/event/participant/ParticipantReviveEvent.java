package fr.bgoodes.uhc.event.participant;

import com.hypixel.hytale.event.ICancellable;
import com.hypixel.hytale.event.IEvent;
import com.hypixel.hytale.math.vector.Transform;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ParticipantReviveEvent implements IEvent<Void>, ICancellable {

    private final PlayerRef playerRef;

    private @Nullable Transform spawnPoint;
    private boolean killFeed;
    private @Nullable Message message;
    private boolean cancelled;

    public ParticipantReviveEvent(@NotNull PlayerRef playerRef, @Nullable Transform spawnPoint) {
        this.playerRef = playerRef;
        this.spawnPoint = spawnPoint;
        this.killFeed = true;
        this.message = null;
        this.cancelled = false;
    }

    public @NotNull PlayerRef getPlayerRef() {
        return playerRef;
    }

    public @Nullable Transform getSpawnPoint() {
        return spawnPoint;
    }

    public void setSpawnPoint(@Nullable Transform spawnPoint) {
        this.spawnPoint = spawnPoint;
    }

    public boolean isKillFeed() {
        return killFeed;
    }

    public void setKillFeed(boolean killFeed) {
        this.killFeed = killFeed;
    }

    public @Nullable Message getMessage() {
        return message;
    }

    public void setMessage(@Nullable Message message) {
        this.message = message;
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
