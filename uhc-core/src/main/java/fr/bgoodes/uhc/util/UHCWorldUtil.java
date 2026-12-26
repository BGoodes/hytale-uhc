package fr.bgoodes.uhc.util;

import com.hypixel.hytale.math.util.ChunkUtil;
import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.event.world.WorldRegenerateEvent;
import fr.bgoodes.uhc.service.WorldService;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.awt.Color;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntConsumer;

public class UHCWorldUtil {

    private static final int MAX_LOADING = ForkJoinPool.getCommonPoolParallelism() * 16;

    private UHCWorldUtil() {}

    public static @NotNull WorldRegenerateEvent regenerate(@Nullable PlayerRef source) {
        return HytaleServer.get().getEventBus()
                .dispatchFor(WorldRegenerateEvent.class)
                .dispatch(new WorldRegenerateEvent(source));
    }

    public static @NotNull Message getStatus() {
        WorldService worldService = UHC.get().getWorldService();

        if (worldService.isGenerating()) {
            return UHCMessageUtil.tr("uhc.game.world.generating")
                    .param("progress", worldService.getProgress())
                    .color(Color.ORANGE);
        }

        if (!worldService.isReady()) {
            return UHCMessageUtil.tr("uhc.game.world.missing").color(UHCMessageUtil.ERROR_COLOR);
        }

        return UHCMessageUtil.tr("uhc.game.world.ready").color(UHCMessageUtil.SUCCESS_COLOR);
    }

    public static @NotNull CompletableFuture<Void> pregenerate(@NotNull World world, int radius, @NotNull IntConsumer onProgress) {
        if (radius <= 0) {
            onProgress.accept(100);
            return CompletableFuture.completedFuture(null);
        }

        return CompletableFuture.runAsync(() -> loadSections(world, radius, onProgress), Thread::startVirtualThread);
    }

    private static void loadSections(World world, int radius, IntConsumer onProgress) {
        int min = ChunkUtil.chunkCoordinate(-radius);
        int max = ChunkUtil.chunkCoordinate(radius);
        int maxY = ChunkUtil.chunkCoordinate(UHCLocationUtil.WORLD_MAX_Y);
        int total = (max - min + 1) * (max - min + 1) * (maxY + 1);

        Semaphore loading = new Semaphore(MAX_LOADING);
        AtomicInteger done = new AtomicInteger();
        AtomicInteger failed = new AtomicInteger();

        for (int x = min; x <= max; x++) {
            for (int z = min; z <= max; z++) {
                for (int y = 0; y <= maxY; y++) {
                    if (!world.isAlive()) {
                        return;
                    }

                    loading.acquireUninterruptibly();

                    world.getChunkStore().getChunkSectionReferenceAsync(x, y, z).whenComplete((_, error) -> {
                        if (error != null) {
                            failed.incrementAndGet();
                        }

                        onProgress.accept(done.incrementAndGet() * 100 / total);
                        loading.release();
                    });
                }
            }
        }

        loading.acquireUninterruptibly(MAX_LOADING);
        UHC.LOGGER.atInfo().log("World %s pregenerated: %d sections, %d failed", world.getName(), total, failed.get());
    }
}
