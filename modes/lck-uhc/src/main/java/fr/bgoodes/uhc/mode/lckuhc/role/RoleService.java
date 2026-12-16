package fr.bgoodes.uhc.mode.lckuhc.role;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class RoleService {

    private final List<LCKRole> roles = new ArrayList<>();
    private final Map<UUID, LCKRole> players = new HashMap<>();

    public synchronized void register(@NotNull LCKRole role) {
        roles.add(role);
    }

    public synchronized @NotNull List<LCKRole> getRoles() {
        return List.copyOf(roles);
    }

    public void assign(@NotNull UUID uuid, @NotNull LCKRole role) {
        synchronized (this) {
            players.put(uuid, role);
        }

        role.onAssigned(uuid);
    }

    public synchronized @Nullable LCKRole getRole(@NotNull UUID uuid) {
        return players.get(uuid);
    }

    public synchronized boolean hasRole(@NotNull UUID uuid, @NotNull LCKRole role) {
        return players.get(uuid) == role;
    }
}
