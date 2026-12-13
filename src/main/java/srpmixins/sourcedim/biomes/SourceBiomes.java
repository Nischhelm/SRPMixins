package srpmixins.sourcedim.biomes;

import net.minecraft.block.state.IBlockState;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.tweaks.SourceDimConfig;
import srpmixins.sourcedim.SourceBlocks;
import srpmixins.util.SRPVersion;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * The biomes of the source dimension. Most of it stays SRP's normal parasite biome, with regions of these in between.
 * Each biome has {@link Settings} for the generator: which blocks the ground is made of and how much grows there.
 */
public class SourceBiomes {

    /** How the top layer of the ground looks. */
    public enum Palette { DEFAULT, BONE, FLESH, COLONY }

    /** What the generator does differently in a biome. Chances are per floor/ceiling block unless noted. */
    public static class Settings {
        /** Multiplier for SRP's features (trees, flowers, bushes, ...) on floors. */
        public double featureChance = 1.0D;
        /** Hanging bines from ceilings. */
        public double bineChance = 0.05D;
        /** Extra glowing eye bushes on floors. */
        public double eyeBushChance = 0.0D;
        /** Sacs, cysts and lumps on floors and ceilings. */
        public double canisterChance = 0.0D;
        /** Multipliers for the per-chunk chances of deadblood lakes, fossils and colony buildings. */
        public double lakeMultiplier = 1.0D;
        public double fossilMultiplier = 1.0D;
        /** Colony buildings only stand in the colony wastes. */
        public double colonyBuildingMultiplier = 0.0D;
        public Palette palette = Palette.DEFAULT;
        /** Chance for every natural parasite spawn to bring a second one of the same kind (see SourceSpawnHandler). */
        public double extraSpawnChance = 0.0D;
        /** Deadblood falls: tries per chunk to find a spot in a ceiling or wall to leak from (see SourceFeatures). */
        public int deadbloodFalls = 0;
        /** Chances per chunk for the features in SourceFeatures. */
        public double ribcageChance = 0.0D;
        public double eggMoundChance = 0.0D;
        /** A whole jaw of giant teeth, built a bit later because it's so big. */
        public double giantJawChance = 0.0D;
        /** Fog color in this biome (RGB), or -1 to keep SRP's parasite fog color. */
        public int fogColor = -1;
        /** Multiplier for how thick SRP's parasite fog is here. */
        public double fogDensity = 1.0D;
    }

    /** SRP's own parasite biome, which most of the dimension is. */
    public static final Settings DEFAULT_SETTINGS = new Settings();

    public static Biome BONE_FIELDS, FLESH_SWAMP, BROOD_HOLLOWS, COLONY_WASTES;
    private static final Settings BONE_SETTINGS, FLESH_SETTINGS, BROOD_SETTINGS, COLONY_SETTINGS;

    //Fog, extra spawns and growth come from the config, see applyConfig
    static {
        //Wide fields of bone with little growing, lots of fossils
        Settings bone = new Settings();
        bone.bineChance = 0.02D;
        bone.fossilMultiplier = 6.0D;
        bone.lakeMultiplier = 0.3D;
        bone.palette = Palette.BONE;
        bone.ribcageChance = 0.08D;
        BONE_SETTINGS = bone;

        //Wet flesh and mud, many deadblood lakes, lots of glowing eyes
        Settings flesh = new Settings();
        flesh.bineChance = 0.08D;
        flesh.eyeBushChance = 0.015D;
        flesh.lakeMultiplier = 4.0D;
        flesh.palette = Palette.FLESH;
        FLESH_SETTINGS = flesh;

        //Where parasites breed: sacs and cysts everywhere, bines hanging from every ceiling
        Settings brood = new Settings();
        brood.bineChance = 0.2D;
        brood.canisterChance = 0.03D;
        brood.deadbloodFalls = 8;
        brood.eggMoundChance = 0.3D;
        brood.eyeBushChance = 0.005D;
        BROOD_SETTINGS = brood;

        //Hardened colony ground and abandoned colony buildings
        Settings colony = new Settings();
        colony.bineChance = 0.03D;
        colony.colonyBuildingMultiplier = 1.0D; //Chance comes from the structure config
        colony.lakeMultiplier = 0.5D;
        colony.palette = Palette.COLONY;
        COLONY_SETTINGS = colony;
    }

    private static Biome create(String name, String displayName, Settings settings) {
        Biome.BiomeProperties properties = new Biome.BiomeProperties(displayName).setRainDisabled().setWaterColor(0x6B0A0A);
        return SRPVersion.isLegacy() ? SourceBiomeLegacy.create(name, properties, settings) : SourceBiomeLatest.create(name, properties, settings);
    }

    /**
     * Takes the configurable values (fog, extra spawns, growth, giant jaws) from the config into the biome settings.
     * Called on startup and when the config gets changed in game.
     */
    public static void applyConfig() {
        SourceDimConfig.BiomeConfig config = ConfigHandler.tweaks.sourcedim.biomes;
        apply(DEFAULT_SETTINGS, config.parasite);
        apply(BONE_SETTINGS, config.boneFields);
        apply(FLESH_SETTINGS, config.fleshSwamp);
        apply(BROOD_SETTINGS, config.broodHollows);
        apply(COLONY_SETTINGS, config.colonyWastes);
        BONE_SETTINGS.giantJawChance = ConfigHandler.tweaks.sourcedim.structures.giantJawChance;
    }

