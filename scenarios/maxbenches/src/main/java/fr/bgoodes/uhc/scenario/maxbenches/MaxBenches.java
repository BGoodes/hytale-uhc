package fr.bgoodes.uhc.scenario.maxbenches;

import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import fr.bgoodes.uhc.service.scenario.UHCScenario;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

public class MaxBenches extends UHCScenario {

    public static final String SCENARIO_ID = "maxbenches";

    private final MaxBenchesConfig config = new MaxBenchesConfig();

    public MaxBenches(JavaPluginInit init) {
        super(init, SCENARIO_ID);
    }

    @Override
    protected void setupScenario() {
        getChunkStoreRegistry().registerSystem(new MaxBenchesSystem(this));
    }

    @Override
    public @NotNull MaxBenchesConfig getConfig() {
        return config;
    }

    @Override
    public @NotNull Set<String> getIncompatibilities() {
        return Set.of();
    }
}
