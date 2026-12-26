package fr.bgoodes.uhc.listener;

import com.hypixel.hytale.event.EventPriority;
import com.hypixel.hytale.event.EventRegistry;
import com.hypixel.hytale.math.vector.Transform;
import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.event.events.player.PlayerDisconnectEvent;
import com.hypixel.hytale.server.core.event.events.player.PlayerSetupConnectEvent;
import com.hypixel.hytale.server.core.event.events.player.PlayerSetupDisconnectEvent;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.event.ClockEvent;
import fr.bgoodes.uhc.event.participant.ParticipantDeathEvent;
import fr.bgoodes.uhc.event.participant.ParticipantEliminatedEvent;
import fr.bgoodes.uhc.event.participant.ParticipantReviveEvent;
import fr.bgoodes.uhc.event.participant.ParticipantSpawnEvent;
import fr.bgoodes.uhc.event.team.TeamEliminatedEvent;
import fr.bgoodes.uhc.service.PlayerService;
import fr.bgoodes.uhc.service.WorldService;
import fr.bgoodes.uhc.service.config.impl.option.KitSlot;
import fr.bgoodes.uhc.service.flag.FlagService;
import fr.bgoodes.uhc.service.flag.impl.UHCFlag;
import fr.bgoodes.uhc.service.team.Team;
import fr.bgoodes.uhc.util.UHCInventoryUtil;
import fr.bgoodes.uhc.util.UHCMessageUtil;
import fr.bgoodes.uhc.util.UHCPlayerUtil;
import fr.bgoodes.uhc.util.UHCSoundUtil;
import fr.bgoodes.uhc.util.UHCSpawnUtil;
import fr.bgoodes.uhc.util.UHCTeamUtil;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;

