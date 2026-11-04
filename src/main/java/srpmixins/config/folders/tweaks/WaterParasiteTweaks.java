package srpmixins.config.folders.tweaks;

import fermiumbooter.annotations.MixinConfig;
import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.Tags;

@MixinConfig(name = Tags.MODID)
public class WaterParasiteTweaks {
    @Config.Comment("Make Water Parasites (Assim Squid + Prim Devourer) target Squids")
    @Config.Name("Water Parasites Target Squids")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(lateMixin = "mixins.srpmixins.srp.squidtargeting.json", defaultValue = true)
    @Order(0)
    public boolean parasTargetSquids = true;

    @Config.Comment("How many blocks away Assimilated Squid can attack targets from. Set to -1 to disable fully, requires restart.")
    @Config.Name("Assimilated Squid Attack Range")
    @Config.RangeInt(min = -1, max = 100)
    @Order(1)
    public double infSquidAttackRange = 3.0;
}
