package fr.bgoodes.uhc.listener;

import com.hypixel.hytale.event.EventPriority;
import com.hypixel.hytale.event.EventRegistry;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.event.preset.PresetLoadEvent;
import fr.bgoodes.uhc.service.config.model.Option;
import fr.bgoodes.uhc.service.config.model.UHCConfig;
import fr.bgoodes.uhc.service.flag.impl.UHCFlag;
import fr.bgoodes.uhc.service.scenario.UHCScenario;
import fr.bgoodes.uhc.util.UHCOptionUtil;
import org.bson.BsonDocument;
import org.bson.BsonValue;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public class PresetListener {

    public void register(EventRegistry eventRegistry) {
        eventRegistry.register(EventPriority.FIRST, PresetLoadEvent.class, this::checkPresetLoad);
        eventRegistry.register(EventPriority.LAST, PresetLoadEvent.class, this::applyPresetLoad);
    }

    private void checkPresetLoad(PresetLoadEvent event) {
        if (!UHC.get().getFlagService().isEnabled(UHCFlag.CONFIG)) {
            event.setCancelled(true);
        }
    }

    private void applyPresetLoad(PresetLoadEvent event) {
        if (event.isCancelled()) {
            return;
        }

        // TODO: fix when scenario is always true?
        for (UHCScenario scenario : UHC.get().getScenarioService().getScenarios()) {
            UHCOptionUtil.change(event.getSource(), scenario.getConfig().enabled, false);
        }

        int refused = 0;

        for (Map.Entry<String, UHCConfig> entry : UHC.get().getConfigService().getConfigs().entrySet()) {
            if (!(event.getPreset().get(entry.getKey()) instanceof BsonDocument values)) {
                continue;
            }

            for (Option<?> option : entry.getValue().getOptions()) {
                BsonValue value = values.get(option.getKey());

                if (value != null && !load(event.getSource(), option, value)) {
                    refused++;
                }
            }
        }

        event.setRefused(refused);
    }

    private <T> boolean load(@Nullable PlayerRef source, Option<T> option, BsonValue bson) {
        T value = option.read(bson);
        return value != null && UHCOptionUtil.change(source, option, value);
    }
}
