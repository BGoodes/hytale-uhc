package fr.bgoodes.uhc.page.host;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.packets.interface_.CustomPageLifetime;
import com.hypixel.hytale.protocol.packets.interface_.CustomUIEventBindingType;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.entities.player.pages.InteractiveCustomUIPage;
import com.hypixel.hytale.server.core.ui.builder.EventData;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.service.PermissionService;
import fr.bgoodes.uhc.util.UHCMessageUtil;
import fr.bgoodes.uhc.util.UHCSoundUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class CoHostPage extends InteractiveCustomUIPage<CoHostPage.Data> {

    private static final String DOCUMENT = "Host/CoHost/CoHostPage.ui";
    private static final String ROW = "Host/CheckboxRow.ui";

    private static final String REFUSED_SOUND = "SFX_Bow_No_Ammo";

    private record Entry(UUID uuid, String username, boolean online) {}

    public CoHostPage(@NotNull PlayerRef playerRef) {
        super(playerRef, CustomPageLifetime.CanDismiss, Data.CODEC);
    }

    @Override
    public void build(
            @NotNull Ref<EntityStore> ref,
            @NotNull UICommandBuilder ui,
            @NotNull UIEventBuilder events,
            @NotNull Store<EntityStore> store
    ) {
        ui.append(DOCUMENT);
        ui.set("#PageTitle.TextSpans", UHCMessageUtil.tr("uhc.page.cohost.title"));

        HostTab.append(HostTab.CO_HOSTS, playerRef, ui, events);
        StartBar.append(playerRef, ui, events);

        buildList(ui, events);
    }

    @Override
    public void handleDataEvent(@NotNull Ref<EntityStore> ref, @NotNull Store<EntityStore> store, @NotNull Data data) {
        if ("Tab".equals(data.action) && data.id != null) {
            HostTab.valueOf(data.id).open(playerRef, ref, store);
            return;
        }

        if ("Start".equals(data.action)) {
            UICommandBuilder refusal = StartBar.start(playerRef);

            if (refusal != null) {
                sendUpdate(refusal, false);
            }

            return;
        }

        UUID uuid = "Toggle".equals(data.action) ? parseUuid(data.id) : null;

        if (uuid == null || data.bool == null || data.bool == UHC.get().getPermissionService().isCoHost(uuid)) {
            return;
        }

        if (!toggle(uuid, data.bool)) {
            UHCSoundUtil.send(playerRef, REFUSED_SOUND);
        }

        UICommandBuilder ui = new UICommandBuilder();
        UIEventBuilder events = new UIEventBuilder();

        buildList(ui, events);
        sendUpdate(ui, events, false);
    }

    private boolean toggle(UUID uuid, boolean coHost) {
        PermissionService permissionService = UHC.get().getPermissionService();

        if (!permissionService.canManageCoHosts(playerRef.getUuid())) {
            return false;
        }

        PlayerRef target = Universe.get().getPlayer(uuid);

        if (coHost) {
            if (target == null || !permissionService.addCoHost(uuid, target.getUsername())) {
                return false;
            }

            UHCMessageUtil.send(target, UHCMessageUtil.tr("uhc.page.cohost.added").color(UHCMessageUtil.SUCCESS_COLOR));
            return true;
        }

        if (!permissionService.removeCoHost(uuid)) {
            return false;
        }

        if (target != null) {
            UHCMessageUtil.send(target, UHCMessageUtil.tr("uhc.page.cohost.removed").color(UHCMessageUtil.ERROR_COLOR));
        }

        return true;
    }

    private void buildList(UICommandBuilder ui, UIEventBuilder events) {
        PermissionService permissionService = UHC.get().getPermissionService();
        Map<UUID, String> coHosts = permissionService.getCoHosts();
        List<Entry> entries = new ArrayList<>();

        for (PlayerRef player : Universe.get().getPlayers()) {
            if (!permissionService.isHost(player.getUuid())) {
                entries.add(new Entry(player.getUuid(), player.getUsername(), true));
            }
        }

        coHosts.forEach((uuid, username) -> {
            if (Universe.get().getPlayer(uuid) == null) {
                entries.add(new Entry(uuid, username, false));
            }
        });

        entries.sort(Comparator.comparing(Entry::online).reversed()
                .thenComparing(Entry::username, String.CASE_INSENSITIVE_ORDER));

        ui.clear("#PlayerList");
        ui.set("#Empty.Visible", entries.isEmpty());
        ui.set("#Empty.TextSpans", UHCMessageUtil.tr("uhc.page.cohost.empty"));

        for (int i = 0; i < entries.size(); i++) {
            Entry entry = entries.get(i);
            String row = "#PlayerList[" + i + "]";

            ui.append("#PlayerList", ROW);
            ui.set(row + " #Label.TextSpans", entry.online()
                    ? Message.raw(entry.username())
                    : UHCMessageUtil.tr("uhc.page.cohost.offline").param("player", entry.username()));
            ui.set(row + " #Input.Value", coHosts.containsKey(entry.uuid()));

            events.addEventBinding(CustomUIEventBindingType.ValueChanged, row + " #Input",
                    new EventData().append("Action", "Toggle").append("Id", entry.uuid().toString())
                            .append("@Bool", row + " #Input.Value"), false);
        }
    }

    private static @Nullable UUID parseUuid(@Nullable String id) {
        try {
            return id != null ? UUID.fromString(id) : null;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public static class Data {

        public static final BuilderCodec<Data> CODEC = BuilderCodec.builder(Data.class, Data::new)
                .append(new KeyedCodec<>("Action", Codec.STRING, false),
                        (data, value) -> data.action = value,
                        (data) -> data.action).add()
                .append(new KeyedCodec<>("Id", Codec.STRING, false),
                        (data, value) -> data.id = value,
                        (data) -> data.id).add()
                .append(new KeyedCodec<>("@Bool", Codec.BOOLEAN, false),
                        (data, value) -> data.bool = value,
                        (data) -> data.bool).add()
                .build();

        private @Nullable String action;
        private @Nullable String id;
        private @Nullable Boolean bool;
    }
}
