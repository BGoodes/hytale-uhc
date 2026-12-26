package fr.bgoodes.uhc.event.world;

import com.hypixel.hytale.event.ICancellable;
import com.hypixel.hytale.event.IEvent;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import fr.bgoodes.uhc.util.UHCMessageUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class WorldRegenerateEvent implements IEvent<Void>, ICancellable {

    private final @Nullable PlayerRef source;

    private Message reason;
    private boolean cancelled;

    public WorldRegenerateEvent(@Nullable PlayerRef source) {
        this.source = source;
        this.reason = UHCMessageUtil.tr("uhc.game.world.refused");
        this.cancelled = false;
    }

    public @Nullable PlayerRef getSource() {
        return source;
    }

    public @NotNull Message getReason() {
        return reason;
    }

    public void cancel(@NotNull Message reason) {
        this.reason = reason;
        this.cancelled = true;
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
