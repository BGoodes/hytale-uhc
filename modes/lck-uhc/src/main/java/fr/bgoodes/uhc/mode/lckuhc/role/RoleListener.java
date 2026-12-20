package fr.bgoodes.uhc.mode.lckuhc.role;

import com.hypixel.hytale.event.EventRegistry;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.event.game.GameStartedEvent;
import fr.bgoodes.uhc.mode.lckuhc.LCKUHC;
import fr.bgoodes.uhc.service.hud.model.Title;
import fr.bgoodes.uhc.util.UHCMessageUtil;
import fr.bgoodes.uhc.util.UHCTitleUtil;
import org.jetbrains.annotations.NotNull;

import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class RoleListener {

    private final RoleService roleService;

    public RoleListener(@NotNull RoleService roleService) {
        this.roleService = roleService;
    }

    public void register(@NotNull EventRegistry eventRegistry) {
        eventRegistry.register(GameStartedEvent.class, this::onGameStarted);
    }

    private void onGameStarted(GameStartedEvent event) {
        List<LCKRole> roles = new ArrayList<>(roleService.getRoles());

        if (roles.isEmpty()) { // not normal
            return;
        }

        event.setTitle(null);
        event.setSound(null);

        List<UUID> players = new ArrayList<>(UHC.get().getPlayerService().getParticipants());

        Collections.shuffle(roles);
        Collections.shuffle(players);

        for (int i = 0; i < players.size(); i++) {
            UUID uuid = players.get(i);
            LCKRole role = roles.get(i % roles.size());

            roleService.assign(uuid, role);
            showTitle(uuid, role);
        }
    }

    private void showTitle(UUID uuid, LCKRole role) {
        PlayerRef playerRef = Universe.get().getPlayer(uuid);

        if (playerRef != null) {
            UHCTitleUtil.send(playerRef, new Title(
                    role.getDisplayName().color(Color.YELLOW),
                    UHCMessageUtil.tr("%s.role.reveal".formatted(LCKUHC.MODE_ID)),
                    6
            ));
        }
    }
}
