package srpmixins.config.folders.tweaks;

import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;

public class WaterParasiteTweaks {
    public static final String NAME = "Water Parasites";
    public static final String DIR = MobTweaks.DIR + "." + NAME;

    @Config.Comment("Make Water Parasites (Assim Squid + Prim Devourer) target Squids")
    @Config.Name(WATER_PARASITES_TARGET_SQUIDS)
    @Config.RequiresMcRestart
    @Order(0)
    public boolean parasTargetSquids = true;
    public static final String WATER_PARASITES_TARGET_SQUIDS = "Water Parasites Target Squids";

    @Config.Comment("How many blocks away Assimilated Squid can attack targets from. Set to -1 to disable fully, requires restart.")
    @Config.Name(ASSIMILATED_SQUID_ATTACK_RANGE)
    @Config.RangeInt(min = -1, max = 100)
    @Order(1)
    public double infSquidAttackRange = 3.0;
    public static final String ASSIMILATED_SQUID_ATTACK_RANGE = "Assimilated Squid Attack Range";
}
