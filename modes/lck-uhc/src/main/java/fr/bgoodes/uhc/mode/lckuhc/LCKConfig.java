package fr.bgoodes.uhc.mode.lckuhc;

import fr.bgoodes.uhc.service.config.impl.option.IntOption;
import fr.bgoodes.uhc.service.config.model.UHCConfig;

public class LCKConfig extends UHCConfig {

    public final IntOption internTime = add(new IntOption("InternTime", 3600, 0, 7200));
}
