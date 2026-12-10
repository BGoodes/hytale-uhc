package fr.bgoodes.uhc.page.host.row;

import com.hypixel.hytale.protocol.packets.interface_.CustomUIEventBindingType;
import com.hypixel.hytale.server.core.ui.DropdownEntryInfo;
import com.hypixel.hytale.server.core.ui.LocalizableString;
import com.hypixel.hytale.server.core.ui.builder.EventData;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import fr.bgoodes.uhc.event.option.OptionChangeEvent;
import fr.bgoodes.uhc.service.config.impl.option.EnumOption;
import fr.bgoodes.uhc.util.UHCMessageUtil;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

final class EnumRows {

    private EnumRows() {}

    static int append(
            EnumOption<?> option,
            String labelKey,
            String list, int index,
            UICommandBuilder ui,
            UIEventBuilder events
    ) {
        String row = list + "[" + index + "]";
        String input = row + " #Input";

        ui.append(list, "Host/DropdownRow.ui");
        ui.set(row + " #Label.TextSpans", UHCMessageUtil.tr(labelKey));
        ui.set(input + ".Entries", entries(option, labelKey));
        ui.set(input + ".Value", option.get().name());

        events.addEventBinding(CustomUIEventBindingType.ValueChanged, input,
                new EventData().append("Action", "Option").append("Id", option.getKey()).append("@Text", input + ".Value"), false);

        return 1;
    }

    static void update(EnumOption<?> option, String list, int index, UICommandBuilder ui) {
        ui.set(list + "[" + index + "] #Input.Value", option.get().name());
    }

    static <E extends Enum<E>> @Nullable OptionChangeEvent request(EnumOption<E> option, String text, PlayerRef source) {
        E value = option.parse(text);
        return value != null ? new OptionChangeEvent(source, option, value) : null;
    }

    private static List<DropdownEntryInfo> entries(EnumOption<?> option, String labelKey) {
        List<DropdownEntryInfo> entries = new ArrayList<>();

        for (Enum<?> value : option.getValues()) {
            entries.add(new DropdownEntryInfo(LocalizableString.fromMessageId(labelKey + "." + value.name()), value.name()));
        }

        return entries;
    }
}
