package fr.bgoodes.uhc.scenario.superheroes;

import com.hypixel.hytale.server.core.Message;
import fr.bgoodes.uhc.service.modifier.impl.UHCStat;
import fr.bgoodes.uhc.service.modifier.model.IStat;
import fr.bgoodes.uhc.util.UHCMessageUtil;
import org.jetbrains.annotations.NotNull;

public enum HeroPower {
    STRENGTH("Strength", UHCStat.DAMAGE, 0.3f),
    RESISTANCE("Resistance", UHCStat.RESISTANCE, 0.25f),
    SPEED("Speed", UHCStat.SPEED, 0.4f),
    JUMP("Jump", UHCStat.JUMP, 0.5f),
    INVISIBILITY("Invisibility", UHCStat.INVISIBILITY, 1f);

    private final String key;
    private final IStat stat;
    private final float value;

    HeroPower(String key, IStat stat, float value) {
        this.key = key;
        this.stat = stat;
        this.value = value;
    }

    public @NotNull String getKey() {
        return key;
    }

    public @NotNull IStat getStat() {
        return stat;
    }

    public float getValue() {
        return value;
    }

    public @NotNull Message getDisplayName() {
        return UHCMessageUtil.tr("scenario.%s.power.%s".formatted(SuperHeroes.SCENARIO_ID, key));
    }
}
