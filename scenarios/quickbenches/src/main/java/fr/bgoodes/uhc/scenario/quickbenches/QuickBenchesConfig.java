package fr.bgoodes.uhc.scenario.quickbenches;

import fr.bgoodes.uhc.service.config.impl.option.FloatOption;
import fr.bgoodes.uhc.service.config.model.ScenarioConfig;

public class QuickBenchesConfig extends ScenarioConfig {

    public final FloatOption speedMultiplier = add(new FloatOption("SpeedMultiplier", 3f, 1f, 100f));
}
