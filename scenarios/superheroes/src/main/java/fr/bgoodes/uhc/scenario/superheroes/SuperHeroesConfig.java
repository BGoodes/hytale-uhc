package fr.bgoodes.uhc.scenario.superheroes;

import fr.bgoodes.uhc.service.config.impl.option.BooleanOption;
import fr.bgoodes.uhc.service.config.model.ScenarioConfig;
import org.jetbrains.annotations.NotNull;

import java.util.EnumMap;
import java.util.Map;

public class SuperHeroesConfig extends ScenarioConfig {

    private final Map<HeroPower, BooleanOption> powers = new EnumMap<>(HeroPower.class);

    public SuperHeroesConfig() {
        for (HeroPower power : HeroPower.values()) {
            powers.put(power, add(new BooleanOption(power.getKey(), true)));
        }
    }

    public boolean isEnabled(@NotNull HeroPower power) {
        return powers.get(power).get();
    }
}
