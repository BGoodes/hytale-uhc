package fr.bgoodes.uhc.util;

import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import fr.bgoodes.uhc.event.game.GameStartEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class UHCGameUtil {

    private UHCGameUtil() {}

    public static @NotNull GameStartEvent start(@Nullable PlayerRef source) {
        return HytaleServer.get().getEventBus()
                .dispatchFor(GameStartEvent.class)
                .dispatch(new GameStartEvent(source));
    }
}
