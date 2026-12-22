package fr.bgoodes.uhc.mode.lckuhc.util;

import com.hypixel.hytale.server.core.universe.PlayerRef;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.mode.lckuhc.phone.PhoneHud;
import org.jetbrains.annotations.NotNull;

public class LCKPhoneUtil {

    private LCKPhoneUtil() {}

    public static void raise(@NotNull PlayerRef playerRef) {
        if (UHC.get().getHudService().get(playerRef.getUuid(), PhoneHud.HUD_ID) instanceof PhoneHud hud) {
            hud.raise();
        }
    }

    public static void lower(@NotNull PlayerRef playerRef) {
        if (UHC.get().getHudService().get(playerRef.getUuid(), PhoneHud.HUD_ID) instanceof PhoneHud hud) {
            hud.lower();
        }
    }
}
