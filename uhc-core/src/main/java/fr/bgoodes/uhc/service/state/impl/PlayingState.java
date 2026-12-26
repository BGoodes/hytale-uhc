package fr.bgoodes.uhc.service.state.impl;

import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.event.IEventBus;
import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.modules.time.WorldTimeResource;
import com.hypixel.hytale.server.core.ui.Value;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.event.game.BorderShrinkEvent;
import fr.bgoodes.uhc.event.game.GameStartedEvent;
import fr.bgoodes.uhc.event.game.InvincibilityEndEvent;
import fr.bgoodes.uhc.event.game.PvpEnableEvent;
import fr.bgoodes.uhc.service.config.impl.game.BorderPhase;
import fr.bgoodes.uhc.service.config.impl.game.GameConfig;
import fr.bgoodes.uhc.service.flag.impl.UHCFlag;
import fr.bgoodes.uhc.service.hud.impl.PlayingHud;
import fr.bgoodes.uhc.service.hud.model.UHCHud;
import fr.bgoodes.uhc.service.state.model.IGameState;
import fr.bgoodes.uhc.util.UHCTimeUtil;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class PlayingState implements IGameState {

    public static final String STATE_ID = "playing";

    private volatile boolean ready = false;
    private int time;

    @Override
    public void start() {
        this.ready = false;
        this.time = 0;

        World world = UHC.get().getWorldService().getGameWorld();

        world.execute(() -> {
            onStarted(world);
            dispatchTimedEvents();

            this.ready = true;
        });
    }

    @Override
    public void onClock() {
        if (!ready) {
            return;
        }

        time++;
        dispatchTimedEvents();
    }

    public int getTime() {
        return time;
    }

    public @NotNull List<Countdown> getCountdowns() {
        GameConfig config = UHC.get().getGameConfig();
        List<Countdown> countdowns = new ArrayList<>();

        countdowns.add(new Countdown(config.invincibilityTime.get(), "uhc.hud.countdown.invincibility", PlayingHud.INVINCIBILITY_ICON, PlayingHud.INVINCIBILITY_COLOR));
        countdowns.add(new Countdown(config.pvpTime.get(), "uhc.hud.countdown.pvp", PlayingHud.PVP_ICON, PlayingHud.PVP_COLOR));

        for (BorderPhase phase : config.borderPhases.get()) {
            countdowns.add(new Countdown(phase.time(), "uhc.hud.countdown.border", PlayingHud.BORDER_ICON, PlayingHud.BORDER_COLOR));
        }

        return countdowns;
    }

    @Override
    public @Nullable UHCHud createHud(@NotNull PlayerRef playerRef) {
        return new PlayingHud(playerRef, this);
    }

    protected void onStarted(@NotNull World world) {
        for (World gameWorld : UHC.get().getWorldService().getGameWorlds()) {
            gameWorld.execute(() -> {
                Store<EntityStore> store = gameWorld.getEntityStore().getStore();
                store.getResource(WorldTimeResource.getResourceType()).setDayTime(UHCTimeUtil.SUNRISE, gameWorld, store);
            });
        }

        UHC.get().getFlagService().setEnabled(UHCFlag.BUILD, true);
        UHC.get().getFlagService().setEnabled(UHCFlag.CHECK_VICTORY, true);

        HytaleServer.get().getEventBus()
                .dispatchFor(GameStartedEvent.class)
                .dispatch(new GameStartedEvent());
    }

    protected void dispatchTimedEvents() {
        GameConfig config = UHC.get().getGameConfig();
        IEventBus eventBus = HytaleServer.get().getEventBus();

        if (time == config.invincibilityTime.get()) {
            eventBus.dispatchFor(InvincibilityEndEvent.class).dispatch(new InvincibilityEndEvent());
        }

        if (time == config.pvpTime.get()) {
            eventBus.dispatchFor(PvpEnableEvent.class).dispatch(new PvpEnableEvent());
        }

        for (BorderPhase phase : config.borderPhases.get()) {
            if (time == phase.time()) {
                eventBus.dispatchFor(BorderShrinkEvent.class).dispatch(new BorderShrinkEvent(phase.radius(), phase.speed()));
            }
        }
    }

    public record Countdown(int time, @NotNull String key, @NotNull Value<String> icon, @NotNull Value<String> color) {}
}
