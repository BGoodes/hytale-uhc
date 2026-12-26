package fr.bgoodes.uhc.listener;

import com.hypixel.hytale.event.EventPriority;
import com.hypixel.hytale.event.EventRegistry;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.event.events.player.PlayerChatEvent;
import com.hypixel.hytale.server.core.modules.voice.VoiceModule;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.event.option.OptionChangedEvent;
import fr.bgoodes.uhc.service.config.impl.game.GameConfig;
import fr.bgoodes.uhc.service.flag.impl.UHCFlag;
import fr.bgoodes.uhc.service.team.Team;
import fr.bgoodes.uhc.util.UHCMessageUtil;
import fr.bgoodes.uhc.util.UHCPlayerUtil;

import java.awt.Color;

public class ChatListener {

    public void register(EventRegistry eventRegistry) {
        eventRegistry.registerAsyncGlobal(EventPriority.FIRST, PlayerChatEvent.class, future -> future.thenApply(this::checkChat));
        eventRegistry.register(OptionChangedEvent.class, this::onOptionChanged);
    }

    private PlayerChatEvent checkChat(PlayerChatEvent event) {
        PlayerRef sender = event.getSender();

        if (!UHC.get().getGameConfig().chat.get()) {
            event.setCancelled(true);
            UHCMessageUtil.send(sender, UHCMessageUtil.tr("uhc.game.chat.disabled").color(UHCMessageUtil.ERROR_COLOR));
            return event;
        }

        event.setFormatter(this::format);

        if (UHCPlayerUtil.isSpectator(sender) && !UHC.get().getFlagService().isEnabled(UHCFlag.GAME_ENDED)) {
            event.setTargets(event.getTargets().stream().filter(UHCPlayerUtil::isSpectator).toList());
            event.setFormatter(this::formatSpectator);
        }

        return event;
    }

    private Message formatSpectator(PlayerRef sender, String content) {
        return Message.join(UHCMessageUtil.tag("Spec", Color.GRAY), format(sender, content));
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

    private void onOptionChanged(OptionChangedEvent event) {
        GameConfig config = UHC.get().getGameConfig();

        if (event.getOption() == config.proximityChat) {
            VoiceModule.get().setVoiceEnabled(config.proximityChat.get());
        } else if (event.getOption() == config.proximityChatDistance) {
            VoiceModule.get().setMaxHearingDistance(config.proximityChatDistance.get());
        }
    }
}
