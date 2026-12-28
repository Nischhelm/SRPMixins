package srpmixins.config.folders.modcompat;

import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.config.folders.ModCompatConfig;
import srpmixins.util.SRPVersions;

public class OverLastCompatConfig {
    public static final String NAME = "OverLast";
    public static final String DIR = ModCompatConfig.DIR + "." + NAME;

    @Config.Comment("SRPMixins has compat with OverLast when using custom phases (player phases or chunk phases). \n" +
            "Use this to toggle off the compatibility.\n" +
            "It is auto disabled anyway if you dont use custom phases or OverLast.\n" +
            "Works with both OverLast and OverLastLite (only HUD)")
    @Config.Name("Custom Phases Compat")
    @Config.RequiresMcRestart
    @Order(0)
    public boolean enableOverLastCustomPhases = true;

    @Config.Comment("Remove point display from overlast phase HUD for more immersion and uncertainty.")
    @Config.Name(HUD_WITHOUT_POINTS)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(1)
    public boolean overlastHUDnoPoints = false;
    public static final String HUD_WITHOUT_POINTS = "HUD Without Points";

    @Config.Comment("Fixes the OpenGL State before rendering the OverLast evolution bar so it doesn't take on the color of the gui that was rendered before it.")
    @Config.Name(HUD_GL_STATE_FIX)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(2)
    public boolean overlastGLFix = true;
    public static final String HUD_GL_STATE_FIX = "HUD GL State Fix";

    @Config.Comment("Shows changes of the evolution points as rising and fading numbers (+1, +5, -100) above the phase number of the OverLast evolution bar.\n" +
            "Needs to be enabled on the server as well.")
    @Config.Name(HUD_POINT_CHANGES)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(3)
    public boolean overlastHUDPointChanges = false;
    public static final String HUD_POINT_CHANGES = "HUD Point Changes";
}
