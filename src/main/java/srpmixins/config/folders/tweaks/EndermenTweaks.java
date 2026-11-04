package srpmixins.config.folders.tweaks;

import fermiumbooter.FermiumRegistryAPI;
import fermiumbooter.annotations.MixinConfig;
import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.Tags;

@MixinConfig(name = Tags.MODID, classloadEarly = true)
public class EndermenTweaks {
    static {
        FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.srp.simmermantp.json");
    }

    @Config.Comment("Distance from which Assimilated and Feral Endermen search for mobs to tp, default 64 (performance)")
    @Config.Name("Assimilated/Feral Endermen tp radius")
    @Config.RangeDouble(min = 0.0)
    @Order(0)
    public double simmermenTpDistance = 40.0;

    @Config.Comment("Disable this to not use min and max target tp radius config on Simmermen and Feral Endermen.")
    @Config.Name("Modify Assim/Feral Endermen target tp radius")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.simmermantptarget.json", defaultValue = true)
    @Order(1)
    public boolean simmermenUseTargetTpRadius = true;

    @Config.Comment("Min Distance from target at which Assimilated Endermen will tp themselves and other mobs for mobs to, default 1. Set to 0 to disable")
    @Config.Name("Assimilated Endermen min target tp radius")
    @Config.RangeDouble(min = 0.0)
    @Order(2)
    public double simmermenTpDistanceFromTargetMin = 4.0;

    @Config.Comment("Max Distance from target at which Assimilated Endermen will tp themselves and other mobs for mobs to, default 4. Set to 0 to disable")
    @Config.Name("Assimilated Endermen max target tp radius")
    @Config.RangeDouble(min = 0.0)
    @Order(3)
    public double simmermenTpDistanceFromTargetMax = 6.0;

    @Config.Comment("Min Distance from target at which Feral Endermen will tp themselves and other mobs for mobs to, default 1. Set to 0 to disable")
    @Config.Name("Feral Endermen min target tp radius")
    @Config.RangeDouble(min = 0.0)
    @Order(4)
    public double fermenTpDistanceFromTargetMin = 4.0;

    @Config.Comment("Max Distance from target at which Feral Endermen will tp themselves and other mobs for mobs to, default 4. Set to 0 to disable")
    @Config.Name("Feral Endermen max target tp radius")
    @Config.RangeDouble(min = 0.0)
    @Order(5)
    public double fermenTpDistanceFromTargetMax = 6.0;
}
