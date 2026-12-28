package srpmixins.config.folders.fixes;

import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;

import java.util.List;
import srpmixins.config.folders.FixesConfig;
import srpmixins.util.SRPVersions;

public class PhaseFixes {
    public static final String NAME = "Phases and Points";
    public static final String DIR = FixesConfig.DIR + "." + NAME;

    @Config.Comment("Limit point reduction from parasite kills to the min point value for each phase, stopping unintended phase decreases")
    @Config.Name(FIX_PHASE_POINT_REDUCTION)
    @Config.RequiresMcRestart
    @Order(0)
    public boolean limitPointReduction = true;
    public static final String FIX_PHASE_POINT_REDUCTION = "Fix phase point reduction";

    @Config.Comment("SRP sometimes gets Evolution Data on clientside which overrides the current evolution phase in single player. Enable to stop this from happening")
    @Config.Name(FIX_PHASE_RESETS)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(1)
    public boolean fixPhaseResets = true;
    public static final String FIX_PHASE_RESETS = "Fix Phase Resets";

    @Config.Comment("SRP doesn't prevent getting Node Data on clientside which would override the current node/colony data in single player. Nothing in SRP code actually does that, but SRP addon mods might. Enable to prevent this from happening.")
    @Config.Name(FIX_NODE_RESETS)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(2)
    public boolean fixNodeResets = true;
    public static final String FIX_NODE_RESETS = "Fix Node Resets";

    @Config.Comment("If Adapted mobs spawn and instantly despawn again due to distance to a player, SRP still gives players point penalty. This fixes it.")
    @Config.Name(FIX_ADAPTED_PENALTY_ON_INSTANT_DESPAWN)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(3)
    public boolean fixAdaptedPenaltyInstantDespawn = true;
    public static final String FIX_ADAPTED_PENALTY_ON_INSTANT_DESPAWN = "Fix Adapted Penalty on Instant Despawn";

    @Config.Comment("Allows using parasite names instead of ids for the SRParasitesSystems.cfg \"Evolution Parasite Lock List\".\n" +
            "Also checks for currphase >= lockphase instead of only currphase == lockphase as SRP does (only matters when using commands or high dim starting phases).")
    @Config.Name(FIX_PARASITES_UNLOCKING)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(4)
    public boolean unlockOnHigherPhases = true;
    public static final String FIX_PARASITES_UNLOCKING = "Fix Parasites Unlocking";
}
