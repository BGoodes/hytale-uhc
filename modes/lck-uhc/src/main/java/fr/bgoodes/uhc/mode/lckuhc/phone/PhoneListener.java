package fr.bgoodes.uhc.mode.lckuhc.phone;

import com.hypixel.hytale.event.EventPriority;
import com.hypixel.hytale.event.EventRegistry;
import fr.bgoodes.uhc.event.ClockEvent;
import org.jetbrains.annotations.NotNull;

public class PhoneListener {

    public void register(@NotNull EventRegistry eventRegistry) {
        eventRegistry.register(EventPriority.LAST, ClockEvent.class, _ -> PhonePage.refreshAll());
    }
}
