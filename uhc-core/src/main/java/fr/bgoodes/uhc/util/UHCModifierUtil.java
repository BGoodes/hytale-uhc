package fr.bgoodes.uhc.util;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.asset.type.entityeffect.config.EntityEffect;
import com.hypixel.hytale.server.core.entity.effect.EffectControllerComponent;
import com.hypixel.hytale.server.core.entity.entities.player.movement.MovementManager;
import com.hypixel.hytale.server.core.entity.nameplate.Nameplate;
import com.hypixel.hytale.server.core.modules.entity.component.DisplayNameComponent;
import com.hypixel.hytale.server.core.modules.entity.component.PersistentGameModeType;
import com.hypixel.hytale.server.core.modules.entitystats.EntityStatMap;
import com.hypixel.hytale.server.core.modules.entitystats.asset.DefaultEntityStatTypes;
import com.hypixel.hytale.server.core.modules.entitystats.modifier.Modifier;
import com.hypixel.hytale.server.core.modules.entitystats.modifier.StaticModifier;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.event.modifier.ModifierChangeEvent;
import fr.bgoodes.uhc.service.flag.impl.UHCFlag;
import fr.bgoodes.uhc.service.modifier.ModifierService;
import fr.bgoodes.uhc.service.modifier.impl.UHCStat;
import fr.bgoodes.uhc.service.modifier.model.IStat;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class UHCModifierUtil {

    private static final String MODIFIER_KEY = "uhc:modifier";
    private static final String INVISIBLE_EFFECT_ID = "UHC_Invisible";
    private static final String FREEZE_EFFECT_ID = "UHC_Freeze";

    private UHCModifierUtil() {}

    public static void change(@NotNull UUID uuid, @NotNull IStat stat, @NotNull String source, float value) {
        HytaleServer.get().getEventBus()
                .dispatchFor(ModifierChangeEvent.class)
                .dispatch(new ModifierChangeEvent(uuid, stat, source, value));
    }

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
        boolean invisible = modifierService.getValue(uuid, UHCStat.INVISIBILITY) > 0;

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
                applyMovement(movementManager, speed, jump);
                movementManager.update(playerRef.getPacketHandler());
            }

            EffectControllerComponent effectController = store.getComponent(ref, EffectControllerComponent.getComponentType());

            if (effectController != null) {
                applyEffect(ref, store, effectController, INVISIBLE_EFFECT_ID, invisible);
                applyEffect(ref, store, effectController, FREEZE_EFFECT_ID, frozen);
            }

            applyNameplate(ref, store, playerRef, invisible);
        });
    }

    public static void clear(@NotNull PlayerRef playerRef) {
        UHC.get().getModifierService().clear(playerRef.getUuid());
        apply(playerRef);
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

    private static void applyEffect(
            Ref<EntityStore> ref,
            Store<EntityStore> store,
            EffectControllerComponent effectController,
            String effectId,
            boolean enabled
    ) {
        EntityEffect effect = EntityEffect.getAssetMap().getAsset(effectId);
        int index = EntityEffect.getAssetMap().getIndex(effectId);

        if (effect == null) {
            return;
        }

        if (enabled) {
            effectController.addEffect(ref, effect, store);
        } else if (effectController.hasEffect(index)) {
            effectController.removeEffect(ref, index, store);
        }
    }

    private static void applyNameplate(Ref<EntityStore> ref, Store<EntityStore> store, PlayerRef playerRef, boolean invisible) {
        Nameplate nameplate = store.getComponent(ref, Nameplate.getComponentType());

        if (nameplate == null) {
            return;
        }

        if (invisible) {
            nameplate.setText("");
            return;
        }

        DisplayNameComponent displayName = store.getComponent(ref, DisplayNameComponent.getComponentType());

        nameplate.setText(displayName != null && displayName.getDisplayName() != null
                ? displayName.getDisplayName().getAnsiMessage()
                : playerRef.getUsername());
    }

    private static void applyMovement(MovementManager movementManager, float speed, float jump) {
        movementManager.applyDefaultSettings();
        movementManager.getSettings().baseSpeed *= Math.max(0, 1 + speed);
        movementManager.getSettings().jumpForce *= Math.max(0, 1 + jump);
    }
}
