package fr.bgoodes.uhc.event.game;

import fr.bgoodes.uhc.event.AnnouncementEvent;
import fr.bgoodes.uhc.service.hud.model.Title;
import fr.bgoodes.uhc.util.UHCMessageUtil;

public class InvincibilityEndEvent extends AnnouncementEvent {

    public InvincibilityEndEvent() {
        super(
                UHCMessageUtil.tr("uhc.game.invincibility.chat"),
                new Title(UHCMessageUtil.tr("uhc.game.invincibility.title"))
        );
    }
}
