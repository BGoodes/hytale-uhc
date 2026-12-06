package fr.bgoodes.uhc.service;

import com.hypixel.hytale.server.core.universe.world.World;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public class WorldService {

    public static final String LOBBY_WORLD = "lobby";
    public static final String GAME_WORLD = "game";

    private final Map<String, World> worlds = new HashMap<>();
    private @Nullable World lobby;

    public synchronized @NotNull World getLobby() {
        if (lobby == null) {
            throw new IllegalStateException("Lobby world does not exist");
        }

        return lobby;
    }

    public synchronized void setLobby(@NotNull World lobby) {
        this.lobby = lobby;
    }

    public synchronized @Nullable World getWorld(@NotNull String id) {
        return worlds.get(id);
    }

    public synchronized @NotNull World getGameWorld() {
        World world = worlds.get(GAME_WORLD);

        if (world == null) {
            throw new IllegalStateException("Game world does not exist");
        }

        return world;
    }

    public synchronized void setWorld(@NotNull String id, @NotNull World world) {
        worlds.put(id, world);
    }

    public synchronized @Nullable World removeWorld(@NotNull String id) {
        return worlds.remove(id);
    }

    public synchronized boolean isGameWorld(@NotNull World world) {
        return worlds.containsValue(world);
    }
}
