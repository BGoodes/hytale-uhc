package fr.bgoodes.uhc.service;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Instant;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class PlayerService {

    private final Set<UUID> participants = new HashSet<>();
    private final Set<UUID> observers = new HashSet<>();

    private final Map<UUID, Instant> disconnections = new HashMap<>();
    private final Map<UUID, Integer> kills = new HashMap<>();
    private final Map<UUID, String> usernames = new HashMap<>();

    public synchronized @NotNull Set<UUID> getParticipants() {
        return Set.copyOf(participants);
    }

    public synchronized boolean isParticipant(@NotNull UUID uuid) {
        return participants.contains(uuid);
    }

    public synchronized boolean addParticipant(@NotNull UUID uuid) {
        return participants.add(uuid);
    }

    public synchronized boolean removeParticipant(@NotNull UUID uuid) {
        disconnections.remove(uuid);
        return participants.remove(uuid);
    }

    public synchronized boolean isObserver(@NotNull UUID uuid) {
        return observers.contains(uuid);
    }

    public synchronized void addObserver(@NotNull UUID uuid) {
        observers.add(uuid);
    }

    public synchronized void removeObserver(@NotNull UUID uuid) {
        observers.remove(uuid);
    }

    public synchronized @NotNull Map<UUID, Instant> getDisconnections() {
        return Map.copyOf(disconnections);
    }

    public synchronized void setDisconnected(@NotNull UUID uuid) {
        disconnections.put(uuid, Instant.now());
    }

    public synchronized void removeDisconnected(@NotNull UUID uuid) {
        disconnections.remove(uuid);
    }

    public synchronized @Nullable String getUsername(@NotNull UUID uuid) {
        return usernames.get(uuid);
    }

    public synchronized void setUsername(@NotNull UUID uuid, @NotNull String username) {
        usernames.put(uuid, username);
    }

    public synchronized int getKills(@NotNull UUID uuid) {
        return kills.getOrDefault(uuid, 0);
    }

    public synchronized void addKill(@NotNull UUID uuid) {
        kills.merge(uuid, 1, Integer::sum);
    }
}
