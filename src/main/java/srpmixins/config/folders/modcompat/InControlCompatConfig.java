package srpmixins.config.folders.modcompat;

import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.config.folders.ModCompatConfig;
import srpmixins.util.SRPVersions;

public class InControlCompatConfig {
    public static final String NAME = "In Control";
    public static final String DIR = ModCompatConfig.DIR + "." + NAME;

    @Config.Comment("This allows using some additional rules in InControl specifically for SRP\n" +
            "New Rules: \"srp_minphase\", \"srp_maxphase\", \"srp_minnodes\", \"srp_maxnodes\", \"srp_mincolos\", \"srp_maxcolos\"\n" +
            "All rules take a single integer number as comparison and can be used in any incontrol json.\n" +
            "Note: Nodes and Colonies are counted over all dimensions, thats just how SRP works")
    @Config.Name(ADD_SRP_RULES)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(0)
    public boolean enableInControlCompat = true;
    public static final String ADD_SRP_RULES = "Add SRP Rules";
}
