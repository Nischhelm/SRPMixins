package srpmixins.config.folders.fixes;

import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.config.folders.FixesConfig;
import srpmixins.util.SRPVersions;

public class ClientFixes {
    public static final String NAME = "Client and Rendering";
    public static final String DIR = FixesConfig.DIR + "." + NAME;

    @Config.Comment("Disables non-SRP armor models from rendering in SRPLayerBipedArmor to avoid crashes")
    @Config.Name(SRPMODELBIPED_RENDER_CRASH_FIX)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.9")
    @Order(0)
    public boolean srpModelBipedRenderCrashFix = true;
    public static final String SRPMODELBIPED_RENDER_CRASH_FIX = "SRPModelBiped Render Crash Fix";

    @Config.Comment({
            "Bit hard to explain but basically when Gnats die after 1 minute they call some serverside methods on the clientside which can lead to crashes on multiplayer servers.",
            "This fixes it by just calling the relevant code on the serverside."
    })
    @Config.Name(FIX_GNAT_CLIENT_CRASH)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.10")
    @Order(1)
    public boolean gnatClientFix = true;
    public static final String FIX_GNAT_CLIENT_CRASH = "Fix Gnat Client Crash";

    @Config.Comment("Fixes SRP playing multiple phase increase warning sounds at the same time if there is multiple players in the dimension it happens in.")
    @Config.Name(FIX_MULTIPLE_PHASE_WARNINGS)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(2)
    public boolean fixMovingSound = true;
    public static final String FIX_MULTIPLE_PHASE_WARNINGS = "Fix Multiple Phase Warnings";

    @Config.Comment("Using RenderLib makes the head entity of Stage 4 Dispatchers not render. This fixes it.")
    @Config.Name(FIX_DISPATCHER_STAGE_IV_HEAD)
    @Config.RequiresMcRestart
    @Order(3)
    public boolean fixDispatcher4Head = true;
    public static final String FIX_DISPATCHER_STAGE_IV_HEAD = "Fix Dispatcher Stage IV Head";
}
