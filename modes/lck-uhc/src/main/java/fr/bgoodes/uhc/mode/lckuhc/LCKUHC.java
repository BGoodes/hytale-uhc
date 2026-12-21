package fr.bgoodes.uhc.mode.lckuhc;

import com.hypixel.hytale.server.core.entity.entities.player.pages.CustomUIPage;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.UHCMode;
import fr.bgoodes.uhc.mode.lckuhc.phone.PhoneListener;
import fr.bgoodes.uhc.mode.lckuhc.role.RoleListener;
import fr.bgoodes.uhc.mode.lckuhc.role.RoleService;
import fr.bgoodes.uhc.mode.lckuhc.role.impl.CourierRole;
import org.jetbrains.annotations.NotNull;

public class LCKUHC extends UHCMode {

    public static final String MODE_ID = "lckuhc";

    private final LCKConfig config = new LCKConfig();

    public LCKUHC(JavaPluginInit init) {
        super(init, MODE_ID);
    }

    @Override
    protected void setupMode() {
        UHC.get().getConfigService().registerConfig(MODE_ID, config);

        // services
        UHC.get().getServices().register(RoleService.class, new RoleService());

        // roles
        getRoleService().register(new CourierRole());

        // listeners
        new RoleListener().register(getEventRegistry());
        new PhoneListener().register(getEventRegistry());
    }

    @Override
    public @NotNull CustomUIPage createHostPage(@NotNull PlayerRef playerRef) {
        return new LCKHostPage(playerRef, config);
    }

    public @NotNull LCKConfig getConfig() {
        return config;
    }

    public static @NotNull RoleService getRoleService() {
        return UHC.get().getServices().get(RoleService.class);
    }
}
