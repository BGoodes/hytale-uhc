package fr.bgoodes.uhc;

import com.hypixel.hytale.event.EventPriority;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.modules.voice.VoiceModule;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.util.Config;
import fr.bgoodes.uhc.command.UHCCommand;
import fr.bgoodes.uhc.event.ClockEvent;
import fr.bgoodes.uhc.listener.game.BorderClockListener;
import fr.bgoodes.uhc.listener.game.DisconnectTimeoutListener;
import fr.bgoodes.uhc.listener.game.GameListener;
import fr.bgoodes.uhc.listener.game.ParticipantListener;
import fr.bgoodes.uhc.listener.game.ReviveListener;
import fr.bgoodes.uhc.listener.game.TeamListener;
import fr.bgoodes.uhc.listener.game.TeamPageListener;
import fr.bgoodes.uhc.listener.hytale.ChatListener;
import fr.bgoodes.uhc.listener.hytale.ConnectionListener;
import fr.bgoodes.uhc.listener.hytale.HudListener;
import fr.bgoodes.uhc.listener.hytale.MapListener;
import fr.bgoodes.uhc.listener.hytale.WorldListener;
import fr.bgoodes.uhc.listener.modifier.ModifierListener;
import fr.bgoodes.uhc.listener.option.BorderOptionListener;
import fr.bgoodes.uhc.listener.option.HostPageListener;
import fr.bgoodes.uhc.listener.option.OptionListener;
import fr.bgoodes.uhc.listener.option.TeamOptionListener;
import fr.bgoodes.uhc.listener.option.ScenarioOptionListener;
import fr.bgoodes.uhc.listener.option.VoiceOptionListener;
import fr.bgoodes.uhc.service.*;
import fr.bgoodes.uhc.service.config.ConfigService;
import fr.bgoodes.uhc.service.config.impl.game.GameConfig;
import fr.bgoodes.uhc.service.flag.FlagService;
import fr.bgoodes.uhc.service.hud.HudService;
import fr.bgoodes.uhc.service.modifier.ModifierService;
import fr.bgoodes.uhc.service.state.StateService;
import fr.bgoodes.uhc.service.state.impl.EndingState;
import fr.bgoodes.uhc.service.state.impl.LobbyState;
import fr.bgoodes.uhc.service.state.impl.PlayingState;
import fr.bgoodes.uhc.service.state.impl.StartingState;
import fr.bgoodes.uhc.service.scenario.ScenarioService;
import fr.bgoodes.uhc.service.team.TeamService;
import fr.bgoodes.uhc.system.*;
import fr.bgoodes.uhc.util.UHCLobbyUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Files;

public class UHC extends JavaPlugin {

    private final ServiceRegistry services = new ServiceRegistry();

    private final Config<ServerConfig> serverConfig = withConfig(ServerConfig.CODEC);
    private final GameConfig gameConfig = new GameConfig();

    public static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();

    private static UHC instance;

    private @Nullable UHCMode mode;

    public UHC(JavaPluginInit init) {
        super(init);
        instance = this;
    }

