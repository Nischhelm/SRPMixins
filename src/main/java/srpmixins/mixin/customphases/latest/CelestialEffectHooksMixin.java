package srpmixins.mixin.customphases.latest;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.customphasemechanics.CelestialPhases;

import java.util.Set;
import srpmixins.util.SRPVersions;

@Pseudo
@SRPVersions(since = "1.10.1")
@Mixin(targets = "com.dhanantry.scapeandrunparasites.world.celestial.CelestialEffectHooks")
public abstract class CelestialEffectHooksMixin {
    @WrapOperation(
            method = "onEntityJoinWorld",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/celestial/CelestialEffectRegistry;getActiveIds(Lnet/minecraft/world/World;)Ljava/util/Set;", remap = false),
            remap = false
    )
    private Set<String> srpmixins_activeAtParasite(World world, Operation<Set<String>> original, @Local(argsOnly = true) EntityJoinWorldEvent event) {
        return CelestialPhases.filter(world, original.call(world), null, event.getEntity().getPosition());
    }
}
