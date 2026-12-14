package srpmixins.mixin.customphases.latest;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.customphasemechanics.CelestialPhases;

import java.util.Set;
import srpmixins.util.SRPVersions;

@Pseudo
@SRPVersions(since = "1.10.10")
@Mixin(targets = "com.dhanantry.scapeandrunparasites.network.MsgTwentySevenRofSpawn$Handler")
public abstract class MsgTwentySevenRofSpawnMixin {
    @WrapOperation(
            method = "handle",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/celestial/CelestialEffectRegistry;getActiveIds(Lnet/minecraft/world/World;)Ljava/util/Set;", remap = false),
            remap = false
    )
    private static Set<String> srpmixins_activeForPlayer(World world, Operation<Set<String>> original, @Local(argsOnly = true) EntityPlayerMP player) {
        return CelestialPhases.filter(world, original.call(world), player, null);
    }
}
