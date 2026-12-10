package fr.bgoodes.uhc.service;

import com.hypixel.hytale.server.core.universe.world.World;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class WorldService {

    public static final String LOBBY_WORLD = "lobby";
    public static final String GAME_WORLD = "uhc-game";

    private @Nullable World lobby;
    private @Nullable World gameWorld;

    public synchronized @NotNull World getLobby() {
        if (lobby == null) {
            throw new IllegalStateException("Lobby world does not exist");
        }

        return lobby;
    }

    public synchronized void setLobby(@NotNull World lobby) {
        this.lobby = lobby;
    }

    public synchronized @NotNull World getGameWorld() {
        if (gameWorld == null) {
            throw new IllegalStateException("Game world does not exist");
        }

        return gameWorld;
    }

    public synchronized void setGameWorld(@NotNull World gameWorld) {
        this.gameWorld = gameWorld;
    }

    public synchronized boolean hasGameWorld() {
        return gameWorld != null;
    }

    public synchronized boolean isUHCWorld(@NotNull World world) {
        return world == lobby || world == gameWorld;
    }
}
