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
import com.hypixel.hytale.server.core.entity.entities.player.pages.CustomUIPage;
import com.hypixel.hytale.server.core.entity.entities.player.pages.InteractiveCustomUIPage;
import com.hypixel.hytale.server.core.ui.Value;
import com.hypixel.hytale.server.core.ui.builder.EventData;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.event.option.OptionChangeEvent;
import fr.bgoodes.uhc.page.host.row.InventoryRows;
import fr.bgoodes.uhc.page.host.row.OptionRows;
import fr.bgoodes.uhc.service.config.impl.game.BorderPhasesOption;
import fr.bgoodes.uhc.service.config.impl.game.KitOption;
import fr.bgoodes.uhc.service.config.model.Option;
import fr.bgoodes.uhc.service.config.model.ScenarioConfig;
import fr.bgoodes.uhc.service.scenario.ScenarioService;
import fr.bgoodes.uhc.service.scenario.UHCScenario;
import fr.bgoodes.uhc.util.UHCMessageUtil;
import fr.bgoodes.uhc.util.UHCSoundUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public class ScenarioPage extends InteractiveCustomUIPage<ScenarioPage.Data> {

    private static final String DOCUMENT = "Host/Scenario/ScenarioPage.ui";
    private static final String CARD = "Host/Scenario/Card.ui";

    private static final String CATEGORY_BUTTON = "Host/CategoryButton.ui";
    private static final Value<String> FILTER_STYLE = Value.ref(CATEGORY_BUTTON, "LabelStyle");
    private static final Value<String> FILTER_SELECTED_STYLE = Value.ref(CATEGORY_BUTTON, "SelectedLabelStyle");

    private static final Value<String> CARD_OFF_STYLE = Value.ref(CARD, "OffStyle");
    private static final Value<String> CARD_ON_STYLE = Value.ref(CARD, "OnStyle");

    private static final Value<String> OPTIONS_OFF_STYLE = Value.ref(CARD, "OptionsOffStyle");
    private static final Value<String> OPTIONS_ON_STYLE = Value.ref(CARD, "OptionsOnStyle");
    private static final Value<String> OPTIONS_LOCKED_STYLE = Value.ref(CARD, "OptionsLockedStyle");
    private static final String OPTIONS_ICON = "Icons/ItemCategories/Items-Tools.png";

    private static final String REFUSED_SOUND = "SFX_Bow_No_Ammo";

    private boolean enabledOnly = false;
    private String search = "";
    private @Nullable UHCScenario selected;
    private final Map<Option<?>, Integer> rows = new HashMap<>();

    public ScenarioPage(@NotNull PlayerRef playerRef) {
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
        ui.set("#PageTitle.TextSpans", UHCMessageUtil.tr("uhc.page.scenario.title"));
        ui.set("#BackToGrid.TextSpans", UHCMessageUtil.tr("uhc.page.scenario.back"));

        HostTab.append(HostTab.SCENARIOS, playerRef, ui, events);

        events.addEventBinding(CustomUIEventBindingType.Activating, "#FilterAll",
                new EventData().append("Action", "Filter").append("Id", "All"));
        events.addEventBinding(CustomUIEventBindingType.Activating, "#FilterEnabled",
                new EventData().append("Action", "Filter").append("Id", "Enabled"));
        events.addEventBinding(CustomUIEventBindingType.ValueChanged, "#SearchInput",
                new EventData().append("Action", "Search").append("@Text", "#SearchInput.Value"), false);
        events.addEventBinding(CustomUIEventBindingType.Activating, "#BackToGrid",
                new EventData().append("Action", "Back"));

        search = "";

        if (selected != null) {
            openOptions(selected.getId(), ui, events);
        } else {
            buildGrid(ui, events);
        }
    }

    @Override
    public void handleDataEvent(@NotNull Ref<EntityStore> ref, @NotNull Store<EntityStore> store, @NotNull Data data) {
        if ("Tab".equals(data.action) && data.id != null) {
            HostTab.valueOf(data.id).open(playerRef, ref, store);
            return;
        }

        if ("Options".equals(data.action) && openCustomOptions(data.id, ref, store)) {
            return;
        }

        if ("EditItems".equals(data.action) && editItems(data.id, ref, store)) {
            return;
        }

        UICommandBuilder ui = new UICommandBuilder();
        UIEventBuilder events = new UIEventBuilder();

        switch (data.action) {
            case "Filter" -> {
                enabledOnly = "Enabled".equals(data.id);
                buildGrid(ui, events);
            }
            case "Search" -> {
                search = data.text != null ? data.text.toLowerCase(Locale.ROOT).replace(" ", "") : "";
                buildGrid(ui, events);
            }
            case "Toggle" -> {
                toggle(data.id);
                buildGrid(ui, events);
            }
            case "Options" -> openOptions(data.id, ui, events);
            case "Back" -> {
                selected = null;
                buildGrid(ui, events);
            }
            case "Option" -> changeOption(data, ui, events);
            case null, default -> {}
        }

        sendUpdate(ui, events, false);
    }

    public void refresh(@NotNull Option<?> option) {
        UICommandBuilder ui = new UICommandBuilder();
        UIEventBuilder events = new UIEventBuilder();

        if (selected == null) {
            boolean toggle = UHC.get().getScenarioService().getScenarios().stream()
                    .anyMatch(scenario -> scenario.getConfig().enabled == option);

            if (!toggle) {
                return;
            }

            buildGrid(ui, events);
        } else {
            Integer row = rows.get(option);

            if (row == null) {
                return;
            }

            if (!OptionRows.update(option, "#OptionList", row, ui)) {
                buildOptions(ui, events);
            }
        }

        sendUpdate(ui, events, false);
    }

    private void buildGrid(UICommandBuilder ui, UIEventBuilder events) {
        ScenarioService scenarioService = UHC.get().getScenarioService();
        List<UHCScenario> shown = scenarioService.getScenarios().stream()
                .filter(scenario -> !enabledOnly || scenario.isEnabled())
                .filter(scenario -> scenario.getId().toLowerCase(Locale.ROOT).contains(search))
                .sorted(Comparator.comparing(UHCScenario::getId))
                .toList();

        ui.set("#GridView.Visible", true);
        ui.set("#OptionsView.Visible", false);

        ui.set("#FilterAll.TextSpans", UHCMessageUtil.tr("uhc.page.scenario.filter.all"));
        ui.set("#FilterEnabled.TextSpans", UHCMessageUtil.tr("uhc.page.scenario.filter.enabled")
                .param("count", scenarioService.getEnabledScenarios().size()));
        ui.set("#FilterAll.Style", enabledOnly ? FILTER_STYLE : FILTER_SELECTED_STYLE);
        ui.set("#FilterEnabled.Style", enabledOnly ? FILTER_SELECTED_STYLE : FILTER_STYLE);

        ui.set("#Empty.Visible", shown.isEmpty());
        ui.set("#Empty.TextSpans", UHCMessageUtil.tr("uhc.page.scenario.empty"));

        ui.clear("#ScenarioGrid");

        for (int i = 0; i < shown.size(); i++) {
            UHCScenario scenario = shown.get(i);
            Message conflict = scenarioService.findConflict(scenario);
            boolean locked = !scenario.isEnabled() && conflict != null;
            boolean hasOptions = !options(scenario).isEmpty();
            String card = "#ScenarioGrid[" + i + "]";

            ui.append("#ScenarioGrid", CARD);
            ui.set(card + " #Toggle.TextSpans", scenario.getDisplayName());
            ui.set(card + " #Toggle.Style", scenario.isEnabled() ? CARD_ON_STYLE : CARD_OFF_STYLE);
            ui.set(card + " #Toggle.Disabled", locked);
            ui.set(card + " #Options.Visible", hasOptions);
            ui.set(card + " #Toggle.TooltipTextSpans", tooltip(scenario, locked ? conflict : null));

            events.addEventBinding(CustomUIEventBindingType.Activating, card + " #Toggle",
                    new EventData().append("Action", "Toggle").append("Id", scenario.getId()), false);

            if (hasOptions) {
                ui.set(card + " #Options.Style", locked ? OPTIONS_LOCKED_STYLE : scenario.isEnabled() ? OPTIONS_ON_STYLE : OPTIONS_OFF_STYLE);
                ui.set(card + " #OptionsIcon.AssetPath", OPTIONS_ICON);

                events.addEventBinding(CustomUIEventBindingType.Activating, card + " #Options",
                        new EventData().append("Action", "Options").append("Id", scenario.getId()), false);
            }
        }
    }

    private void toggle(@Nullable String id) {
        UHCScenario scenario = id != null ? UHC.get().getScenarioService().getScenario(id) : null;

        if (scenario == null) {
            return;
        }

        ScenarioConfig config = scenario.getConfig();

        OptionChangeEvent event = HytaleServer.get().getEventBus()
                .dispatchFor(OptionChangeEvent.class)
                .dispatch(new OptionChangeEvent(playerRef, config.enabled, !config.enabled.get()));

        if (event.isCancelled()) {
            UHCSoundUtil.send(playerRef, REFUSED_SOUND);
        }
    }

    private boolean openCustomOptions(@Nullable String id, Ref<EntityStore> ref, Store<EntityStore> store) {
        UHCScenario scenario = id != null ? UHC.get().getScenarioService().getScenario(id) : null;
        Player player = store.getComponent(ref, Player.getComponentType());
        CustomUIPage page = scenario != null ? scenario.createOptionsPage(playerRef) : null;

        if (player == null || page == null) {
            return false;
        }

        player.getPageManager().openCustomPage(ref, store, page);
        return true;
    }

    private boolean editItems(@Nullable String id, Ref<EntityStore> ref, Store<EntityStore> store) {
        if (selected == null) {
            return false;
        }

        for (Option<?> option : options(selected)) {
            if (option.getKey().equals(id) && option instanceof KitOption kit) {
                return InventoryRows.edit(kit, this, playerRef, ref, store);
            }
        }

        return false;
    }

    private void openOptions(@Nullable String id, UICommandBuilder ui, UIEventBuilder events) {
        selected = id != null ? UHC.get().getScenarioService().getScenario(id) : null;

        if (selected == null) {
            buildGrid(ui, events);
            return;
        }

        ui.set("#GridView.Visible", false);
        ui.set("#OptionsView.Visible", true);
        ui.set("#ScenarioTitle.TextSpans", selected.getDisplayName());

        buildOptions(ui, events);
    }

    private void buildOptions(UICommandBuilder ui, UIEventBuilder events) {
        if (selected == null) {
            return;
        }

        ui.clear("#OptionList");
        rows.clear();

        int row = 0;

        for (Option<?> option : options(selected)) {
            rows.put(option, row);
            row += OptionRows.append(option, labelKey(selected, option), "#OptionList", row, ui, events);
        }
    }

    private void changeOption(Data data, UICommandBuilder ui, UIEventBuilder events) {
        if (selected == null) {
            return;
        }

        for (Option<?> option : options(selected)) {
            if (!option.getKey().equals(data.id)) {
                continue;
            }

            OptionChangeEvent event = OptionRows.request(option, data.text, data.bool, data.phase, data.field, playerRef);

            if (event == null) {
                UHCSoundUtil.send(playerRef, REFUSED_SOUND);
                buildOptions(ui, events);
                return;
            }

            if (Objects.deepEquals(event.getNewValue(), option.get())) {
                return;
            }

            HytaleServer.get().getEventBus().dispatchFor(OptionChangeEvent.class).dispatch(event);

            if (event.isCancelled()) {
                UHCSoundUtil.send(playerRef, REFUSED_SOUND);
                buildOptions(ui, events);
            } else if (option instanceof BorderPhasesOption) {
                buildOptions(ui, events);
            }

            return;
        }
    }

    private static Message tooltip(UHCScenario scenario, @Nullable Message conflict) {
        if (conflict == null) {
            return scenario.getDescription();
        }

        return Message.join(scenario.getDescription(), Message.raw("\n\n"),
                UHCMessageUtil.tr("uhc.page.scenario.incompatible").param("scenario", conflict));
    }

    private static List<Option<?>> options(UHCScenario scenario) {
        ScenarioConfig config = scenario.getConfig();
        return config.getOptions().stream().filter(option -> option != config.enabled).toList();
    }

    private static String labelKey(UHCScenario scenario, Option<?> option) {
        return "scenario.%s.option.%s".formatted(scenario.getId(), option.getKey());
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
                .append(new KeyedCodec<>("@Bool", Codec.BOOLEAN, false),
                        (data, value) -> data.bool = value,
                        (data) -> data.bool).add()
                .append(new KeyedCodec<>("Phase", Codec.STRING, false),
                        (data, value) -> data.phase = value,
                        (data) -> data.phase).add()
                .append(new KeyedCodec<>("Field", Codec.STRING, false),
                        (data, value) -> data.field = value,
                        (data) -> data.field).add()
                .build();

        private @Nullable String action;
        private @Nullable String id;
        private @Nullable String text;
        private @Nullable Boolean bool;
        private @Nullable String phase;
        private @Nullable String field;
    }
}
