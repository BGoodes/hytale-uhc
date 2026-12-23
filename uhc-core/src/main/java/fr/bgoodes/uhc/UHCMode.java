package fr.bgoodes.uhc;

import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.entities.player.pages.CustomUIPage;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import fr.bgoodes.uhc.util.UHCMessageUtil;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

public abstract class UHCMode extends JavaPlugin {

    private final String id;

    protected UHCMode(@NotNull JavaPluginInit init, @NotNull String id) {
        super(init);
        this.id = id;
    }

    @Override
    protected final void setup() {
        UHC.get().setMode(this);

        setupMode();
    }

    protected void setupMode() {}

    public final @NotNull String getId() {
        return id;
    }

    public final @NotNull Message getDisplayName() {
        return UHCMessageUtil.tr("%s.name".formatted(id));
    }

    public @NotNull Set<String> getIncompatibilities() {
        return Set.of();
    }

    public abstract @NotNull CustomUIPage createHostPage(@NotNull PlayerRef playerRef);
}
