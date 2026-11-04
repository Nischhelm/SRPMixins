package srpmixins.config.folders.fixes;

import fermiumbooter.annotations.MixinConfig;
import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.Tags;

@MixinConfig(name = Tags.MODID)
public class ClientFixes {
    @Config.Comment("Disables non-SRP armor models from rendering in SRPLayerBipedArmor to avoid crashes")
    @Config.Name("SRPModelBiped Render Crash Fix")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(lateMixin = "mixins.srpmixins.srp.armorcrash.json", defaultValue = true)
    @Order(0)
    public boolean srpModelBipedRenderCrashFix = true;

    @Config.Comment({
            "Bit hard to explain but basically when Gnats die after 1 minute they call some serverside methods on the clientside which can lead to crashes on multiplayer servers.",
            "This fixes it by just calling the relevant code on the serverside."
    })
    @Config.Name("Fix Gnat Client Crash")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(lateMixin = "mixins.srpmixins.srp.gnatclientfix.json", defaultValue = true)
    @Order(1)
    public boolean gnatClientFix = true;

    @Config.Comment("Fixes SRP playing multiple phase increase warning sounds at the same time if there is multiple players in the dimension it happens in.")
    @Config.Name("Fix Multiple Phase Warnings")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(lateMixin = "mixins.srpmixins.srp.movingsoundfix.json", defaultValue = true)
    @Order(2)
    public boolean fixMovingSound = true;

    @Config.Comment("Using RenderLib makes the head entity of Stage 4 Dispatchers not render. This fixes it.")
    @Config.Name("Fix Dispatcher Stage IV Head")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(lateMixin = "mixins.srpmixins.srp.renderdispatcherhead.json", defaultValue = true)
    @Order(3)
    public boolean fixDispatcher4Head = true;
}
