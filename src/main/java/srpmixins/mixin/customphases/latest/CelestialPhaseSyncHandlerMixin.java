package srpmixins.mixin.customphases.latest;

import com.dhanantry.scapeandrunparasites.client.celestial.CelestialObjectDefinition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.SRPVersions;

@Pseudo
@SRPVersions(since = "1.10.1")
@Mixin(targets = "com.dhanantry.scapeandrunparasites.network.CelestialPhaseSyncHandler")
public abstract class CelestialPhaseSyncHandlerMixin {
    //Events roll for every phase, CelestialPhases filters them per player and position
    @WrapOperation(
            method = "rollNight",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/client/celestial/CelestialObjectDefinition;isPhaseAllowed(I)Z", remap = false),
            remap = false
    )
    private static boolean srpmixins_rollForAllPhases(CelestialObjectDefinition def, int phase, Operation<Boolean> original) {
        return true;
    }
}
