package fr.bgoodes.uhc.service;

import com.hypixel.hytale.server.core.universe.world.World;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class WorldService {

    public static final String LOBBY_WORLD = "lobby";
    public static final String GAME_WORLD = "uhc-game";

    private @Nullable World lobby;
    private final Set<String> names = new LinkedHashSet<>(Set.of(GAME_WORLD));
    private final Map<String, World> gameWorlds = new HashMap<>();

    public synchronized @NotNull World getLobby() {
        if (lobby == null) {
            throw new IllegalStateException("Lobby world does not exist");
        }

        return lobby;
    }

    public synchronized void setLobby(@NotNull World lobby) {
        this.lobby = lobby;
    }

    public synchronized void registerGameWorld(@NotNull String name) {
        if (!names.add(name)) {
            throw new IllegalArgumentException("Game world already registered: %s".formatted(name));
        }
    }

    public synchronized @NotNull List<String> getGameWorldNames() {
        return List.copyOf(names);
    }

    public synchronized @NotNull World getGameWorld() {
        World world = gameWorlds.get(GAME_WORLD);

        if (world == null) {
            throw new IllegalStateException("Game world does not exist");
        }

        return world;
    }

    public synchronized @Nullable World getGameWorld(@NotNull String name) {
        return gameWorlds.get(name);
    }

    public synchronized @NotNull List<World> getGameWorlds() {
        return List.copyOf(gameWorlds.values());
    }

    public synchronized void addGameWorld(@NotNull World world) {
        gameWorlds.put(world.getName(), world);
    }

    public synchronized boolean isReady() {
        return gameWorlds.keySet().containsAll(names);
    }

    public synchronized boolean isUHCWorld(@NotNull World world) {
        return world == lobby || gameWorlds.containsValue(world);
    }
}
