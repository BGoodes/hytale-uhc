package fr.bgoodes.uhc.service.preset.impl;

import com.hypixel.hytale.server.core.util.BsonUtil;
import fr.bgoodes.uhc.service.preset.model.IPresetStorage;
import org.bson.BsonDocument;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

public class FilePresetStorage implements IPresetStorage {

    private static final String EXTENSION = ".json";

    private final Path directory;

    public FilePresetStorage(@NotNull Path directory) {
        this.directory = directory;
    }

    @Override
    public @NotNull CompletableFuture<List<String>> list(@NotNull UUID owner) {
        return CompletableFuture.supplyAsync(() -> {
            Path path = directory.resolve(owner.toString());

            if (!Files.isDirectory(path)) {
                return List.of();
            }

            try (Stream<Path> files = Files.list(path)) {
                return files.map(file -> file.getFileName().toString())
                        .filter(name -> name.endsWith(EXTENSION))
                        .map(name -> name.substring(0, name.length() - EXTENSION.length()))
                        .toList();
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
    }

    @Override
    public @NotNull CompletableFuture<@Nullable BsonDocument> load(@NotNull UUID owner, @NotNull String name) {
        return BsonUtil.readDocument(getFile(owner, name), false);
    }

    @Override
    public @NotNull CompletableFuture<Void> save(@NotNull UUID owner, @NotNull String name, @NotNull BsonDocument preset) {
        return BsonUtil.writeDocument(getFile(owner, name), preset, false);
    }

    @Override
    public @NotNull CompletableFuture<Void> delete(@NotNull UUID owner, @NotNull String name) {
        return CompletableFuture.runAsync(() -> {
            try {
                Files.deleteIfExists(getFile(owner, name));
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
    }

    private Path getFile(UUID owner, String name) {
        return directory.resolve(owner.toString()).resolve(name + EXTENSION);
    }
}
