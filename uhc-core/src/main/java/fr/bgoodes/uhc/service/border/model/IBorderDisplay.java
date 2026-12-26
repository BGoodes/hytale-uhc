package fr.bgoodes.uhc.service.border.model;

import com.hypixel.hytale.server.core.universe.world.World;
import org.jetbrains.annotations.NotNull;

public interface IBorderDisplay {

    void display(@NotNull World world, double radius, boolean moving);
}
