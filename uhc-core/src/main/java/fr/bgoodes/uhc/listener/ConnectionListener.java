package fr.bgoodes.uhc.listener;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.event.EventPriority;
import com.hypixel.hytale.event.EventRegistry;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.event.events.player.AddPlayerToWorldEvent;
import com.hypixel.hytale.server.core.event.events.player.PlayerConnectEvent;
import com.hypixel.hytale.server.core.event.events.player.PlayerDisconnectEvent;
import com.hypixel.hytale.server.core.event.events.player.PlayerReadyEvent;
import com.hypixel.hytale.server.core.event.events.player.PlayerSetupConnectEvent;
import com.hypixel.hytale.server.core.event.events.player.RemovedPlayerFromWorldEvent;
import com.hypixel.hytale.server.core.modules.i18n.I18nModule;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.SpawnUtil;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.service.flag.impl.UHCFlag;
import fr.bgoodes.uhc.service.PermissionService;
import fr.bgoodes.uhc.service.WorldService;
import fr.bgoodes.uhc.util.UHCTeleportUtil;
import fr.bgoodes.uhc.util.UHCMessageUtil;
import fr.bgoodes.uhc.util.UHCModifierUtil;
import fr.bgoodes.uhc.util.UHCPlayerUtil;

import java.awt.*;
import java.util.Objects;

public class ConnectionListener {

    private static final String DENIED_HOST_KEY = "uhc.connection.denied.host";

    public void register(EventRegistry eventRegistry) {
        eventRegistry.register(EventPriority.FIRST, PlayerSetupConnectEvent.class, this::checkPlayerSetupConnect);
        eventRegistry.register(EventPriority.LAST, PlayerSetupConnectEvent.class, this::applyPlayerSetupConnect);
        eventRegistry.register(EventPriority.FIRST, PlayerConnectEvent.class, this::checkPlayerConnect);
        eventRegistry.registerGlobal(EventPriority.FIRST, AddPlayerToWorldEvent.class, this::checkAddPlayerToWorld);
        eventRegistry.registerGlobal(PlayerReadyEvent.class, this::onPlayerReady);
        eventRegistry.registerGlobal(EventPriority.FIRST, RemovedPlayerFromWorldEvent.class, this::checkRemovedPlayerFromWorld);
        eventRegistry.register(PlayerDisconnectEvent.class, this::onPlayerDisconnect);
    }

    private void checkPlayerSetupConnect(PlayerSetupConnectEvent event) {
        PermissionService permissionService = UHC.get().getPermissionService();
        permissionService.resetRoles(event.getUuid());

        boolean hostRequired = UHC.get().getServerConfig().isHostRequired();

        if (hostRequired && !permissionService.hasHost() && !permissionService.canHost(event.getUuid())) {
            String reason = I18nModule.get().getMessage(I18nModule.DEFAULT_LANGUAGE, DENIED_HOST_KEY);
            event.setReason(Message.raw(Objects.requireNonNullElse(reason, DENIED_HOST_KEY)).color(Color.RED));
            event.setCancelled(true);
        }
    }

    private void applyPlayerSetupConnect(PlayerSetupConnectEvent event) {
        if (event.isCancelled()) {
            return;
        }

        UHC.get().getPlayerService().setUsername(event.getUuid(), event.getUsername());
    }

    private void checkPlayerConnect(PlayerConnectEvent event) {
        if (UHC.get().getPlayerService().isParticipant(event.getPlayerRef().getUuid())) {
            return;
        }

        WorldService worldService = UHC.get().getWorldService();
        boolean newPlayers = UHC.get().getFlagService().isEnabled(UHCFlag.NEW_PLAYERS);

        event.setWorld(newPlayers ? worldService.getLobby() : worldService.getGameWorld());
    }

    private void checkAddPlayerToWorld(AddPlayerToWorldEvent event) {
        event.setBroadcastJoinMessage(false);
    }

    private void onPlayerReady(PlayerReadyEvent event) {
        Ref<EntityStore> ref = event.getPlayerRef();
        PlayerRef playerRef = ref.getStore().getComponent(ref, PlayerRef.getComponentType());

        if (playerRef == null || event.getReadyId() != 0) {
            return;
        }

        UHCMessageUtil.broadcast(connectionMessage("+", UHCMessageUtil.SUCCESS_COLOR, playerRef), false);

        if (UHC.get().getPlayerService().isParticipant(playerRef.getUuid())) {
            return;
        }

        if (!UHC.get().getFlagService().isEnabled(UHCFlag.NEW_PLAYERS)) {
            UHCPlayerUtil.setSpectator(playerRef);
            return;
        }

        UHCPlayerUtil.reset(playerRef);
        UHCModifierUtil.clear(playerRef);
        World lobby = UHC.get().getWorldService().getLobby();
        SpawnUtil.resolveSpawnPoint(lobby, playerRef.getUuid()).thenAccept(spawn -> UHCTeleportUtil.teleport(playerRef, lobby, spawn));

        PermissionService permissionService = UHC.get().getPermissionService();

        if (!permissionService.hasHost() && permissionService.canHost(playerRef.getUuid())) {
            UHCMessageUtil.send(playerRef, UHCMessageUtil.tr("uhc.connection.host.missing"));
        }
    }

    private void checkRemovedPlayerFromWorld(RemovedPlayerFromWorldEvent event) {
        event.setBroadcastLeaveMessage(false);
    }

    private void onPlayerDisconnect(PlayerDisconnectEvent event) {
        UHCMessageUtil.broadcast(connectionMessage("-", UHCMessageUtil.ERROR_COLOR, event.getPlayerRef()), false);
    }

    private static Message connectionMessage(String symbol, Color color, PlayerRef playerRef) {
        return Message.join(
                UHCMessageUtil.tag(symbol, color),
                Message.raw(playerRef.getUsername()).bold(true)
        );
    }
}
