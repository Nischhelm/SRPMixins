package srpmixins.sourcedim.biomes;

import com.dhanantry.scapeandrunparasites.init.SRPBiomes;
import com.dhanantry.scapeandrunparasites.util.ParasiteEventWorld;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigWorld;
import com.dhanantry.scapeandrunparasites.world.biome.BiomeParasiteBase;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import srpmixins.util.SRPVersion;

import javax.annotation.Nullable;
import java.util.Random;

/**
 * SRP's parasite biome in both SRP versions. SRP 1.9.21 has a single one (BiomeParasite, SRPBiomes.biomeInfested),
 * SRP 1.10+ has several (BiomeParasiteBase), of which the source dimension uses the shrouded one.
 * Names that only exist in one version are looked up via reflection.
 */
public abstract class ParasiteBiomeCompat {
    private static Biome defaultBiome;
    private static Class<?> parasiteBiomeClass;

    public static Biome defaultBiome() {
        if (defaultBiome == null) {
            try {
                defaultBiome = (Biome) SRPBiomes.class.getField(SRPVersion.isLegacy() ? "biomeInfested" : "biomeShrouded").get(null);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException("SRPMixins: could not find SRP's parasite biome", e);
            }
        }
        return defaultBiome;
    }

    public static boolean isParasiteBiome(@Nullable Biome biome) {
        if (parasiteBiomeClass == null) {
            try {
                parasiteBiomeClass = Class.forName(SRPVersion.isLegacy()
                        ? "com.dhanantry.scapeandrunparasites.world.biome.BiomeParasite"
                        : "com.dhanantry.scapeandrunparasites.world.biome.BiomeParasiteBase");
            } catch (ClassNotFoundException e) {
                throw new RuntimeException("SRPMixins: could not find SRP's parasite biome class", e);
            }
        }
        return parasiteBiomeClass.isInstance(biome);
    }

    /** SRP's trees, flowers, bushes, balls etc. on a floor */
    public static void spawnGenFeatureParasite(World world, BlockPos pos, Random rand) {
        if (SRPVersion.isLegacy()) ParasiteEventWorld.spawnGenFeatureParasite(world, pos, rand);
        else ((BiomeParasiteBase) defaultBiome()).spawnGenFeatureParasite(world, pos, rand);
    }

    /** SRP's hanging bines on a ceiling */
    public static void spawnGenRoofParasite(World world, BlockPos pos, Random rand) {
        if (SRPVersion.isLegacy()) ParasiteEventWorld.spawnGenRoofParasite(world, pos, rand);
        else ((BiomeParasiteBase) defaultBiome()).spawnGenRoofParasite(world, pos, rand);
    }

    /** Chance of SRP's floor decoration to be a Big Ball. Fixed in SRP 1.10+'s shrouded biome, no config anymore */
    public static double bigBallChance() {
        return SRPVersion.isLegacy() ? SRPConfigWorld.biomeBigBall : 0.00002D;
    }
}
