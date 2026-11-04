package srpmixins.config.folders.tweaks;

import fermiumbooter.annotations.MixinConfig;
import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.Tags;

@MixinConfig(name = Tags.MODID)
public class VariousTweaks {
    @Config.Comment("Make SRP Blacklists/Whitelists use wildcards to dis/enable whole mods (*). WARNING: this forces you to change all current SRP config lists that use full mod names without wildcards")
    @Config.Name("SRP Blacklists are Wildcard-able")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.wildcardablelists.json", defaultValue = false)
    //TODO: prob just delete
    @Order(0)
    public boolean blacklistsWildcardable = false;

    @Config.Comment("Plays randomly overlayered different pitches of the phase sound (and occasionally some others) which according to this features author Iqury sounds more scary.")
    @Config.Name("Alt Phase Sounds")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.altphasesounds.json", defaultValue = false)
    @Order(1)
    public boolean altPhaseSounds = false;
}
