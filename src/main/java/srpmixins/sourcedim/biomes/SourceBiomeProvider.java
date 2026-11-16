package srpmixins.sourcedim.biomes;

import com.dhanantry.scapeandrunparasites.init.SRPBiomes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeProvider;
import net.minecraft.world.gen.NoiseGeneratorPerlin;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * Biome layout of the source dimension: two large-scale noises pick between SRP's parasite biome and the source biomes,
 * see {@link SourceBiomes#pick}. The chunk generator fills its chunks from this, so both always agree.
 */
public class SourceBiomeProvider extends BiomeProvider {
    private final NoiseGeneratorPerlin first;
    private final NoiseGeneratorPerlin second;

    public SourceBiomeProvider(long seed) {
        super();
        this.first = new NoiseGeneratorPerlin(new Random(seed * 31L + 1L), 3);
        this.second = new NoiseGeneratorPerlin(new Random(seed * 31L + 2L), 3);
    }

    public Biome getBiomeAt(int x, int z) {
        double scale = SourceBiomes.regionNoiseScale();
        return SourceBiomes.pick(this.first.getValue(x * scale, z * scale), this.second.getValue(x * scale, z * scale));
    }

    @Override
    public Biome getBiome(BlockPos pos) {
        return this.getBiomeAt(pos.getX(), pos.getZ());
    }

    @Override
    public Biome getBiome(BlockPos pos, Biome defaultBiome) {
        return this.getBiomeAt(pos.getX(), pos.getZ());
    }

    /** Vanilla asks for these in quarter resolution (one entry per 4x4 blocks). */
    @Override
    public Biome[] getBiomesForGeneration(@Nullable Biome[] biomes, int x, int z, int width, int height) {
        if (biomes == null || biomes.length < width * height) biomes = new Biome[width * height];
        for (int dz = 0; dz < height; dz++) for (int dx = 0; dx < width; dx++)
            biomes[dz * width + dx] = this.getBiomeAt((x + dx) * 4, (z + dz) * 4);
        return biomes;
    }

    @Override
    public Biome[] getBiomes(@Nullable Biome[] biomes, int x, int z, int width, int depth) {
        return this.getBiomes(biomes, x, z, width, depth, true);
    }

    @Override
    public Biome[] getBiomes(@Nullable Biome[] biomes, int x, int z, int width, int depth, boolean cacheFlag) {
        if (biomes == null || biomes.length < width * depth) biomes = new Biome[width * depth];
        for (int dz = 0; dz < depth; dz++) for (int dx = 0; dx < width; dx++)
            biomes[dz * width + dx] = this.getBiomeAt(x + dx, z + dz);
        return biomes;
    }

    @Override
    public boolean areBiomesViable(int x, int z, int radius, List<Biome> allowed) {
        for (int dx = -radius; dx <= radius; dx += 8) for (int dz = -radius; dz <= radius; dz += 8)
            if (!allowed.contains(this.getBiomeAt(x + dx, z + dz))) return false;
        return true;
    }

    @Nullable
    @Override
    public BlockPos findBiomePosition(int x, int z, int range, List<Biome> biomes, Random random) {
        BlockPos found = null;
        int count = 0;
        for (int dx = -range; dx <= range; dx += 4) for (int dz = -range; dz <= range; dz += 4) {
            if (!biomes.contains(this.getBiomeAt(x + dx, z + dz))) continue;
            //Pick a random one of the matches
            if (found == null || random.nextInt(count + 1) == 0) found = new BlockPos(x + dx, 0, z + dz);
            count++;
        }
        return found;
    }

    @Override
    public List<Biome> getBiomesToSpawnIn() {
        return Arrays.asList(SRPBiomes.biomeInfested, SourceBiomes.BONE_FIELDS, SourceBiomes.FLESH_SWAMP, SourceBiomes.BROOD_HOLLOWS, SourceBiomes.COLONY_WASTES);
    }

    @Override
    public boolean isFixedBiome() {
        return false;
    }
}
