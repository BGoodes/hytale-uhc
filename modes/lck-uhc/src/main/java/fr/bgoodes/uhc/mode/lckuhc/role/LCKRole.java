package fr.bgoodes.uhc.mode.lckuhc.role;

import com.hypixel.hytale.server.core.Message;
import fr.bgoodes.uhc.mode.lckuhc.LCKUHC;
import fr.bgoodes.uhc.util.UHCMessageUtil;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public abstract class LCKRole {

    private final String id;

    protected LCKRole(@NotNull String id) {
        this.id = id;
    }

    public final @NotNull String getId() {
        return id;
    }

    public void onAssigned(@NotNull UUID uuid) {}

    public final @NotNull Message getDisplayName() {
        return UHCMessageUtil.tr("%s.role.%s.name".formatted(LCKUHC.MODE_ID, id));
    }

    public final @NotNull Message getDescription() {
        return UHCMessageUtil.tr("%s.role.%s.description".formatted(LCKUHC.MODE_ID, id));
    }
}
