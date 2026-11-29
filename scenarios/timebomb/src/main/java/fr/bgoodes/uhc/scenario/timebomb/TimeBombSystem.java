package fr.bgoodes.uhc.scenario.timebomb;

import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.component.RemoveReason;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.tick.EntityTickingSystem;
import com.hypixel.hytale.server.core.entity.nameplate.Nameplate;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import org.jetbrains.annotations.NotNull;

class TimeBombSystem extends EntityTickingSystem<EntityStore> {

    private final TimeBomb scenario;
    private final ComponentType<EntityStore, TimeBombComponent> componentType;

    TimeBombSystem(TimeBomb scenario, ComponentType<EntityStore, TimeBombComponent> componentType) {
        this.scenario = scenario;
        this.componentType = componentType;
    }

    @Override
    public void tick(
            float dt,
            int index,
            @NotNull ArchetypeChunk<EntityStore> chunk,
            @NotNull Store<EntityStore> store,
            @NotNull CommandBuffer<EntityStore> commandBuffer
    ) {
        TimeBombComponent bomb = chunk.getComponent(index, componentType);
        Nameplate nameplate = chunk.getComponent(index, Nameplate.getComponentType());

        if (bomb == null || nameplate == null) {
            return;
        }

        bomb.tick(dt);

        if (!bomb.isOver()) {
            nameplate.setText(bomb.getText());
            return;
        }

        World world = store.getExternalData().getWorld();
        int radius = scenario.getConfig().explosionRadius.get();

        commandBuffer.removeEntity(chunk.getReferenceTo(index), RemoveReason.REMOVE);
        world.execute(() -> TimeBombChestUtil.explode(world, bomb.getChest(), radius));
    }

    @Override
    public @NotNull Query<EntityStore> getQuery() {
        return Query.and(componentType, Nameplate.getComponentType());
    }
}
