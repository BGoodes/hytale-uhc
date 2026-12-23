package fr.bgoodes.uhc.mode.lckuhc.phone;

import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.mode.lckuhc.LCKUHC;
import fr.bgoodes.uhc.service.hud.model.UHCHud;
import fr.bgoodes.uhc.util.UHCSoundUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

public class PhoneHud extends UHCHud {

    public static final String HUD_ID = "%s:phone".formatted(LCKUHC.MODE_ID);

    private static final String SPRITE = "#PhoneSprite";
    private static final String SCREEN = "#PhoneScreen";
    private static final String NOTIFICATION_SOUND = "SFX_Phone_Notification";

    private static final int FRAMES_PER_SECOND = 40;
    private static final int UP_FRAME_COUNT = 15;
    private static final int DOWN_FRAME_COUNT = 16;

    private boolean raised;
    private @Nullable ScheduledFuture<?> task;

    public PhoneHud(@NotNull PlayerRef playerRef) {
        super(playerRef, HUD_ID);
    }

    @Override
    protected void build(@NotNull UICommandBuilder ui) {
        ui.append("LCK/Phone/Hud/PhoneHud.ui");
    }

    public synchronized void raise() {
        if (raised) {
            return;
        }

        this.raised = true;
        play("LCK/Phone/Hud/PhoneUp.ui", false);
        UHCSoundUtil.send(getPlayerRef(), NOTIFICATION_SOUND);

        schedule(UP_FRAME_COUNT, () -> play("LCK/Phone/Hud/PhoneIdle.ui", true));
    }

    public synchronized void lower() {
        if (!raised) {
            return;
        }

        this.raised = false;
        play("LCK/Phone/Hud/PhoneDown.ui", false);

        schedule(DOWN_FRAME_COUNT, () -> play(null, false));
    }

    private void schedule(int frameCount, Runnable action) {
        if (task != null) {
            task.cancel(false);
        }

        long delay = frameCount * 1000L / FRAMES_PER_SECOND;
        boolean target = raised;

        this.task = UHC.get().getTaskRegistry().schedule(() -> {
            synchronized (this) {
                if (raised == target) {
                    action.run();
                }
            }
        }, delay, TimeUnit.MILLISECONDS);
    }

    private void play(@Nullable String document, boolean screenVisible) {
        UICommandBuilder ui = new UICommandBuilder();
        ui.set("%s.Visible".formatted(SCREEN), screenVisible);
        ui.clear(SPRITE);

        if (document != null) {
            ui.append(SPRITE, document);
        }

        update(false, ui);
    }
}
