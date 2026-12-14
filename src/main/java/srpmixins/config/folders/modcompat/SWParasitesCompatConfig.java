package srpmixins.config.folders.modcompat;

import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.config.folders.ModCompatConfig;

public class SWParasitesCompatConfig {
    public static final String NAME = "Scape and Spartan Parasites";
    public static final String DIR = ModCompatConfig.DIR + "." + NAME;

    @Config.Comment("Set to true to make \"Scape and Spartan: Parasites\" weapons with the Uncapped property ignore parasite damage caps.\n" +
            "NOTE: This property works without SRPMixins as well, this just streamlines the handling a bit. \n" +
            "I kinda thought it didn't work - without actually testing it...")
    @Config.Name(IGNORE_DMG_CAP)
    @Config.RequiresMcRestart
    @Order(0)
    public boolean enableSWParasitesCompat = true;
    public static final String IGNORE_DMG_CAP = "Ignore Dmg Cap";
}
