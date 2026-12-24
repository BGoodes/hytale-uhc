package fr.bgoodes.uhc.util;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.Color;
import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.nameplate.Nameplate;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.event.MapVisibilityEvent;
import fr.bgoodes.uhc.event.game.GameEndEvent;
import fr.bgoodes.uhc.event.team.TeamChangeEvent;
import fr.bgoodes.uhc.service.PlayerService;
import fr.bgoodes.uhc.service.config.impl.game.GameConfig;
import fr.bgoodes.uhc.service.flag.FlagService;
import fr.bgoodes.uhc.service.flag.impl.UHCFlag;
import fr.bgoodes.uhc.service.team.Team;
import fr.bgoodes.uhc.service.team.TeamColor;
import fr.bgoodes.uhc.service.team.TeamService;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public class UHCTeamUtil {

    private UHCTeamUtil() {}

    public static void resetTeams() {
        TeamService teamService = UHC.get().getTeamService();
        GameConfig config = UHC.get().getGameConfig();

        for (Team team : teamService.getTeams()) {
            team.getMembers().forEach(uuid -> changeTeam(uuid, null));
            teamService.removeTeam(team.getId());
        }

        if (isSolo()) {
            return;
        }

        TeamColor[] colors = TeamColor.values();
        int count = Math.min(config.teamCount.get(), colors.length);

        for (int i = 0; i < count; i++) {
            teamService.createTeam(colors[i].getId(), colors[i].getName(), colors[i].getColor(), config.teamSize.get());
        }
    }

    public static @NotNull TeamChangeEvent changeTeam(@NotNull UUID uuid, @Nullable String teamId) {
        return HytaleServer.get().getEventBus()
                .dispatchFor(TeamChangeEvent.class)
                .dispatch(new TeamChangeEvent(uuid, teamId));
    }

    public static boolean isSolo() {
        return UHC.get().getGameConfig().teamSize.get() <= 1;
    }

    public static boolean isChoiceOpen() {
        return !isSolo() && UHC.get().getGameConfig().teamChoice.get() && UHC.get().getFlagService().isEnabled(UHCFlag.TEAM_CHOICE);
    }

    public static void checkVictory() {
        FlagService flagService = UHC.get().getFlagService();

        if (!flagService.isEnabled(UHCFlag.GAME_STARTED) || flagService.isEnabled(UHCFlag.GAME_ENDED)) {
            return;
        }

        List<Team> aliveTeams = UHC.get().getTeamService().getAliveTeams();

        if (aliveTeams.size() > 1) {
            return;
        }

        HytaleServer.get().getEventBus()
                .dispatchFor(GameEndEvent.class)
                .dispatch(new GameEndEvent(aliveTeams.isEmpty() ? null : aliveTeams.getFirst()));
    }

    public static boolean isVisibleOnMap(@NotNull UUID viewer, @NotNull UUID other) {
        return HytaleServer.get().getEventBus()
                .dispatchFor(MapVisibilityEvent.class)
                .dispatch(new MapVisibilityEvent(viewer, other, canSeeOnMap(viewer, other)))
                .isVisible();
    }

    private static boolean canSeeOnMap(UUID viewer, UUID other) {
        PlayerService playerService = UHC.get().getPlayerService();

        if (!playerService.isParticipant(other)) {
            return false;
        }

        if (!playerService.isParticipant(viewer)) {
            return true;
        }

        TeamService teamService = UHC.get().getTeamService();
        Team viewerTeam = teamService.getPlayerTeam(viewer);

        return UHC.get().getGameConfig().teammatesOnMap.get() && viewerTeam == teamService.getPlayerTeam(other);
    }

    public static void updateNameColor(@NotNull UUID uuid) {
        PlayerRef playerRef = Universe.get().getPlayer(uuid);
        Ref<EntityStore> ref = playerRef != null ? playerRef.getReference() : null;

        if (ref == null || !ref.isValid()) {
            return;
        }

        Store<EntityStore> store = ref.getStore();

        store.getExternalData().getWorld().execute(() -> {
            Nameplate nameplate = ref.isValid() ? store.getComponent(ref, Nameplate.getComponentType()) : null;

            if (nameplate == null) {
                return;
            }

            Team team = UHC.get().getTeamService().getPlayerTeam(uuid);
            var color = team != null ? team.getColor() : null;

            nameplate.setColor(color != null ? new Color((byte) color.getRed(), (byte) color.getGreen(), (byte) color.getBlue()) : null);
        });
    }

    public static void createSoloTeam(@NotNull PlayerRef playerRef) {
        TeamService teamService = UHC.get().getTeamService();
        String teamId = playerRef.getUuid().toString();

        if (teamService.getPlayerTeam(playerRef.getUuid()) != null || UHC.get().getPlayerService().isObserver(playerRef.getUuid())) {
            return;
        }

        teamService.createTeam(teamId, Message.raw(playerRef.getUsername()), null, 1);
        changeTeam(playerRef.getUuid(), teamId);
    }

    public static void fillTeams() {
        TeamService teamService = UHC.get().getTeamService();

        List<PlayerRef> players = new ArrayList<>(Universe.get().getPlayers());
        Collections.shuffle(players);

        for (PlayerRef playerRef : players) {
            if (teamService.getPlayerTeam(playerRef.getUuid()) != null || UHC.get().getPlayerService().isObserver(playerRef.getUuid())) {
                continue;
            }

            List<Team> teams = new ArrayList<>(teamService.getTeams());
            Collections.shuffle(teams);

            Team smallest = teams.stream()
                    .filter(team -> !team.isFull())
                    .min(Comparator.comparingInt(team -> team.getMembers().size()))
                    .orElse(null);

            if (smallest == null) {
                return;
            }

            changeTeam(playerRef.getUuid(), smallest.getId());
        }
    }

    public static void removeEmptyTeams() {
        TeamService teamService = UHC.get().getTeamService();

        for (Team team : teamService.getTeams()) {
            if (team.getMembers().isEmpty()) {
                teamService.removeTeam(team.getId());
            }
        }
    }
}
