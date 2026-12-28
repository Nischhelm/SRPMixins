package srpmixins.config.folders.fixes;

import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.config.folders.FixesConfig;
import srpmixins.util.SRPVersions;

public class WeaponFixes {
    public static final String NAME = "Weapons";
    public static final String DIR = FixesConfig.DIR + "." + NAME;

    @Config.Comment("Fix parasites getting hit by sentient weapons not doing the correct things")
    @Config.Name(FIX_PARASITE_WEAPON_DAMAGE)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(0)
    public boolean fixParasiteDmg = true;
    public static final String FIX_PARASITE_WEAPON_DAMAGE = "Fix parasite weapon damage";

    @Config.Comment("Make living weapons evolving to sentient keep their NBT")
    @Config.Name(FIX_PARASITE_WEAPON_EVOLUTION_NBT_LOSS)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.10")
    @Order(1)
    public boolean fixSentientEvolutionNBT = true;
    public static final String FIX_PARASITE_WEAPON_EVOLUTION_NBT_LOSS = "Fix parasite weapon evolution NBT loss";

    @Config.Comment({
            "Sentient Maul uses as its first lore line the second lore line of the living scythe because of an id overlap.",
            "This makes Sentient Maul use a different lang key (ending in 69 instead of 10) for its first line to fix it."
    })
    @Config.Name(FIX_SENTIENT_MAUL_LANG_KEY)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.3")
    @Order(2)
    public boolean fixSentMaulLangKey = true;
    public static final String FIX_SENTIENT_MAUL_LANG_KEY = "Fix Sentient Maul Lang Key";
}
