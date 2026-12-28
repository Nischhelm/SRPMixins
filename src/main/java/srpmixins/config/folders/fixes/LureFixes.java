package srpmixins.config.folders.fixes;

import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.config.folders.FixesConfig;
import srpmixins.util.SRPVersions;

public class LureFixes {
    public static final String NAME = "Lures and Carcasses";
    public static final String DIR = FixesConfig.DIR + "." + NAME;

    @Config.Comment("Make Carcasses reduce points while cooldown is active")
    @Config.Name(FIX_CARCASSES_NOT_WORKING_DURING_COOLDOWN)
    @Config.RequiresMcRestart
    @Order(0)
    public boolean fixCarcassDuringCooldown = true;
    public static final String FIX_CARCASSES_NOT_WORKING_DURING_COOLDOWN = "Fix Carcasses not working during cooldown";

    @Config.Comment("When using faint lures, SRP also calls setCooldown for lures 9 and 10 (they forgot to set a break). This fixes it.")
    @Config.Name(FIX_COOLDOWN_OVERFLOW)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(1)
    public boolean fixCooldownOverflow = true;
    public static final String FIX_COOLDOWN_OVERFLOW = "Fix Cooldown Overflow";

    @Config.Comment("Carcasses spawn scents with a certain level dependent on their own level. These scents will fall back to lvl 0 once they get updated once. This fixes it.")
    @Config.Name(FIX_CARCASS_SCENT_LEVEL)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(2)
    public boolean fixCarcassScentLvl = true;
    public static final String FIX_CARCASS_SCENT_LEVEL = "Fix Carcass Scent Level";

    @Config.Comment("Only allow carcasses built from 5 lures of the same type. Without this fix, only the level of the center lure matters")
    @Config.Name(FORCE_CARCASS_ALL_SAME_LURE_TYPE)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(3)
    public boolean forceCarcassSameLureVariant = true;
    public static final String FORCE_CARCASS_ALL_SAME_LURE_TYPE = "Force carcass all same lure type";
}
