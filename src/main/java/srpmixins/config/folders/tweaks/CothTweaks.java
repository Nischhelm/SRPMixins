package srpmixins.config.folders.tweaks;

import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;

import java.util.LinkedHashMap;
import srpmixins.config.folders.TweaksConfig;

public class CothTweaks {
    public static final String NAME = "Call of the Hive";
    public static final String DIR = TweaksConfig.DIR + "." + NAME;

    @Config.Comment({
            "SRP uses the min assimilation values of the corresponding assimilated mob to allow feral mobs to spawn naturally. Use this list to override that with custom values. Remove entries to use default assimilated values.",
            "Pattern: feralmobname=minFeralisations"
    })
    @Config.Name("Min Feralisations")
    @Order(0)
    public LinkedHashMap<String, Integer> minFeralisations = new LinkedHashMap<String, Integer>() {{
        put("fer_cow", 4);
        put("fer_enderman", 9);
        put("fer_horse", 3);
        put("fer_human", 5);
        put("fer_pig", 4);
        put("fer_sheep", 3);
        put("fer_villager", 6);
        put("fer_wolf", 2);
        put("fer_bear", 2);
    }};

    @Config.Comment("SRP has the min assimilation value for big spider be hardcoded at 0 which is fixed by SRPMixins \"Fix Min Assimilations Zero\" to actually mean 0. \n" +
            "Due to this, sim big spiders actually spawn naturally from the phase spawn lists they are in. \n" +
            "To make them again only spawn from some beckon spawn lists - how it behaves (incorrectly?) in base SRP - the default value here is 1, which can only be reached if using wyrmsofnyrus (since no other mobs are assimilated to big spiders). \n" +
            "To have them spawn naturally as i think its intended to (why else would the be in the phase spawn lists?), set this value back to 0.\n" +
            "Fully disable this mixin with -1 (requires restart).")
    @Config.Name(SIM_BIG_SPIDER_MIN_ASSIMILATIONS)
    @Order(1)
    public int assimBigSpiderMinAssimilations = 1;
    public static final String SIM_BIG_SPIDER_MIN_ASSIMILATIONS = "Sim Big Spider Min Assimilations";

    @Config.Comment("Makes bosses not be affected by COTH removing drops")
    @Config.Name(BOSS_LOOT_IGNORES_COTH)
    @Config.RequiresMcRestart
    @Order(2)
    public boolean fixCOTHBossDrops = true;
    public static final String BOSS_LOOT_IGNORES_COTH = "Boss loot ignores COTH";
}
