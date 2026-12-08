package fr.bgoodes.uhc.service.modifier;

import fr.bgoodes.uhc.service.modifier.model.IStat;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ModifierService {

    private final Map<UUID, Map<IStat, Map<String, Float>>> modifiers = new HashMap<>();

    public synchronized float getValue(@NotNull UUID uuid, @NotNull IStat stat) {
        Map<String, Float> sources = getSources(uuid, stat);
        float total = 0;

        for (float value : sources.values()) {
            total += value;
        }

        return total;
    }

    public synchronized float getValue(@NotNull UUID uuid, @NotNull IStat stat, @NotNull String source) {
        return getSources(uuid, stat).getOrDefault(source, 0f);
    }

    public synchronized void setValue(@NotNull UUID uuid, @NotNull IStat stat, @NotNull String source, float value) {
        modifiers.computeIfAbsent(uuid, _ -> new HashMap<>())
                .computeIfAbsent(stat, _ -> new HashMap<>())
                .put(source, value);
    }

    public synchronized void removeValue(@NotNull UUID uuid, @NotNull IStat stat, @NotNull String source) {
        Map<String, Float> sources = modifiers.getOrDefault(uuid, Map.of()).get(stat);

        if (sources != null) {
            sources.remove(source);
        }
    }

    public synchronized void clear(@NotNull UUID uuid) {
        modifiers.remove(uuid);
    }

    private Map<String, Float> getSources(UUID uuid, IStat stat) {
        return modifiers.getOrDefault(uuid, Map.of()).getOrDefault(stat, Map.of());
    }
}
