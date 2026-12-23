package fr.bgoodes.uhc.event.game;

import fr.bgoodes.uhc.event.AnnouncementEvent;

public class BorderShrunkEvent extends AnnouncementEvent {

    private final double radius;

    public BorderShrunkEvent(double radius) {
        super(null, null);

        this.radius = radius;
    }

    public double getRadius() {
        return radius;
    }
}
