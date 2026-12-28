package srpmixins.config.folders.tweaks;

import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.config.folders.TweaksConfig;
import srpmixins.util.SRPVersions;

public class LureTweaks {
    public static final String NAME = "Lures and Carcasses";
    public static final String DIR = TweaksConfig.DIR + "." + NAME;

    @Config.Comment("Make Carcass point reduction amount be based on current phase, see multipliers below")
    @Config.Name(CARCASS_PHASE_DEPENDENT)
    @Config.RequiresMcRestart
    @Order(0)
    public boolean variableCarcassValues = false;
    public static final String CARCASS_PHASE_DEPENDENT = "Carcass Phase Dependent";

    @Config.Comment("Phase multiplier on carcass values (0 to 10). Default values are balanced against Carcasses having values of 1,3,10,40,100,1000 for the 6 available Carcass variants in SRPSystems cfg.")
    @Config.Name("Carcass Phase Multipliers")
    @Order(1)
    public int[] carcassPhaseMultis = {
            40,
            40,
            80,
            1000,
            6000,
            50000,
            200000,
            200000,
            200000,
            400000,
            400000
    };

    @Config.Comment("Make using Lures add their cooldown to current cooldown instead of setting it to a fixed value, possibly even reducing the cooldown by doing that")
    @Config.Name(LURES_STACK_COOLDOWN)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(2)
    public boolean lureCooldownStacking = true;
    public static final String LURES_STACK_COOLDOWN = "Lures stack cooldown";

    @Config.Comment("If enabled, disallows using lures and carcasses until the current phase at least matches their inherent phase")
    @Config.Name(BLOCK_LURES_UNTIL_RESPECTIVE_PHASE)
    @Config.RequiresMcRestart
    @Order(3)
    public boolean blockLureUntilRespPhase = false;
    public static final String BLOCK_LURES_UNTIL_RESPECTIVE_PHASE = "Block Lures until respective phase";

    @Config.Comment("If enabled, carcasses can maximally decrease the phase by 1. At max they can reduce from some phase at 99% to the phase one lower at 0%, so max the span of two entire phases. Need to use multiple carcasses to decrease by more than one phase.")
    @Config.Name(CARCASSES_DECREASE_MAX_ONE_PHASE)
    @Config.RequiresMcRestart
    @Order(4)
    public boolean decreaseMaxOnePhase = false;
    public static final String CARCASSES_DECREASE_MAX_ONE_PHASE = "Carcasses decrease max one phase";
}
