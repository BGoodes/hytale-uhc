package fr.bgoodes.uhc.page.host;

import com.hypixel.hytale.server.core.universe.PlayerRef;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.service.config.impl.game.GameConfig;
import fr.bgoodes.uhc.service.config.model.Option;
import fr.bgoodes.uhc.util.UHCMessageUtil;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class HostPage extends OptionPage {

    public HostPage(@NotNull PlayerRef playerRef) {
        super(playerRef, HostTab.GAME, categories(UHC.get().getGameConfig()));
    }

    @Override
    protected @NotNull String labelKey(@NotNull Option<?> option) {
        return "uhc.option." + option.getKey();
    }

    private static List<Category> categories(GameConfig config) {
        return List.of(
                new Category(UHCMessageUtil.tr("uhc.page.host.category.teams"), List.of(
                        config.teamCount, config.teamSize, config.teamChoice, config.teammatesOnMap,
                        config.teamSpawnTogether
                )),

                new Category(UHCMessageUtil.tr("uhc.page.host.category.time"), List.of(
                        config.invincibilityTime, config.pvpTime
                )),

                new Category(UHCMessageUtil.tr("uhc.page.host.category.border"), List.of(
                        config.borderStartRadius, config.borderDamage, config.borderPhases
                )),

                new Category(UHCMessageUtil.tr("uhc.page.host.category.inventory"), List.of(
                        config.startInventory, config.deathItems
                )),

                new Category(UHCMessageUtil.tr("uhc.page.host.category.proximity.chat"), List.of(
                        config.proximityChat, config.proximityChatDistance
                )),

                new Category(UHCMessageUtil.tr("uhc.page.host.category.other"), List.of(
                        config.spawnRadius, config.pregenerateRadius, config.disconnectTimeout, config.scenariosVisible,
                        config.chat
                ))
        );
    }
}
