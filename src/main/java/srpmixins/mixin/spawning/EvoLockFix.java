package srpmixins.mixin.spawning;

import com.dhanantry.scapeandrunparasites.init.SRPSpawning;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigSystems;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.SpawningFixes;
import srpmixins.util.SRPVersions;

// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.0")
@Mixin(SRPSpawning.DimensionHandler.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = SpawningFixes.DIR, defaultEnabled = true,
        name = SpawningFixes.FIX_EVOLUTION_LOCK
)
public abstract class EvoLockFix {
    @WrapOperation(
            method = "onSpawn",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/init/SRPSpawning$DimensionHandler;checkEvoLock(ILcom/dhanantry/scapeandrunparasites/world/SRPSaveData;)Z"),
            remap = false
    )
    private static boolean srpmixins_onlyCheckIfActivated(int in, SRPSaveData data, Operation<Boolean> original){
        return SRPConfigSystems.useEvolution && original.call(in, data);
    }
}
