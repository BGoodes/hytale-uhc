package fr.bgoodes.uhc.scenario.timebomb;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.math.vector.Rotation3f;
import com.hypixel.hytale.protocol.BlockMaterial;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.RotationTuple;
import com.hypixel.hytale.server.core.entity.ExplosionUtils;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.inventory.container.ItemContainer;
import com.hypixel.hytale.server.core.inventory.transaction.ItemStackTransaction;
import com.hypixel.hytale.server.core.modules.block.BlockModule;
import com.hypixel.hytale.server.core.modules.block.components.ItemContainerBlock;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.client.ExplodeInteraction;
import com.hypixel.hytale.server.core.universe.world.SetBlockSettings;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.chunk.BlockOperations;
import com.hypixel.hytale.server.core.universe.world.chunk.section.BlockSection;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import com.hypixel.hytale.server.core.util.FillerBlockUtil;
import org.jetbrains.annotations.Nullable;
import org.joml.RoundingMode;
import org.joml.Vector3d;
import org.joml.Vector3i;

import java.util.List;

class TimeBombChestUtil {

    private static final String BLOCK_ID = "UHC_TimeBomb_Chest";

    private TimeBombChestUtil() {}

    static @Nullable Vector3i place(World world, Vector3d position) {
        Vector3i block = new Vector3i(position, RoundingMode.FLOOR);

        while (isSolid(getBlock(world, block))) {
            block.y++;
        }

        return setBlock(world, block, BlockType.getAssetMap().getAsset(BLOCK_ID)) ? block : null;
    }

    static List<ItemStack> fill(World world, Vector3i block, List<ItemStack> items) {
        ItemContainer container = getContainer(world, block);

        if (container == null) {
            return items;
        }

        return container.addItemStacks(items).getList().stream()
                .map(ItemStackTransaction::getRemainder)
                .filter(remainder -> !ItemStack.isEmpty(remainder))
                .toList();
    }

    static void explode(World world, Vector3i block, int radius) {
        BlockType chest = BlockType.getAssetMap().getAsset(BLOCK_ID);

        if (chest == null || chest.getExplosionConfig() == null) {
            return;
        }

        BlockType current = getBlock(world, block);

        if (current != null && (current == chest || chest.getId().equals(current.getDefaultStateKey()))) {
            ItemContainer container = getContainer(world, block);

            if (container != null) {
                container.clear();
            }

            setBlock(world, block, BlockType.EMPTY);
        }

        ExplosionUtils.performExplosion(
                ExplodeInteraction.DAMAGE_SOURCE_EXPLOSION,
                new Vector3d(block.x + 0.5, block.y + 0.5, block.z + 0.5),
                new Rotation3f(),
                new TimeBombExplosion(chest.getExplosionConfig(), radius),
                null,
                world.getEntityStore().getStore(),
                world.getChunkStore().getStore()
        );
    }

    private static @Nullable ItemContainer getContainer(World world, Vector3i block) {
        ItemContainerBlock container = BlockModule.getComponent(ItemContainerBlock.getComponentType(), world, block.x, block.y, block.z);

        return container != null ? container.getItemContainer() : null;
    }

    private static boolean isSolid(@Nullable BlockType block) {
        return block != null && block.getMaterial() == BlockMaterial.Solid;
    }

    private static @Nullable BlockType getBlock(World world, Vector3i block) {
        Ref<ChunkStore> sectionRef = world.getChunkStore().getChunkSectionReferenceAtBlock(block.x, block.y, block.z);

        if (sectionRef == null || !sectionRef.isValid()) {
            return null;
        }

        BlockSection section = world.getChunkStore().getStore().getComponent(sectionRef, BlockSection.getComponentType());

        return section != null ? BlockType.getAssetMap().getAsset(section.get(block.x, block.y, block.z)) : null;
    }

    private static boolean setBlock(World world, Vector3i block, BlockType type) {
        ChunkStore chunkStore = world.getChunkStore();
        Ref<ChunkStore> sectionRef = chunkStore.getChunkSectionReferenceAtBlock(block.x, block.y, block.z);

        return sectionRef != null && sectionRef.isValid() && BlockOperations.setBlock(
                chunkStore, sectionRef, block.x, block.y, block.z,
                BlockType.getAssetMap().getIndex(type.getId()), type,
                RotationTuple.NONE_INDEX, FillerBlockUtil.NO_FILLER, SetBlockSettings.NONE
        );
    }
}
