package fr.bgoodes.uhc.command;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractAsyncCommand;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractCommandCollection;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.command.system.basecommands.CommandBase;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.entity.entities.Player;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.event.participant.ParticipantReviveEvent;
import fr.bgoodes.uhc.page.host.HostPage;
import fr.bgoodes.uhc.service.PermissionService;
import fr.bgoodes.uhc.service.PlayerService;
import fr.bgoodes.uhc.service.flag.impl.UHCFlag;
import fr.bgoodes.uhc.service.state.impl.StartingState;
import fr.bgoodes.uhc.util.UHCKitUtil;
import fr.bgoodes.uhc.util.UHCMessageUtil;
import fr.bgoodes.uhc.util.UHCSoundUtil;
import fr.bgoodes.uhc.util.UHCTeamUtil;
import org.jetbrains.annotations.NotNull;

import java.awt.Color;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class HostCommand extends AbstractCommandCollection {

    public HostCommand(String name, String description) {
        super(name, description);

        this.requireNoPermission();

        this.addSubCommand(new ClaimCommand("claim", "Claim the UHC as host"));
        this.addSubCommand(new ConfigCommand("config", "Configure the UHC"));
        this.addSubCommand(new StartCommand("start", "Start the UHC"));
        this.addSubCommand(new SpectateCommand("spectate", "Choose to play or to spectate the next game"));
        this.addSubCommand(new ReviveCommand("revive", "Revive a dead player"));
        this.addSubCommand(new KitCommand("kit", "Give the starting inventory to every player"));
        this.addSubCommand(new BroadcastCommand("info", "Send an information to every player", "uhc.broadcast.info", Color.GREEN, Color.WHITE));
        this.addSubCommand(new BroadcastCommand("warn", "Send a warning to every player", "uhc.broadcast.warn", Color.ORANGE, Color.YELLOW));
    }

    private static class ClaimCommand extends AbstractPlayerCommand {

        public ClaimCommand(@NotNull String name, @NotNull String description) {
            super(name, description);

            this.requirePermission("uhc.game.host");
        }

        @Override
        protected void execute(
                @NotNull CommandContext commandContext,
                @NotNull Store<EntityStore> store,
                @NotNull Ref<EntityStore> ref,
                @NotNull PlayerRef playerRef,
                @NotNull World world
        ) {
            PermissionService permissionService = UHC.get().getPermissionService();

            if (!permissionService.hasHost()) {
                permissionService.setHost(playerRef.getUuid());
                UHCMessageUtil.send(playerRef, UHCMessageUtil.tr("uhc.command.host.claim.success").color(UHCMessageUtil.SUCCESS_COLOR));
            } else {
                UHCMessageUtil.send(playerRef, UHCMessageUtil.tr("uhc.command.host.claim.failure").color(UHCMessageUtil.ERROR_COLOR));
            }
        }
    }

    private static class ConfigCommand extends AbstractPlayerCommand {

        public ConfigCommand(@NotNull String name, @NotNull String description) {
            super(name, description);

            this.requirePermission("uhc.host.config");
        }

        @Override
        protected void execute(
                @NotNull CommandContext commandContext,
                @NotNull Store<EntityStore> store,
                @NotNull Ref<EntityStore> ref,
                @NotNull PlayerRef playerRef,
                @NotNull World world
        ) {
            Player player = store.getComponent(ref, Player.getComponentType());

            if (player != null) {
                player.getPageManager().openCustomPage(ref, store, new HostPage(playerRef));
            }
        }
    }

    private static class StartCommand extends AbstractAsyncCommand {

        private boolean started = false;

        public StartCommand(String name, String description) {
            super(name, description);

            this.requirePermission("uhc.host.start");
        }

        @Override
        protected @NotNull CompletableFuture<Void> executeAsync(@NotNull CommandContext context) {

            if (!UHC.get().getWorldService().hasGameWorld()) {
                UHCMessageUtil.reply(context, UHCMessageUtil.tr("uhc.command.host.start.world").color(UHCMessageUtil.ERROR_COLOR));
            } else if (!started) {
                started = true;
                UHC.get().getStateService().changeGameState(StartingState.STATE_ID);
            } else {
                UHCMessageUtil.reply(context, UHCMessageUtil.tr("uhc.command.host.start.failure").color(UHCMessageUtil.ERROR_COLOR));
            }

            return CompletableFuture.completedFuture(null);
        }
    }

    private static class SpectateCommand extends AbstractPlayerCommand {

        public SpectateCommand(@NotNull String name, @NotNull String description) {
            super(name, description);

            this.requirePermission("uhc.host.spectate");
        }

        @Override
        protected void execute(
                @NotNull CommandContext commandContext,
                @NotNull Store<EntityStore> store,
                @NotNull Ref<EntityStore> ref,
                @NotNull PlayerRef playerRef,
                @NotNull World world
        ) {
            PlayerService playerService = UHC.get().getPlayerService();
            UUID uuid = playerRef.getUuid();

            if (!UHC.get().getFlagService().isEnabled(UHCFlag.NEW_PLAYERS)) {
                UHCMessageUtil.send(playerRef, UHCMessageUtil.tr("uhc.command.host.spectate.failure").color(UHCMessageUtil.ERROR_COLOR));
            } else if (playerService.isObserver(uuid)) {
                playerService.removeObserver(uuid);
                UHCMessageUtil.send(playerRef, UHCMessageUtil.tr("uhc.command.host.spectate.disabled").color(UHCMessageUtil.SUCCESS_COLOR));
            } else {
                playerService.addObserver(uuid);
                UHCTeamUtil.changeTeam(uuid, null);
                UHCMessageUtil.send(playerRef, UHCMessageUtil.tr("uhc.command.host.spectate.enabled").color(UHCMessageUtil.SUCCESS_COLOR));
            }
        }
    }

    private static class ReviveCommand extends CommandBase {

        private final RequiredArg<PlayerRef> playerArg = withRequiredArg("player", "Player to revive", ArgTypes.PLAYER_REF);

        public ReviveCommand(String name, String description) {
            super(name, description);

            this.requirePermission("uhc.host.revive");
        }

        @Override
        protected void executeSync(@NotNull CommandContext context) {
            PlayerRef target = playerArg.get(context);

            ParticipantReviveEvent event = HytaleServer.get().getEventBus()
                    .dispatchFor(ParticipantReviveEvent.class)
                    .dispatch(new ParticipantReviveEvent(target, null));

            if (event.isCancelled()) {
                UHCMessageUtil.reply(context, UHCMessageUtil.tr("uhc.command.host.revive.failure")
                        .param("player", target.getUsername())
                        .color(UHCMessageUtil.ERROR_COLOR));
                return;
            }

            UHCMessageUtil.reply(context, UHCMessageUtil.tr("uhc.command.host.revive.success")
                    .param("player", target.getUsername())
                    .color(UHCMessageUtil.SUCCESS_COLOR));
        }
    }

    private static class KitCommand extends CommandBase {

        public KitCommand(String name, String description) {
            super(name, description);

            this.requirePermission("uhc.host.kit");
            this.addUsageVariant(new KitPlayerCommand("Give the starting inventory to a player"));
        }

        @Override
        protected void executeSync(@NotNull CommandContext context) {
            List<PlayerRef> players = UHC.get().getPlayerService().getParticipants().stream()
                    .map(uuid -> Universe.get().getPlayer(uuid))
                    .filter(Objects::nonNull)
                    .toList();

            players.forEach(player -> UHCKitUtil.give(player, UHC.get().getGameConfig().startInventory.get()));

            UHCMessageUtil.reply(context, UHCMessageUtil.tr("uhc.command.host.kit.all")
                    .param("count", players.size())
                    .color(UHCMessageUtil.SUCCESS_COLOR));
        }
    }

    private static class KitPlayerCommand extends CommandBase {

        private final RequiredArg<PlayerRef> playerArg = withRequiredArg("player", "Player to give the starting inventory to", ArgTypes.PLAYER_REF);

        public KitPlayerCommand(String description) {
            super(description);

            this.requirePermission("uhc.host.kit");
        }

        @Override
        protected void executeSync(@NotNull CommandContext context) {
            PlayerRef target = playerArg.get(context);

            if (!UHC.get().getPlayerService().isParticipant(target.getUuid())) {
                UHCMessageUtil.reply(context, UHCMessageUtil.tr("uhc.command.host.kit.failure")
                        .param("player", target.getUsername())
                        .color(UHCMessageUtil.ERROR_COLOR));
                return;
            }

            UHCKitUtil.give(target, UHC.get().getGameConfig().startInventory.get());

            UHCMessageUtil.reply(context, UHCMessageUtil.tr("uhc.command.host.kit.player")
                    .param("player", target.getUsername())
                    .color(UHCMessageUtil.SUCCESS_COLOR));
        }
    }

    private static class BroadcastCommand extends CommandBase {

        private static final String SOUND = "SFX_Sleep_Notification";

        private final RequiredArg<String> messageArg = withRequiredArg("message", "Message to send", ArgTypes.GREEDY_STRING);

        private final String labelKey;
        private final Color labelColor;
        private final Color textColor;

        public BroadcastCommand(String name, String description, String labelKey, Color labelColor, Color textColor) {
            super(name, description);

            this.labelKey = labelKey;
            this.labelColor = labelColor;
            this.textColor = textColor;

            this.requirePermission("uhc.host.broadcast");
        }

        @Override
        protected void executeSync(@NotNull CommandContext context) {
            UHCMessageUtil.broadcast(Message.join(
                    UHCMessageUtil.tag(UHCMessageUtil.tr(labelKey), labelColor),
                    Message.raw(messageArg.get(context)).color(textColor)
            ), false);

            UHCSoundUtil.broadcast(SOUND);
        }
    }
}
