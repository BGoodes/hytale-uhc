package fr.bgoodes.uhc.event.game;

import fr.bgoodes.uhc.event.AnnouncementEvent;
import fr.bgoodes.uhc.service.hud.model.Title;
import fr.bgoodes.uhc.util.UHCMessageUtil;

public class GameStartedEvent extends AnnouncementEvent {

    private static final String SOUND = "SFX_Rex_Alerted";

    public GameStartedEvent() {
        super(new Title(UHCMessageUtil.tr("uhc.game.start.title").color(UHCMessageUtil.PREFIX_COLOR), null, 6), SOUND);
    }
}
