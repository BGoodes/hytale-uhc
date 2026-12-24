package fr.bgoodes.uhc.scenario.maxbenches;

import com.hypixel.hytale.builtin.crafting.component.BenchBlock;
import com.hypixel.hytale.builtin.crafting.component.ProcessingBenchBlock;
import com.hypixel.hytale.component.AddReason;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.RemoveReason;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.RefSystem;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.bench.Bench;
import com.hypixel.hytale.server.core.modules.block.BlockModule;
import com.hypixel.hytale.server.core.universe.world.chunk.section.BlockSection;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

class MaxBenchesSystem extends RefSystem<ChunkStore> {

    private final MaxBenches scenario;

    MaxBenchesSystem(MaxBenches scenario) {
        this.scenario = scenario;
    }

    @Override
    public void onEntityAdded(
            @NotNull Ref<ChunkStore> ref,
            @NotNull AddReason addReason,
            @NotNull Store<ChunkStore> store,
            @NotNull CommandBuffer<ChunkStore> commandBuffer
    ) {
        if (!scenario.isEnabled()) {
            return;
        }

        BenchBlock benchBlock = commandBuffer.getComponent(ref, BenchBlock.getComponentType());
        Bench bench = findBench(ref, commandBuffer);

        if (benchBlock != null && bench != null) {
            benchBlock.setTierLevel(getMaxTier(bench));
        }
    }

    @Override
    public void onEntityRemove(
            @NotNull Ref<ChunkStore> ref,
            @NotNull RemoveReason removeReason,
            @NotNull Store<ChunkStore> store,
            @NotNull CommandBuffer<ChunkStore> commandBuffer
    ) {}

    @Override
    public @Nullable Query<ChunkStore> getQuery() {
        return Query.and(
                BenchBlock.getComponentType(),
                BlockModule.BlockStateInfo.getComponentType(),
                Query.not(ProcessingBenchBlock.getComponentType())
        );
    }

    private static @Nullable Bench findBench(Ref<ChunkStore> ref, CommandBuffer<ChunkStore> commandBuffer) {
        BlockModule.BlockStateInfo blockInfo = commandBuffer.getComponent(ref, BlockModule.BlockStateInfo.getComponentType());

        if (blockInfo == null || !blockInfo.getSectionRef().isValid()) {
            return null;
        }

        BlockSection section = commandBuffer.getComponent(blockInfo.getSectionRef(), BlockSection.getComponentType());

        if (section == null) {
            return null;
        }

        BlockType blockType = BlockType.getAssetMap().getAsset(section.get(blockInfo.getIndex()));
        return blockType != null ? blockType.getBench() : null;
    }

    private static int getMaxTier(Bench bench) {
        int tier = 1;

        while (bench.getUpgradeRequirement(tier) != null) {
            tier++;
        }

        return tier;
    }
}
