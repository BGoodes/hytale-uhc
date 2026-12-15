package fr.bgoodes.uhc.service.scenario;

import com.hypixel.hytale.server.core.Message;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.UHCMode;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ScenarioService {

    private final Map<String, UHCScenario> scenarios = new LinkedHashMap<>();

    public synchronized void register(@NotNull UHCScenario scenario) {
        if (scenarios.putIfAbsent(scenario.getId(), scenario) != null) {
            throw new IllegalStateException("Scenario already registered: %s".formatted(scenario.getId()));
        }
    }

    public synchronized @Nullable UHCScenario getScenario(@NotNull String id) {
        return scenarios.get(id);
    }

    public synchronized @NotNull List<UHCScenario> getScenarios() {
        return List.copyOf(scenarios.values());
    }

    public synchronized @NotNull List<UHCScenario> getEnabledScenarios() {
        return scenarios.values().stream().filter(UHCScenario::isEnabled).toList();
    }

    public synchronized @Nullable Message findConflict(@NotNull UHCScenario scenario) {
        UHCMode mode = UHC.get().getMode();

        if (mode != null && conflicts(scenario, mode.getId(), mode.getIncompatibilities())) {
            return mode.getDisplayName();
        }

        for (UHCScenario other : getEnabledScenarios()) {
            if (other != scenario && conflicts(scenario, other.getId(), other.getIncompatibilities())) {
                return other.getDisplayName();
            }
        }

        return null;
    }

    public synchronized void disableConflicts() {
        for (UHCScenario scenario : scenarios.values()) {
            if (scenario.isEnabled() && findConflict(scenario) != null) {
                scenario.getConfig().enabled.set(false);
                UHC.LOGGER.atWarning().log("Scenario %s disabled: conflict.", scenario.getId());
            }
        }
    }

    private static boolean conflicts(UHCScenario scenario, String otherId, Set<String> otherIncompatibilities) {
        return scenario.getIncompatibilities().contains(otherId) || otherIncompatibilities.contains(scenario.getId());
    }
}
