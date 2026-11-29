package fr.bgoodes.uhc.scenario.hasteyboys;

import fr.bgoodes.uhc.service.config.impl.option.FloatOption;
import fr.bgoodes.uhc.service.config.model.ScenarioConfig;

public class HasteyBoysConfig extends ScenarioConfig {

    public final FloatOption damageMultiplier = add(new FloatOption("DamageMultiplier", 3f, 1f, 10f));
}
