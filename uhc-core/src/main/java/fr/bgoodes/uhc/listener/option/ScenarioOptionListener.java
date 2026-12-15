package fr.bgoodes.uhc.listener.option;

import com.hypixel.hytale.event.EventPriority;
import com.hypixel.hytale.event.EventRegistry;
import com.hypixel.hytale.server.core.HytaleServer;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.event.option.OptionChangeEvent;
import fr.bgoodes.uhc.event.option.OptionChangedEvent;
import fr.bgoodes.uhc.event.scenario.ScenarioToggledEvent;
import fr.bgoodes.uhc.service.config.model.Option;
import fr.bgoodes.uhc.service.scenario.UHCScenario;
import org.jetbrains.annotations.Nullable;

public class ScenarioOptionListener {

    public void register(EventRegistry eventRegistry) {
        eventRegistry.register(EventPriority.FIRST, OptionChangeEvent.class, this::checkOptionChange);
        eventRegistry.register(OptionChangedEvent.class, this::onOptionChanged);
    }

    private void checkOptionChange(OptionChangeEvent event) {
        UHCScenario scenario = findScenario(event.getOption());

        if (scenario != null
                && Boolean.TRUE.equals(event.getNewValue())
                && UHC.get().getScenarioService().findConflict(scenario) != null) {
            event.setCancelled(true);
        }
    }

    private void onOptionChanged(OptionChangedEvent event) {
        UHCScenario scenario = findScenario(event.getOption());

        if (scenario == null || event.getOldValue().equals(scenario.isEnabled())) {
            return;
        }

        HytaleServer.get().getEventBus()
                .dispatchFor(ScenarioToggledEvent.class)
                .dispatch(new ScenarioToggledEvent(event.getSource(), scenario, scenario.isEnabled()));
    }

    private static @Nullable UHCScenario findScenario(Option<?> option) {
        for (UHCScenario scenario : UHC.get().getScenarioService().getScenarios()) {
            if (scenario.getConfig().enabled == option) {
                return scenario;
            }
        }

        return null;
    }
}
