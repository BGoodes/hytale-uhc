package fr.bgoodes.uhc.util;

import com.hypixel.hytale.builtin.instances.InstancesPlugin;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.util.io.FileUtil;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.service.WorldService;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.stream.Stream;

public class UHCLobbyUtil {

    private static final String WORLD_CONFIG = "config.json";

    private UHCLobbyUtil() {}

    public static void install(@NotNull String instanceName) {
        if (!InstancesPlugin.doesInstanceAssetExist(instanceName)) {
            UHC.LOGGER.atSevere().log("Lobby instance %s not found", instanceName);
            return;
        }

        Path source = InstancesPlugin.getInstanceAssetPath(instanceName);
        Path target = Universe.get().validateWorldPath(WorldService.LOBBY_WORLD);

        try {
            if (Files.exists(target)) {
                FileUtil.deleteDirectory(target);
            }

            copy(source, target);
            Files.move(target.resolve(InstancesPlugin.CONFIG_FILENAME), target.resolve(WORLD_CONFIG), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            UHC.LOGGER.atSevere().withCause(e).log("Failed to install the lobby instance %s", instanceName);
        }
    }

    private static void copy(Path source, Path target) throws IOException {
        try (Stream<Path> paths = Files.walk(source)) {
            for (Path path : paths.toList()) {
                Path destination = target.resolve(source.relativize(path).toString());

                if (Files.isDirectory(path)) {
                    Files.createDirectories(destination);
                } else {
                    Files.copy(path, destination);
                }
            }
        }
    }
}
