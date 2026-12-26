package fr.bgoodes.uhc.page.host;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.packets.interface_.CustomPageLifetime;
import com.hypixel.hytale.protocol.packets.interface_.CustomUIEventBindingType;
import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.pages.InteractiveCustomUIPage;
import com.hypixel.hytale.server.core.ui.builder.EventData;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.event.preset.PresetLoadEvent;
import fr.bgoodes.uhc.service.preset.PresetService;
import fr.bgoodes.uhc.service.preset.model.IPresetStorage;
import fr.bgoodes.uhc.util.UHCMessageUtil;
import fr.bgoodes.uhc.util.UHCSoundUtil;
import org.bson.BsonDocument;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public class PresetPage extends InteractiveCustomUIPage<PresetPage.Data> {

    private static final String DOCUMENT = "Host/Preset/PresetPage.ui";
    private static final String ROW = "Host/Preset/Row.ui";

    private static final String REFUSED_SOUND = "SFX_Bow_No_Ammo";

    public PresetPage(@NotNull PlayerRef playerRef) {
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
        ui.set("#PageTitle.TextSpans", UHCMessageUtil.tr("uhc.page.preset.title"));
        ui.set("#NameLabel.TextSpans", UHCMessageUtil.tr("uhc.page.preset.name"));
        ui.set("#SaveButton.TextSpans", UHCMessageUtil.tr("uhc.page.preset.save"));
        ui.set("#Empty.TextSpans", UHCMessageUtil.tr("uhc.page.preset.empty"));

        HostTab.append(HostTab.PRESETS, playerRef, ui, events);
        StartBar.append(playerRef, ui, events);

        events.addEventBinding(CustomUIEventBindingType.Activating, "#SaveButton",
                new EventData().append("Action", "Save").append("@Text", "#NameInput.Value"), false);

        refresh(ref, store);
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

        PresetService presetService = UHC.get().getPresetService();
        IPresetStorage storage = presetService.getStorage();
        UUID owner = playerRef.getUuid();
        String name = "Save".equals(data.action) ? data.text : data.id;

        if (name == null || !presetService.isValidName(name.trim())) {
            showError(UHCMessageUtil.tr("uhc.page.preset.invalid"));
            return;
        }

        String preset = name.trim();

        switch (data.action) {
            case "Save" -> await(storage.save(owner, preset, UHC.get().getConfigService().encode()), ref, store, _ -> {
                showSuccess(UHCMessageUtil.tr("uhc.page.preset.saved").param("preset", preset));
                refresh(ref, store);
            });
            case "Load" -> await(storage.load(owner, preset), ref, store, document -> load(preset, document));
            case "Delete" -> await(storage.delete(owner, preset), ref, store, _ -> {
                showSuccess(UHCMessageUtil.tr("uhc.page.preset.deleted").param("preset", preset));
                refresh(ref, store);
            });
            case null, default -> {}
        }
    }

    private void load(String name, @Nullable BsonDocument document) {
        if (document == null) {
            showError(UHCMessageUtil.tr("uhc.page.preset.error"));
            return;
        }

        PresetLoadEvent event = HytaleServer.get().getEventBus()
                .dispatchFor(PresetLoadEvent.class)
                .dispatch(new PresetLoadEvent(playerRef, document));

        if (event.isCancelled()) {
            showError(UHCMessageUtil.tr("uhc.page.preset.refused").param("preset", name));
        } else if (event.getRefused() > 0) {
            showError(UHCMessageUtil.tr("uhc.page.preset.partial").param("preset", name).param("count", event.getRefused()));
        } else {
            showSuccess(UHCMessageUtil.tr("uhc.page.preset.loaded").param("preset", name));
        }
    }

    private void refresh(Ref<EntityStore> ref, Store<EntityStore> store) {
        await(UHC.get().getPresetService().getStorage().list(playerRef.getUuid()), ref, store, this::showList);
    }

    private void showList(List<String> names) {
        List<String> sorted = names.stream().sorted(String.CASE_INSENSITIVE_ORDER).toList();
        UICommandBuilder ui = new UICommandBuilder();
        UIEventBuilder events = new UIEventBuilder();

        ui.clear("#PresetList");
        ui.set("#Empty.Visible", sorted.isEmpty());

        for (int i = 0; i < sorted.size(); i++) {
            String name = sorted.get(i);
            String row = "#PresetList[" + i + "]";

            ui.append("#PresetList", ROW);
            ui.set(row + " #Label.TextSpans", Message.raw(name));
            ui.set(row + " #LoadButton.TextSpans", UHCMessageUtil.tr("uhc.page.preset.load"));
            ui.set(row + " #DeleteButton.TextSpans", UHCMessageUtil.tr("uhc.page.preset.delete"));

            events.addEventBinding(CustomUIEventBindingType.Activating, row + " #LoadButton",
                    new EventData().append("Action", "Load").append("Id", name), false);
            events.addEventBinding(CustomUIEventBindingType.Activating, row + " #DeleteButton",
                    new EventData().append("Action", "Delete").append("Id", name), false);
        }

        sendUpdate(ui, events, false);
    }

    private void showSuccess(Message message) {
        showStatus(message.color(UHCMessageUtil.SUCCESS_COLOR));
    }

    private void showError(Message message) {
        showStatus(message.color(UHCMessageUtil.ERROR_COLOR));
        UHCSoundUtil.send(playerRef, REFUSED_SOUND);
    }

    private void showStatus(Message message) {
        UICommandBuilder ui = new UICommandBuilder();
        ui.set("#Status.TextSpans", message);
        sendUpdate(ui, false);
    }

    private <T> void await(CompletableFuture<T> future, Ref<EntityStore> ref, Store<EntityStore> store, Consumer<T> action) {
        future.whenComplete((result, error) -> store.getExternalData().getWorld().execute(() -> {
            if (error != null) {
                UHC.LOGGER.atWarning().withCause(error).log("Preset storage failed.");
            }

            Player player = ref.isValid() ? store.getComponent(ref, Player.getComponentType()) : null;

            if (player == null || player.getPageManager().getCustomPage() != this) {
                return;
            }

            if (error != null) {
                showError(UHCMessageUtil.tr("uhc.page.preset.error"));
            } else {
                action.accept(result);
            }
        }));
    }

    public static class Data {

        public static final BuilderCodec<Data> CODEC = BuilderCodec.builder(Data.class, Data::new)
                .append(new KeyedCodec<>("Action", Codec.STRING, false),
                        (data, value) -> data.action = value,
                        (data) -> data.action).add()
                .append(new KeyedCodec<>("Id", Codec.STRING, false),
                        (data, value) -> data.id = value,
                        (data) -> data.id).add()
                .append(new KeyedCodec<>("@Text", Codec.STRING, false),
                        (data, value) -> data.text = value,
                        (data) -> data.text).add()
                .build();

        private @Nullable String action;
        private @Nullable String id;
        private @Nullable String text;
    }
}
