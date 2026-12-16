package srpmixins.mixin.modcompat.srpextra.customphases.latest;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import energon.srpextra.init.SRPETransform;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;
import srpmixins.util.SRPVersions;

@SRPVersions(since = "1.10.0")
@Mixin(SRPETransform.class)
public abstract class SRPETransformMixin {
    @WrapOperation(
            method = {"convertEntity", "hijackEntity"},
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;"),
            remap = false
    )
    private static SRPSaveData srpmixins_useCustomPhases(World world, int id, Operation<SRPSaveData> original, @Local(argsOnly = true) EntityLivingBase target){
        return SRPSaveDataInterface.get(world, null, target.getPosition(), EnumSRPSaveDataMethod.MULTIPLE_BOTH);
    }

    @WrapOperation(
            method = "mergeAquaLesh",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;"),
            remap = false
    )
    private static SRPSaveData srpmixins_useCustomPhasesMerge(World world, int id, Operation<SRPSaveData> original, @Local(argsOnly = true) EntityParasiteBase host){
        return SRPSaveDataInterface.get(world, null, host.getPosition(), EnumSRPSaveDataMethod.MULTIPLE_BOTH);
    }
}
