package fr.bgoodes.uhc.listener;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.event.EventPriority;
import com.hypixel.hytale.event.EventRegistry;
import com.hypixel.hytale.protocol.packets.interface_.HudComponent;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.event.events.player.PlayerDisconnectEvent;
import com.hypixel.hytale.server.core.event.events.player.PlayerReadyEvent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.event.ClockEvent;
import fr.bgoodes.uhc.event.game.GameStateChangedEvent;
import fr.bgoodes.uhc.event.participant.ParticipantDeathEvent;
import fr.bgoodes.uhc.event.participant.ParticipantReviveEvent;
import fr.bgoodes.uhc.service.hud.HudService;
import fr.bgoodes.uhc.service.hud.impl.KillFeedHud;
import fr.bgoodes.uhc.service.hud.impl.TitleHud;
import fr.bgoodes.uhc.service.hud.model.UHCHud;
import fr.bgoodes.uhc.service.state.model.IGameState;
import fr.bgoodes.uhc.service.team.Team;
import fr.bgoodes.uhc.util.UHCKillFeedUtil;

import java.util.UUID;

public class HudListener {

    public void register(EventRegistry eventRegistry) {
        eventRegistry.registerGlobal(PlayerReadyEvent.class, this::onPlayerReady);
        eventRegistry.register(PlayerDisconnectEvent.class, this::onPlayerDisconnect);
        eventRegistry.register(GameStateChangedEvent.class, this::onGameStateChanged);
        eventRegistry.register(EventPriority.LAST, ParticipantDeathEvent.class, this::showDeath);
        eventRegistry.register(EventPriority.LAST, ParticipantReviveEvent.class, this::showRevive);
        eventRegistry.register(EventPriority.LAST, ClockEvent.class, _ -> UHC.get().getHudService().refreshAll());
    }

    private void onPlayerReady(PlayerReadyEvent event) {
        Ref<EntityStore> ref = event.getPlayerRef();
        PlayerRef playerRef = ref.getStore().getComponent(ref, PlayerRef.getComponentType());

        if (playerRef == null) {
            return;
        }

        // check if this is a world change or a connexion
        if (event.getReadyId() > 0) {
            return;
        }

        UHC.get().getHudService().hideComponents(playerRef, HudComponent.ObjectivePanel, HudComponent.PortalPanel);
        UHC.get().getHudService().show(playerRef, new TitleHud(playerRef));
        UHC.get().getHudService().show(playerRef, new KillFeedHud(playerRef));
        showStateHud(playerRef);
    }

    private void onPlayerDisconnect(PlayerDisconnectEvent event) {
        UHC.get().getHudService().forget(event.getPlayerRef().getUuid());
    }

    private void onGameStateChanged(GameStateChangedEvent event) {
        Universe.get().getPlayers().forEach(this::showStateHud);
    }

    private void showDeath(ParticipantDeathEvent event) {
        if (event.isCancelled() || !event.isKillFeed()) {
            return;
        }

        PlayerRef killer = event.getKiller();
        Message killerName = killer != null ? formatName(killer.getUuid(), killer.getUsername()) : null;

        UHCKillFeedUtil.broadcast(killerName, formatName(event.getUuid(), event.getUsername()));
    }

    private void showRevive(ParticipantReviveEvent event) {
        if (event.isCancelled() || !event.isKillFeed()) {
            return;
        }

        PlayerRef playerRef = event.getPlayerRef();
        UHCKillFeedUtil.broadcast(KillFeedHud.REVIVE_ICON, null, formatName(playerRef.getUuid(), playerRef.getUsername()));
    }

    private Message formatName(UUID uuid, String username) {
        Team team = UHC.get().getTeamService().getPlayerTeam(uuid);
        Message name = Message.raw(username);

        if (team != null && team.getColor() != null) {
            name.color(team.getColor());
        }

        return name;
    }

    private void showStateHud(PlayerRef playerRef) {
        HudService hudService = UHC.get().getHudService();
        UHCHud hud = UHC.get().getStateService().getCurrentState().createHud(playerRef);

        if (hud == null) {
            hudService.hide(playerRef, IGameState.HUD_KEY);
        } else {
            hudService.show(playerRef, hud);
        }
    }
}
