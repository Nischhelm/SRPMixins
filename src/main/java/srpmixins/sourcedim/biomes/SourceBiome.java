package srpmixins.sourcedim.biomes;

/**
 * A biome of the source dimension. Extends SRP's parasite biome class ({@link SourceBiomeLegacy}, {@link SourceBiomeLatest}),
 * so everything that checks for "is this the parasite biome" (spawns, block spreading, ...) treats it like the normal parasite biome.
 * It never generates in the overworld, it isn't added to any biome list there.
 */
public interface SourceBiome {
    SourceBiomes.Settings settings();
}
