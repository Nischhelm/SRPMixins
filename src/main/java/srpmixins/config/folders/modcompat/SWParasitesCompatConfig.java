package srpmixins.config.folders.modcompat;

import fermiumbooter.annotations.MixinConfig;
import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.Tags;

@MixinConfig(name = Tags.MODID)
public class SWParasitesCompatConfig {
    @Config.Comment("Set to true to make \"Scape and Spartan: Parasites\" weapons with the Uncapped property ignore parasite damage caps.\n" +
            "NOTE: This property works without SRPMixins as well, this just streamlines the handling a bit. \n" +
            "I kinda thought it didn't work - without actually testing it...")
    @Config.Name("Ignore Dmg Cap")
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.swparasites.json", defaultValue = true)
    @MixinConfig.CompatHandling(
            modid = "swparasites",
            desired = true,
            reason = "Mod Compat for Scape and Spartan: Parasites, requires Scape and Spartan: Parasites",
            warnIngame = false
    )
    @Config.RequiresMcRestart
    @Order(0)
    public boolean enableSWParasitesCompat = true;
}
