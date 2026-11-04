package srpmixins.config.folders.modcompat;

import fermiumbooter.FermiumRegistryAPI;
import fermiumbooter.annotations.MixinConfig;
import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.Tags;
import srpmixins.compat.overlast.OverLastCompat;

@MixinConfig(name = Tags.MODID, classloadEarly = true)
public class OverLastCompatConfig {
    static {
        FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.overlast.json", () -> FermiumRegistryAPI.isModPresent("overlast"));
        FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.overlast_customphases.json", () -> OverLastCompat.shouldEnqueueOverLastMixins(OverLastCompat.OverLastVersion.FULL));
        FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.overlastlite_customphases.json", () -> OverLastCompat.shouldEnqueueOverLastMixins(OverLastCompat.OverLastVersion.LITE));
    }

    @Config.Comment("SRPMixins has compat with OverLast when using custom phases (player phases or chunk phases). \n" +
            "Use this to toggle off the compatibility.\n" +
            "It is auto disabled anyway if you dont use custom phases or OverLast.\n" +
            "Works with both OverLast and OverLastLite (only HUD)")
    @Config.Name("Custom Phases Compat")
    @Config.RequiresMcRestart
    @Order(0)
    public boolean enableOverLastCustomPhases = true;

    @Config.Comment("Remove point display from overlast phase HUD for more immersion and uncertainty.")
    @Config.Name("HUD Without Points")
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.overlast.nopointsinhud.json", defaultValue = false)
    @MixinConfig.CompatHandling(
            modid = "overlast",
            desired = true,
            reason = "Mod Compat for OverLast, requires OverLast"
    )
    @Config.RequiresMcRestart
    @Order(1)
    public boolean overlastHUDnoPoints = false;

    @Config.Comment("Fixes the OpenGL State before rendering the OverLast evolution bar so it doesn't take on the color of the gui that was rendered before it.")
    @Config.Name("HUD GL State Fix")
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.overlast.glstatefix.json", defaultValue = false)
    @MixinConfig.CompatHandling(
            modid = "overlast",
            desired = true,
            reason = "Mod Compat for OverLast, requires OverLast",
            warnIngame = false
    )
    @Config.RequiresMcRestart
    @Order(2)
    public boolean overlastGLFix = true;

    @Config.Comment("Shows changes of the evolution points as rising and fading numbers (+1, +5, -100) above the phase number of the OverLast evolution bar.\n" +
            "Needs to be enabled on the server as well.")
    @Config.Name("HUD Point Changes")
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.overlast.pointchanges.json", defaultValue = true)
    @MixinConfig.CompatHandling(
            modid = "overlast",
            desired = true,
            reason = "Mod Compat for OverLast, requires OverLast",
            warnIngame = false
    )
    @Config.RequiresMcRestart
    @Order(3)
    public boolean overlastHUDPointChanges = false;
}
