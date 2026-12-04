package fr.bgoodes.uhc.scenario.nocrudetools;

import com.hypixel.hytale.builtin.crafting.component.CraftingManager;
import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.EntityEventSystem;
import com.hypixel.hytale.server.core.asset.type.item.config.CraftingRecipe;
import com.hypixel.hytale.server.core.asset.type.item.config.Item;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.event.events.ecs.CraftRecipeEvent;
import com.hypixel.hytale.server.core.inventory.InventoryUtils;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.inventory.container.ItemContainer;
import com.hypixel.hytale.server.core.inventory.container.SimpleItemContainer;
import com.hypixel.hytale.server.core.modules.entity.player.PlayerSettings;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

class NoCrudeToolsSystem extends EntityEventSystem<EntityStore, CraftRecipeEvent.Post> {

    private static final Map<String, String> TOOLS = Map.of(
            "Tool_Pickaxe_Crude", "Tool_Pickaxe_%s",
            "Tool_Hatchet_Crude", "Tool_Hatchet_%s"
    );

    private final NoCrudeTools scenario;

    NoCrudeToolsSystem(NoCrudeTools scenario) {
        super(CraftRecipeEvent.Post.class);
        this.scenario = scenario;
    }

    @Override
    public void handle(
            int index,
            @NotNull ArchetypeChunk<EntityStore> chunk,
            @NotNull Store<EntityStore> store,
            @NotNull CommandBuffer<EntityStore> commandBuffer,
            @NotNull CraftRecipeEvent.Post event
    ) {
        if (event.isCancelled() || !scenario.isEnabled()) {
            return;
        }

        CraftingRecipe recipe = event.getCraftedRecipe();
        int quantity = recipe.getTimeSeconds() > 0 ? 1 : event.getQuantity();
        List<ItemStack> output = CraftingManager.getOutputItemStacks(recipe, quantity);

        if (output.stream().allMatch(stack -> upgrade(stack) == null)) {
            return;
        }

        event.setCancelled(true);

        Ref<EntityStore> ref = chunk.getReferenceTo(index);
        PlayerSettings settings = commandBuffer.getComponent(ref, PlayerSettings.getComponentType());

        for (ItemStack stack : output) {
            if (ItemStack.isEmpty(stack)) {
                continue;
            }

            ItemStack upgraded = upgrade(stack);
            ItemStack given = upgraded != null ? upgraded : stack;
            ItemContainer container = InventoryUtils.getContainerForItemPickup(
                    ref, given.getItem(), settings != null ? settings : PlayerSettings.defaults(), commandBuffer);

            SimpleItemContainer.addOrDropItemStack(commandBuffer, ref, container, given);
        }
    }

    private @Nullable ItemStack upgrade(ItemStack stack) {
        String pattern = TOOLS.get(stack.getItemId());

        if (pattern == null) {
            return null;
        }

        String itemId = pattern.formatted(scenario.getConfig().tier.get().getMaterial());
        return Item.getAssetMap().getAsset(itemId) != null ? new ItemStack(itemId, stack.getQuantity()) : null;
    }

    @Override
    public @NotNull Query<EntityStore> getQuery() {
        return Player.getComponentType();
    }
}
