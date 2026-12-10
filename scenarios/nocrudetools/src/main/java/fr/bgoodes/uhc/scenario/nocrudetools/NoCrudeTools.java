package fr.bgoodes.uhc.scenario.nocrudetools;

import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import fr.bgoodes.uhc.service.scenario.UHCScenario;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

public class NoCrudeTools extends UHCScenario {

    public static final String SCENARIO_ID = "nocrudetools";

    private final NoCrudeToolsConfig config = new NoCrudeToolsConfig();

    public NoCrudeTools(JavaPluginInit init) {
        super(init, SCENARIO_ID);
    }

    @Override
    protected void setupScenario() {
        getEntityStoreRegistry().registerSystem(new NoCrudeToolsSystem(this));
    }

    @Override
    public @NotNull NoCrudeToolsConfig getConfig() {
        return config;
    }

    @Override
    public @NotNull Set<String> getIncompatibilities() {
        return Set.of();
    }
}
