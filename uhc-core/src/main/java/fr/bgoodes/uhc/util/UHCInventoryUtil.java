package fr.bgoodes.uhc.util;

import com.hypixel.hytale.component.AddReason;
import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.Holder;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.math.util.ChunkUtil;
import com.hypixel.hytale.math.util.MathUtil;
import com.hypixel.hytale.math.vector.Rotation3f;
import com.hypixel.hytale.server.core.inventory.InventoryComponent;
import com.hypixel.hytale.server.core.inventory.InventoryUtils;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.inventory.container.ItemContainer;
import com.hypixel.hytale.server.core.inventory.container.SimpleItemContainer;
import com.hypixel.hytale.server.core.modules.entity.item.ItemComponent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import fr.bgoodes.uhc.service.config.impl.option.KitSlot;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3d;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class UHCInventoryUtil {

    private static final int[] SECTIONS = {
            InventoryComponent.HOTBAR_SECTION_ID,
            InventoryComponent.STORAGE_SECTION_ID,
            InventoryComponent.ARMOR_SECTION_ID,
            InventoryComponent.UTILITY_SECTION_ID
    };

    private UHCInventoryUtil() {}

    public static void give(@NotNull PlayerRef playerRef, KitSlot @NotNull [] kit) {
        Ref<EntityStore> ref = playerRef.getReference();

        if (ref == null || !ref.isValid()) {
            return;
        }

        Store<EntityStore> store = ref.getStore();

        store.getExternalData().getWorld().execute(() -> {
            if (ref.isValid()) {
                put(ref, store, kit);
            }
        });
    }

    private static void put(Ref<EntityStore> ref, Store<EntityStore> store, KitSlot[] kit) {
        for (KitSlot slot : kit) {
            ItemContainer container = InventoryUtils.getSectionById(ref, slot.section(), store);

            if (container != null && slot.slot() < container.getCapacity() && ItemStack.isEmpty(container.getItemStack((short) slot.slot()))) {
                container.setItemStackForSlot((short) slot.slot(), slot.item());
            } else {
                ItemContainer inventory = InventoryComponent.getCombined(store, ref, InventoryComponent.HOTBAR_FIRST);
                SimpleItemContainer.addOrDropItemStack(store, ref, inventory, slot.item());
            }
        }
    }

    public static KitSlot @NotNull [] read(@NotNull Ref<EntityStore> ref, @NotNull Store<EntityStore> store) {
        List<KitSlot> kit = new ArrayList<>();

        for (int section : SECTIONS) {
            ItemContainer container = InventoryUtils.getSectionById(ref, section, store);

            if (container == null) {
                continue;
            }

            for (short slot = 0; slot < container.getCapacity(); slot++) {
                ItemStack item = container.getItemStack(slot);

                if (item != null && !item.isEmpty()) {
                    kit.add(new KitSlot(section, slot, item));
                }
            }
        }

        return kit.toArray(KitSlot[]::new);
    }

    public static @NotNull List<ItemStack> getInventory(
            @NotNull Ref<EntityStore> ref,
            @NotNull ComponentAccessor<EntityStore> accessor
    ) {
        List<ItemStack> items = new ArrayList<>();
        InventoryComponent.getCombined(accessor, ref, InventoryComponent.EVERYTHING)
                .forEach((_, item) -> items.add(item));

        return items;
    }

    public static @NotNull List<ItemStack> getStoredInventory(@NotNull Holder<EntityStore> holder) {
        List<ItemStack> items = new ArrayList<>();

        for (var inventoryType : InventoryComponent.EVERYTHING) {
            InventoryComponent inventory = holder.getComponent(inventoryType);

            if (inventory != null) {
                inventory.getInventory().forEach((_, item) -> items.add(item));
            }
        }

        return items;
    }

    public static void clearInventory(@NotNull PlayerRef playerRef) {
        Ref<EntityStore> ref = playerRef.getReference();

        if (ref != null && ref.isValid()) {
            InventoryUtils.clear(ref, ref.getStore());
        }
    }

    public static void clearStoredInventory(@NotNull UUID uuid) {
        Universe.get().getPlayerStorage().update(uuid, holder -> {
            for (var inventoryType : InventoryComponent.EVERYTHING) {
                InventoryComponent inventory = holder.getComponent(inventoryType);

                if (inventory != null) {
                    inventory.getInventory().clear();
                }
            }
        });
    }

    public static void dropItems(@NotNull World world, @NotNull List<ItemStack> items, @NotNull Vector3d position) {
        if (items.isEmpty()) {
            return;
        }

        int x = MathUtil.floor(position.x);
        int y = MathUtil.floor(position.y);
        int z = MathUtil.floor(position.z);

        CompletableFuture.allOf(
                world.getChunkStore().getChunkSectionReferenceAtBlockAsync(x, y, z),
                world.getChunkStore().getChunkSectionReferenceAtBlockAsync(x, y - ChunkUtil.SIZE, z)
        ).thenRunAsync(() -> spawnDrops(world.getEntityStore().getStore(), items, position), world);
    }

    private static void spawnDrops(Store<EntityStore> store, List<ItemStack> items, Vector3d position) {
        Holder<EntityStore>[] drops = ItemComponent.generateItemDrops(
                store, items, new Vector3d(position).add(0, 1, 0), new Rotation3f()
        );

        store.addEntities(drops, AddReason.SPAWN);
    }
}
