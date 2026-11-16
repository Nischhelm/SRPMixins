package srpmixins.sourcedim.biomes;

import com.dhanantry.scapeandrunparasites.world.biome.BiomeParasite;
import srpmixins.SRPMixins;

/**
 * A biome of the source dimension. Extends SRP's parasite biome class, so everything that checks for
 * "is this the parasite biome" (spawns, block spreading, ...) treats it like the normal parasite biome.
 * It never generates in the overworld, it isn't added to any biome list there.
 */
public class SourceBiome extends BiomeParasite {
    public final SourceBiomes.Settings settings;

    public SourceBiome(String name, BiomeProperties properties, SourceBiomes.Settings settings) {
        super(properties);
        this.settings = settings;
        this.setRegistryName(SRPMixins.MODID, name);
    }
}
