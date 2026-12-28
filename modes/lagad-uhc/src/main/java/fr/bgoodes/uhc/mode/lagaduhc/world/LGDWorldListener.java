package fr.bgoodes.uhc.mode.lagaduhc.world;

import com.hypixel.hytale.event.EventRegistry;
import com.hypixel.hytale.server.core.universe.world.events.AddWorldEvent;
import fr.bgoodes.uhc.service.WorldService;

public class LGDWorldListener {

    private static final String WEATHER = "Lagad_Weather";

    public void register(EventRegistry eventRegistry) {
        eventRegistry.register(AddWorldEvent.class, WorldService.GAME_WORLD, this::onAddWorld);
    }

    private void onAddWorld(AddWorldEvent event) {
        event.getWorld().getWorldConfig().setForcedWeather(WEATHER);
    }
}
