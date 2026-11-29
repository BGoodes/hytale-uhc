package fr.bgoodes.uhc.scenario.timebomb;

import fr.bgoodes.uhc.service.config.impl.option.IntOption;
import fr.bgoodes.uhc.service.config.model.ScenarioConfig;

public class TimeBombConfig extends ScenarioConfig {

    public final IntOption duration = add(new IntOption("Duration", 30, 1, 600));
    public final IntOption explosionRadius = add(new IntOption("ExplosionRadius", 6, 1, 15));
}
