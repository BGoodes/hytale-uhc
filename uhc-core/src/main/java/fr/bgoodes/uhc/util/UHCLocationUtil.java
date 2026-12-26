package fr.bgoodes.uhc.util;

import com.hypixel.hytale.math.util.MathUtil;
import com.hypixel.hytale.math.vector.Transform;
import com.hypixel.hytale.server.core.asset.type.fluid.Fluid;
import com.hypixel.hytale.server.core.modules.collision.WorldUtil;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.chunk.heightmap.HeightmapColumn;
import com.hypixel.hytale.server.core.universe.world.spawn.FitToHeightMapSpawnProvider;
import com.hypixel.hytale.server.core.universe.world.spawn.GlobalSpawnProvider;
import fr.bgoodes.uhc.UHC;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;

public class UHCLocationUtil {

    public static final int WORLD_MAX_Y = 319;

    private static final int RETRY_MIN_RADIUS = 10;

    private UHCLocationUtil() {}

    public static @NotNull CompletableFuture<Transform> findSurface(@NotNull World world, double x, double z) {
        Transform column = new Transform(x, HeightmapColumn.NO_HEIGHT, z);

        return new FitToHeightMapSpawnProvider(new GlobalSpawnProvider(column))
                .getSpawnPointAsync(world, new UUID(0, 0));
    }

    public static @NotNull CompletableFuture<Transform> findRandom(@NotNull World world, int radius) {
        int attempts = radius < RETRY_MIN_RADIUS ? 1 : UHC.get().getServerConfig().getSpawnMaxAttempts();

        return findRandom(world, radius, attempts);
    }

    public static @NotNull CompletableFuture<Boolean> hasFluid(@NotNull World world, @NotNull Transform location) {
        int x = MathUtil.floor(location.getPosition().x());
        int y = MathUtil.floor(location.getPosition().y());
        int z = MathUtil.floor(location.getPosition().z());

        return world.getChunkStore().getChunkSectionReferenceAtBlockAsync(x, y, z).thenApplyAsync(
                _ -> WorldUtil.getFluidIdAtPosition(world.getChunkStore(), x, y, z) != Fluid.EMPTY_ID, world);
    }

    public static @NotNull CompletableFuture<Transform> findFluidSurface(@NotNull World world, @NotNull Transform location) {
        int x = MathUtil.floor(location.getPosition().x());
        int y = MathUtil.floor(location.getPosition().y());
        int z = MathUtil.floor(location.getPosition().z());

        return world.getChunkStore().getChunkSectionReferenceAtBlockAsync(x, y, z).thenApplyAsync(_ -> {
            int level = WorldUtil.getWaterLevel(world.getChunkStore(), x, z, y, WORLD_MAX_Y);

            return new Transform(location.getPosition().x(), Math.max(y, level + 1), location.getPosition().z());
        }, world);
    }

    private static CompletableFuture<Transform> findRandom(World world, int radius, int attempts) {
        double x = randomCoordinate(radius);
        double z = randomCoordinate(radius);

        return findSurface(world, x, z).thenCompose(location ->
                hasFluid(world, location).thenCompose(hasFluid -> {
                    if (!hasFluid) {
                        return CompletableFuture.completedFuture(location);
                    }

                    if (attempts <= 1) {
                        return findFluidSurface(world, location);
                    }

                    return findRandom(world, radius, attempts - 1);
                }));
    }

    private static double randomCoordinate(int radius) {
        return ThreadLocalRandom.current().nextInt(-radius, Math.max(1, radius)) + 0.5;
    }
}
