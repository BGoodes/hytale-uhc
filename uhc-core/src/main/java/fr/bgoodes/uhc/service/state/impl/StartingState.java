package fr.bgoodes.uhc.service.state.impl;

import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.service.SpawnService;
import fr.bgoodes.uhc.service.flag.FlagService;
import fr.bgoodes.uhc.service.flag.impl.UHCFlag;
import fr.bgoodes.uhc.service.state.model.IGameState;
import fr.bgoodes.uhc.util.UHCKitUtil;
import fr.bgoodes.uhc.util.UHCMessageUtil;
import fr.bgoodes.uhc.util.UHCPlayerUtil;
import fr.bgoodes.uhc.util.UHCSoundUtil;
import fr.bgoodes.uhc.util.UHCTeamUtil;
import fr.bgoodes.uhc.util.UHCTitleUtil;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class StartingState implements IGameState {

    public static final String STATE_ID = "starting";

    private static final int COUNTDOWN = 20;
    private static final Set<Integer> TITLES = Set.of(15, 10, 5, 4, 3, 2, 1);

    private volatile boolean spawned;
    private int time;

    @Override
    public void start() {
        this.spawned = false;
        this.time = COUNTDOWN;

        prepareGame();
        assignTeams();
        setupParticipants();

        spawnParticipants(UHC.get().getWorldService().getGameWorld()).whenComplete((_, error) -> {
            if (error != null) {
                UHC.LOGGER.atSevere().withCause(error).log("Failed to spawn participants");
            }

            UHCMessageUtil.broadcast(UHCMessageUtil.tr("uhc.game.starting.chat").param("seconds", COUNTDOWN));
            this.spawned = true;
        });
    }

    @Override
    public void onClock() {
        if (!spawned) {
            return;
        }

        if (TITLES.contains(time)) {
            UHCTitleUtil.broadcast(Message.raw(String.valueOf(time)), null, 1);
            UHCSoundUtil.broadcast("SFX_Axe_Iron_Impact");
        } else if (time <= 0) {
            UHCSoundUtil.broadcast("SFX_Rex_Alerted");
            UHC.get().getStateService().changeGameState(PlayingState.STATE_ID);
        }

        time--;
    }

    @Override
    public void end() {
        UHC.get().getFlagService().setEnabled(UHCFlag.FREEZE, false);

        for (PlayerRef playerRef : Universe.get().getPlayers()) {
            if (UHC.get().getPlayerService().isParticipant(playerRef.getUuid())) {
                UHCPlayerUtil.unfreeze(playerRef);
            }
        }
    }

    protected void prepareGame() {
        FlagService flagService = UHC.get().getFlagService();

        flagService.setEnabled(UHCFlag.NEW_PLAYERS, false);
        flagService.setEnabled(UHCFlag.HUD_STATS, true);
        flagService.setEnabled(UHCFlag.FREEZE, true);

        UHC.get().getWorldBorderService().setRadius(UHC.get().getGameConfig().borderStartRadius.get());
    }

    protected void assignTeams() {
        UHCTeamUtil.removeOfflineMembers();

        if (UHCTeamUtil.isSolo()) {
            Universe.get().getPlayers().forEach(UHCTeamUtil::createSoloTeam);
        } else {
            UHCTeamUtil.fillTeams();
        }

        UHCTeamUtil.removeEmptyTeams();
    }

    protected void setupParticipants() {
        for (PlayerRef playerRef : Universe.get().getPlayers()) {
            if (UHC.get().getTeamService().getPlayerTeam(playerRef.getUuid()) == null) {
                UHCPlayerUtil.setSpectator(playerRef);
                continue;
            }

            UHC.get().getPlayerService().addParticipant(playerRef.getUuid());
            UHCPlayerUtil.reset(playerRef);
            UHCKitUtil.give(playerRef, UHC.get().getGameConfig().startInventory.get());
        }
    }

    protected @NotNull CompletableFuture<Void> spawnParticipants(@NotNull World world) {
        SpawnService spawnService = UHC.get().getSpawnService();
        boolean together = UHC.get().getGameConfig().teamSpawnTogether.get();

        return spawnService.spawnTeams(world, UHC.get().getTeamService().getTeams(), spawnService.getRadius(), together);
    }
}
