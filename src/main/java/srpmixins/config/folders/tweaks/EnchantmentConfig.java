package srpmixins.config.folders.tweaks;

import net.minecraftforge.common.config.Config;
import srpmixins.config.folders.TweaksConfig;

public class EnchantmentConfig {
    public static final String NAME = "Enchantments";
    public static final String DIR = TweaksConfig.DIR + "." + NAME;

    @Config.Comment("Parasite Piercer Enchantment")
    @Config.Name(PiercerConfig.NAME)
    public PiercerConfig piercer = new PiercerConfig();

    @Config.Comment("Parasite Slicer Enchantment")
    @Config.Name(SlicerConfig.NAME)
    public SlicerConfig slicer = new SlicerConfig();

    public static class PiercerConfig{
        public static final String NAME = "Parasite Piercer";
        public static final String DIR = EnchantmentConfig.DIR + "." + NAME;

        @Config.Comment("Register Parasite Piercer Enchantment")
        @Config.Name(PARASITE_PIERCER_ENABLED)
        @Config.RequiresMcRestart
        public boolean enabled = true;
        public static final String PARASITE_PIERCER_ENABLED = "Parasite Piercer - Enabled";

        @Config.Comment("Max Lvl of Parasite Piercer Enchantment")
        @Config.Name("Parasite Piercer - Max Lvl")
        public int maxLvl = 3;

        @Config.Comment("Chance to ignore dmg cap per enchantment lvl of Parasite Piercer Enchantment")
        @Config.Name("Parasite Piercer - Chance to ignore")
        public float ignoreChance = 0.2F;

        @Config.Comment("Whether Parasite Piercer Enchantment is a treasure enchant")
        @Config.Name("Parasite Piercer - Treasure")
        public boolean isTreasure = false;

        @Config.Comment("Whether Parasite Piercer Enchantment should be incompatible with Fire Aspect")
        @Config.Name("Parasite Piercer - Incompatibility")
        public boolean incompatible = true;
    }

    public static class SlicerConfig {
        public static final String NAME = "Parasite Slicer";
        public static final String DIR = EnchantmentConfig.DIR + "." + NAME;

        @Config.Comment("Register Parasite Slicer Enchantment")
        @Config.Name(PARASITE_SLICER_ENABLED)
        @Config.RequiresMcRestart
        public boolean enabled = true;
        public static final String PARASITE_SLICER_ENABLED = "Parasite Slicer - Enabled";

        @Config.Comment("Max Lvl of Parasite Slicer Enchantment")
        @Config.Name("Parasite Slicer - Max Lvl")
        public int maxLvl = 5;

        @Config.Comment("Added Damage per enchantment lvl of Parasite Slicer Enchantment")
        @Config.Name("Parasite Slicer - Damage")
        public float dmg = 2.5F;

        @Config.Comment("Whether Parasite Slicer Enchantment is a treasure enchant")
        @Config.Name("Parasite Slicer - Treasure")
        public boolean isTreasure = false;

        @Config.Comment("Whether Parasite Slicer Enchantment should be incompatible with Sharp/Smite/BoA")
        @Config.Name("Parasite Slicer - Incompatibility")
        public boolean incompatible = true;
    }
}
