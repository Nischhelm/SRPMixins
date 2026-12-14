package srpmixins.config.folders.tweaks;

import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.config.folders.TweaksConfig;

public class VariousTweaks {
    public static final String NAME = "Various";
    public static final String DIR = TweaksConfig.DIR + "." + NAME;

    @Config.Comment("Make SRP Blacklists/Whitelists use wildcards to dis/enable whole mods (*). WARNING: this forces you to change all current SRP config lists that use full mod names without wildcards")
    @Config.Name(SRP_BLACKLISTS_ARE_WILDCARD_ABLE)
    @Config.RequiresMcRestart
    //TODO: prob just delete
    @Order(0)
    public boolean blacklistsWildcardable = false;
    public static final String SRP_BLACKLISTS_ARE_WILDCARD_ABLE = "SRP Blacklists are Wildcard-able";

    @Config.Comment("Plays randomly overlayered different pitches of the phase sound (and occasionally some others) which according to this features author Iqury sounds more scary.")
    @Config.Name(ALT_PHASE_SOUNDS)
    @Config.RequiresMcRestart
    @Order(1)
    public boolean altPhaseSounds = false;
    public static final String ALT_PHASE_SOUNDS = "Alt Phase Sounds";
}
