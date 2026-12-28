package srpmixins.config.folders.modcompat;

import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.config.folders.ModCompatConfig;
import srpmixins.util.SRPVersions;

public class SRPExtraCompatConfig {
    public static final String NAME = "SRPExtra";
    public static final String DIR = ModCompatConfig.DIR + "." + NAME;

    @Config.Comment({
            "The issue here is Aqua Remains using a clientside field crashing them.",
            "This is caught but makes them not spawn, and spams the server log",
            "For SRPExtra 0.6.x, will probably crash in other versions"
    })
    @Config.Name(FIX_SERVERSIDE_DAMAGEANI_ISSUES)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(0)
    public boolean enableSRPExtraFixes = false;
    public static final String FIX_SERVERSIDE_DAMAGEANI_ISSUES = "Fix serverside damageAni issues";
}
