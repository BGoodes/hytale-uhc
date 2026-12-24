package fr.bgoodes.uhc.listener;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.event.EventPriority;
import com.hypixel.hytale.event.EventRegistry;
import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.event.events.player.PlayerDisconnectEvent;
import com.hypixel.hytale.server.core.event.events.player.PlayerReadyEvent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.event.game.GameStateChangedEvent;
import fr.bgoodes.uhc.event.option.OptionChangedEvent;
import fr.bgoodes.uhc.event.team.TeamChangeEvent;
import fr.bgoodes.uhc.event.team.TeamChangedEvent;
import fr.bgoodes.uhc.page.team.TeamPage;
import fr.bgoodes.uhc.service.config.impl.game.GameConfig;
import fr.bgoodes.uhc.service.flag.impl.UHCFlag;
import fr.bgoodes.uhc.service.team.Team;
import fr.bgoodes.uhc.service.team.TeamService;
import fr.bgoodes.uhc.util.UHCTeamUtil;

import java.util.Objects;
import java.util.UUID;

public class TeamListener {

    public void register(EventRegistry eventRegistry) {
        eventRegistry.registerGlobal(PlayerReadyEvent.class, this::onPlayerReady);
        eventRegistry.register(PlayerDisconnectEvent.class, this::onPlayerDisconnect);
        eventRegistry.register(EventPriority.FIRST, TeamChangeEvent.class, this::checkTeamChange);
        eventRegistry.register(EventPriority.LAST, TeamChangeEvent.class, this::applyTeamChange);
        eventRegistry.register(TeamChangedEvent.class, this::onTeamChanged);
        eventRegistry.register(OptionChangedEvent.class, this::onOptionChanged);
        eventRegistry.register(GameStateChangedEvent.class, _ -> TeamPage.refreshAll());
    }

    private void onPlayerReady(PlayerReadyEvent event) {
        Ref<EntityStore> ref = event.getPlayerRef();
        PlayerRef playerRef = ref.getStore().getComponent(ref, PlayerRef.getComponentType());

        if (playerRef == null || event.getReadyId() != 0) {
            return;
        }

        UUID viewer = playerRef.getUuid();
        UHCTeamUtil.updateNameColor(viewer);
        playerRef.getWorldMapTracker().setPlayerMapFilter(other -> !UHCTeamUtil.isVisibleOnMap(viewer, other.getUuid()));
    }

    private void onPlayerDisconnect(PlayerDisconnectEvent event) {
        if (UHC.get().getFlagService().isEnabled(UHCFlag.NEW_PLAYERS)) {
            UHCTeamUtil.changeTeam(event.getPlayerRef().getUuid(), null);
            UHC.get().getPlayerService().removeObserver(event.getPlayerRef().getUuid());
        }
    }

    private void checkTeamChange(TeamChangeEvent event) {
        String toId = event.getToId();

        if (Objects.equals(toId, event.getFromId())) {
            event.setCancelled(true);
            return;
        }

        if (toId == null) {
            return;
        }

        Team to = UHC.get().getTeamService().getTeam(toId);

        if (to == null || to.isFull()) {
            event.setCancelled(true);
        }
    }

    private void applyTeamChange(TeamChangeEvent event) {
        if (event.isCancelled()) {
            return;
        }

        TeamService teamService = UHC.get().getTeamService();
        UUID uuid = event.getUuid();
        String toId = event.getToId();
        Team from = teamService.getPlayerTeam(uuid);

        if (toId == null) {
            teamService.removePlayer(uuid);
        } else {
            teamService.addPlayer(toId, uuid);
        }

        HytaleServer.get().getEventBus()
                .dispatchFor(TeamChangedEvent.class)
                .dispatch(new TeamChangedEvent(uuid, from, teamService.getPlayerTeam(uuid)));

        UHCTeamUtil.checkVictory();
    }

    private void onTeamChanged(TeamChangedEvent event) {
        if (event.getTo() != null) {
            UHC.get().getPlayerService().removeObserver(event.getUuid());
        }

        UHCTeamUtil.updateNameColor(event.getUuid());
        TeamPage.refreshAll();
    }

    private void onOptionChanged(OptionChangedEvent event) {
        GameConfig config = UHC.get().getGameConfig();

        if (event.getOption() == config.teamSize || event.getOption() == config.teamCount || event.getOption() == config.teamChoice) {
            UHCTeamUtil.resetTeams();
        }

        TeamPage.refreshAll();
    }
}
