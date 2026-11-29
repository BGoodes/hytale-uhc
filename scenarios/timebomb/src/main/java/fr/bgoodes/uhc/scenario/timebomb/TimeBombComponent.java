package fr.bgoodes.uhc.scenario.timebomb;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.Component;
import com.hypixel.hytale.math.util.MathUtil;
import com.hypixel.hytale.math.vector.Vector3iUtil;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import fr.bgoodes.uhc.util.UHCTimeUtil;
import org.joml.Vector3i;

class TimeBombComponent implements Component<EntityStore> {

    static final BuilderCodec<TimeBombComponent> CODEC = BuilderCodec.builder(TimeBombComponent.class, TimeBombComponent::new)
            .append(new KeyedCodec<>("Chest", Vector3iUtil.CODEC), (bomb, chest) -> bomb.chest = chest, bomb -> bomb.chest).add()
            .append(new KeyedCodec<>("Remaining", Codec.FLOAT), (bomb, remaining) -> bomb.remaining = remaining, bomb -> bomb.remaining).add()
            .build();

    private Vector3i chest = new Vector3i();
    private float remaining;

    private TimeBombComponent() {}

    TimeBombComponent(Vector3i chest, float remaining) {
        this.chest = chest;
        this.remaining = remaining;
    }

    Vector3i getChest() {
        return chest;
    }

    void tick(float dt) {
        remaining -= dt;
    }

    boolean isOver() {
        return remaining <= 0;
    }

    String getText() {
        return UHCTimeUtil.formatDuration(MathUtil.ceil(remaining));
    }

    @Override
    public Component<EntityStore> clone() {
        return new TimeBombComponent(new Vector3i(chest), remaining);
    }
}
