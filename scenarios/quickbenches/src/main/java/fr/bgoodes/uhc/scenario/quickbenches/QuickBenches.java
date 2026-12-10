package fr.bgoodes.uhc.scenario.quickbenches;

import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import fr.bgoodes.uhc.service.scenario.UHCScenario;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

public class QuickBenches extends UHCScenario {

    public static final String SCENARIO_ID = "quickbenches";

    private final QuickBenchesConfig config = new QuickBenchesConfig();

    public QuickBenches(JavaPluginInit init) {
        super(init, SCENARIO_ID);
    }

    @Override
    protected void setupScenario() {
        getChunkStoreRegistry().registerSystem(new QuickBenchesSystem(this));
    }

    @Override
    public @NotNull QuickBenchesConfig getConfig() {
        return config;
    }

    @Override
    public @NotNull Set<String> getIncompatibilities() {
        return Set.of();
    }
}
