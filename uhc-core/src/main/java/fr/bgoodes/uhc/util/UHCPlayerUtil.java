package fr.bgoodes.uhc.util;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.math.vector.Transform;
import com.hypixel.hytale.protocol.GameMode;
import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.inventory.InventoryUtils;
import com.hypixel.hytale.server.core.modules.entity.damage.Damage;
import com.hypixel.hytale.server.core.modules.entity.damage.DamageCause;
import com.hypixel.hytale.server.core.modules.entity.damage.DeathComponent;
import com.hypixel.hytale.server.core.modules.entity.gamemode.GameModeTypes;
import com.hypixel.hytale.server.core.modules.entity.teleport.Teleport;
import com.hypixel.hytale.server.core.modules.entitystats.EntityStatMap;
import com.hypixel.hytale.server.core.modules.entitystats.asset.DefaultEntityStatTypes;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.event.participant.ParticipantReviveEvent;
import fr.bgoodes.uhc.service.flag.impl.UHCFlag;
import org.jetbrains.annotations.NotNull;

public class UHCPlayerUtil {

    public static final String SPECTATOR_GAME_MODE_TYPE_ID = "UHC_Spectator";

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
        });

        heal(playerRef);
    }

    public static void heal(@NotNull PlayerRef playerRef) {
        Ref<EntityStore> ref = playerRef.getReference();

        if (ref == null || !ref.isValid()) {
            return;
        }

        Store<EntityStore> store = ref.getStore();

        store.getExternalData().getWorld().execute(() -> {
            EntityStatMap statMap = ref.isValid() ? store.getComponent(ref, EntityStatMap.getComponentType()) : null;

            if (statMap != null) {
                statMap.maximizeStatValue(DefaultEntityStatTypes.getHealth());
            }
        });
    }

    public static void teleport(@NotNull PlayerRef playerRef, @NotNull World world, @NotNull Transform destination) {
        Ref<EntityStore> ref = playerRef.getReference();

        if (ref == null || !ref.isValid()) {
            return;
        }

        ref.getStore().getExternalData().getWorld().execute(() -> {
            if (ref.isValid()) {
                ref.getStore().addComponent(ref, Teleport.getComponentType(), Teleport.createForPlayer(world, destination));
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

    public static void kill(@NotNull PlayerRef playerRef) {
        Ref<EntityStore> ref = playerRef.getReference();

        if (ref == null || !ref.isValid() || !UHC.get().getPlayerService().isParticipant(playerRef.getUuid())) {
            return;
        }

        Store<EntityStore> store = ref.getStore();

        store.getExternalData().getWorld().execute(() -> {
            if (ref.isValid()) {
                DeathComponent.tryAddComponent(store, ref, new Damage(Damage.NULL_SOURCE, DamageCause.getAssetMap().getIndex("Command"), Integer.MAX_VALUE));
            }
        });
    }

    public static boolean isSpectator(@NotNull PlayerRef playerRef) {
        return !UHC.get().getFlagService().isEnabled(UHCFlag.NEW_PLAYERS) &&
                !UHC.get().getPlayerService().isParticipant(playerRef.getUuid());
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

        UHCLocationUtil.findSurface(world, 0, 0)
                .thenAccept(location -> teleport(playerRef, world, location));
    }

    public static void enterSpectatorMode(@NotNull PlayerRef playerRef) {
        Ref<EntityStore> ref = playerRef.getReference();

        if (ref == null || !ref.isValid()) {
            return;
        }

        Store<EntityStore> store = ref.getStore();

        store.getExternalData().getWorld().execute(() -> {
            if (ref.isValid()) {
                GameModeTypes.enterOnDeath(ref, store, SPECTATOR_GAME_MODE_TYPE_ID);
            }
        });
    }

    public static boolean revive(@NotNull PlayerRef playerRef) {
        return !HytaleServer.get().getEventBus()
                .dispatchFor(ParticipantReviveEvent.class)
                .dispatch(new ParticipantReviveEvent(playerRef, null))
                .isCancelled();
    }
}
