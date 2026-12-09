package fr.bgoodes.uhc.scenario.superheroes;

import com.hypixel.hytale.event.EventPriority;
import com.hypixel.hytale.event.EventRegistry;
import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.event.game.GameStartedEvent;
import fr.bgoodes.uhc.event.modifier.ModifierChangeEvent;
import fr.bgoodes.uhc.service.team.Team;
import fr.bgoodes.uhc.util.UHCMessageUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

class SuperHeroesListener {

    private final SuperHeroes scenario;

    SuperHeroesListener(SuperHeroes scenario) {
        this.scenario = scenario;
    }

    void register(EventRegistry eventRegistry) {
        eventRegistry.register(EventPriority.LAST, GameStartedEvent.class, _ -> onGameStarted());
    }

    private void onGameStarted() {
        if (!scenario.isEnabled()) {
            return;
        }

        List<HeroPower> deck = new ArrayList<>();

        for (HeroPower power : HeroPower.values()) {
            if (scenario.getConfig().isEnabled(power)) {
                deck.add(power);
            }
        }

        if (deck.isEmpty()) {
            return;
        }

        List<Team> teams = new ArrayList<>(UHC.get().getTeamService().getTeams());

        Collections.shuffle(deck);
        Collections.shuffle(teams);

        int cursor = 0;

        for (Team team : teams) {
            List<UUID> members = new ArrayList<>(team.getMembers());
            Collections.shuffle(members);

            for (UUID uuid : members) {
                give(uuid, deck.get(cursor % deck.size()));
                cursor++;
            }
        }
    }

    private void give(UUID uuid, HeroPower power) {
        HytaleServer.get().getEventBus()
                .dispatchFor(ModifierChangeEvent.class)
                .dispatch(new ModifierChangeEvent(uuid, power.getStat(), SuperHeroes.SCENARIO_ID, power.getValue()));

        PlayerRef playerRef = Universe.get().getPlayer(uuid);

        if (playerRef != null) {
            UHCMessageUtil.send(playerRef, UHCMessageUtil.tr("scenario.superheroes.power.received").param("power", power.getDisplayName()));
        }
    }
}
