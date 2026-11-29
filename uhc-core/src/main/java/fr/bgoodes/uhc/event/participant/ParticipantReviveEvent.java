package fr.bgoodes.uhc.event.participant;

import com.hypixel.hytale.event.ICancellable;
import com.hypixel.hytale.event.IEvent;
import com.hypixel.hytale.math.vector.Transform;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import fr.bgoodes.uhc.util.UHCMessageUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.awt.Color;

public class ParticipantReviveEvent implements IEvent<Void>, ICancellable {

    private final PlayerRef playerRef;

    private @Nullable Transform spawnPoint;
    private @Nullable Message message;
    private boolean cancelled;

    public ParticipantReviveEvent(@NotNull PlayerRef playerRef, @Nullable Transform spawnPoint) {
        this.playerRef = playerRef;
        this.spawnPoint = spawnPoint;
        this.message = defaultMessage(playerRef.getUsername());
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

    private static Message defaultMessage(String username) {
        return Message.join(
                UHCMessageUtil.tag("+", UHCMessageUtil.SUCCESS_COLOR),
                UHCMessageUtil.tr("uhc.game.revive")
                        .param("player", username)
                        .color(Color.GRAY)
                        .bold(true)
        );
    }
}
