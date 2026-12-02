package fr.bgoodes.uhc.scenario.quickbenches;

import com.hypixel.hytale.builtin.crafting.component.ProcessingBenchBlock;
import com.hypixel.hytale.builtin.crafting.system.BenchSystems;
import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.dependency.Dependency;
import com.hypixel.hytale.component.dependency.Order;
import com.hypixel.hytale.component.dependency.SystemDependency;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.tick.EntityTickingSystem;
import com.hypixel.hytale.server.core.modules.time.WorldTimeResource;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.time.Instant;
import java.util.Set;

class QuickBenchesSystem extends EntityTickingSystem<ChunkStore> {

    private final QuickBenches scenario;

    QuickBenchesSystem(QuickBenches scenario) {
        this.scenario = scenario;
    }

    @Override
    public void tick(
            float dt,
            int index,
            @NotNull ArchetypeChunk<ChunkStore> chunk,
            @NotNull Store<ChunkStore> store,
            @NotNull CommandBuffer<ChunkStore> commandBuffer
    ) {
        ProcessingBenchBlock bench = chunk.getComponent(index, ProcessingBenchBlock.getComponentType());
        Instant last = bench != null ? bench.getLastTickGameTime() : null;

        if (last == null || !scenario.isEnabled()) {
            return;
        }

        Instant now = store.getExternalData().getWorld().getEntityStore().getStore()
                .getResource(WorldTimeResource.getResourceType())
                .getGameTime();

        long extra = (long) (Duration.between(last, now).toMillis() * (scenario.getConfig().speedMultiplier.get() - 1));
        bench.setLastTickGameTime(last.minusMillis(extra));
    }

    @Override
    public @NotNull Query<ChunkStore> getQuery() {
        return ProcessingBenchBlock.getComponentType();
    }

    @Override
    public @NotNull Set<Dependency<ChunkStore>> getDependencies() {
        return Set.of(new SystemDependency<>(Order.BEFORE, BenchSystems.ProcessingBenchTick.class));
    }
}
