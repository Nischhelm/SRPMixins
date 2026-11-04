package srpmixins.config.folders;

import fermiumbooter.annotations.MixinConfig;
import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.SRPMixins;
import srpmixins.Tags;

@MixinConfig(name = Tags.MODID)
public class DebugConfig {
    @Config.Comment("Send logs when methods try to find a player to do player phase stuff with and not finding one")
    @Config.Name("Player Phases debug mode")
    @Order(0)
    public boolean playerPhaseDebugMode = false;

    @Config.Comment("Send logs when phase or nodes would get accidentally reset (gets prevented by SRPMixins, but should still be fixed directly)")
    @Config.Name("Phases reset debug mode")
    @Order(1)
    public boolean phaseResetDebugMode = true;

    @Config.Comment("Enable detailed logging for dispatcher storage.")
    @Config.Name("Enable Dispatcher Store Logging")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(lateMixin = "mixins.srpmixins.logdispatcher.json", defaultValue = false)
    @Order(2)
    public boolean dispatcherEnabled = false;
}
