package fr.bgoodes.uhc.mode.lagaduhc;

import com.hypixel.hytale.server.core.universe.PlayerRef;
import fr.bgoodes.uhc.page.host.HostTab;
import fr.bgoodes.uhc.page.host.OptionPage;
import fr.bgoodes.uhc.service.config.model.Option;
import fr.bgoodes.uhc.util.UHCMessageUtil;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class LGDHostPage extends OptionPage {

    public LGDHostPage(@NotNull PlayerRef playerRef) {
        super(playerRef, HostTab.MODE, List.of(
                new Category(UHCMessageUtil.tr("lagaduhc.category.game"), List.of())
        ));
    }

    @Override
    protected @NotNull String labelKey(@NotNull Option<?> option) {
        return "lagaduhc.option." + option.getKey();
    }
}