import java.awt.Color;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class ParticipantListener {

    public void register(EventRegistry eventRegistry) {
        eventRegistry.register(EventPriority.LAST, PlayerSetupConnectEvent.class, this::applyPlayerSetupConnect);
        eventRegistry.register(PlayerSetupDisconnectEvent.class, event -> markDisconnected(event.getUuid()));
        eventRegistry.register(PlayerDisconnectEvent.class, event -> markDisconnected(event.getPlayerRef().getUuid()));
        eventRegistry.register(EventPriority.LAST, ParticipantSpawnEvent.class, this::applySpawn);
        eventRegistry.register(EventPriority.FIRST, ParticipantDeathEvent.class, this::checkDeath);
        eventRegistry.register(EventPriority.LAST, ParticipantDeathEvent.class, this::applyDeath);
        eventRegistry.register(ParticipantEliminatedEvent.class, this::onParticipantEliminated);
        eventRegistry.register(EventPriority.FIRST, ParticipantReviveEvent.class, this::checkRevive);
        eventRegistry.register(EventPriority.LAST, ParticipantReviveEvent.class, this::applyRevive);
        eventRegistry.register(ClockEvent.class, _ -> onClock());
    }

    private void applyPlayerSetupConnect(PlayerSetupConnectEvent event) {
        if (event.isCancelled()) {
            return;
        }

        UUID uuid = event.getUuid();
        PlayerService playerService = UHC.get().getPlayerService();

        if (playerService.isParticipant(uuid)) {
            playerService.removeDisconnected(uuid);
        } else {
            Universe.get().getPlayerStorage().save(uuid, EntityStore.REGISTRY.newHolder(), true);
        }
    }

    private void applySpawn(ParticipantSpawnEvent event) {
        UHCPlayerUtil.teleport(event.getPlayerRef(), event.getWorld(), event.getSpawnPoint());
    }

    private void checkDeath(ParticipantDeathEvent event) {
        for (KitSlot slot : UHC.get().getGameConfig().deathItems.get()) {
            event.getItems().add(slot.item());
        }
    }

    private void applyDeath(ParticipantDeathEvent event) {
        if (event.isCancelled()) {
            return;
        }

        UUID uuid = event.getUuid();
        PlayerRef playerRef = event.getPlayerRef();

        if (playerRef != null) {
            UHCInventoryUtil.clearInventory(playerRef);
            UHCPlayerUtil.enterSpectatorMode(playerRef);
        } else {
            UHCInventoryUtil.clearStoredInventory(uuid);
        }

        UHCInventoryUtil.dropItems(event.getWorld(), List.copyOf(event.getItems()), event.getPosition());

        PlayerRef killer = event.getKiller();

        if (killer != null) {
            UHC.get().getPlayerService().addKill(killer.getUuid());
        }

        Message message = event.getMessage();

        if (message != null) {
            UHCMessageUtil.broadcast(message, false);
            UHCSoundUtil.broadcast("SFX_Taiko");
        }

        if (UHC.get().getPlayerService().removeParticipant(uuid)) {
            HytaleServer.get().getEventBus()
                    .dispatchFor(ParticipantEliminatedEvent.class)
                    .dispatch(new ParticipantEliminatedEvent(uuid));
        }
    }

    private void onParticipantEliminated(ParticipantEliminatedEvent event) {
        UHC.get().getPermissionService().addSpectator(event.getUuid());

        Team team = UHC.get().getTeamService().getPlayerTeam(event.getUuid());

        if (team != null && !team.isAlive()) {
            HytaleServer.get().getEventBus()
                    .dispatchFor(TeamEliminatedEvent.class)
                    .dispatch(new TeamEliminatedEvent(team));
        }

        UHCTeamUtil.checkVictory();
    }

    private void checkRevive(ParticipantReviveEvent event) {
        FlagService flagService = UHC.get().getFlagService();
        UUID uuid = event.getPlayerRef().getUuid();

        if (flagService.isEnabled(UHCFlag.NEW_PLAYERS) ||
                flagService.isEnabled(UHCFlag.GAME_ENDED) ||
                UHC.get().getPlayerService().isParticipant(uuid) ||
                UHC.get().getTeamService().getPlayerTeam(uuid) == null) {

            event.setCancelled(true);
        }
    }

    private void applyRevive(ParticipantReviveEvent event) {
        if (event.isCancelled()) {
            return;
        }

        PlayerRef playerRef = event.getPlayerRef();

        UHC.get().getPermissionService().removeSpectator(playerRef.getUuid());
        UHC.get().getPlayerService().addParticipant(playerRef.getUuid());

        UHCPlayerUtil.reset(playerRef);

        spawnRevived(playerRef, event.getSpawnPoint());

        Message message = event.getMessage();

        if (message != null) {
            UHCMessageUtil.broadcast(message, false);
        }
    }

    private void onClock() {
        int timeout = UHC.get().getGameConfig().disconnectTimeout.get();

        if (timeout <= 0) {
            return;
        }

        PlayerService playerService = UHC.get().getPlayerService();

        playerService.getDisconnections().forEach((uuid, disconnectedAt) -> {
            if (disconnectedAt.isBefore(Instant.now().minusSeconds(timeout))) {
                playerService.removeDisconnected(uuid);
                kill(uuid);
            }
        });
    }

    private static void markDisconnected(UUID uuid) {
        PlayerService playerService = UHC.get().getPlayerService();

        if (playerService.isParticipant(uuid)) {
            playerService.setDisconnected(uuid);
        }
    }

    private void spawnRevived(PlayerRef playerRef, @Nullable Transform spawnPoint) {
        World world = UHC.get().getWorldService().getGameWorld();

        if (spawnPoint != null) {
            UHCSpawnUtil.spawn(playerRef, world, spawnPoint);
            return;
        }

        UHCSpawnUtil.spawnRandom(playerRef, world, UHCSpawnUtil.getRadius()).whenComplete((_, error) -> {
            if (error != null) {
                UHC.LOGGER.atSevere().withCause(error).log("Failed to spawn revived participant %s", playerRef.getUsername());
            }
        });
    }

    private void kill(UUID uuid) {
        Universe.get().getPlayerStorage().load(uuid).thenAccept(holder -> {
            WorldService worldService = UHC.get().getWorldService();
            Player player = holder.getComponent(Player.getComponentType());
            String lastWorld = player != null ? player.getPlayerConfigData().getWorld() : null;
            World playerWorld = lastWorld != null ? worldService.getGameWorld(lastWorld) : null;
            World world = playerWorld != null ? playerWorld : worldService.getGameWorld();

            world.execute(() -> {
                if (Universe.get().getPlayer(uuid) != null || !UHC.get().getPlayerService().isParticipant(uuid)) {
                    return;
                }

                TransformComponent transform = holder.getComponent(TransformComponent.getComponentType());

                String username = Objects.requireNonNullElse(UHC.get().getPlayerService().getUsername(uuid), uuid.toString());
                Vector3d position = transform != null ? transform.getPosition() : new Vector3d();

                ParticipantDeathEvent event = new ParticipantDeathEvent(
                        uuid, username, null, world, position, null, null, UHCInventoryUtil.getStoredInventory(holder)
                );

                event.setMessage(Message.join(
                        UHCMessageUtil.tag("×", UHCMessageUtil.ERROR_COLOR),
                        UHCMessageUtil.tr("uhc.game.death.disconnected")
                                .param("player", username)
                                .color(Color.GRAY)
                                .bold(true)
                ));

                HytaleServer.get().getEventBus()
                        .dispatchFor(ParticipantDeathEvent.class)
                        .dispatch(event);

                if (event.isCancelled()) {
                    UHC.get().getPlayerService().setDisconnected(uuid);
                }
            });
        });
    }
}
