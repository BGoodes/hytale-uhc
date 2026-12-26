package fr.bgoodes.uhc.service.preset;

import fr.bgoodes.uhc.service.preset.model.IPresetStorage;
import org.jetbrains.annotations.NotNull;

import java.util.regex.Pattern;

public class PresetService {

    private static final Pattern NAME = Pattern.compile("[\\p{L}\\p{N}_-]([\\p{L}\\p{N} _-]{0,30}[\\p{L}\\p{N}_-])?");

    private volatile IPresetStorage storage;

    public PresetService(@NotNull IPresetStorage storage) {
        this.storage = storage;
    }

    public @NotNull IPresetStorage getStorage() {
        return storage;
    }

    public void setStorage(@NotNull IPresetStorage storage) {
        this.storage = storage;
    }

    public boolean isValidName(@NotNull String name) {
        return NAME.matcher(name).matches();
    }
}
