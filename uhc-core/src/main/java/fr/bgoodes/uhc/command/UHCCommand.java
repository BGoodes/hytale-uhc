package fr.bgoodes.uhc.command;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractCommandCollection;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.permissions.PermissionsModule;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.event.modifier.ModifierChangeEvent;
import fr.bgoodes.uhc.service.modifier.impl.UHCStat;
import fr.bgoodes.uhc.service.scenario.UHCScenario;
import fr.bgoodes.uhc.page.team.TeamPage;
import fr.bgoodes.uhc.util.UHCMessageUtil;
import fr.bgoodes.uhc.util.UHCTeamUtil;
import org.jetbrains.annotations.NotNull;

import java.awt.*;
import java.util.Comparator;
import java.util.List;


public class UHCCommand extends AbstractCommandCollection {

    public UHCCommand() {
        super("uhc", "UHC gamemode commands");

        this.requireNoPermission();

        this.addSubCommand(new HostCommand("host", "Configure the UHC"));
        this.addSubCommand(new TeamCommand("team", "Choose your team"));
        this.addSubCommand(new ScenariosCommand("scenarios", "Show the enabled scenarios"));
        this.addSubCommand(new TestCommand("test", "Test command"));
    }

    private static class ScenariosCommand extends AbstractPlayerCommand {

        private static final String CONFIG_PERMISSION = "uhc.host.config";

        public ScenariosCommand(@NotNull String name, @NotNull String description) {
            super(name, description);

            this.requireNoPermission();
        }

        @Override
        protected void execute(
                @NotNull CommandContext commandContext,
                @NotNull Store<EntityStore> store,
                @NotNull Ref<EntityStore> ref,
                @NotNull PlayerRef playerRef,
                @NotNull World world
        ) {
            if (!canView(playerRef)) {
                UHCMessageUtil.send(playerRef, UHCMessageUtil.tr("uhc.command.scenarios.hidden").color(UHCMessageUtil.ERROR_COLOR));
                return;
            }

            List<UHCScenario> enabled = UHC.get().getScenarioService().getEnabledScenarios().stream()
                    .sorted(Comparator.comparing(UHCScenario::getId))
                    .toList();

            if (enabled.isEmpty()) {
                UHCMessageUtil.send(playerRef, UHCMessageUtil.tr("uhc.command.scenarios.empty"));
                return;
            }

            UHCMessageUtil.send(playerRef, UHCMessageUtil.tr("uhc.command.scenarios.header"));

            for (UHCScenario scenario : enabled) {
                UHCMessageUtil.send(playerRef, Message.join(
                        Message.raw(" • ").color(Color.DARK_GRAY),
                        scenario.getDisplayName().color(Color.GRAY),
                        Message.raw(" : ").color(Color.DARK_GRAY),
                        scenario.getDescription().color(Color.WHITE)
                ), false);
            }
        }

        private static boolean canView(PlayerRef playerRef) {
            return UHC.get().getGameConfig().scenariosVisible.get() ||
                    PermissionsModule.get().hasPermission(playerRef.getUuid(), CONFIG_PERMISSION);
        }
    }

    private static class TeamCommand extends AbstractPlayerCommand {

        public TeamCommand(@NotNull String name, @NotNull String description) {
            super(name, description);

            this.requireNoPermission();
        }

        @Override
        protected void execute(
                @NotNull CommandContext commandContext,
                @NotNull Store<EntityStore> store,
                @NotNull Ref<EntityStore> ref,
                @NotNull PlayerRef playerRef,
                @NotNull World world
        ) {
            if (!UHCTeamUtil.isChoiceOpen()) {
                UHCMessageUtil.send(playerRef, UHCMessageUtil.tr("uhc.command.team.closed").color(UHCMessageUtil.ERROR_COLOR));
                return;
            }

            Player player = store.getComponent(ref, Player.getComponentType());

            if (player != null) {
                player.getPageManager().openCustomPage(ref, store, new TeamPage(playerRef));
            }
        }
    }

    private static class TestCommand extends AbstractPlayerCommand {

        private static final String SOURCE = "test";

        public TestCommand(String name, String description) {
            super(name, description);
        }

        @Override
        protected void execute(
                @NotNull CommandContext commandContext,
                @NotNull Store<EntityStore> store,
                @NotNull Ref<EntityStore> ref,
                @NotNull PlayerRef playerRef,
                @NotNull World world)
        {
            boolean invisible = UHC.get().getModifierService().getValue(playerRef.getUuid(), UHCStat.INVISIBILITY, SOURCE) > 0;

            HytaleServer.get().getEventBus()
                    .dispatchFor(ModifierChangeEvent.class)
                    .dispatch(new ModifierChangeEvent(playerRef.getUuid(), UHCStat.INVISIBILITY, SOURCE, invisible ? 0 : 1));

            UHCMessageUtil.send(playerRef, Message.raw("Invisibility: " + (invisible ? "off" : "on")));
        }
    }
}
