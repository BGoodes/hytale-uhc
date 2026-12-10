package fr.bgoodes.uhc.service.config.impl.option;

import com.hypixel.hytale.codec.Codec;
import org.jetbrains.annotations.NotNull;

public class LongOption extends NumberOption<Long> {

    public LongOption(@NotNull String key, long defaultValue, long min, long max) {
        super(key, Codec.LONG, defaultValue, min, max);
    }
}
