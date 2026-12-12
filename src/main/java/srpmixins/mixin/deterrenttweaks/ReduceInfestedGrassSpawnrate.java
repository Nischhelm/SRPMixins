package srpmixins.mixin.deterrenttweaks;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.Random;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.config.ConfigHandler;
import srpmixins.util.SupportsLatestSRP;

//@Pseudo as BeckonBlockInfestation only exists in SRP 1.10+
@SupportsLatestSRP
@Pseudo
@Mixin(targets = {
        "com.dhanantry.scapeandrunparasites.util.ParasiteEventWorld",
        "com.dhanantry.scapeandrunparasites.util.convert.BeckonBlockInfestation"
})
public abstract class ReduceInfestedGrassSpawnrate {
    @WrapOperation(
            method = "spawnGenFeatureInfested",
            at = @At(value = "INVOKE", target = "Ljava/util/Random;nextInt(I)I", ordinal = 0),
            remap = false
    )
    private static int srpmixins_startPropagatingStagedInfestation(Random instance, int i, Operation<Integer> original) {
        return original.call(instance, (int) (i * ConfigHandler.tweaks.infestation.infestedGrassSpawnRateMultiplier));
    }
}
