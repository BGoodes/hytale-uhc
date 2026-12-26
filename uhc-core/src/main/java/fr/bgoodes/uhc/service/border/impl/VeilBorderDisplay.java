package fr.bgoodes.uhc.service.border.impl;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.ParticleUtil;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import fr.bgoodes.uhc.service.border.model.IBorderDisplay;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3d;

import java.util.List;

public class VeilBorderDisplay implements IBorderDisplay {

    private static final String STILL_PARTICLE = "UHC_Border_Still";
    private static final String MOVING_PARTICLE = "UHC_Border_Moving";
    private static final int PANEL_SIZE = 16;
    private static final int DISPLAY_DISTANCE = 64;

    @Override
    public void display(@NotNull World world, double radius, boolean moving) {
        String particle = moving ? MOVING_PARTICLE : STILL_PARTICLE;
        double size = 2 * radius / Math.max(1, Math.ceil(2 * radius / PANEL_SIZE));

        for (PlayerRef playerRef : world.getPlayerRefs()) {
            Ref<EntityStore> ref = playerRef.getReference();

            if (ref == null || !ref.isValid()) {
                continue;
            }

            Vector3d position = playerRef.getTransform().getPosition();

            for (double wall : new double[]{-radius, radius}) {
                for (double offset = size / 2 - radius; offset < radius; offset += size) {
                    if (isNear(wall, position.x) && isNear(offset, position.z)) {
                        displayColumn(ref, particle, wall, position.y, offset, 90, size);
                    }

                    if (isNear(wall, position.z) && isNear(offset, position.x)) {
                        displayColumn(ref, particle, offset, position.y, wall, 0, size);
                    }
                }
            }
        }
    }

    private void displayColumn(Ref<EntityStore> ref, String particle, double x, double height, double z, int yaw, double size) {
        double bottom = Math.floor((height - DISPLAY_DISTANCE) / size) * size + size / 2;

        for (double y = bottom; y < height + DISPLAY_DISTANCE; y += size) {
            ParticleUtil.spawnParticleEffect(
                    particle, x, y, z, (float) Math.toRadians(yaw), 0, 0,
                    (float) size / PANEL_SIZE, null, null, List.of(ref), ref.getStore()
            );
        }
    }

    private boolean isNear(double value, double playerValue) {
        return Math.abs(value - playerValue) <= DISPLAY_DISTANCE;
    }
}
