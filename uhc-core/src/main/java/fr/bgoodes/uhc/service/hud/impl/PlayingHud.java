package fr.bgoodes.uhc.service.hud.impl;

import com.hypixel.hytale.server.core.ui.Value;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.service.PlayerService;
import fr.bgoodes.uhc.service.border.WorldBorderService;
import fr.bgoodes.uhc.service.hud.model.UHCHud;
import fr.bgoodes.uhc.service.state.model.IGameState;
import fr.bgoodes.uhc.service.state.impl.PlayingState;
import fr.bgoodes.uhc.service.state.impl.PlayingState.Countdown;
import fr.bgoodes.uhc.util.UHCMessageUtil;
import fr.bgoodes.uhc.util.UHCTeamUtil;
import fr.bgoodes.uhc.util.UHCTimeUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class PlayingHud extends UHCHud {

    public static final String DOCUMENT = "Hud/Game.ui";

    public static final Value<String> INVINCIBILITY_ICON = Value.ref(DOCUMENT, "InvincibilityIcon");
    public static final Value<String> INVINCIBILITY_COLOR = Value.ref(DOCUMENT, "InvincibilityColor");
    public static final Value<String> PVP_ICON = Value.ref(DOCUMENT, "PvpIcon");
    public static final Value<String> PVP_COLOR = Value.ref(DOCUMENT, "PvpColor");
    public static final Value<String> BORDER_ICON = Value.ref(DOCUMENT, "BorderIcon");
    public static final Value<String> BORDER_COLOR = Value.ref(DOCUMENT, "BorderColor");

    private static final String KILLS_ICON = "Icons/ItemCategories/Items-Weapons.png";
    private static final String PLAYERS_ICON = "Icons/players.png";
    private static final String TEAMS_ICON = "Icons/teams.png";
    private static final String TIME_ICON = "Icons/timer.png";

    private final PlayingState state;

    public PlayingHud(@NotNull PlayerRef playerRef, @NotNull PlayingState state) {
        super(playerRef, IGameState.HUD_KEY);
        this.state = state;
    }

    @Override
    protected void build(@NotNull UICommandBuilder ui) {
        ui.append(DOCUMENT);
        ui.set("#KillsIcon.AssetPath", KILLS_ICON);
        ui.set("#PlayersIcon.AssetPath", PLAYERS_ICON);
        ui.set("#TeamsIcon.AssetPath", TEAMS_ICON);
        ui.set("#TimeIcon.AssetPath", TIME_ICON);
        ui.set("#EventRow.Visible", false);
    }

    @Override
    public void refresh() {
        UICommandBuilder ui = new UICommandBuilder();

        refreshStats(ui);
        refreshEvent(ui);

        update(false, ui);
    }

    private void refreshStats(UICommandBuilder ui) {
        PlayerService playerService = UHC.get().getPlayerService();

        ui.set("#KillsCount.Text", String.valueOf(playerService.getKills(getPlayerRef().getUuid())));
        ui.set("#PlayersCount.Text", String.valueOf(playerService.getParticipants().size()));
        ui.set("#TeamsStat.Visible", !UHCTeamUtil.isSolo());
        ui.set("#TeamsCount.Text", String.valueOf(UHC.get().getTeamService().getAliveTeams().size()));
    }

    private void refreshEvent(UICommandBuilder ui) {
        int time = state.getTime();
        WorldBorderService border = UHC.get().getWorldBorderService();
        Countdown next = findNextCountdown(time);

        ui.set("#TimeCount.Text", UHCTimeUtil.formatDuration(time));
        ui.set("#EventRow.Visible", next != null || border.isMoving());

        if (next != null) {
            setEvent(ui, next.icon(), next.color(), next.key(), UHCTimeUtil.formatDuration(next.time() - time));
        } else if (border.isMoving()) {
            setEvent(ui, BORDER_ICON, BORDER_COLOR, "uhc.hud.border",
                    "%d > %d".formatted(Math.round(border.getRadius()), Math.round(border.getTargetRadius())));
        }
    }

    private void setEvent(UICommandBuilder ui, Value<String> icon, Value<String> color, String key, String value) {
        ui.set("#EventIcon.Background", icon);
        ui.set("#EventLabel.TextSpans", UHCMessageUtil.tr(key));
        ui.set("#EventLabel.Style.TextColor", color);
        ui.set("#EventTime.Text", value);
        ui.set("#EventTime.Style.TextColor", color);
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
