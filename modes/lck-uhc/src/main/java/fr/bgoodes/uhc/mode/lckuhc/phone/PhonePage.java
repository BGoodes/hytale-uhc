package fr.bgoodes.uhc.mode.lckuhc.phone;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.packets.interface_.CustomPageLifetime;
import com.hypixel.hytale.server.core.entity.entities.player.pages.BasicCustomUIPage;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import fr.bgoodes.uhc.UHC;
import fr.bgoodes.uhc.mode.lckuhc.LCKUHC;
import fr.bgoodes.uhc.mode.lckuhc.role.LCKRole;
import fr.bgoodes.uhc.mode.lckuhc.util.LCKPhoneUtil;
import fr.bgoodes.uhc.service.state.impl.PlayingState;
import fr.bgoodes.uhc.util.UHCMessageUtil;
import fr.bgoodes.uhc.util.UHCTimeUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class PhonePage extends BasicCustomUIPage {

    private static final String DOCUMENT = "LCK/Phone/Phone.ui";

    private static final Set<PhonePage> OPEN_PAGES = ConcurrentHashMap.newKeySet();

    private final @Nullable LCKRole role;

    public PhonePage(@NotNull PlayerRef playerRef, @Nullable LCKRole role) {
        super(playerRef, CustomPageLifetime.CanDismiss);
        this.role = role;
    }

    public static void refreshAll() {
        OPEN_PAGES.forEach(PhonePage::refresh);
    }

    @Override
    public void build(@NotNull UICommandBuilder ui) {
        OPEN_PAGES.add(this);

        ui.append(DOCUMENT);
        ui.set("#TimeLabel.Text", formatTime());
        ui.set("#DescriptionLabel.Visible", role != null);

        if (role == null) {
            ui.set("#RoleLabel.TextSpans", UHCMessageUtil.tr("%s.phone.noRole".formatted(LCKUHC.MODE_ID)));
            return;
        }

        ui.set("#RoleLabel.TextSpans", role.getDisplayName());
        ui.set("#DescriptionLabel.TextSpans", role.getDescription());
    }

    @Override
    public void onDismiss(@NotNull Ref<EntityStore> ref, @NotNull Store<EntityStore> store) {
        OPEN_PAGES.remove(this);
        LCKPhoneUtil.lower(playerRef);
    }

    private void refresh() {
        Ref<EntityStore> ref = playerRef.getReference();

        if (ref == null || !ref.isValid()) {
            return;
        }

        UICommandBuilder ui = new UICommandBuilder();
        ui.set("#TimeLabel.Text", formatTime());

        ref.getStore().getExternalData().getWorld().execute(() -> {
            if (ref.isValid() && OPEN_PAGES.contains(this)) {
                sendUpdate(ui);
            }
        });
    }

    private static String formatTime() {
        int time = UHC.get().getStateService().getCurrentState() instanceof PlayingState state ? state.getTime() : 0;
        return UHCTimeUtil.formatDuration(time);
    }
}
