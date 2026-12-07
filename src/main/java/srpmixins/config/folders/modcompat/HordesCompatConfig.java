package srpmixins.config.folders.modcompat;

import fermiumbooter.annotations.MixinConfig;
import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.Tags;

@MixinConfig(name = Tags.MODID)
public class HordesCompatConfig {
    @Config.Comment("Registers \"srparasites:phase\", \"srparasites:kills\" and \"srparasites:nodes\" value getters and more importantly  \"srpmixins:phase\", \"srpmixins:kills\" and \"srpmixins:nodes\" conditions for The Hordes mod.\n" +
            "Note: i prefixed the conditions with srpmixins modid to not compete with Hordes unreleased SRP compat conditions srparasites:phase and srparasites:kills which work slightly differently and don't have srpmixins custom phase compat.")
    @Config.Name("Register Conditions & ValueGetters")
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.hordes.json", defaultValue = true)
    @MixinConfig.CompatHandling(
            modid = "hordes",
            desired = true,
            reason = "Fixes value getters without \"value\", only needed for The Hordes before 1.6.3d",
            warnIngame = false,
            targetVersionRange = "[,1.6.3d)"
    )
    @Config.RequiresMcRestart
    @Order(0)
    public boolean enableHordesCompat = true;
}
