package fr.bgoodes.uhc.service.config.impl.option;

import com.hypixel.hytale.codec.codecs.EnumCodec;
import fr.bgoodes.uhc.service.config.model.Option;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class EnumOption<E extends Enum<E>> extends Option<E> {

    private final Class<E> type;

    public EnumOption(@NotNull String key, @NotNull Class<E> type, @NotNull E defaultValue) {
        super(key, new EnumCodec<>(type), defaultValue);
        this.type = type;
    }

    public @NotNull E[] getValues() {
        return type.getEnumConstants();
    }

    public @Nullable E parse(@NotNull String name) {
        for (E value : getValues()) {
            if (value.name().equals(name)) {
                return value;
            }
        }

        return null;
    }
}
