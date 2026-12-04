package fr.bgoodes.uhc.scenario.nocrudetools;

import fr.bgoodes.uhc.service.config.impl.option.EnumOption;
import fr.bgoodes.uhc.service.config.model.ScenarioConfig;

public class NoCrudeToolsConfig extends ScenarioConfig {

    public final EnumOption<ToolTier> tier = add(new EnumOption<>("Tier", ToolTier.class, ToolTier.IRON));
}
