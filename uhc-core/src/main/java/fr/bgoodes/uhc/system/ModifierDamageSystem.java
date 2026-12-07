package fr.bgoodes.uhc.system;

import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.dependency.Dependency;
import com.hypixel.hytale.component.dependency.Order;
import com.hypixel.hytale.component.dependency.SystemDependency;
import com.hypixel.hytale.component.dependency.SystemGroupDependency;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.server.core.modules.entity.damage.Damage;
import com.hypixel.hytale.server.core.modules.entity.damage.DamageEventSystem;
import com.hypixel.hytale.server.core.modules.entity.damage.DamageModule;
import com.hypixel.hytale.server.core.modules.entity.damage.DamageSystems;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.service.modifier.ModifierService;
import fr.bgoodes.uhc.service.modifier.impl.UHCStat;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

public class ModifierDamageSystem extends DamageEventSystem {

    private final Set<Dependency<EntityStore>> dependencies = Set.of(
            new SystemGroupDependency<>(Order.AFTER, DamageModule.get().getFilterDamageGroup()),
            new SystemDependency<>(Order.BEFORE, DamageSystems.ApplyDamage.class)
    );

    @Override
    public void handle(
            int index,
            @NotNull ArchetypeChunk<EntityStore> chunk,
            @NotNull Store<EntityStore> store,
            @NotNull CommandBuffer<EntityStore> commandBuffer,
            @NotNull Damage damage
    ) {
        if (damage.isCancelled()) {
            return;
        }

        ModifierService modifierService = UHC.get().getModifierService();
        float multiplier = 1;

        if (damage.getSource() instanceof Damage.EntitySource entitySource) {
            Ref<EntityStore> sourceRef = entitySource.getRef();
            PlayerRef attacker = sourceRef.isValid() ? commandBuffer.getComponent(sourceRef, PlayerRef.getComponentType()) : null;

            if (attacker != null) {
                multiplier *= Math.max(0, 1 + modifierService.getValue(attacker.getUuid(), UHCStat.DAMAGE));
            }
        }

        PlayerRef victim = chunk.getComponent(index, PlayerRef.getComponentType());

        if (victim != null) {
            multiplier *= Math.max(0, 1 - modifierService.getValue(victim.getUuid(), UHCStat.RESISTANCE));
        }

        if (multiplier != 1) {
            damage.setAmount(damage.getAmount() * multiplier);
        }
    }

    @Override
    public @NotNull Query<EntityStore> getQuery() {
        return Query.any();
    }

    @Override
    public @NotNull Set<Dependency<EntityStore>> getDependencies() {
        return dependencies;
    }
}
