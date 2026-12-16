package srpmixins.mixin.customphases;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.util.ParasiteEventEntity;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;
import srpmixins.util.SRPVersions;

@SRPVersions(until = "1.10.0")
@Mixin(ParasiteEventEntity.class)
public abstract class ParasiteEventEntityMixin {
    @Redirect(
            method = "merge",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;"),
            remap = false
    )
    private static SRPSaveData srpmixins_getPlayerData_addPoints(World world, @Local(argsOnly = true) EntityParasiteBase entityin) {
        return SRPSaveDataInterface.get(world, null, entityin.getPosition(), EnumSRPSaveDataMethod.ADD_POINTS);
    }

    @Redirect(
            method ="spawnBeckonE",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;"),
            remap = false
    )
    private static SRPSaveData srpmixins_getPlayerData_getPhase(World world, @Local(argsOnly = true) EntityParasiteBase entityin) {
        return SRPSaveDataInterface.get(world, null, entityin.getPosition(), EnumSRPSaveDataMethod.GET_PHASE);
    }

    @Redirect(
            method = {"hijackEntity", "convertEntityFeral"},
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;"),
            remap = false
    )
    private static SRPSaveData srpmixins_getPlayerData3(World world, @Local(argsOnly = true) EntityLivingBase entityIn) {
        return SRPSaveDataInterface.get(world, null, entityIn.getPosition(), EnumSRPSaveDataMethod.INC_ASSIMCOUNT);
    }

    @Redirect(
            method = "convertEntity",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;", ordinal = 0),
            remap = false
    )
    private static SRPSaveData srpmixins_getPlayerData4(World world, @Local(argsOnly = true) EntityLivingBase entityIn) {
        return SRPSaveDataInterface.get(world, null, entityIn.getPosition(), EnumSRPSaveDataMethod.GET_PHASE);
    }

    @Redirect(
            method = "convertEntity",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;", ordinal = 1),
            remap = false
    )
    private static SRPSaveData srpmixins_getPlayerData5(World world, @Local(argsOnly = true) EntityLivingBase entityIn) {
        return SRPSaveDataInterface.get(world, null, entityIn.getPosition(), EnumSRPSaveDataMethod.INC_ASSIMCOUNT);
    }
}