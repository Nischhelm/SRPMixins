package srpmixins.config.folders.tweaks;

import fermiumbooter.FermiumRegistryAPI;
import fermiumbooter.annotations.MixinConfig;
import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.Tags;
import srpmixins.config.SRPMixinsConfigHandler;

@MixinConfig(name = Tags.MODID, classloadEarly = true)
public class WaterParasiteTweaks {
    static {
        FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.srp.infsquidreach.json", () -> SRPMixinsConfigHandler.tweaks.mobs.waterParasites.infSquidAttackRange >= 0);
    }

    @Config.Comment("Make Water Parasites (Assim Squid + Prim Devourer) target Squids")
    @Config.Name("Water Parasites Target Squids")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.squidtargeting.json", defaultValue = true)
    @Order(0)
    public boolean parasTargetSquids = true;

    @Config.Comment("How many blocks away Assimilated Squid can attack targets from. Set to -1 to disable fully, requires restart.")
    @Config.Name("Assimilated Squid Attack Range")
    @Config.RangeInt(min = -1, max = 100)
    @Order(1)
    public double infSquidAttackRange = 3.0;
}
