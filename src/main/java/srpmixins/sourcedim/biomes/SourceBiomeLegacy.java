package srpmixins.sourcedim.biomes;

import com.dhanantry.scapeandrunparasites.world.biome.BiomeParasite;
import net.minecraft.world.biome.Biome;
import srpmixins.Tags;

/** {@link SourceBiome} for SRP 1.9.21 */
public class SourceBiomeLegacy extends BiomeParasite implements SourceBiome {
    private final SourceBiomes.Settings settings;

    private SourceBiomeLegacy(String name, BiomeProperties properties, SourceBiomes.Settings settings) {
        super(properties);
        this.settings = settings;
        this.setRegistryName(Tags.MODID, name);
    }

    //Returns Biome, so callers never refer to this class, which can't load with SRP 1.10+
    public static Biome create(String name, BiomeProperties properties, SourceBiomes.Settings settings) {
        return new SourceBiomeLegacy(name, properties, settings);
    }

    @Override
    public SourceBiomes.Settings settings() {
        return this.settings;
    }
}
