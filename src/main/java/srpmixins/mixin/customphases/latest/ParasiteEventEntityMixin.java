package srpmixins.mixin.customphases.latest;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.util.ParasiteEventEntity;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.customphasemechanics.CustomPhaseContext;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;
import srpmixins.util.SRPVersions;

@SRPVersions(since = "1.10.0")
@Mixin(ParasiteEventEntity.class)
public abstract class ParasiteEventEntityMixin {
    @WrapOperation(
            method = "convertEntity",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;", remap = false),
            remap = false
    )
    private static SRPSaveData srpmixins_getPlayerData_convert(World world, int id, Operation<SRPSaveData> original, @Local(argsOnly = true) EntityLivingBase entityIn) {
        return SRPSaveDataInterface.get(world, null, entityIn.getPosition(), EnumSRPSaveDataMethod.MULTIPLE_BOTH);
    }

    @WrapOperation(
            method = {"convertEntityFeral", "hijackEntity"},
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;", remap = false),
            remap = false
    )
    private static SRPSaveData srpmixins_getPlayerData_assim(World world, int id, Operation<SRPSaveData> original, @Local(argsOnly = true) EntityLivingBase entityIn) {
        return SRPSaveDataInterface.get(world, null, entityIn.getPosition(), EnumSRPSaveDataMethod.INC_ASSIMCOUNT);
    }

    @WrapOperation(
            method = "spawnInsider",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;", remap = false),
            remap = false
    )
    private static SRPSaveData srpmixins_getPlayerData_insider(World world, int id, Operation<SRPSaveData> original, @Local(argsOnly = true) EntityLivingBase entity) {
        return SRPSaveDataInterface.get(world, null, entity.getPosition(), EnumSRPSaveDataMethod.GET_PHASE);
    }

    @WrapOperation(
            method = "spawnBeckonE",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;", remap = false),
            remap = false
    )
    private static SRPSaveData srpmixins_getPlayerData_beckon(World world, int id, Operation<SRPSaveData> original, @Local(argsOnly = true) EntityParasiteBase entity) {
        return SRPSaveDataInterface.get(world, null, entity.getPosition(), EnumSRPSaveDataMethod.GET_PHASE);
    }

    @WrapOperation(
            method = "getRSchance",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;", remap = false),
            remap = false
    )
    private static SRPSaveData srpmixins_getPlayerData_reinforcements(World world, int id, Operation<SRPSaveData> original) {
        BlockPos pos = CustomPhaseContext.getPos();
        if(pos == null) return original.call(world, id);
        return SRPSaveDataInterface.get(world, null, pos, EnumSRPSaveDataMethod.GET_PHASE);
    }
}
