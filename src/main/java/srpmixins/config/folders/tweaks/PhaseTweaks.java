package srpmixins.config.folders.tweaks;

import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.config.folders.TweaksConfig;

public class PhaseTweaks {
    public static final String NAME = "Phases";
    public static final String DIR = TweaksConfig.DIR + "." + NAME;

    @Config.Comment({
            "SRP does the evolution mechanic per dimension. Custom phases do it per player, per chunk region or both.",
            "Player phases: each player has their own phase and points. Cooldown, min/max days per phase, unlocks and assimilation counts are tracked per player, and players can gain or lose phases on their own.",
            "Chunk phases: each chunk region has its own phase and points. Chunk regions have no cooldown of their own and their phase changes never send messages.",
            "Using both: the phase at a position is the higher one of the nearest player and the chunk region there, except that phase -2 on either side overrides the other.",
            "Points always go through the nearest player: the player gets them first, and the chunk region only gets them if the player accepted them.",
            "Nothing gets points if no player is nearby or if either side is at phase -2.",
            "Commands target the player.",
            "Chunk phases (and with that the combination) get disabled if SRP Cotesia is loaded. Both toggles only take effect after a restart."
    })
    @Config.Name(CustomPhasesConfig.NAME)
    @Order(0)
    public CustomPhasesConfig custom = new CustomPhasesConfig();

    @Config.Comment("SRP phase configs for quick access and increase/decrease of phases")
    @Config.Name(MorePhasesConfig.NAME)
    @Order(1)
    public MorePhasesConfig morePhases = new MorePhasesConfig();

    @Config.Comment("Evolution phase point tweaks")
    @Config.Name(PhasePointsConfig.NAME)
    @Order(2)
    public PhasePointsConfig points = new PhasePointsConfig();
}
