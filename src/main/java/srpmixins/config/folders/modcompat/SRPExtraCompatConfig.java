package srpmixins.config.folders.modcompat;

import fermiumbooter.FermiumRegistryAPI;
import fermiumbooter.annotations.MixinConfig;
import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;

@MixinConfig(name = Tags.MODID, classloadEarly = true)
public class SRPExtraCompatConfig {
    static {
        FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.srpextra_customphases.json", () -> FermiumRegistryAPI.isModPresent("srpextra") && ConfigHandler.tweaks.phases.custom.isEnabled());
        FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.srpextra_conversionpickupdrops.json", () -> FermiumRegistryAPI.isModPresent("srpextra") && ConfigHandler.fixes.coth.fixConversionPickupDrops);
    }

    @Config.Comment({
            "The issue here is Aqua Remains using a clientside field crashing them.",
            "This is caught but makes them not spawn, and spams the server log",
            "For SRPExtra 0.6.x, will probably crash in other versions"
    })
    @Config.Name("Fix serverside damageAni issues")
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srpextra_damageanifix.json", defaultValue = false)
    @MixinConfig.CompatHandling(
            modid = "srpextra",
            desired = true,
            reason = "Mod Compat for SRPExtra, requires SRPExtra",
            warnIngame = false,
            targetVersionRange = "[0.6.2]"
    )
    @Config.RequiresMcRestart
    @Order(0)
    public boolean enableSRPExtraFixes = false;
}
