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
import java.util.concurrent.CompletableFuture;

public class HostCommand extends AbstractCommandCollection {

    public HostCommand(String name, String description) {
        super(name, description);

        this.requirePermission("uhc.game.host");

        this.addSubCommand(new ClaimCommand("claim", "Claim the UHC as host"));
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
}
