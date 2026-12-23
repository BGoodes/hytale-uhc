package fr.bgoodes.uhc.service.hud.impl;

import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import fr.bgoodes.uhc.service.hud.model.Title;
import fr.bgoodes.uhc.service.hud.model.UHCHud;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayDeque;
import java.util.Queue;

public class TitleHud extends UHCHud {

    public static final String HUD_ID = "uhc:title";
    private static final int Z_ORDER = 10;

    private final Queue<Title> queue = new ArrayDeque<>();

    private int remaining;
    private boolean justShown;

    public TitleHud(@NotNull PlayerRef playerRef) {
        super(playerRef, HUD_ID, Z_ORDER);
    }

    @Override
    protected void build(@NotNull UICommandBuilder ui) {
        ui.append("Hud/Title.ui");
        ui.set("#TitleRoot.Visible", false);
    }

    public synchronized void show(@NotNull Title title) {
        if (remaining > 0) {
            queue.add(title);
            return;
        }

        display(title);
        this.justShown = true;
    }

    @Override
    public synchronized void refresh() {
        if (justShown) {
            this.justShown = false;
            return;
        }

        if (remaining > 1) {
            this.remaining--;
            return;
        }

        boolean visible = remaining == 1;
        Title title = queue.poll();
        this.remaining = 0;

        if (title != null) {
            display(title);
        } else if (visible) {
            hide();
        }
    }

    private void display(Title title) {
        UICommandBuilder ui = new UICommandBuilder();
        Message secondary = title.secondary();

        ui.set("#TitleRoot.Visible", true);
        ui.set("#PrimaryLabel.TextSpans", title.primary());
        ui.set("#SecondaryLabel.Visible", secondary != null);

        if (secondary != null) {
            ui.set("#SecondaryLabel.TextSpans", secondary);
        }

        update(false, ui);

        this.remaining = Math.max(title.duration(), 1);
    }

    private void hide() {
        UICommandBuilder ui = new UICommandBuilder();
        ui.set("#TitleRoot.Visible", false);
        update(false, ui);
    }
}
