package fr.bgoodes.uhc.page.host;

import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.packets.interface_.CustomPageLifetime;
import com.hypixel.hytale.protocol.packets.interface_.CustomUIEventBindingType;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.pages.InteractiveCustomUIPage;
import com.hypixel.hytale.server.core.permissions.PermissionsModule;
import com.hypixel.hytale.server.core.ui.builder.EventData;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.event.game.GameStartEvent;
import fr.bgoodes.uhc.event.world.WorldRegenerateEvent;
import fr.bgoodes.uhc.service.PermissionService;
import fr.bgoodes.uhc.service.flag.impl.UHCFlag;
import fr.bgoodes.uhc.util.UHCGameUtil;
import fr.bgoodes.uhc.util.UHCMessageUtil;
import fr.bgoodes.uhc.util.UHCSoundUtil;
import fr.bgoodes.uhc.util.UHCWorldUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class AbstractHostPage<T> extends InteractiveCustomUIPage<T> {

    private static final String FOOTER = "Host/Footer.ui";

    private boolean footerVisible;

    protected AbstractHostPage(@NotNull PlayerRef playerRef, @NotNull BuilderCodec<T> codec) {
        super(playerRef, CustomPageLifetime.CanDismiss, codec);
    }

    public static void refreshFooters() {
        for (PlayerRef playerRef : Universe.get().getPlayers()) {
            Ref<EntityStore> ref = playerRef.getReference();

            if (ref == null || !ref.isValid()) {
                continue;
            }

            Store<EntityStore> store = ref.getStore();

            store.getExternalData().getWorld().execute(() -> {
                Player player = ref.isValid() ? store.getComponent(ref, Player.getComponentType()) : null;

                if (player != null && player.getPageManager().getCustomPage() instanceof AbstractHostPage<?> page) {
                    page.showStatus(UHCWorldUtil.getStatus());
                }
            });
        }
    }

    protected void buildFrame(@NotNull HostTab tab, @NotNull UICommandBuilder ui, @NotNull UIEventBuilder events) {
        HostTab.append(tab, playerRef, ui, events);

        footerVisible = UHC.get().getFlagService().isEnabled(UHCFlag.CONFIG);

        if (!footerVisible) {
            return;
        }

        ui.append("#Footer", FOOTER);
        ui.set("#FooterStatus.TextSpans", UHCWorldUtil.getStatus());
        ui.set("#RegenerateButton.TextSpans", UHCMessageUtil.tr("uhc.page.host.regenerate"));
        ui.set("#StartButton.TextSpans", UHCMessageUtil.tr("uhc.page.host.start"));
        ui.set("#StartButton.Visible", canStart());

        events.addEventBinding(CustomUIEventBindingType.Activating, "#RegenerateButton",
                new EventData().append("Action", "Regenerate"), false);
        events.addEventBinding(CustomUIEventBindingType.Activating, "#StartButton",
                new EventData().append("Action", "Start"), false);
    }

    protected boolean handleFrame(
            @Nullable String action,
            @Nullable String id,
            @NotNull Ref<EntityStore> ref,
            @NotNull Store<EntityStore> store
    ) {
        switch (action) {
            case "Tab" -> {
                if (id != null) {
                    HostTab.valueOf(id).open(playerRef, ref, store);
                }
            }
            case "Start" -> start();
            case "Regenerate" -> regenerate();
            case null, default -> {
                return false;
            }
        }

        return true;
    }

    private void start() {
        if (!canStart()) {
            return;
        }

        GameStartEvent event = UHCGameUtil.start(playerRef);

        if (event.isCancelled()) {
            showRefusal(event.getReason());
        }
    }

    private void regenerate() {
        WorldRegenerateEvent event = UHCWorldUtil.regenerate(playerRef);

        if (event.isCancelled()) {
            showRefusal(event.getReason());
        } else {
            showStatus(UHCWorldUtil.getStatus());
        }
    }

    private void showRefusal(Message reason) {
        showStatus(reason.color(UHCMessageUtil.ERROR_COLOR));
        UHCSoundUtil.sendRefusal(playerRef);
    }

    private void showStatus(Message message) {
        if (!footerVisible) {
            return;
        }

        UICommandBuilder ui = new UICommandBuilder();
        ui.set("#FooterStatus.TextSpans", message);
        sendUpdate(ui, false);
    }

    private boolean canStart() {
        return PermissionsModule.get().hasPermission(playerRef.getUuid(), PermissionService.START_PERMISSION);
    }
}
