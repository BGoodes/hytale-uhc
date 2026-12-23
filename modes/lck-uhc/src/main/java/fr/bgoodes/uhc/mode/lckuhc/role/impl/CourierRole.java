package fr.bgoodes.uhc.mode.lckuhc.role.impl;

import fr.bgoodes.uhc.mode.lckuhc.LCKUHC;
import fr.bgoodes.uhc.mode.lckuhc.role.LCKRole;
import fr.bgoodes.uhc.service.modifier.impl.UHCStat;
import fr.bgoodes.uhc.util.UHCModifierUtil;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class CourierRole extends LCKRole {

    public static final String ROLE_ID = "courier";

    public CourierRole() {
        super(ROLE_ID);
    }

    @Override
    public void onAssigned(@NotNull UUID uuid) {
        UHCModifierUtil.change(uuid, UHCStat.SPEED, "%s:%s".formatted(LCKUHC.MODE_ID, ROLE_ID), 0.3f);
    }
}
