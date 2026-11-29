package fr.bgoodes.uhc.scenario.timebomb;

import com.hypixel.hytale.codec.ExtraInfo;
import com.hypixel.hytale.server.core.entity.ExplosionConfig;

class TimeBombExplosion extends ExplosionConfig {

    TimeBombExplosion(ExplosionConfig base, int radius) {
        CODEC.inherit(this, base, new ExtraInfo());
        processConfig();

        this.blockDamageRadius = radius;
        this.entityDamageRadius = radius;
    }
}
