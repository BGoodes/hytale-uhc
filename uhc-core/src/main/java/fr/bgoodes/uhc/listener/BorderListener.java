package fr.bgoodes.uhc.listener;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.event.EventPriority;
import com.hypixel.hytale.event.EventRegistry;
import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.modules.entity.damage.Damage;
import com.hypixel.hytale.server.core.modules.entity.damage.DamageCause;
import com.hypixel.hytale.server.core.modules.entity.damage.DamageSystems;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.event.ClockEvent;
import fr.bgoodes.uhc.event.game.BorderShrinkEvent;
import fr.bgoodes.uhc.event.game.BorderShrunkEvent;
import fr.bgoodes.uhc.event.option.OptionChangeEvent;
import fr.bgoodes.uhc.service.border.WorldBorderService;
import fr.bgoodes.uhc.service.config.impl.game.BorderPhase;
import fr.bgoodes.uhc.service.config.impl.game.GameConfig;
import fr.bgoodes.uhc.util.UHCMessageUtil;

import java.util.concurrent.TimeUnit;

public class BorderListener {

    private static final String DAMAGE_SOURCE = "World Border";
    private static final String DAMAGE_CAUSE = "OutOfWorld"; // TODO: create a custom damage cause

    private static final int UPDATE_INTERVAL = 200;

    public void register(EventRegistry eventRegistry) {
        eventRegistry.register(EventPriority.FIRST, OptionChangeEvent.class, this::checkOptionChange);
        eventRegistry.register(EventPriority.LAST, BorderShrinkEvent.class, this::applyBorderShrink);
        eventRegistry.register(EventPriority.LAST, BorderShrunkEvent.class, this::applyBorderShrunk);
        eventRegistry.register(ClockEvent.class, _ -> onClock());

        UHC.get().getTaskRegistry().scheduleAtFixedRate(this::update, UPDATE_INTERVAL, UPDATE_INTERVAL, TimeUnit.MILLISECONDS);
    }

    private void checkOptionChange(OptionChangeEvent event) {
        if (event.isCancelled()) {
            return;
        }

        GameConfig config = UHC.get().getGameConfig();
        int startRadius = config.borderStartRadius.get();
        BorderPhase[] phases = config.borderPhases.get();

        if (event.getOption() == config.borderStartRadius && event.getNewValue() instanceof Integer radius) {
            startRadius = radius;
        } else if (event.getOption() == config.borderPhases && event.getNewValue() instanceof BorderPhase[] newPhases) {
            phases = newPhases;
        } else {
            return;
        }

        if (phases.length > 0 && phases[0].radius() >= startRadius) {
            event.setCancelled(true);
        }
    }

    private void applyBorderShrink(BorderShrinkEvent event) {
        UHC.get().getWorldBorderService().shrinkTo(event.getTargetRadius(), event.getSpeed());
        UHCMessageUtil.announce(event);
    }

    private void applyBorderShrunk(BorderShrunkEvent event) {
        UHCMessageUtil.announce(event);
    }

    private void onClock() {
        WorldBorderService border = UHC.get().getWorldBorderService();

        if (Double.isInfinite(border.getRadius())) {
            return;
        }

        World world = UHC.get().getWorldService().getGameWorld();
        world.execute(() -> damagePlayers(world, border));
    }

    private void update() {
        try {
            WorldBorderService border = UHC.get().getWorldBorderService();

            if (Double.isInfinite(border.getRadius())) {
                return;
            }

            if (border.update(UPDATE_INTERVAL / 1000.0)) {
                HytaleServer.get().getEventBus()
                        .dispatchFor(BorderShrunkEvent.class)
                        .dispatch(new BorderShrunkEvent(border.getRadius()));
            }

            World world = UHC.get().getWorldService().getGameWorld();
            world.execute(() -> border.getDisplay().display(world, border.getRadius(), border.isMoving()));
        } catch (Exception e) {
            UHC.LOGGER.atSevere().withCause(e).log("Failed to update the world border.");
        }
    }

    private void damagePlayers(World world, WorldBorderService border) {
        for (PlayerRef playerRef : world.getPlayerRefs()) {
            Ref<EntityStore> ref = playerRef.getReference();

            if (ref == null || !ref.isValid() || !UHC.get().getPlayerService().isParticipant(playerRef.getUuid())) {
                continue;
            }

            Store<EntityStore> store = ref.getStore();
            TransformComponent transform = store.getComponent(ref, TransformComponent.getComponentType());

            if (transform == null || !border.isOutside(transform.getPosition())) {
                continue;
            }

            Damage damage = new Damage(
                    new Damage.EnvironmentSource(DAMAGE_SOURCE),
                    DamageCause.getAssetMap().getIndex(DAMAGE_CAUSE),
                    UHC.get().getGameConfig().borderDamage.get()
            );

            DamageSystems.executeDamage(ref, store, damage);
        }
    }
}
