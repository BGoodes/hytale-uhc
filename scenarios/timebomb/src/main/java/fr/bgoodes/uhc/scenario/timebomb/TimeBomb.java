package fr.bgoodes.uhc.scenario.timebomb;

import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import fr.bgoodes.uhc.service.scenario.UHCScenario;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

public class TimeBomb extends UHCScenario {

    public static final String SCENARIO_ID = "timebomb";

    private final TimeBombConfig config = new TimeBombConfig();

    public TimeBomb(JavaPluginInit init) {
        super(init, SCENARIO_ID);
    }

    @Override
    protected void setupScenario() {
        ComponentType<EntityStore, TimeBombComponent> componentType = getEntityStoreRegistry()
                .registerComponent(TimeBombComponent.class, "UHCTimeBomb", TimeBombComponent.CODEC);

        getEntityStoreRegistry().registerSystem(new TimeBombSystem(this, componentType));
        new TimeBombListener(this, componentType).register(getEventRegistry());
    }

    @Override
    public @NotNull TimeBombConfig getConfig() {
        return config;
    }

    @Override
    public @NotNull Set<String> getIncompatibilities() {
        return Set.of();
    }
}
