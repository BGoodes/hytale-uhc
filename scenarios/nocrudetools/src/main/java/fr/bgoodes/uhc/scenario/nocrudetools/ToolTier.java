package fr.bgoodes.uhc.scenario.nocrudetools;

public enum ToolTier {

    COPPER("Copper"),
    IRON("Iron"),
    THORIUM("Thorium"),
    COBALT("Cobalt"),
    ADAMANTITE("Adamantite"),
    MITHRIL("Mithril");

    private final String material;

    ToolTier(String material) {
        this.material = material;
    }

    public String getMaterial() {
        return material;
    }
}
