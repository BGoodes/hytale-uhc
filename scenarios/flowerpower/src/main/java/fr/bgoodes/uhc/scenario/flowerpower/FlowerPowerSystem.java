package fr.bgoodes.uhc.scenario.flowerpower;

import com.hypixel.hytale.component.*;
import com.hypixel.hytale.component.dependency.Dependency;
import com.hypixel.hytale.component.dependency.Order;
import com.hypixel.hytale.component.dependency.SystemDependency;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.EntityEventSystem;
import com.hypixel.hytale.math.vector.Rotation3f;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.event.events.ecs.BreakBlockEvent;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.modules.entity.item.ItemComponent;
import com.hypixel.hytale.server.core.modules.interaction.BlockHarvestUtils;
import com.hypixel.hytale.server.core.modules.interaction.BlockInteractionUtils;
import com.hypixel.hytale.server.core.universe.world.SetBlockSettings;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.chunk.section.BlockSection;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import fr.bgoodes.uhc.system.BlockSystems;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3d;
import org.joml.Vector3i;

import java.util.List;
import java.util.Set;

class FlowerPowerSystem extends EntityEventSystem<EntityStore, BreakBlockEvent> {

    private static final int BREAK_SETTINGS = SetBlockSettings.NO_DROP_ITEMS | SetBlockSettings.PERFORM_BLOCK_UPDATE;

    private final FlowerPower scenario;
    private final FlowerPowerItems items;

    FlowerPowerSystem(FlowerPower scenario, FlowerPowerItems items) {
        super(BreakBlockEvent.class);
        this.scenario = scenario;
        this.items = items;
    }

    @Override
    public void handle(
            int index,
            @NotNull ArchetypeChunk<EntityStore> chunk,
            @NotNull Store<EntityStore> store,
            @NotNull CommandBuffer<EntityStore> commandBuffer,
            @NotNull BreakBlockEvent event
    ) {
        if (event.isCancelled() || !scenario.isEnabled() || !FlowerPowerItems.isFlower(event.getBlockType().getId())) {
            return;
        }

        if (!BlockInteractionUtils.isNaturalAction(chunk.getReferenceTo(index), commandBuffer)) {
            return;
        }

        World world = store.getExternalData().getWorld();
        Vector3i block = new Vector3i(event.getTargetBlock());

        event.setCancelled(true);
        world.execute(() -> breakFlower(world, block));
    }

    @Override
    public @NotNull Query<EntityStore> getQuery() {
        return Player.getComponentType();
    }

    @Override
    public @NotNull Set<Dependency<EntityStore>> getDependencies() {
        return Set.of(new SystemDependency<>(Order.AFTER, BlockSystems.BreakBlock.class));
    }

    private void breakFlower(World world, Vector3i block) {
        Store<EntityStore> entityStore = world.getEntityStore().getStore();
        Store<ChunkStore> chunkStore = world.getChunkStore().getStore();
        Ref<ChunkStore> sectionRef = world.getChunkStore().getChunkSectionReferenceAtBlock(block.x, block.y, block.z);
        BlockSection section = sectionRef != null && sectionRef.isValid() ?
                chunkStore.getComponent(sectionRef, BlockSection.getComponentType()) : null;

        if (section == null) {
            return;
        }

        BlockType type = BlockType.getAssetMap().getAsset(section.get(block.x, block.y, block.z));

        if (type == null || !FlowerPowerItems.isFlower(type.getId())) {
            return;
        }

        BlockHarvestUtils.naturallyRemoveBlock(
                block, type, section.getFiller(block.x, block.y, block.z),
                0, null, null, BREAK_SETTINGS, sectionRef, entityStore, chunkStore
        );

        ItemStack item = items.random();

        entityStore.addEntities(ItemComponent.generateItemDrops(
                entityStore, List.of(item), new Vector3d(block.x + 0.5, block.y, block.z + 0.5), new Rotation3f()
        ), AddReason.SPAWN);
    }
}
