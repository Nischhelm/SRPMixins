package srpmixins.mixin.modcompat.overlast.customphases.full;

import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.overlast.util.OverUtil;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;
import srpmixins.util.SRPVersions;

@SRPVersions(until = "1.10.0")
@Mixin(OverUtil.class)
public abstract class OverUtilMixin {
    @WrapOperation(
            method = {
                    "getPhase",
                    "setPhase",
                    "getTotalPoint",
                    "addEvoPoint"
            },
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;"),
            remap = false
    )
    private SRPSaveData srpmixins_useCustomPhases_both(World world, Operation<SRPSaveData> original, @Local(argsOnly = true) EntityPlayer player){
        return SRPSaveDataInterface.get(world, player, null, EnumSRPSaveDataMethod.MULTIPLE_BOTH);
    }

    @WrapOperation(
            method = {
                    "setCooldown",
                    "getCooldown"
            },
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;"),
            remap = false
    )
    private SRPSaveData srpmixins_useCustomPhases_player(World world, Operation<SRPSaveData> original, @Local(argsOnly = true) EntityPlayer player){
        return SRPSaveDataInterface.get(world, player, null, EnumSRPSaveDataMethod.MULTIPLE_PLAYER);
    }
}
