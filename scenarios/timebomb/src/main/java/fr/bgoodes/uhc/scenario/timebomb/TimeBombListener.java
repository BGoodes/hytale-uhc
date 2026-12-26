package fr.bgoodes.uhc.scenario.timebomb;

import com.hypixel.hytale.component.AddReason;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.component.Holder;
import com.hypixel.hytale.event.EventPriority;
import com.hypixel.hytale.event.EventRegistry;
import com.hypixel.hytale.math.util.MathUtil;
import com.hypixel.hytale.math.vector.Rotation3f;
import com.hypixel.hytale.server.core.asset.type.model.config.Model;
import com.hypixel.hytale.server.core.asset.type.model.config.ModelAsset;
import com.hypixel.hytale.server.core.entity.UUIDComponent;
import com.hypixel.hytale.server.core.entity.nameplate.Nameplate;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.modules.entity.component.Intangible;
import com.hypixel.hytale.server.core.modules.entity.component.PersistentModel;
import com.hypixel.hytale.server.core.modules.entity.component.PropComponent;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import fr.bgoodes.uhc.event.participant.ParticipantDeathEvent;
import fr.bgoodes.uhc.util.UHCInventoryUtil;
import org.joml.Vector3d;
import org.joml.Vector3i;

import java.util.List;
import java.util.logging.Level;

class TimeBombListener {

    private static final String BOMB_MODEL = "Invisible_Projectile";

    private final TimeBomb scenario;
    private final ComponentType<EntityStore, TimeBombComponent> componentType;

    TimeBombListener(TimeBomb scenario, ComponentType<EntityStore, TimeBombComponent> componentType) {
        this.scenario = scenario;
        this.componentType = componentType;
    }

    void register(EventRegistry eventRegistry) {
        eventRegistry.register(EventPriority.LATE, ParticipantDeathEvent.class, this::onDeath);
    }

    private void onDeath(ParticipantDeathEvent event) {
        if (event.isCancelled() || !scenario.isEnabled()) {
            return;
        }

        World world = event.getWorld();
        Vector3d position = event.getPosition();
        List<ItemStack> items = List.copyOf(event.getItems());

        event.getItems().clear();

        world.getChunkStore()
                .getChunkSectionReferenceAtBlockAsync(MathUtil.floor(position.x), MathUtil.floor(position.y), MathUtil.floor(position.z))
                .thenRunAsync(() -> spawn(world, position, items), world)
                .exceptionally(error -> {
                    scenario.getLogger().at(Level.SEVERE).withCause(error).log("Failed to spawn the time bomb");
                    return null;
                });
    }

    private void spawn(World world, Vector3d position, List<ItemStack> items) {
        Vector3i chest = TimeBombChestUtil.place(world, position);

        if (chest == null) {
            UHCInventoryUtil.dropItems(world, items, position);
            return;
        }

        UHCInventoryUtil.dropItems(world, TimeBombChestUtil.fill(world, chest, items), position);
        world.getEntityStore().getStore().addEntity(createBomb(chest), AddReason.SPAWN);
    }

    private Holder<EntityStore> createBomb(Vector3i chest) {
        Model model = Model.createUnitScaleModel(ModelAsset.getAssetMap().getAsset(BOMB_MODEL));
        TimeBombComponent bomb = new TimeBombComponent(chest, scenario.getConfig().duration.get());
        Vector3d position = new Vector3d(chest.x + 0.5, chest.y + 1.2, chest.z + 0.5);

        Holder<EntityStore> holder = EntityStore.REGISTRY.newHolder();
        holder.addComponent(TransformComponent.getComponentType(), new TransformComponent(position, new Rotation3f()));
        holder.addComponent(PersistentModel.getComponentType(), new PersistentModel(model.toReference()));
        holder.addComponent(PropComponent.getComponentType(), PropComponent.get());
        holder.addComponent(Nameplate.getComponentType(), new Nameplate(bomb.getText()));
        holder.addComponent(componentType, bomb);
        holder.ensureComponent(UUIDComponent.getComponentType());
        holder.ensureComponent(Intangible.getComponentType());

        return holder;
    }
}
