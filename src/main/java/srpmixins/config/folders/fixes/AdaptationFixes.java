package srpmixins.config.folders.fixes;

import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.config.folders.FixesConfig;
import srpmixins.util.SRPVersions;

public class AdaptationFixes {
    public static final String NAME = "Adaptation";
    public static final String DIR = FixesConfig.DIR + "." + NAME;

    @Config.Comment({
            "In SRP, adaptable Parasites will have a chance to fail adapting to a damage type if they got hit by inFire or onFire dmg maximum 10 ticks (half a second) before the current hit.",
            "This means you would have to hit them during the iframe the fire tick creates to make them fail the adaptation.",
            "Enable this fix to instead make them have a chance to fail adaptation whenever they are burning (and not having fire resistance).",
            "Warning: this makes any burn inflicting method to deal with parasites about twice as useful against their adaptation"
    })
    @Config.Name(FIX_ADAPTATION_WHILE_BURNING)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(0)
    public boolean fixAdaptationWhileBurning = true;
    public static final String FIX_ADAPTATION_WHILE_BURNING = "Fix Adaptation While Burning";

    @Config.Comment("If adapting during an attack with no immediate attacker entity, SRP adapts to \"\". This fixes that bug. Requires \"Overhaul Adaptation\".")
    @Config.Name("Fix Null Adaptation")
    @Order(1)
    public boolean fixNullAdaptation = true;

    @Config.Comment("If SRP doesn't find a blacklisted damage type for a mob/player in BlackList Mobs, it will also search the Blacklist Else list. This fixes that bug. Requires \"Overhaul Adaptation\".")
    @Config.Name("Fix Blacklist Check")
    @Order(2)
    public boolean fixBlacklistCheck = true;

    @Config.Comment("SRPConfig has a list \"Adaptation Bonus\" which isn't read properly and will crash if filled with entries. This fixes it.")
    @Config.Name(FIX_ADAPTATION_BONUS_CONFIG)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.2")
    @Order(3)
    public boolean fixAdaptationBonusList = true;
    public static final String FIX_ADAPTATION_BONUS_CONFIG = "Fix Adaptation Bonus Config";

    @Config.Comment("Adaptable parasites will adapt to the players mainhand weapon when hit by indirect dmgs (harming splash potions, arrows, modded indirect dmg sources). Enable this to make them adapt to the indirect dmg source instead (so magic, arrow etc). Moved from RLMixins (thanks Kotlin!)")
    @Config.Name(FIX_ADAPTATION_TO_INDIRECT_DAMAGES)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(4)
    public boolean fixAdaptationToIndirect = true;
    public static final String FIX_ADAPTATION_TO_INDIRECT_DAMAGES = "Fix Adaptation to Indirect Damages";
}
