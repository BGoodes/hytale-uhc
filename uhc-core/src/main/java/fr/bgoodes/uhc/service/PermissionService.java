package fr.bgoodes.uhc.service;

import com.hypixel.hytale.server.core.permissions.PermissionsModule;
import fr.bgoodes.uhc.ServerConfig;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class PermissionService {

    private @Nullable UUID host;
    private final Map<UUID, String> coHosts = new HashMap<>();

    public static final String HOST_GROUP = "uhc:Host";
    public static final String CO_HOST_GROUP = "uhc:CoHost";
    public static final String SPECTATOR_GROUP = "uhc:Spectator";
    public static final String HOST_PERMISSION = "uhc.game.host";
    public static final String CO_HOST_PERMISSION = "uhc.host.cohost";
    public static final String START_PERMISSION = "uhc.host.start";

    public synchronized void initialize(@NotNull ServerConfig serverConfig) {
        applyGroup(HOST_GROUP, serverConfig.getHost().getPermissions());
        applyGroup(CO_HOST_GROUP, serverConfig.getCoHost().getPermissions());
        applyGroup(SPECTATOR_GROUP, serverConfig.getSpectator().getPermissions());
    }

    public synchronized boolean hasHost() {
        return host != null;
    }

    public synchronized boolean isHost(@NotNull UUID uuid) {
        return uuid.equals(host);
    }

    public boolean canHost(@NotNull UUID uuid) {
        return PermissionsModule.get().hasPermission(uuid, HOST_PERMISSION);
    }

    public synchronized void setHost(@NotNull UUID uuid) {
        removeHost();
        removeCoHost(uuid);

        host = uuid;
        PermissionsModule.get().addUserToGroup(uuid, HOST_GROUP);
    }

    public synchronized void removeHost() {
        if (host != null) {
            PermissionsModule.get().removeUserFromGroup(host, HOST_GROUP);
            host = null;
        }
    }

    public boolean canManageCoHosts(@NotNull UUID uuid) {
        return PermissionsModule.get().hasPermission(uuid, CO_HOST_PERMISSION);
    }

    public synchronized boolean isCoHost(@NotNull UUID uuid) {
        return coHosts.containsKey(uuid);
    }

    public synchronized @NotNull Map<UUID, String> getCoHosts() {
        return Map.copyOf(coHosts);
    }

    public synchronized boolean addCoHost(@NotNull UUID uuid, @NotNull String username) {
        if (uuid.equals(host) || coHosts.containsKey(uuid)) {
            return false;
        }

        coHosts.put(uuid, username);
        PermissionsModule.get().addUserToGroup(uuid, CO_HOST_GROUP);
        return true;
    }

    public synchronized boolean removeCoHost(@NotNull UUID uuid) {
        if (coHosts.remove(uuid) == null) {
            return false;
        }

        PermissionsModule.get().removeUserFromGroup(uuid, CO_HOST_GROUP);
        return true;
    }

    public synchronized void addSpectator(@NotNull UUID uuid) {
        PermissionsModule.get().addUserToGroup(uuid, SPECTATOR_GROUP);
    }

    public synchronized void removeSpectator(@NotNull UUID uuid) {
        PermissionsModule.get().removeUserFromGroup(uuid, SPECTATOR_GROUP);
    }

    public synchronized void resetRoles(@NotNull UUID uuid) {
        if (!uuid.equals(host)) {
            removeFromGroup(uuid, HOST_GROUP);
        }

        if (!coHosts.containsKey(uuid)) {
            removeFromGroup(uuid, CO_HOST_GROUP);
        }

        removeFromGroup(uuid, SPECTATOR_GROUP);
    }

    private void removeFromGroup(UUID uuid, String group) {
        if (PermissionsModule.get().getGroupsForUser(uuid).contains(group)) {
            PermissionsModule.get().removeUserFromGroup(uuid, group);
        }
    }

    private void applyGroup(String group, Set<String> permissions) {
        PermissionsModule permissionsModule = PermissionsModule.get();
        Set<String> removed = new HashSet<>(permissionsModule.getFirstPermissionProvider().getGroupPermissions(group));
        removed.removeAll(permissions);

        permissionsModule.addGroupPermission(group, permissions);
        permissionsModule.removeGroupPermission(group, removed);
    }
}
