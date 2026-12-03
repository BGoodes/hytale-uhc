package fr.bgoodes.uhc.command;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.HytaleServer;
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
import fr.bgoodes.uhc.service.state.impl.StartingState;
import fr.bgoodes.uhc.util.UHCKitUtil;
import fr.bgoodes.uhc.util.UHCMessageUtil;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public class HostCommand extends AbstractCommandCollection {

    public HostCommand(String name, String description) {
        super(name, description);

        this.requireNoPermission();

        this.addSubCommand(new ClaimCommand("claim", "Claim the UHC as host"));
        this.addSubCommand(new CoHostCommand("cohost", "Manage the co-hosts"));
        this.addSubCommand(new ConfigCommand("config", "Configure the UHC"));
        this.addSubCommand(new StartCommand("start", "Start the UHC"));
        this.addSubCommand(new ReviveCommand("revive", "Revive a dead player"));
        this.addSubCommand(new KitCommand("kit", "Give the starting inventory to every player"));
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

            if (!started) {
                started = true;
                UHC.get().getStateService().changeGameState(StartingState.STATE_ID);
            } else {
                UHCMessageUtil.reply(context, UHCMessageUtil.tr("uhc.command.host.start.failure").color(UHCMessageUtil.ERROR_COLOR));
            }

            return CompletableFuture.completedFuture(null);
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

    private static class CoHostCommand extends AbstractCommandCollection {

        public CoHostCommand(String name, String description) {
            super(name, description);

            this.requirePermission("uhc.host.cohost");

            this.addSubCommand(new CoHostAddCommand("add", "Add a co-host"));
            this.addSubCommand(new CoHostRemoveCommand("remove", "Remove a co-host"));
            this.addSubCommand(new CoHostListCommand("list", "List the co-hosts"));
        }
    }

    private static class CoHostAddCommand extends CommandBase {

        private final RequiredArg<PlayerRef> playerArg = withRequiredArg("player", "Player to add as co-host", ArgTypes.PLAYER_REF);

        public CoHostAddCommand(String name, String description) {
            super(name, description);

            this.requirePermission("uhc.host.cohost");
        }

        @Override
        protected void executeSync(@NotNull CommandContext context) {
            PlayerRef target = playerArg.get(context);

            if (!UHC.get().getPermissionService().addCoHost(target.getUuid())) {
                UHCMessageUtil.reply(context, UHCMessageUtil.tr("uhc.command.host.cohost.add.failure")
                        .param("player", target.getUsername())
                        .color(UHCMessageUtil.ERROR_COLOR));
                return;
            }

            UHCMessageUtil.reply(context, UHCMessageUtil.tr("uhc.command.host.cohost.add.success")
                    .param("player", target.getUsername())
                    .color(UHCMessageUtil.SUCCESS_COLOR));
            UHCMessageUtil.send(target, UHCMessageUtil.tr("uhc.command.host.cohost.added").color(UHCMessageUtil.SUCCESS_COLOR));
        }
    }

    private static class CoHostRemoveCommand extends CommandBase {

        private final RequiredArg<UUID> playerArg = withRequiredArg("player", "Co-host to remove", ArgTypes.PLAYER_UUID);

        public CoHostRemoveCommand(String name, String description) {
            super(name, description);

            this.requirePermission("uhc.host.cohost");
        }

        @Override
        protected void executeSync(@NotNull CommandContext context) {
            UUID uuid = playerArg.get(context);
            String username = getUsername(uuid);

            if (!UHC.get().getPermissionService().removeCoHost(uuid)) {
                UHCMessageUtil.reply(context, UHCMessageUtil.tr("uhc.command.host.cohost.remove.failure")
                        .param("player", username)
                        .color(UHCMessageUtil.ERROR_COLOR));
                return;
            }

            UHCMessageUtil.reply(context, UHCMessageUtil.tr("uhc.command.host.cohost.remove.success")
                    .param("player", username)
                    .color(UHCMessageUtil.SUCCESS_COLOR));

            PlayerRef target = Universe.get().getPlayer(uuid);

            if (target != null) {
                UHCMessageUtil.send(target, UHCMessageUtil.tr("uhc.command.host.cohost.removed").color(UHCMessageUtil.ERROR_COLOR));
            }
        }
    }

    private static class CoHostListCommand extends CommandBase {

        public CoHostListCommand(String name, String description) {
            super(name, description);

            this.requirePermission("uhc.host.cohost");
        }

        @Override
        protected void executeSync(@NotNull CommandContext context) {
            Set<UUID> coHosts = UHC.get().getPermissionService().getCoHosts();

            if (coHosts.isEmpty()) {
                UHCMessageUtil.reply(context, UHCMessageUtil.tr("uhc.command.host.cohost.list.empty"));
                return;
            }

            String players = coHosts.stream()
                    .map(HostCommand::getUsername)
                    .sorted(String.CASE_INSENSITIVE_ORDER)
                    .collect(Collectors.joining(", "));

            UHCMessageUtil.reply(context, UHCMessageUtil.tr("uhc.command.host.cohost.list")
                    .param("count", coHosts.size())
                    .param("players", players));
        }
    }

    private static String getUsername(UUID uuid) {
        PlayerRef playerRef = Universe.get().getPlayer(uuid);
        return playerRef != null ? playerRef.getUsername() : uuid.toString();
    }
}
