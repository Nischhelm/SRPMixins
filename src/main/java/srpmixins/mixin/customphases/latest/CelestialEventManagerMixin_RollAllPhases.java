package srpmixins.mixin.customphases.latest;

import com.dhanantry.scapeandrunparasites.client.celestial.CelestialObjectDefinition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.SRPVersions;

//SRP 1.10.9 rolls the events that effects and the sky use once per day, for all phases like in CelestialPhaseSyncHandlerMixin. CelestialPhases filters them per player and position
@Pseudo
@SRPVersions(since = "1.10.9", until = "1.10.10")
@Mixin(targets = "com.dhanantry.scapeandrunparasites.world.celestial.CelestialEventManager")
public abstract class CelestialEventManagerMixin_RollAllPhases {
    @WrapOperation(
            method = "rollIfNeeded",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/client/celestial/CelestialObjectDefinition;isPhaseAllowed(I)Z", remap = false),
            remap = false
    )
    private static boolean srpmixins_rollForAllPhases(CelestialObjectDefinition def, int phase, Operation<Boolean> original) {
        return true;
    }
}
