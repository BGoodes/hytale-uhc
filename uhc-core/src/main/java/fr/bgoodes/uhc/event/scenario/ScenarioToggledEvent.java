package fr.bgoodes.uhc.event.scenario;

import com.hypixel.hytale.event.IEvent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import fr.bgoodes.uhc.service.scenario.UHCScenario;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ScenarioToggledEvent implements IEvent<Void> {

    private final @Nullable PlayerRef source;
    private final UHCScenario scenario;
    private final boolean enabled;

    public ScenarioToggledEvent(@Nullable PlayerRef source, @NotNull UHCScenario scenario, boolean enabled) {
        this.source = source;
        this.scenario = scenario;
        this.enabled = enabled;
    }

    public @Nullable PlayerRef getSource() {
        return source;
    }

    public @NotNull UHCScenario getScenario() {
        return scenario;
    }

    public boolean isEnabled() {
        return enabled;
    }
}
