package fr.bgoodes.uhc.listener.game;

import com.hypixel.hytale.event.EventPriority;
import com.hypixel.hytale.event.EventRegistry;
import com.hypixel.hytale.math.vector.Transform;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.event.participant.ParticipantReviveEvent;
import fr.bgoodes.uhc.service.SpawnService;
import fr.bgoodes.uhc.service.flag.FlagService;
import fr.bgoodes.uhc.service.flag.impl.UHCFlag;
import fr.bgoodes.uhc.util.UHCMessageUtil;
import fr.bgoodes.uhc.util.UHCPlayerUtil;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class ReviveListener {

    public void register(EventRegistry eventRegistry) {
        eventRegistry.register(EventPriority.EARLY, ParticipantReviveEvent.class, this::onCheck);
        eventRegistry.register(EventPriority.LATE, ParticipantReviveEvent.class, this::onApply);
    }

    private void onCheck(ParticipantReviveEvent event) {
        FlagService flagService = UHC.get().getFlagService();
        UUID uuid = event.getPlayerRef().getUuid();

        if (flagService.isEnabled(UHCFlag.NEW_PLAYERS) ||
                flagService.isEnabled(UHCFlag.GAME_ENDED) ||
                UHC.get().getPlayerService().isParticipant(uuid) ||
                UHC.get().getTeamService().getPlayerTeam(uuid) == null) {

            event.setCancelled(true);
        }
    }

    private void onApply(ParticipantReviveEvent event) {
        if (event.isCancelled()) {
            return;
        }

        PlayerRef playerRef = event.getPlayerRef();

        UHC.get().getPermissionService().removeSpectator(playerRef.getUuid());
        UHC.get().getPlayerService().addParticipant(playerRef.getUuid());

        UHCPlayerUtil.reset(playerRef);

        spawn(playerRef, event.getSpawnPoint());

        Message message = event.getMessage();

        if (message != null) {
            UHCMessageUtil.broadcast(message, false);
        }
    }

    private void spawn(PlayerRef playerRef, @Nullable Transform spawnPoint) {
        World world = UHC.get().getWorldService().getGameWorld();
        SpawnService spawnService = UHC.get().getSpawnService();

        if (spawnPoint != null) {
            spawnService.spawn(playerRef, world, spawnPoint);
            return;
        }

        int radius = Math.max(1, (int) UHC.get().getWorldBorderService().getRadius());

        spawnService.spawnRandom(playerRef, world, radius).whenComplete((_, error) -> {
            if (error != null) {
                UHC.LOGGER.atSevere().withCause(error).log("Failed to spawn revived participant %s", playerRef.getUsername());
            }
        });
    }
}
