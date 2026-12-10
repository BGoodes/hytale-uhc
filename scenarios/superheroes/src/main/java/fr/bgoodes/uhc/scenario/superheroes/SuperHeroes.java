package fr.bgoodes.uhc.scenario.superheroes;

import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import fr.bgoodes.uhc.service.scenario.UHCScenario;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

public class SuperHeroes extends UHCScenario {

    public static final String SCENARIO_ID = "superheroes";

    private final SuperHeroesConfig config = new SuperHeroesConfig();

    public SuperHeroes(JavaPluginInit init) {
        super(init, SCENARIO_ID);
    }

    @Override
    protected void setupScenario() {
        new SuperHeroesListener(this).register(getEventRegistry());
    }

    @Override
    public @NotNull SuperHeroesConfig getConfig() {
        return config;
    }

    @Override
    public @NotNull Set<String> getIncompatibilities() {
        return Set.of();
    }
}
