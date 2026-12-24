package fr.bgoodes.uhc;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.codecs.set.SetCodec;

import java.util.HashSet;
import java.util.Set;

public class ServerConfig {

    public static final BuilderCodec<ServerConfig> CODEC = BuilderCodec.builder(ServerConfig.class, ServerConfig::new)
            .append(new KeyedCodec<>("Host", Host.CODEC),
                    (config, value) -> config.host = value,
                    (config) -> config.host).add()
            .append(new KeyedCodec<>("CoHost", CoHost.CODEC),
                    (config, value) -> config.coHost = value,
                    (config) -> config.coHost).add()
            .append(new KeyedCodec<>("Spectator", Spectator.CODEC),
                    (config, value) -> config.spectator = value,
                    (config) -> config.spectator).add()
            .append(new KeyedCodec<>("RequireHost", Codec.BOOLEAN),
                    (config, value) -> config.hostRequired = value,
                    (config) -> config.hostRequired).add()
            .append(new KeyedCodec<>("LobbyInstance", Codec.STRING),
                    (config, value) -> config.lobbyInstance = value,
                    (config) -> config.lobbyInstance).add()
            .append(new KeyedCodec<>("PregenerateRadius", Codec.INTEGER),
                    (config, value) -> config.pregenerateRadius = value,
                    (config) -> config.pregenerateRadius).add()
            .append(new KeyedCodec<>("SpawnMaxAttempts", Codec.INTEGER),
                    (config, value) -> config.spawnMaxAttempts = value,
                    (config) -> config.spawnMaxAttempts).add()
            .build();

    private Host host = new Host();
    private CoHost coHost = new CoHost();
    private Spectator spectator = new Spectator();
    private boolean hostRequired = false;
    private String lobbyInstance = "UHC_Lobby";
    private int spawnMaxAttempts = 20;
    private int pregenerateRadius = 0;

    public Host getHost() {
        return host;
    }

    public CoHost getCoHost() {
        return coHost;
    }

    public Spectator getSpectator() {
        return spectator;
    }

    public boolean isHostRequired() {
        return hostRequired;
    }

    public String getLobbyInstance() {
        return lobbyInstance;
    }

    public int getSpawnMaxAttempts() {
        return spawnMaxAttempts;
    }

    public int getPregenerateRadius() {
        return pregenerateRadius;
    }

    public static class Host {

        public static final BuilderCodec<Host> CODEC = BuilderCodec.builder(Host.class, Host::new)
                .append(new KeyedCodec<>("Permissions", new SetCodec<>(Codec.STRING, HashSet::new, true)),
                        (host, value) -> host.permissions = value,
                        (host) -> host.permissions).add()
                .build();

        private Set<String> permissions = Set.of(
                "uhc.host.*",
                "hytale.command.gamemode.*",
                "hytale.command.teleport.*",
                "hytale.teleport.command.tp",
                "hytale.command.give.*",
                "hytale.system.command.inventory.clear",
                "hytale.system.command.kick",
                "hytale.command.kill.*",
                "hytale.accesscontrolmodule.command.*",
                "hytale.universe.command.world",
                "hytale.universe.command.world.settings",
                "hytale.universe.command.world.settings.pregenerate.*",
                "hytale.universe.command.world.perf.*",
                "hytale.system.command.server",
                "hytale.system.command.server.stats.*",
                "hytale.system.command.stop"
        );

        public Set<String> getPermissions() {
            return permissions;
        }
    }

    public static class CoHost {

        public static final BuilderCodec<CoHost> CODEC = BuilderCodec.builder(CoHost.class, CoHost::new)
                .append(new KeyedCodec<>("Permissions", new SetCodec<>(Codec.STRING, HashSet::new, true)),
                        (coHost, value) -> coHost.permissions = value,
                        (coHost) -> coHost.permissions).add()
                .build();

        private Set<String> permissions = Set.of(
                "uhc.host.config",
                "uhc.host.broadcast",
                "uhc.host.spectate"
        );

        public Set<String> getPermissions() {
            return permissions;
        }
    }

    public static class Spectator {

        public static final BuilderCodec<Spectator> CODEC = BuilderCodec.builder(Spectator.class, Spectator::new)
                .append(new KeyedCodec<>("Permissions", new SetCodec<>(Codec.STRING, HashSet::new, true)),
                        (spectator, value) -> spectator.permissions = value,
                        (spectator) -> spectator.permissions).add()
                .build();

        private Set<String> permissions = Set.of(
                "hytale.command.spectate.watch"
        );

        public Set<String> getPermissions() {
            return permissions;
        }
    }
}
