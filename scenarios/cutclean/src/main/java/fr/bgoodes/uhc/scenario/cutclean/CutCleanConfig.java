package fr.bgoodes.uhc.scenario.cutclean;

import fr.bgoodes.uhc.service.config.impl.option.BooleanOption;
import fr.bgoodes.uhc.service.config.model.ScenarioConfig;

public class CutCleanConfig extends ScenarioConfig {

    public final BooleanOption smeltOres = add(new BooleanOption("SmeltOres", true));
    public final BooleanOption smeltSand = add(new BooleanOption("SmeltSand", true));
    public final BooleanOption cookFood = add(new BooleanOption("CookFood", true));
    public final BooleanOption tanHides = add(new BooleanOption("TanHides", true));
}
