package fr.bgoodes.uhc.page.host.row;

import com.hypixel.hytale.protocol.packets.interface_.CustomUIEventBindingType;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.ui.builder.EventData;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.event.option.OptionChangeEvent;
import fr.bgoodes.uhc.service.config.impl.game.BorderPhasesOption;
import fr.bgoodes.uhc.service.config.impl.option.KitOption;
import fr.bgoodes.uhc.service.config.impl.option.BooleanOption;
import fr.bgoodes.uhc.service.config.impl.option.EnumOption;
import fr.bgoodes.uhc.service.config.impl.option.FloatOption;
import fr.bgoodes.uhc.service.config.impl.option.IntOption;
import fr.bgoodes.uhc.service.config.impl.option.LongOption;
import fr.bgoodes.uhc.service.config.model.Option;
import fr.bgoodes.uhc.util.UHCMessageUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class OptionRows {

    private OptionRows() {}

    public static int append(
            Option<?> option,
            String labelKey,
            String list, int index,
            UICommandBuilder ui,
            UIEventBuilder events
    ) {
        Message label = UHCMessageUtil.tr(labelKey);
        String row = list + "[" + index + "]";
        String input = row + " #Input";
        EventData data = new EventData().append("Action", "Option").append("Id", option.getKey());

        switch (option) {
            case IntOption intOption -> {
                ui.append(list, "Host/NumberRow.ui");
                ui.set(input + ".Value", String.valueOf(intOption.get()));
                data.append("@Text", input + ".Value");
            }
            case LongOption longOption -> {
                ui.append(list, "Host/NumberRow.ui");
                ui.set(input + ".Value", String.valueOf(longOption.get()));
                data.append("@Text", input + ".Value");
            }
            case FloatOption floatOption -> {
                ui.append(list, "Host/NumberRow.ui");
                ui.set(input + ".Value", String.valueOf(floatOption.get()));
                data.append("@Text", input + ".Value");
            }
            case BooleanOption booleanOption -> {
                ui.append(list, "Host/CheckboxRow.ui");
                ui.set(input + ".Value", booleanOption.get());
                data.append("@Bool", input + ".Value");
            }

            case EnumOption<?> enumOption -> {
                return EnumRows.append(enumOption, labelKey, list, index, ui, events);
            }

            case BorderPhasesOption phasesOption -> {
                return PhaseRows.append(phasesOption, list, index, ui, events);
            }

            case KitOption kitOption -> {
                return InventoryRows.append(kitOption, label, list, index, ui, events);
            }
            
            default -> {
                UHC.LOGGER.atWarning().log("Option %s cannot be displayed, type %s is not supported.", option.getKey(), option.getClass().getSimpleName());
                return 0;
            }
        }

        ui.set(row + " #Label.TextSpans", label);

        if (option instanceof BooleanOption) {
            events.addEventBinding(CustomUIEventBindingType.ValueChanged, input, data, false);
        } else {
            events.addEventBinding(CustomUIEventBindingType.FocusLost, input, data, false);
            events.addEventBinding(CustomUIEventBindingType.Validating, input, data, false);
        }

        return 1;
    }

    public static boolean update(Option<?> option, String list, int index, UICommandBuilder ui) {
        String input = list + "[" + index + "] #Input.Value";

        switch (option) {
            case IntOption intOption -> ui.set(input, String.valueOf(intOption.get()));
            case LongOption longOption -> ui.set(input, String.valueOf(longOption.get()));
            case FloatOption floatOption -> ui.set(input, String.valueOf(floatOption.get()));
            case BooleanOption booleanOption -> ui.set(input, booleanOption.get());
            case EnumOption<?> enumOption -> EnumRows.update(enumOption, list, index, ui);
            case KitOption _ -> {}
            default -> {
                return false;
            }
        }

        return true;
    }

    public static @Nullable OptionChangeEvent request(
            @NotNull Option<?> option,
            @Nullable String text,
            @Nullable Boolean bool,
            @Nullable String phase,
            @Nullable String field,
            @NotNull PlayerRef source
    ) {
        try {
            return switch (option) {
                case IntOption intOption when text != null -> new OptionChangeEvent(source, intOption, Integer.parseInt(text.trim()));
                case LongOption longOption when text != null -> new OptionChangeEvent(source, longOption, Long.parseLong(text.trim()));
                case FloatOption floatOption when text != null -> new OptionChangeEvent(source, floatOption, Float.parseFloat(text.trim().replace(',', '.')));
                case BooleanOption booleanOption when bool != null -> new OptionChangeEvent(source, booleanOption, bool);
                case EnumOption<?> enumOption when text != null -> EnumRows.request(enumOption, text, source);
                case BorderPhasesOption phasesOption when phase != null && field != null -> PhaseRows.request(phasesOption, phase, field, text, source);
                default -> null;
            };
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
