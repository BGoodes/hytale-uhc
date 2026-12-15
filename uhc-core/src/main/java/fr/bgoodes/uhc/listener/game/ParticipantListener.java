package fr.bgoodes.uhc.listener.game;

import com.hypixel.hytale.event.EventPriority;
import com.hypixel.hytale.event.EventRegistry;
import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.event.participant.ParticipantDeathEvent;
import fr.bgoodes.uhc.event.participant.ParticipantEliminatedEvent;
import fr.bgoodes.uhc.event.participant.ParticipantSpawnEvent;
import fr.bgoodes.uhc.event.team.TeamEliminatedEvent;
import fr.bgoodes.uhc.service.config.impl.game.KitSlot;
import fr.bgoodes.uhc.service.team.Team;
import fr.bgoodes.uhc.util.UHCMessageUtil;
import fr.bgoodes.uhc.util.UHCPlayerUtil;
import fr.bgoodes.uhc.util.UHCSoundUtil;
import fr.bgoodes.uhc.util.UHCTeamUtil;
import fr.bgoodes.uhc.util.UHCTeleportUtil;

import java.util.List;
import java.util.UUID;

public class ParticipantListener {

    public void register(EventRegistry eventRegistry) {
        eventRegistry.register(EventPriority.FIRST, ParticipantDeathEvent.class, this::checkDeath);
        eventRegistry.register(EventPriority.LAST, ParticipantDeathEvent.class, this::applyDeath);
        eventRegistry.register(ParticipantEliminatedEvent.class, this::onParticipantEliminated);
        eventRegistry.register(EventPriority.LAST, ParticipantSpawnEvent.class, this::applySpawn);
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
            UHCPlayerUtil.clearInventory(playerRef);
        } else {
            UHCPlayerUtil.clearStoredInventory(uuid);
        }

        UHCPlayerUtil.dropItems(event.getWorld(), List.copyOf(event.getItems()), event.getPosition());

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

    private void applySpawn(ParticipantSpawnEvent event) {
        UHCTeleportUtil.teleport(event.getPlayerRef(), event.getWorld(), event.getSpawnPoint());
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
}
