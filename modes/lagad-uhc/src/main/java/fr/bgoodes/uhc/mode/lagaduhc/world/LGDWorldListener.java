package fr.bgoodes.uhc.mode.lagaduhc.world;

import com.hypixel.hytale.builtin.hytalegenerator.plugin.HandleProvider;
import com.hypixel.hytale.event.EventRegistry;
import com.hypixel.hytale.server.core.universe.world.WorldConfig;
import com.hypixel.hytale.server.core.universe.world.events.AddWorldEvent;
import com.hypixel.hytale.server.core.universe.world.worldgen.provider.IWorldGenProvider;
import fr.bgoodes.uhc.service.WorldService;

public class LGDWorldListener {

    private static final String WEATHER = "Lagad_Weather";
    private static final String WORLD_STRUCTURE = "Lann_Du";

    public void register(EventRegistry eventRegistry) {
        eventRegistry.register(AddWorldEvent.class, WorldService.GAME_WORLD, this::onAddWorld);
    }

    private void onAddWorld(AddWorldEvent event) {
        WorldConfig config = event.getWorld().getWorldConfig();

        config.setForcedWeather(WEATHER);

        HandleProvider generator = (HandleProvider) IWorldGenProvider.CODEC.getCodecFor(HandleProvider.ID).getDefaultValue();
        generator.setWorldStructureName(WORLD_STRUCTURE);

        config.setWorldGenProvider(generator);
    }

}
