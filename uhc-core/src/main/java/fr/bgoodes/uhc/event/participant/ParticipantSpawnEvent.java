package fr.bgoodes.uhc.event.participant;

import com.hypixel.hytale.event.IEvent;
import com.hypixel.hytale.math.vector.Transform;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import org.jetbrains.annotations.NotNull;

public class ParticipantSpawnEvent implements IEvent<Void> {

    private final PlayerRef playerRef;
    private final World world;
    private Transform location;

    public ParticipantSpawnEvent(@NotNull PlayerRef playerRef, @NotNull World world, @NotNull Transform location) {
        this.playerRef = playerRef;
        this.world = world;
        this.location = location;
    }

    public @NotNull PlayerRef getPlayerRef() {
        return playerRef;
    }

    public @NotNull World getWorld() {
        return world;
    }

    public @NotNull Transform getSpawnPoint() {
        return location;
    }

    public void setSpawnPoint(@NotNull Transform location) {
        this.location = location;
    }
}
