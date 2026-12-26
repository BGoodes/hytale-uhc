package fr.bgoodes.uhc.service.preset.model;

import org.bson.BsonDocument;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public interface IPresetStorage {

    @NotNull CompletableFuture<List<String>> list(@NotNull UUID owner);

    @NotNull CompletableFuture<@Nullable BsonDocument> load(@NotNull UUID owner, @NotNull String name);

    @NotNull CompletableFuture<Void> save(@NotNull UUID owner, @NotNull String name, @NotNull BsonDocument preset);

    @NotNull CompletableFuture<Void> delete(@NotNull UUID owner, @NotNull String name);
}
