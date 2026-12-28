package srpmixins.config.folders.tweaks;

import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.config.folders.TweaksConfig;
import srpmixins.util.SRPVersions;

public class BiomePurifierTweaks {
    public static final String NAME = "Biome Purifier";
    public static final String DIR = TweaksConfig.DIR + "." + NAME;

    @Config.Comment("Makes some values of the Biome Purifier tweakable (see configs here) and makes it more performant.\n" +
            "Included fixes without a toggle:\n" +
            "\t- Applies potion effects (glowing/rage) in the whole chunk column (down to bedrock) instead of just in 32 blocks cube distance\n" +
            "\t- Reverts infestation on block place instead of on random tick\n" +
            "\t- Applies potion effects on block interact instead of on random tick\n" +
            "With SRP 1.10+ only \"Apply Glowing To All\" and \"Glowing Duration\" are used.")
    @Config.Name(TWEAK_BIOME_PURIFIER)
    @Config.RequiresMcRestart
    @Order(0)
    public boolean fixBiomePurifier = true;
    public static final String TWEAK_BIOME_PURIFIER = "Tweak Biome Purifier";

    @Config.Comment("How many blocks away the biome purifier will clean up infested (not parasite biome!) blocks when placed.")
    @Config.Name("Infestation Reversion Range")
    @Config.RangeInt(min = 0)
    @SRPVersions(until = "1.10.0")
    @Order(1)
    public int biomePurifReversionRange = 5;

    @Config.Comment("Base SRP Biome Purifier only applies glowing to the first found Nexus parasite, this fix applies it to all of them")
    @Config.Name("Apply Glowing To All")
    @Order(2)
    public boolean biomePurifApplyGlowingToAll = true;

    @Config.Comment("How many ticks a Nexus mob will have Glowing for after being affected by a biome purifier")
    @Config.Name("Glowing Duration")
    @Config.RangeInt(min = 0)
    @Order(3)
    public int biomePurifGlowingDuration = 1200;

    @Config.Comment("How many ticks parasites in range will have Rage II for after being affected by a biome purifier")
    @Config.Name("Rage Duration")
    @Config.RangeInt(min = 0)
    @SRPVersions(until = "1.10.0")
    @Order(4)
    public int biomePurifRageDuration = 1200;

    @Config.Comment("How many chunks(!) away entities are affected (glowing/rage) by the biome purifier.")
    @Config.Name("Effect Range")
    @Config.RangeInt(min = 0)
    @SRPVersions(until = "1.10.0")
    @Order(5)
    public int biomePurifPotionRange = 2;
}
