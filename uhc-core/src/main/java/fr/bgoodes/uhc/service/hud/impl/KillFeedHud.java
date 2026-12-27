package fr.bgoodes.uhc.service.hud.impl;

import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.ui.Value;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import fr.bgoodes.uhc.service.hud.model.UHCHud;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class KillFeedHud extends UHCHud {

    public static final String HUD_ID = "uhc:killfeed";

    private static final String ROW_DOCUMENT = "Hud/KillFeedRow.ui";

    public static final Value<String> DEATH_ICON = Value.ref(ROW_DOCUMENT, "DeathIcon");
    public static final Value<String> REVIVE_ICON = Value.ref(ROW_DOCUMENT, "ReviveIcon");

    private static final int MAX_ENTRIES = 4;
    private static final int DURATION = 6;

    private final List<Entry> entries = new ArrayList<>();

    public KillFeedHud(@NotNull PlayerRef playerRef) {
        super(playerRef, HUD_ID);
    }

    @Override
    protected void build(@NotNull UICommandBuilder ui) {
        ui.append("Hud/KillFeed.ui");
    }

    public synchronized void add(@NotNull Value<String> icon, @Nullable Message killer, @NotNull Message player) {
        if (entries.size() == MAX_ENTRIES) {
            entries.removeFirst();
        }

        entries.add(new Entry(icon, killer, player, Instant.now().plusSeconds(DURATION)));
        display();
    }

    @Override
    public synchronized void refresh() {
        Instant now = Instant.now();

        if (entries.removeIf(entry -> entry.expiresAt().isBefore(now))) {
            display();
        }
    }

    private void display() {
        UICommandBuilder ui = new UICommandBuilder();
        ui.clear("#KillFeed");

        for (int i = 0; i < entries.size(); i++) {
            Entry entry = entries.get(i);
            String row = "#KillFeed[" + i + "]";

            ui.append("#KillFeed", ROW_DOCUMENT);
            ui.set(row + " #Icon.Background", entry.icon());
            ui.set(row + " #PlayerName.TextSpans", entry.player());
            ui.set(row + " #Killer.Visible", entry.killer() != null);

            if (entry.killer() != null) {
                ui.set(row + " #KillerName.TextSpans", entry.killer());
            }
        }

        update(false, ui);
    }

    private record Entry(Value<String> icon, @Nullable Message killer, Message player, Instant expiresAt) {}
}
