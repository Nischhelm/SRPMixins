package srpmixins.mixin.spawning;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.init.SRPSpawning;
import com.dhanantry.scapeandrunparasites.world.biome.BiomeParasite;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.world.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.SpawningFixes;
import srpmixins.util.SRPVersions;

// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.0")
@Mixin(SRPSpawning.DimensionHandler.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = SpawningFixes.DIR, defaultEnabled = true,
        name = SpawningFixes.FIX_PARASITE_BIOME_SPAWNS
)
public abstract class BiomeSpawnFixNoCustomSpawner {
    @WrapOperation(
            method = "onSpawn",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/init/SRPSpawning$DimensionHandler;canSpawninPhase(BLcom/dhanantry/scapeandrunparasites/entity/ai/misc/EntityParasiteBase;)Z"),
            remap = false
    )
    private static boolean srpmixins_onlyCheckIfNotBiome(byte evPhase, EntityParasiteBase parasite, Operation<Boolean> original){
        Biome currBiome = parasite.world.getBiome(parasite.getPosition());
        return currBiome instanceof BiomeParasite || original.call(evPhase, parasite);
    }
}
