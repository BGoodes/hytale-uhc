package fr.bgoodes.uhc.scenario.flowerpower;

import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import fr.bgoodes.uhc.service.scenario.UHCScenario;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

public class FlowerPower extends UHCScenario {

    public static final String SCENARIO_ID = "flowerpower";

    private final FlowerPowerConfig config = new FlowerPowerConfig();

    public FlowerPower(JavaPluginInit init) {
        super(init, SCENARIO_ID);
    }

    @Override
    protected void start() {
        getEntityStoreRegistry().registerSystem(new FlowerPowerSystem(this, new FlowerPowerItems()));
    }

    @Override
    public @NotNull FlowerPowerConfig getConfig() {
        return config;
    }

    @Override
    public @NotNull Set<String> getIncompatibilities() {
        return Set.of();
    }
}
