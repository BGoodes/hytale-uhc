package fr.bgoodes.uhc.listener.game;

import com.hypixel.hytale.event.EventPriority;
import com.hypixel.hytale.event.EventRegistry;
import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.event.game.GameEndedEvent;
import fr.bgoodes.uhc.event.participant.ParticipantDeathEvent;
import fr.bgoodes.uhc.event.participant.ParticipantEliminatedEvent;
import fr.bgoodes.uhc.event.team.TeamEliminatedEvent;
import fr.bgoodes.uhc.service.flag.impl.UHCFlag;
import fr.bgoodes.uhc.service.config.impl.game.KitSlot;
import fr.bgoodes.uhc.service.team.Team;
import fr.bgoodes.uhc.util.UHCMessageUtil;
import fr.bgoodes.uhc.util.UHCPlayerUtil;
import fr.bgoodes.uhc.util.UHCSoundUtil;

import java.util.List;
import java.util.UUID;

public class ParticipantListener {

    public void register(EventRegistry eventRegistry) {
        eventRegistry.register(EventPriority.FIRST, ParticipantDeathEvent.class, this::addDeathItems);
        eventRegistry.register(EventPriority.LATE, ParticipantDeathEvent.class, this::onDeath);
        eventRegistry.register(EventPriority.LATE, ParticipantEliminatedEvent.class, this::onEliminated);
    }

    private void addDeathItems(ParticipantDeathEvent event) {
        for (KitSlot slot : UHC.get().getGameConfig().deathItems.get()) {
            event.getItems().add(slot.item());
        }
    }

    private void onDeath(ParticipantDeathEvent event) {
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

    private void onEliminated(ParticipantEliminatedEvent event) {
        UHC.get().getPermissionService().addSpectator(event.getUuid());

        Team team = UHC.get().getTeamService().getPlayerTeam(event.getUuid());

        if (team != null && !team.isAlive()) {
            HytaleServer.get().getEventBus()
                    .dispatchFor(TeamEliminatedEvent.class)
                    .dispatch(new TeamEliminatedEvent(team));
        }

        checkVictory();
    }

    private void checkVictory() {
        if (UHC.get().getFlagService().isEnabled(UHCFlag.GAME_ENDED)) {
            return;
        }

        List<Team> aliveTeams = UHC.get().getTeamService().getAliveTeams();

        if (aliveTeams.size() > 1) {
            return;
        }

        HytaleServer.get().getEventBus()
                .dispatchFor(GameEndedEvent.class)
                .dispatch(new GameEndedEvent(aliveTeams.isEmpty() ? null : aliveTeams.getFirst()));
    }
}
