package fr.bgoodes.uhc.mode.lckuhc;

import com.hypixel.hytale.server.core.universe.PlayerRef;
import fr.bgoodes.uhc.page.host.HostTab;
import fr.bgoodes.uhc.page.host.OptionPage;
import fr.bgoodes.uhc.service.config.model.Option;
import fr.bgoodes.uhc.util.UHCMessageUtil;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class LCKHostPage extends OptionPage {

    public LCKHostPage(@NotNull PlayerRef playerRef, @NotNull LCKConfig config) {
        super(playerRef, HostTab.MODE, List.of(
                new Category(UHCMessageUtil.tr("lckuhc.category.game"), List.of(
                        config.internTime
                ))
        ));
    }

    @Override
    protected @NotNull String labelKey(@NotNull Option<?> option) {
        return "lckuhc.option." + option.getKey();
    }
}
