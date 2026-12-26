package fr.bgoodes.uhc.util;

import com.hypixel.hytale.math.vector.Transform;
import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.event.participant.ParticipantSpawnEvent;
import fr.bgoodes.uhc.service.team.Team;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

public class UHCSpawnUtil {

    private UHCSpawnUtil() {}

    public static int getRadius() {
        double borderRadius = UHC.get().getWorldBorderService().getRadius();
        return (int) Math.min(UHC.get().getGameConfig().spawnRadius.get(), borderRadius);
    }

    public static void spawn(@NotNull PlayerRef playerRef, @NotNull World world, @NotNull Transform location) {
        HytaleServer.get().getEventBus()
                .dispatchFor(ParticipantSpawnEvent.class)
                .dispatch(new ParticipantSpawnEvent(playerRef, world, location));
    }

    public static @NotNull CompletableFuture<Void> spawnRandom(@NotNull PlayerRef playerRef, @NotNull World world, int radius) {
        return UHCLocationUtil.findRandom(world, radius).thenAccept(location -> spawn(playerRef, world, location));
    }

    public static @NotNull CompletableFuture<Void> spawnTeams(@NotNull World world, @NotNull Collection<Team> teams, int radius, boolean together) {
        List<CompletableFuture<Void>> spawns = new ArrayList<>();

        for (Team team : teams) {
            List<PlayerRef> members = team.getMembers().stream()
                    .map(uuid -> Universe.get().getPlayer(uuid))
                    .filter(Objects::nonNull)
                    .toList();

            if (members.isEmpty()) {
                continue;
            }

            if (together) {
                spawns.add(UHCLocationUtil.findRandom(world, radius).thenAccept(location ->
                        members.forEach(member -> spawn(member, world, location))));
            } else {
                for (PlayerRef member : members) {
                    spawns.add(spawnRandom(member, world, radius));
                }
            }
        }

        return CompletableFuture.allOf(spawns.toArray(CompletableFuture[]::new));
    }
}
