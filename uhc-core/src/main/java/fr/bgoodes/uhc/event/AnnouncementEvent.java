package fr.bgoodes.uhc.event;

import com.hypixel.hytale.event.IEvent;
import fr.bgoodes.uhc.service.hud.model.Title;
import org.jetbrains.annotations.Nullable;

public abstract class AnnouncementEvent implements IEvent<Void> {

    public static final String DEFAULT_SOUND = "SFX_Drum_Stinger";

    private @Nullable Title title;
    private @Nullable String sound;

    protected AnnouncementEvent(@Nullable Title title) {
        this(title, DEFAULT_SOUND);
    }

    protected AnnouncementEvent(@Nullable Title title, @Nullable String sound) {
        this.title = title;
        this.sound = sound;
    }

    public @Nullable Title getTitle() {
        return title;
    }

    public void setTitle(@Nullable Title title) {
        this.title = title;
    }

    public @Nullable String getSound() {
        return sound;
    }

    public void setSound(@Nullable String sound) {
        this.sound = sound;
    }
}
