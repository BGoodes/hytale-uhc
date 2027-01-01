package fr.bgoodes.uhc.mode.lagaduhc;

import com.hypixel.hytale.server.core.entity.entities.player.pages.CustomUIPage;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.UHCMode;
import fr.bgoodes.uhc.mode.lagaduhc.world.LGDWorldListener;
import org.jetbrains.annotations.NotNull;

public class LGDUHC extends UHCMode {

    public static final String MODE_ID = "lagaduhc";

    private static final int SPAWN_RADIUS = 14;
    private static final int BORDER_START_RADIUS = 1200;

    public LGDUHC(JavaPluginInit init) {
        super(init, MODE_ID);
    }

    @Override
    protected void setupMode() {
        UHC.get().getGameConfig().spawnRadius.set(SPAWN_RADIUS);
        UHC.get().getGameConfig().borderStartRadius.set(BORDER_START_RADIUS);

        new LGDWorldListener().register(getEventRegistry());
    }

    @Override
    public @NotNull CustomUIPage createHostPage(@NotNull PlayerRef playerRef) {
        return new LGDHostPage(playerRef);
    }
}
