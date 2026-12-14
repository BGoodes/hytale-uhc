package fr.bgoodes.uhc.service.hud.impl;

import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import fr.bgoodes.uhc.service.hud.model.UHCHud;
import fr.bgoodes.uhc.service.state.model.IGameState;
import fr.bgoodes.uhc.service.state.impl.PlayingState;
import fr.bgoodes.uhc.service.state.impl.PlayingState.Countdown;
import fr.bgoodes.uhc.util.UHCMessageUtil;
import fr.bgoodes.uhc.util.UHCTimeUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class PlayingHud extends UHCHud {

    private final PlayingState state;

    public PlayingHud(@NotNull PlayerRef playerRef, @NotNull PlayingState state) {
        super(playerRef, IGameState.HUD_KEY);
        this.state = state;
    }

    @Override
    protected void build(@NotNull UICommandBuilder ui) {
        ui.append("Hud/Game.ui");
        ui.set("#NextEventLabel.Visible", false);
    }

    @Override
    public void refresh() {
        int time = state.getTime();
        Countdown next = findNextCountdown(time);
        UICommandBuilder ui = new UICommandBuilder();

        ui.set("#TimeLabel.Text", UHCTimeUtil.formatDuration(time));
        ui.set("#NextEventLabel.Visible", next != null);

        if (next != null) {
            ui.set("#NextEventLabel.TextSpans", UHCMessageUtil.tr(next.key())
                    .param("time", UHCTimeUtil.formatDuration(next.time() - time)));
        }

        update(false, ui);
    }

    private @Nullable Countdown findNextCountdown(int time) {
        Countdown next = null;

        for (Countdown countdown : state.getCountdowns()) {
            if (countdown.time() > time && (next == null || countdown.time() < next.time())) {
                next = countdown;
            }
        }

        return next;
    }
}
