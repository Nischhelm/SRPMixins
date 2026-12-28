package srpmixins.config.folders.fixes;

import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.config.folders.FixesConfig;
import srpmixins.util.SRPVersions;

public class PotionFixes {
    public static final String NAME = "Potions";
    public static final String DIR = FixesConfig.DIR + "." + NAME;

    @Config.Comment("SRP always incorrectly applies max dmg ( on mobs getting Needler, no matter the potion effect lvl. It also never applies it on players. This fixes both.")
    @Config.Name(NEEDLER_FIX)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(0)
    public boolean fixNeedler = true;
    public static final String NEEDLER_FIX = "Needler Fix";

    @Config.Comment("SRP soft crashes whenever Needler tries to apply dmg to players. This is fixed if \"Needler Fix\" is enabled. Enable this config to finally make players suffer the fixed Needler effect.")
    @Config.Name("Needler Fix - Allow on Players")
    @SRPVersions(until = "1.10.0")
    @Order(1)
    public boolean allowPlayerNeedler = false;

    @Config.Comment("SRP provides a configable maximum dmg for Needler applied on players, but the base percentage of max health which Needler does as dmg is the same for mobs and players. Use this value to customise this for players. Use any negative value to copy from SRPSystems value \"Needler Damage\" (default 0.4=40%)\n" +
            "Warning: Needler uses a fully custom damaging system via setHealth, which will ignore all other mods attempting to reduce/ignore dmg or cancel attacks/deaths. Only totems will protect players here.")
    @Config.Name("Needler Fix - Dmg Multi for Players")
    @SRPVersions(until = "1.10.0")
    @Order(2)
    public float playerNeedlerMulti = 0.4F;

    @Config.Comment("Potions should always be applied serverside, otherwise there can be desyncs. This fixes a few spots where SRP applies potions on clientside")
    @Config.Name(FIX_CLIENTSIDE_POTIONS)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(3)
    public boolean fixClientPotions = true;
    public static final String FIX_CLIENTSIDE_POTIONS = "Fix clientside potions";

    @Config.Comment("SRP Potions Rage and Heightened Senses use random UUIDs, making them stack on every restart. This fixes it.")
    @Config.Name(FIX_ATTRIBUTE_POTIONS)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(4)
    public boolean fixPotionUUIDs = true;
    public static final String FIX_ATTRIBUTE_POTIONS = "Fix attribute potions";
}
