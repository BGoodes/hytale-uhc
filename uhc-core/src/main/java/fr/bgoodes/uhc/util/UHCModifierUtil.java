package fr.bgoodes.uhc.util;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.entity.entities.player.movement.MovementManager;
import com.hypixel.hytale.server.core.modules.entity.component.PersistentGameModeType;
import com.hypixel.hytale.server.core.modules.entitystats.EntityStatMap;
import com.hypixel.hytale.server.core.modules.entitystats.asset.DefaultEntityStatTypes;
import com.hypixel.hytale.server.core.modules.entitystats.modifier.Modifier;
import com.hypixel.hytale.server.core.modules.entitystats.modifier.StaticModifier;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.service.flag.impl.UHCFlag;
import fr.bgoodes.uhc.service.modifier.ModifierService;
import fr.bgoodes.uhc.service.modifier.impl.UHCStat;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class UHCModifierUtil {

    private static final String MODIFIER_KEY = "uhc:modifier";

    private UHCModifierUtil() {}

    public static void apply(@NotNull PlayerRef playerRef) {
        Ref<EntityStore> ref = playerRef.getReference();

        if (ref == null || !ref.isValid()) {
            return;
        }

        Store<EntityStore> store = ref.getStore();
        UUID uuid = playerRef.getUuid();
        ModifierService modifierService = UHC.get().getModifierService();

        float health = modifierService.getValue(uuid, UHCStat.MAX_HEALTH);
        float speed = modifierService.getValue(uuid, UHCStat.SPEED);
        float jump = modifierService.getValue(uuid, UHCStat.JUMP);

        boolean frozen = UHC.get().getFlagService().isEnabled(UHCFlag.FREEZE) &&
                UHC.get().getPlayerService().isParticipant(uuid);

        store.getExternalData().getWorld().execute(() -> {
            if (!ref.isValid()) {
                return;
            }

            EntityStatMap statMap = store.getComponent(ref, EntityStatMap.getComponentType());

            if (statMap != null) {
                applyMaxHealth(statMap, health);
            }

            MovementManager movementManager = store.getComponent(ref, MovementManager.getComponentType());
            boolean inGameModeType = store.getComponent(ref, PersistentGameModeType.getComponentType()) != null;

            if (movementManager != null && movementManager.getDefaultSettings() != null && !inGameModeType) {
                applyMovement(movementManager, frozen ? -1 : speed, frozen ? -1 : jump);
                movementManager.update(playerRef.getPacketHandler());
            }
        });
    }

    private static void applyMaxHealth(EntityStatMap statMap, float health) {
        if (health == 0) {
            statMap.removeModifier(DefaultEntityStatTypes.getHealth(), MODIFIER_KEY);
            return;
        }

        statMap.putModifier(DefaultEntityStatTypes.getHealth(), MODIFIER_KEY, new StaticModifier(
                Modifier.ModifierTarget.MAX,
                StaticModifier.CalculationType.MULTIPLICATIVE,
                Math.max(0, 1 + health)
        ));
    }

    private static void applyMovement(MovementManager movementManager, float speed, float jump) {
        movementManager.applyDefaultSettings();
        movementManager.getSettings().baseSpeed *= Math.max(0, 1 + speed);
        movementManager.getSettings().jumpForce *= Math.max(0, 1 + jump);
    }
}
