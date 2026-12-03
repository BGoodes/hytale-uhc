package fr.bgoodes.uhc.service;

import com.hypixel.hytale.server.core.permissions.PermissionsModule;
import fr.bgoodes.uhc.ServerConfig;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class PermissionService {

    private @Nullable UUID host;
    private final Set<UUID> coHosts = new HashSet<>();

    public static final String HOST_GROUP = "uhc:Host";
    public static final String CO_HOST_GROUP = "uhc:CoHost";
    public static final String SPECTATOR_GROUP = "uhc:Spectator";
    public static final String HOST_PERMISSION = "uhc.game.host";

    public synchronized void initialize(@NotNull ServerConfig serverConfig) {
        createGroup(HOST_GROUP, serverConfig.getHost().getPermissions());
        createGroup(CO_HOST_GROUP, serverConfig.getCoHost().getPermissions());
        createGroup(SPECTATOR_GROUP, serverConfig.getSpectator().getPermissions());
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

    public synchronized boolean isCoHost(@NotNull UUID uuid) {
        return coHosts.contains(uuid);
    }

    public synchronized @NotNull Set<UUID> getCoHosts() {
        return Set.copyOf(coHosts);
    }

    public synchronized boolean addCoHost(@NotNull UUID uuid) {
        if (uuid.equals(host) || !coHosts.add(uuid)) {
            return false;
        }

        PermissionsModule.get().addUserToGroup(uuid, CO_HOST_GROUP);
        return true;
    }

    public synchronized boolean removeCoHost(@NotNull UUID uuid) {
        if (!coHosts.remove(uuid)) {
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

        if (!coHosts.contains(uuid)) {
            removeFromGroup(uuid, CO_HOST_GROUP);
        }

        removeFromGroup(uuid, SPECTATOR_GROUP);
    }

    private void removeFromGroup(UUID uuid, String group) {
        if (PermissionsModule.get().getGroupsForUser(uuid).contains(group)) {
            PermissionsModule.get().removeUserFromGroup(uuid, group);
        }
    }

    private void createGroup(String group, Set<String> permissions) {
        if (!PermissionsModule.get().getAllRegisteredGroups().contains(group)) {
            PermissionsModule.get().addGroupPermission(group, permissions);
        }
    }
}
