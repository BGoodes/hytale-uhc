package fr.bgoodes.uhc.scenario.hasteyboys;

import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.EntityEventSystem;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.event.events.ecs.DamageBlockEvent;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import org.jetbrains.annotations.NotNull;

class HasteyBoysSystem extends EntityEventSystem<EntityStore, DamageBlockEvent> {

    private final HasteyBoys scenario;

    HasteyBoysSystem(HasteyBoys scenario) {
        super(DamageBlockEvent.class);
        this.scenario = scenario;
    }

    @Override
    public void handle(
            int index,
            @NotNull ArchetypeChunk<EntityStore> chunk,
            @NotNull Store<EntityStore> store,
            @NotNull CommandBuffer<EntityStore> commandBuffer,
            @NotNull DamageBlockEvent event
    ) {
        if (scenario.isEnabled()) {
            event.setDamage(event.getDamage() * scenario.getConfig().damageMultiplier.get());
        }
    }

    @Override
    public @NotNull Query<EntityStore> getQuery() {
        return Player.getComponentType();
    }
}
