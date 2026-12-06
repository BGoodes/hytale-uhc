package fr.bgoodes.uhc.util;

import com.hypixel.hytale.component.AddReason;
import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.Holder;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.math.util.ChunkUtil;
import com.hypixel.hytale.math.util.MathUtil;
import com.hypixel.hytale.math.vector.Rotation3f;
import com.hypixel.hytale.protocol.GameMode;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.movement.MovementManager;
import com.hypixel.hytale.server.core.inventory.InventoryComponent;
import com.hypixel.hytale.server.core.inventory.InventoryUtils;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.modules.entity.gamemode.GameModeTypes;
import com.hypixel.hytale.server.core.modules.entity.item.ItemComponent;
import com.hypixel.hytale.server.core.modules.entitystats.EntityStatMap;
import com.hypixel.hytale.server.core.modules.entitystats.asset.DefaultEntityStatTypes;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import fr.bgoodes.uhc.UHC;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3d;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class UHCPlayerUtil {

    public static final String SPECTATOR_GAME_MODE_TYPE_ID = "Spectator";

    private UHCPlayerUtil() {}

    public static void reset(@NotNull PlayerRef playerRef) {
        Ref<EntityStore> ref = playerRef.getReference();

        if (ref == null || !ref.isValid()) {
            return;
        }

        Store<EntityStore> store = ref.getStore();

        store.getExternalData().getWorld().execute(() -> {
            if (!ref.isValid()) {
                return;
            }

            GameModeTypes.exit(ref, store);
            Player.setGameMode(ref, GameMode.Adventure, store);
            InventoryUtils.clear(ref, store);

            EntityStatMap statMap = store.getComponent(ref, EntityStatMap.getComponentType());

            if (statMap != null) {
                statMap.maximizeStatValue(DefaultEntityStatTypes.getHealth());
            }
        });
    }

    public static void freeze(@NotNull PlayerRef playerRef) {
        Ref<EntityStore> ref = playerRef.getReference();

        if (ref == null || !ref.isValid()) {
            return;
        }

        Store<EntityStore> store = ref.getStore();

        store.getExternalData().getWorld().execute(() -> {
            MovementManager movementManager = ref.isValid() ? store.getComponent(ref, MovementManager.getComponentType()) : null;

            if (movementManager != null) {
                movementManager.getSettings().baseSpeed = 0;
                movementManager.getSettings().jumpForce = 0;
                movementManager.update(playerRef.getPacketHandler());
            }
        });
    }

    public static void unfreeze(@NotNull PlayerRef playerRef) {
        Ref<EntityStore> ref = playerRef.getReference();

        if (ref == null || !ref.isValid()) {
            return;
        }

        Store<EntityStore> store = ref.getStore();

        store.getExternalData().getWorld().execute(() -> {
            MovementManager movementManager = ref.isValid() ? store.getComponent(ref, MovementManager.getComponentType()) : null;

            if (movementManager != null) {
                movementManager.resetDefaultsAndUpdate(ref, store);
            }
        });
    }

    public static void closeInterfaces(@NotNull PlayerRef playerRef) {
        Ref<EntityStore> ref = playerRef.getReference();

        if (ref == null || !ref.isValid()) {
            return;
        }

        Store<EntityStore> store = ref.getStore();

        store.getExternalData().getWorld().execute(() -> {
            Player player = ref.isValid() ? store.getComponent(ref, Player.getComponentType()) : null;

            if (player != null) {
                player.getWindowManager().closeAllWindows(ref, store);
                player.getPageManager().closePage(ref, store);
            }
        });
    }

    public static void setSpectator(@NotNull PlayerRef playerRef) {
        Ref<EntityStore> ref = playerRef.getReference();

        if (ref == null || !ref.isValid()) {
            return;
        }

        Store<EntityStore> store = ref.getStore();

        store.getExternalData().getWorld().execute(() -> {
            if (!ref.isValid()) {
                return;
            }

            InventoryUtils.clear(ref, store);
            GameModeTypes.enter(ref, store, SPECTATOR_GAME_MODE_TYPE_ID);
        });

        UHC.get().getPermissionService().addSpectator(playerRef.getUuid());

        World world = UHC.get().getWorldService().getGameWorld();

        UHCTeleportUtil.findSurface(world, playerRef, 0, 0)
                .thenAccept(location -> UHCTeleportUtil.teleport(playerRef, world, location));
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
