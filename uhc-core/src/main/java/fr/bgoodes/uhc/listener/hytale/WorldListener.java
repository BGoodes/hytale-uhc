package fr.bgoodes.uhc.listener.hytale;

import com.hypixel.hytale.event.EventRegistry;
import com.hypixel.hytale.math.shape.Box;
import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.ShutdownReason;
import com.hypixel.hytale.server.core.asset.type.gameplay.DeathConfig;
import com.hypixel.hytale.server.core.asset.type.gameplay.MutableDeathConfig;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.WorldConfig;
import com.hypixel.hytale.server.core.universe.world.events.AddWorldEvent;
import com.hypixel.hytale.server.core.universe.world.events.AllWorldsLoadedEvent;
import com.hypixel.hytale.server.core.universe.world.events.RemoveWorldEvent;
import com.hypixel.hytale.server.core.universe.world.spawn.GlobalSpawnProvider;
import com.hypixel.hytale.server.core.universe.world.worldgen.provider.VoidWorldGenProvider;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.service.WorldService;
import fr.bgoodes.uhc.util.UHCLobbyUtil;
import fr.bgoodes.uhc.util.UHCPlayerUtil;
import fr.bgoodes.uhc.util.UHCTeleportUtil;

public class WorldListener {

    private static final String GAMEPLAY_CONFIG = "UHC";

    public void register(EventRegistry eventRegistry) {
        eventRegistry.registerGlobal(AddWorldEvent.class, this::onAddWorld);
        eventRegistry.registerGlobal(RemoveWorldEvent.class, this::onRemoveWorld);
        eventRegistry.register(AllWorldsLoadedEvent.class, this::onAllWorldsLoaded);
    }

    private void onAddWorld(AddWorldEvent event) {
        if (!isLobby(event.getWorld())) {
            return;
        }

        WorldConfig worldConfig = event.getWorld().getWorldConfig();

        worldConfig.setDeleteOnUniverseStart(true);
        worldConfig.setWorldGenProvider(new VoidWorldGenProvider());
        worldConfig.setSpawnProvider(new GlobalSpawnProvider(UHCLobbyUtil.LOBBY_SPAWN));
        worldConfig.setGameplayConfig(GAMEPLAY_CONFIG);
        worldConfig.setSpawningNPC(false);
        worldConfig.setPvpEnabled(false);

        worldConfig.markChanged();
    }

    private void onRemoveWorld(RemoveWorldEvent event) {
        if (UHC.get().getWorldService().isUHCWorld(event.getWorld())) {
            event.setCancelled(true);
        }
    }

    private void onAllWorldsLoaded(AllWorldsLoadedEvent event) {
        WorldService worldService = UHC.get().getWorldService();
        Universe universe = Universe.get();
        World lobby = universe.getDefaultWorld();

        if (lobby == null) {
            String reason = "Lobby world could not be loaded";

            UHC.LOGGER.atSevere().log(reason);
            HytaleServer.get().shutdownServer(ShutdownReason.MOD_ERROR.withMessage(Message.raw(reason)));
            return;
        }

        worldService.setLobby(lobby);
        UHCLobbyUtil.generate(lobby);

        String name = WorldService.GAME_WORLD;

        universe.makeWorld(name, universe.validateWorldPath(name), createConfig())
                .thenAccept(worldService::setGameWorld)
                .exceptionally(error -> {
                    UHC.LOGGER.atSevere().withCause(error).log("Failed to create the game world");
                    return null;
                });
    }

    private WorldConfig createConfig() {
        WorldConfig config = new WorldConfig();
        int radius = UHC.get().getServerConfig().getPregenerateRadius();

        config.setDeleteOnUniverseStart(true);
        config.setDeleteOnRemove(true);
        config.setGameplayConfig(GAMEPLAY_CONFIG);
        config.setPvpEnabled(true);

        MutableDeathConfig deathConfig = new MutableDeathConfig();
        deathConfig.setGameModeTypeOnDeath(UHCPlayerUtil.SPECTATOR_GAME_MODE_TYPE_ID);
        deathConfig.setItemsLossMode(DeathConfig.ItemsLossMode.NONE);
        deathConfig.setItemsDurabilityLossPercentage(0);
        config.setDeathConfigOverride(deathConfig);

        if (radius > 0) {
            config.getChunkConfig().setPregenerateRegion(new Box(-radius, 0, -radius, radius, UHCTeleportUtil.WORLD_MAX_Y, radius));
        }

        return config;
    }

    private boolean isLobby(World world) {
        return world.getName().equalsIgnoreCase(WorldService.LOBBY_WORLD);
    }
}
