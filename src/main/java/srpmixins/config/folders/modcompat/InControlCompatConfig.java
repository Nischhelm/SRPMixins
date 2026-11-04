package srpmixins.config.folders.modcompat;

import fermiumbooter.annotations.MixinConfig;
import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.Tags;

@MixinConfig(name = Tags.MODID)
public class InControlCompatConfig {
    @Config.Comment("This allows using some additional rules in InControl specifically for SRP\n" +
            "New Rules: \"srp_minphase\", \"srp_maxphase\", \"srp_minnodes\", \"srp_maxnodes\", \"srp_mincolos\", \"srp_maxcolos\"\n" +
            "All rules take a single integer number as comparison and can be used in any incontrol json.\n" +
            "Note: Nodes and Colonies are counted over all dimensions, thats just how SRP works")
    @Config.Name("Add SRP Rules")
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.incontrol.json", defaultValue = true)
    @MixinConfig.CompatHandling(
            modid = "incontrol",
            modName = "InControl",
            desired = true,
            reason = "Mod Compat for In Control, requires In Control",
            warnIngame = false
    )
    @Config.RequiresMcRestart
    @Order(0)
    public boolean enableInControlCompat = true;
}
