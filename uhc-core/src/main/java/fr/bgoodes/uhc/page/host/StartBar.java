package fr.bgoodes.uhc.page.host;

import com.hypixel.hytale.protocol.packets.interface_.CustomUIEventBindingType;
import com.hypixel.hytale.server.core.permissions.PermissionsModule;
import com.hypixel.hytale.server.core.ui.builder.EventData;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import fr.bgoodes.uhc.event.game.GameStartEvent;
import fr.bgoodes.uhc.service.PermissionService;
import fr.bgoodes.uhc.util.UHCGameUtil;
import fr.bgoodes.uhc.util.UHCMessageUtil;
import fr.bgoodes.uhc.util.UHCSoundUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class StartBar {

    private static final String DOCUMENT = "Host/StartBar.ui";

    private static final String REFUSED_SOUND = "SFX_Bow_No_Ammo";

    private StartBar() {}

    public static boolean isVisible(@NotNull PlayerRef playerRef) {
        return PermissionsModule.get().hasPermission(playerRef.getUuid(), PermissionService.START_PERMISSION);
    }

    public static void append(@NotNull PlayerRef playerRef, @NotNull UICommandBuilder ui, @NotNull UIEventBuilder events) {
        if (!isVisible(playerRef)) {
            return;
        }

        ui.append("#Footer", DOCUMENT);
        ui.set("#StartButton.TextSpans", UHCMessageUtil.tr("uhc.page.host.start"));

        events.addEventBinding(CustomUIEventBindingType.Activating, "#StartButton",
                new EventData().append("Action", "Start"), false);
    }

    public static @Nullable UICommandBuilder start(@NotNull PlayerRef playerRef) {
        if (!isVisible(playerRef)) {
            return null;
        }

        GameStartEvent event = UHCGameUtil.start(playerRef);

        if (!event.isCancelled()) {
            return null;
        }

        UHCSoundUtil.send(playerRef, REFUSED_SOUND);

        UICommandBuilder ui = new UICommandBuilder();
        ui.set("#StartStatus.TextSpans", event.getReason().color(UHCMessageUtil.ERROR_COLOR));
        return ui;
    }
}
