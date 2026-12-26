package fr.bgoodes.uhc.event;

import com.hypixel.hytale.event.IEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class MapVisibilityEvent implements IEvent<Void> {

    private final UUID viewer;
    private final UUID target;
    private boolean visible;

    public MapVisibilityEvent(@NotNull UUID viewer, @NotNull UUID target, boolean visible) {
        this.viewer = viewer;
        this.target = target;
        this.visible = visible;
    }

    public @NotNull UUID getViewer() {
        return viewer;
    }

    public @NotNull UUID getTarget() {
        return target;
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }
}
