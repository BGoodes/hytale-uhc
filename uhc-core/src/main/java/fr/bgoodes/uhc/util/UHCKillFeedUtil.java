package fr.bgoodes.uhc.util;

import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.ui.Value;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.service.hud.impl.KillFeedHud;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class UHCKillFeedUtil {

    private UHCKillFeedUtil() {}

    public static void send(@NotNull PlayerRef playerRef, @Nullable Message killer, @NotNull Message victim) {
        send(playerRef, KillFeedHud.DEATH_ICON, killer, victim);
    }

    public static void send(@NotNull PlayerRef playerRef, @NotNull Value<String> icon, @Nullable Message killer, @NotNull Message player) {
        if (UHC.get().getHudService().get(playerRef.getUuid(), KillFeedHud.HUD_ID) instanceof KillFeedHud hud) {
            hud.add(icon, killer, player);
        }
    }

    public static void broadcast(@Nullable Message killer, @NotNull Message victim) {
        broadcast(KillFeedHud.DEATH_ICON, killer, victim);
    }

    public static void broadcast(@NotNull Value<String> icon, @Nullable Message killer, @NotNull Message player) {
        Universe.get().getPlayers().forEach(playerRef -> send(playerRef, icon, killer, player));
    }
}
