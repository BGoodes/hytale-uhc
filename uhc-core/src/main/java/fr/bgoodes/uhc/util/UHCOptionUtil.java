package fr.bgoodes.uhc.util;

import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import fr.bgoodes.uhc.event.option.OptionChangeEvent;
import fr.bgoodes.uhc.service.config.model.Option;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public class UHCOptionUtil {

    private UHCOptionUtil() {}

    public static <T> boolean change(@Nullable PlayerRef source, @NotNull Option<T> option, @NotNull T value) {
        return change(new OptionChangeEvent(source, option, value));
    }

    public static boolean change(@NotNull OptionChangeEvent event) {
        if (Objects.deepEquals(event.getOption().get(), event.getNewValue())) {
            return true;
        }

        return !HytaleServer.get().getEventBus()
                .dispatchFor(OptionChangeEvent.class)
                .dispatch(event)
                .isCancelled();
    }
}
