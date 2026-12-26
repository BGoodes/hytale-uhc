package fr.bgoodes.uhc.listener;

import com.hypixel.hytale.event.EventPriority;
import com.hypixel.hytale.event.EventRegistry;
import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.ShutdownReason;
import com.hypixel.hytale.server.core.asset.type.gameplay.DeathConfig;
import com.hypixel.hytale.server.core.asset.type.gameplay.MutableDeathConfig;
import com.hypixel.hytale.server.core.entity.UUIDComponent;
import com.hypixel.hytale.server.core.event.events.player.DrainPlayerFromWorldEvent;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.SpawnUtil;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.WorldConfig;
import com.hypixel.hytale.server.core.universe.world.events.AllWorldsLoadedEvent;
import com.hypixel.hytale.server.core.universe.world.events.RemoveWorldEvent;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.event.ClockEvent;
import fr.bgoodes.uhc.event.option.OptionChangedEvent;
import fr.bgoodes.uhc.event.world.WorldRegenerateEvent;
import fr.bgoodes.uhc.page.host.AbstractHostPage;
import fr.bgoodes.uhc.service.WorldService;
import fr.bgoodes.uhc.service.flag.impl.UHCFlag;
import fr.bgoodes.uhc.util.UHCMessageUtil;
import fr.bgoodes.uhc.util.UHCWorldUtil;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;

public class WorldListener {

    private static final String GAMEPLAY_CONFIG = "UHC";

    public void register(EventRegistry eventRegistry) {
        eventRegistry.registerGlobal(EventPriority.FIRST, RemoveWorldEvent.class, this::checkRemoveWorld);
        eventRegistry.registerAsyncGlobal(EventPriority.FIRST, DrainPlayerFromWorldEvent.class, this::onDrainPlayer);
        eventRegistry.register(AllWorldsLoadedEvent.class, this::onAllWorldsLoaded);
        eventRegistry.register(EventPriority.FIRST, WorldRegenerateEvent.class, this::checkWorldRegenerate);
        eventRegistry.register(EventPriority.LAST, WorldRegenerateEvent.class, this::applyWorldRegenerate);
        eventRegistry.register(OptionChangedEvent.class, this::onOptionChanged);
        eventRegistry.register(ClockEvent.class, _ -> onClock());
    }

    private void checkRemoveWorld(RemoveWorldEvent event) {
        if (UHC.get().getWorldService().isUHCWorld(event.getWorld())) {
            event.setCancelled(true);
        }
    }

    private CompletableFuture<DrainPlayerFromWorldEvent> onDrainPlayer(CompletableFuture<DrainPlayerFromWorldEvent> future) {
        return future.thenCompose(event -> {
            UUID uuid = event.getHolder().getComponent(UUIDComponent.getComponentType()).getUuid();

            return SpawnUtil.resolveSpawnPoint(event.getDestinationWorld(), uuid).thenApply(spawn -> {
                event.setTransform(spawn);
                return event;
            });
        });
    }

    private void onAllWorldsLoaded(AllWorldsLoadedEvent event) {
        World lobby = Universe.get().getDefaultWorld();

        if (lobby == null) {
            String reason = "Lobby world could not be loaded";

            UHC.LOGGER.atSevere().log(reason);
            HytaleServer.get().shutdownServer(ShutdownReason.MOD_ERROR.withMessage(Message.raw(reason)));
            return;
        }

        UHC.get().getWorldService().setLobby(lobby);
        generateWorlds();
    }

    private void checkWorldRegenerate(WorldRegenerateEvent event) {
        if (!UHC.get().getFlagService().isEnabled(UHCFlag.CONFIG)) {
            event.cancel(UHCMessageUtil.tr("uhc.game.start.running"));
        } else if (UHC.get().getWorldService().isGenerating()) {
            event.cancel(UHCWorldUtil.getStatus());
        }
    }

    private void applyWorldRegenerate(WorldRegenerateEvent event) {
        if (!event.isCancelled()) {
            generateWorlds();
        }
    }

    private void onOptionChanged(OptionChangedEvent event) {
        if (event.getOption() == UHC.get().getGameConfig().pregenerateRadius) {
            UHCWorldUtil.suggestRegeneration();
        }
    }

    private void onClock() {
        if (UHC.get().getWorldService().isGenerating()) {
            AbstractHostPage.refreshFooters();
        }
    }

    private void generateWorlds() {
        WorldService worldService = UHC.get().getWorldService();
        List<World> oldWorlds = worldService.getGameWorlds();

        worldService.startGeneration();
        oldWorlds.forEach(world -> world.getWorldConfig().setCanSaveChunks(false));

        CompletableFuture.allOf(oldWorlds.stream()
                        .map(world -> Universe.get().removeWorldAsync(world.getName()))
                        .toArray(CompletableFuture[]::new))
                .thenCompose(_ -> CompletableFuture.allOf(worldService.getGameWorldNames().stream()
                        .map(this::createGameWorld)
                        .toArray(CompletableFuture[]::new)))
                .whenComplete((_, error) -> {
                    if (error != null) {
                        UHC.LOGGER.atSevere().withCause(error).log("Failed to generate the game worlds");
                    }

                    worldService.endGeneration();
                    AbstractHostPage.refreshFooters();
                });
    }

    private CompletableFuture<Void> createGameWorld(String name) {
        WorldService worldService = UHC.get().getWorldService();
        Universe universe = Universe.get();
        int radius = UHC.get().getGameConfig().pregenerateRadius.get();

        return universe.makeWorld(name, universe.validateWorldPath(name), createConfig())
                .thenCompose(world -> {
                    world.getWorldMapManager().getMarkerProviders().remove("blockMapMarkers");
                    worldService.addGameWorld(world);
                    return UHCWorldUtil.pregenerate(world, radius, percent -> worldService.setProgress(name, percent));
                })
                .exceptionally(error -> {
                    UHC.LOGGER.atSevere().withCause(error).log("Failed to create the game world %s", name);
                    return null;
                });
    }

    private WorldConfig createConfig() {
        WorldConfig config = new WorldConfig();

        config.setSeed(ThreadLocalRandom.current().nextLong());
        config.setDeleteOnUniverseStart(true);
        config.setDeleteOnRemove(true);
        config.setGameplayConfig(GAMEPLAY_CONFIG);
        config.setPvpEnabled(true);

        MutableDeathConfig deathConfig = new MutableDeathConfig();
        deathConfig.setItemsLossMode(DeathConfig.ItemsLossMode.NONE);
        deathConfig.setItemsDurabilityLossPercentage(0);
        config.setDeathConfigOverride(deathConfig);

        return config;
    }
}