    private static void apply(Settings settings, SourceDimConfig.SingleBiome config) {
        settings.fogColor = parseColor(config.fogColor);
        settings.fogDensity = config.fogDensity;
        settings.extraSpawnChance = config.extraSpawnChance;
        settings.featureChance = config.growthMultiplier;
    }

    /** RRGGBB hex (with or without #) to a color, -1 if empty or invalid. */
    private static int parseColor(String hex) {
        if (hex == null) return -1;
        hex = hex.trim();
        if (hex.startsWith("#")) hex = hex.substring(1);
        if (hex.isEmpty()) return -1;
        try {
            return Integer.parseInt(hex, 16) & 0xFFFFFF;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public static Settings settings(Biome biome) {
        return biome instanceof SourceBiome ? ((SourceBiome) biome).settings() : DEFAULT_SETTINGS;
    }

    @SubscribeEvent
    public static void registerBiomes(RegistryEvent.Register<Biome> event) {
        if (!ConfigHandler.tweaks.sourcedim.isEnabled) return;
        //Created here and not earlier: SRP's biome class uses SRP's blocks, which only exist once blocks are registered
        BONE_FIELDS = create("source_bone_fields", "Bone Fields", BONE_SETTINGS);
        FLESH_SWAMP = create("source_flesh_swamp", "Flesh Swamp", FLESH_SETTINGS);
        BROOD_HOLLOWS = create("source_brood_hollows", "Brood Hollows", BROOD_SETTINGS);
        COLONY_WASTES = create("source_colony_wastes", "Colony Wastes", COLONY_SETTINGS);

        for (Biome biome : new Biome[]{BONE_FIELDS, FLESH_SWAMP, BROOD_HOLLOWS, COLONY_WASTES}) {
            //Only registered, not added to any biome list, so they never generate outside the source dimension
            event.getRegistry().register(biome);
            BiomeDictionary.addTypes(biome, BiomeDictionary.Type.SPOOKY, BiomeDictionary.Type.DEAD);
        }
    }

    /**
     * Gives the source biomes the same spawns as SRP's parasite biome. With "Fix Spawning Entirely" parasites come from
     * SRPMixins' own lists for every parasite biome anyway, without it they come from the biome's lists.
     * Called in post init, after SRP filled its biome's lists.
     */
    public static void copySpawnsFromParasiteBiome() {
        for (Biome biome : new Biome[]{BONE_FIELDS, FLESH_SWAMP, BROOD_HOLLOWS, COLONY_WASTES}) {
            for (EnumCreatureType type : EnumCreatureType.values()) {
                biome.getSpawnableList(type).clear();
                biome.getSpawnableList(type).addAll(ParasiteBiomeCompat.defaultBiome().getSpawnableList(type));
            }
        }
    }

    // ---------------------------------------------------------------------------------------------------------------
    // Biome layout
    // ---------------------------------------------------------------------------------------------------------------

    /** Size of the biome regions at "Region Size" 1: higher values mean smaller regions. */
    private static final double REGION_NOISE_SCALE = 0.00375D;

    /** Noise values (about -3.3..3.3) beyond these become a special biome at "Special Biome Amount" 1. */
    private static final double FIRST_THRESHOLD = 2.3D;
    private static final double SECOND_THRESHOLD = 1.9D;

    public static double regionNoiseScale() {
        return REGION_NOISE_SCALE / Math.max(0.1D, ConfigHandler.tweaks.sourcedim.biomes.regionSize);
    }

    /** Picks the biome from the two region noise values at a position. */
    public static Biome pick(double first, double second) {
        double amount = Math.max(0.1D, ConfigHandler.tweaks.sourcedim.biomes.specialBiomeAmount);
        double firstThreshold = FIRST_THRESHOLD / amount, secondThreshold = SECOND_THRESHOLD / amount;
        if (first > firstThreshold) return BONE_FIELDS;
        if (first < -firstThreshold) return FLESH_SWAMP;
        if (second > secondThreshold) return BROOD_HOLLOWS;
        if (second < -secondThreshold) return COLONY_WASTES;
        return ParasiteBiomeCompat.defaultBiome();
    }

    // ---------------------------------------------------------------------------------------------------------------
    // Ground blocks
    // ---------------------------------------------------------------------------------------------------------------

    /**
     * The top layer of a column.
     * @param variantNoise the generator's patch noise (about -5..5)
     * @param fleshThreshold above this, the normal biome gets flesh patches
     */
    public static IBlockState topBlock(Palette palette, double variantNoise, double fleshThreshold) {
        switch (palette) {
            case BONE: return variantNoise > -0.5D ? SourceBlocks.BONE_RUBBLE : SourceBlocks.STAIN;
            case FLESH: return variantNoise > -1.0D ? SourceBlocks.FLESH : SourceBlocks.MUD;
            case COLONY: return variantNoise > 0.5D ? SourceBlocks.COLONY_STONE : SourceBlocks.STAIN;
            default: return variantNoise > fleshThreshold ? SourceBlocks.FLESH : SourceBlocks.STAIN;
        }
    }
}
