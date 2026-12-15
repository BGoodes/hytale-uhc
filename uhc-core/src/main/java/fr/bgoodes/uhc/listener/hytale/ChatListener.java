package fr.bgoodes.uhc.listener.hytale;

import com.hypixel.hytale.event.EventPriority;
import com.hypixel.hytale.event.EventRegistry;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.event.events.player.PlayerChatEvent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.service.team.Team;
import fr.bgoodes.uhc.util.UHCMessageUtil;

import java.awt.Color;

public class ChatListener {

    public void register(EventRegistry eventRegistry) {
        eventRegistry.registerAsyncGlobal(EventPriority.FIRST, PlayerChatEvent.class, future -> future.thenApply(this::checkChat));
    }

    private PlayerChatEvent checkChat(PlayerChatEvent event) {
        PlayerRef sender = event.getSender();

        if (!UHC.get().getGameConfig().chat.get()) {
            event.setCancelled(true);
            UHCMessageUtil.send(sender, UHCMessageUtil.tr("uhc.game.chat.disabled").color(UHCMessageUtil.ERROR_COLOR));
            return event;
        }

        event.setFormatter(this::format);
        return event;
    }

    private Message format(PlayerRef sender, String content) {
        Team team = UHC.get().getTeamService().getPlayerTeam(sender.getUuid());
        Message name = Message.raw(sender.getUsername());

        if (team != null && team.getColor() != null) {
            name.color(team.getColor());
        }

        return Message.empty()
                .insert(name)
                .insert(Message.raw(" » ").color(Color.DARK_GRAY))
                .insert(content);
    }
}
