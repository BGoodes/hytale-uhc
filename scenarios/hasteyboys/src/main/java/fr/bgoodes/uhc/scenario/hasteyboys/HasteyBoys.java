package fr.bgoodes.uhc.scenario.hasteyboys;

import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import fr.bgoodes.uhc.service.scenario.UHCScenario;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

public class HasteyBoys extends UHCScenario {

    public static final String SCENARIO_ID = "hasteyboys";

    private final HasteyBoysConfig config = new HasteyBoysConfig();

    public HasteyBoys(JavaPluginInit init) {
        super(init, SCENARIO_ID);
    }

    @Override
    protected void setupScenario() {
        getEntityStoreRegistry().registerSystem(new HasteyBoysSystem(this));
    }

    @Override
    public @NotNull HasteyBoysConfig getConfig() {
        return config;
    }

    @Override
    public @NotNull Set<String> getIncompatibilities() {
        return Set.of();
    }
}
