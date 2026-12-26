package fr.bgoodes.uhc.service.config.impl.game;

import fr.bgoodes.uhc.service.config.impl.option.KitOption;
import fr.bgoodes.uhc.service.config.model.UHCConfig;
import fr.bgoodes.uhc.service.team.TeamColor;
import fr.bgoodes.uhc.service.config.impl.option.BooleanOption;
import fr.bgoodes.uhc.service.config.impl.option.FloatOption;
import fr.bgoodes.uhc.service.config.impl.option.IntOption;

public class GameConfig extends UHCConfig {

    public static final String CONFIG_ID = "uhc";

    public final IntOption teamSize = add(new IntOption("TeamSize", 1, 1, 100));
    public final IntOption teamCount = add(new IntOption("TeamCount", 4, 2, TeamColor.values().length));
    public final BooleanOption teamChoice = add(new BooleanOption("TeamChoice", false));
    public final BooleanOption teammatesOnMap = add(new BooleanOption("TeammatesOnMap", true));

    public final BooleanOption teamSpawnTogether = add(new BooleanOption("TeamSpawnTogether", true));
    public final IntOption spawnRadius = add(new IntOption("SpawnRadius", 500, 0, 10000));
    public final IntOption pregenerateRadius = add(new IntOption("PregenerateRadius", 0, 0, 3000));

    public final KitOption startInventory = add(new KitOption("StartInventory"));
    public final KitOption deathItems = add(new KitOption("DeathItems"));

    public final IntOption invincibilityTime = add(new IntOption("InvincibilityTime", 60, 0, 3600));
    public final IntOption pvpTime = add(new IntOption("PvpTime", 600, 0, 7200));

    public final IntOption borderStartRadius = add(new IntOption("BorderStartRadius", 1600, 50, 10000));
    public final FloatOption borderDamage = add(new FloatOption("BorderDamage", 10f, 0f, 100f));
    public final BorderPhasesOption borderPhases = add(new BorderPhasesOption("BorderPhases", new BorderPhase(2400, 100, 1)));

    public final IntOption disconnectTimeout = add(new IntOption("DisconnectTimeout", 300, 0, 3600));
    public final BooleanOption scenariosVisible = add(new BooleanOption("ScenariosVisible", true));
    public final BooleanOption chat = add(new BooleanOption("Chat", true));

    public final BooleanOption proximityChat = add(new BooleanOption("ProximityChat", false));
    public final IntOption proximityChatDistance = add(new IntOption("ProximityChatDistance", 50, 5, 200));
}
