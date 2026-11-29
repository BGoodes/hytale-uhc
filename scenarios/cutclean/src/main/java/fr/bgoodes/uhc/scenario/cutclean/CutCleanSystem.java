package fr.bgoodes.uhc.scenario.cutclean;

import com.hypixel.hytale.component.AddReason;
import com.hypixel.hytale.component.Holder;
import com.hypixel.hytale.component.RemoveReason;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.dependency.Dependency;
import com.hypixel.hytale.component.dependency.Order;
import com.hypixel.hytale.component.dependency.SystemDependency;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.HolderSystem;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.modules.entity.item.ItemComponent;
import com.hypixel.hytale.server.core.modules.entity.item.ItemSystems;
import com.hypixel.hytale.server.core.modules.entity.item.PickupItemComponent;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

class CutCleanSystem extends HolderSystem<EntityStore> {

    private final CutClean scenario;

    CutCleanSystem(CutClean scenario) {
        this.scenario = scenario;
    }

    @Override
    public void onEntityAdd(@NotNull Holder<EntityStore> holder, @NotNull AddReason reason, @NotNull Store<EntityStore> store) {
        if (reason != AddReason.SPAWN || !scenario.isEnabled()) {
            return;
        }

        ItemComponent item = holder.getComponent(ItemComponent.getComponentType());
        ItemStack stack = item != null ? item.getItemStack() : null;
        String result = stack != null ? findResult(stack.getItemId()) : null;

        if (result != null) {
            item.setItemStack(new ItemStack(result, stack.getQuantity()));
        }
    }

    @Override
    public void onEntityRemoved(@NotNull Holder<EntityStore> holder, @NotNull RemoveReason reason, @NotNull Store<EntityStore> store) {}

    @Override
    public @NotNull Query<EntityStore> getQuery() {
        return Query.and(ItemComponent.getComponentType(), Query.not(PickupItemComponent.getComponentType()));
    }

    @Override
    public @NotNull Set<Dependency<EntityStore>> getDependencies() {
        return Set.of(new SystemDependency<>(Order.BEFORE, ItemSystems.EnsureRequiredComponents.class));
    }

    private @Nullable String findResult(String itemId) {
        CutCleanConfig config = scenario.getConfig();
        String result = config.smeltOres.get() ? CutCleanItems.ORES.get(itemId) : null;

        if (result == null && config.smeltSand.get()) {
            result = CutCleanItems.SANDS.get(itemId);
        }

        if (result == null && config.cookFood.get()) {
            result = CutCleanItems.FOOD.get(itemId);
        }

        if (result == null && config.tanHides.get()) {
            result = CutCleanItems.HIDES.get(itemId);
        }

        return result;
    }
}
