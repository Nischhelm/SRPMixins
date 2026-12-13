package srpmixins.sourcedim.biomes;

import com.dhanantry.scapeandrunparasites.world.biome.BiomeParasiteBase;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import srpmixins.Tags;

import java.util.Random;

/** {@link SourceBiome} for SRP 1.10+. Takes its blocks, colors and decoration from SRP's shrouded biome. */
public class SourceBiomeLatest extends BiomeParasiteBase implements SourceBiome {
    private final SourceBiomes.Settings settings;

    private SourceBiomeLatest(String name, BiomeProperties properties, SourceBiomes.Settings settings) {
        super(properties);
        this.settings = settings;
        this.setRegistryName(Tags.MODID, name);
        this.setBlocks();
    }

    //Returns Biome, so callers never refer to this class, which can't load with SRP 1.9.21
    public static Biome create(String name, BiomeProperties properties, SourceBiomes.Settings settings) {
        return new SourceBiomeLatest(name, properties, settings);
    }

    @Override
    public SourceBiomes.Settings settings() {
        return this.settings;
    }

    private static BiomeParasiteBase shrouded() {
        return (BiomeParasiteBase) ParasiteBiomeCompat.defaultBiome();
    }

    @Override public float getRedValue() { return shrouded().getRedValue(); }
    @Override public float getGreenValue() { return shrouded().getGreenValue(); }
    @Override public float getBlueValue() { return shrouded().getBlueValue(); }

    @Override public String[] getBlockList() { return shrouded().getBlockList(); }
    @Override public String getDirt() { return shrouded().getDirt(); }
    @Override public String getGravel() { return shrouded().getGravel(); }
    @Override public String getSand() { return shrouded().getSand(); }
    @Override public String getLog() { return shrouded().getLog(); }
    @Override public String getStone() { return shrouded().getStone(); }
    @Override public String getCobblestone() { return shrouded().getCobblestone(); }
    @Override public String getSandstone() { return shrouded().getSandstone(); }
    @Override public String getLeaves() { return shrouded().getLeaves(); }
    @Override public String getLeavesG() { return shrouded().getLeavesG(); }
    @Override public String getPlank() { return shrouded().getPlank(); }
    @Override public String getBush() { return shrouded().getBush(); }

    @Override
    public void spawnGenFeatureParasite(World worldIn, BlockPos pos, Random rand) {
        shrouded().spawnGenFeatureParasite(worldIn, pos, rand);
    }

    @Override
    public void spawnGenRoofParasite(World worldIn, BlockPos pos, Random rand) {
        shrouded().spawnGenRoofParasite(worldIn, pos, rand);
    }
}