    @Override
    protected void setup() {

        // server config
        if (!Files.exists(getDataDirectory().resolve("config.json"))) {
            serverConfig.save();
        }

        // change default world name
        HytaleServer.get().getConfig().getDefaults().setWorld(WorldService.LOBBY_WORLD);
        UHCLobbyUtil.install(getServerConfig().getLobbyInstance());

        // services
        services.register(ConfigService.class, new ConfigService(getDataDirectory()));
        services.register(StateService.class, new StateService());
        services.register(ClockService.class, new ClockService());
        services.register(ScenarioService.class, new ScenarioService());
        services.register(FlagService.class, new FlagService());
        services.register(PermissionService.class, new PermissionService());
        services.register(PlayerService.class, new PlayerService());
        services.register(TeamService.class, new TeamService());
        services.register(WorldService.class, new WorldService());
        services.register(WorldBorderService.class, new WorldBorderService());
        services.register(HudService.class, new HudService());
        services.register(SpawnService.class, new SpawnService());
        services.register(ModifierService.class, new ModifierService());

        // game config
        getConfigService().registerConfig(GameConfig.CONFIG_ID, gameConfig);

        // states
        getStateService().registerGameState(LobbyState.STATE_ID, new LobbyState());
        getStateService().registerGameState(StartingState.STATE_ID, new StartingState());
        getStateService().registerGameState(PlayingState.STATE_ID, new PlayingState());
        getStateService().registerGameState(EndingState.STATE_ID, new EndingState());

        getStateService().changeGameState(LobbyState.STATE_ID);

        // commands
        this.getCommandRegistry().registerCommand(new UHCCommand());

        // systems
        getEntityStoreRegistry().registerSystem(new BlockSystems.BreakBlock());
        getEntityStoreRegistry().registerSystem(new BlockSystems.DamageBlock());
        getEntityStoreRegistry().registerSystem(new BlockSystems.PlaceBlock());
        getEntityStoreRegistry().registerSystem(new BlockSystems.HarvestBlock());
        getEntityStoreRegistry().registerSystem(new DamageSystem());
        getEntityStoreRegistry().registerSystem(new ModifierDamageSystem());
        getEntityStoreRegistry().registerSystem(new DeathSystem());
        getChunkStoreRegistry().registerSystem(new BenchSystem());
        getChunkStoreRegistry().registerSystem(new HiddenMapMarkerSystem());

        // listeners
        getEventRegistry().register(EventPriority.FIRST, ClockEvent.class, _ -> getStateService().onClock());
        new ConnectionListener().register(getEventRegistry());
        new ChatListener().register(getEventRegistry());
        new MapListener().register(getEventRegistry());
        new OptionListener().register(getEventRegistry());
        new BorderOptionListener().register(getEventRegistry());
        new WorldListener().register(getEventRegistry());
        new GameListener().register(getEventRegistry());
        new BorderClockListener().register(getEventRegistry());
        new HudListener().register(getEventRegistry());
        new ParticipantListener().register(getEventRegistry());
        new ReviveListener().register(getEventRegistry());
        new TeamListener().register(getEventRegistry());
        new TeamPageListener().register(getEventRegistry());
        new TeamOptionListener().register(getEventRegistry());
        new DisconnectTimeoutListener().register(getEventRegistry());
        new ModifierListener().register(getEventRegistry());
        new VoiceOptionListener().register(getEventRegistry());
        new ScenarioOptionListener().register(getEventRegistry());
        new HostPageListener().register(getEventRegistry());

        LOGGER.atInfo().log("UHC Core plugin setup.");
    }

    @Override
    protected void start() {
        getPermissionService().initialize(getServerConfig());
        getScenarioService().disableConflicts();

        VoiceModule.get().setVoiceEnabled(gameConfig.proximityChat.get());
        VoiceModule.get().setMaxHearingDistance(gameConfig.proximityChatDistance.get());

        LOGGER.atInfo().log("UHC Core plugin start.");
    }

    @Override
    protected void shutdown() {}

    public static @NotNull UHC get() {
        return instance;
    }

    public @NotNull ServerConfig getServerConfig() {
        return serverConfig.get();
    }

    public @NotNull GameConfig getGameConfig() {
        return gameConfig;
    }

    public synchronized @Nullable UHCMode getMode() {
        return mode;
    }

    public synchronized void setMode(@NotNull UHCMode mode) {
        if (this.mode != null) {
            throw new IllegalStateException("Game mode already registered: %s".formatted(this.mode.getId()));
        }

        this.mode = mode;
        LOGGER.atInfo().log("Game mode: %s", mode.getId());
    }

    // services
    public @NotNull ServiceRegistry getServices() {
        return services;
    }

    public @NotNull ConfigService getConfigService() {
        return services.get(ConfigService.class);
    }

    public @NotNull StateService getStateService() {
        return services.get(StateService.class);
    }

    public @NotNull ClockService getClockService() {
        return services.get(ClockService.class);
    }

    public @NotNull FlagService getFlagService() {
        return services.get(FlagService.class);
    }

    public @NotNull PermissionService getPermissionService() {
        return services.get(PermissionService.class);
    }

    public @NotNull PlayerService getPlayerService() {
        return services.get(PlayerService.class);
    }

    public @NotNull TeamService getTeamService() {
        return services.get(TeamService.class);
    }

    public @NotNull WorldService getWorldService() {
        return services.get(WorldService.class);
    }

    public @NotNull WorldBorderService getWorldBorderService() {
        return services.get(WorldBorderService.class);
    }

    public @NotNull HudService getHudService() {
        return services.get(HudService.class);
    }

    public @NotNull SpawnService getSpawnService() {
        return services.get(SpawnService.class);
    }

    public @NotNull ScenarioService getScenarioService() {
        return services.get(ScenarioService.class);
    }

    public @NotNull ModifierService getModifierService() {
        return services.get(ModifierService.class);
    }
}
