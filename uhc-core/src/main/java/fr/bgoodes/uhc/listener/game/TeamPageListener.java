package fr.bgoodes.uhc.listener.game;

import com.hypixel.hytale.event.EventRegistry;
import fr.bgoodes.uhc.event.game.GameStateChangedEvent;
import fr.bgoodes.uhc.event.option.OptionChangedEvent;
import fr.bgoodes.uhc.event.team.TeamChangedEvent;
import fr.bgoodes.uhc.page.team.TeamPage;

public class TeamPageListener {

    public void register(EventRegistry eventRegistry) {
        eventRegistry.register(TeamChangedEvent.class, _ -> TeamPage.refreshAll());
        eventRegistry.register(OptionChangedEvent.class, _ -> TeamPage.refreshAll());
        eventRegistry.register(GameStateChangedEvent.class, _ -> TeamPage.refreshAll());
    }
}
