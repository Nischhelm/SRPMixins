package srpmixins.mixin.modcompat.overlast.customphases.full.latest;

import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.overlast.util.OverUtil;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.customphasemechanics.CustomPhaseContext;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;
import srpmixins.util.SRPVersions;

//OverLast for SRP 1.10+ only passes the world into OverUtil, the player comes from the callers (CustomPhaseContext)
@SRPVersions(since = "1.10.0")
@Mixin(OverUtil.class)
public abstract class OverUtilMixin {
    @WrapOperation(
            method = {
                    "getPhase",
                    "setPhase",
                    "getTotalPoint",
                    "addEvoPoint",
                    "reduceEvoPoint"
            },
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;"),
            remap = false
    )
    private SRPSaveData srpmixins_useCustomPhases_both(World world, int id, Operation<SRPSaveData> original){
        return srpmixins$getFromContext(world, id, original, EnumSRPSaveDataMethod.MULTIPLE_BOTH);
    }

    @WrapOperation(
            method = {
                    "setCooldown",
                    "getCooldown"
            },
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;"),
            remap = false
    )
    private SRPSaveData srpmixins_useCustomPhases_player(World world, int id, Operation<SRPSaveData> original){
        return srpmixins$getFromContext(world, id, original, EnumSRPSaveDataMethod.MULTIPLE_PLAYER);
    }

    @Unique
    private static SRPSaveData srpmixins$getFromContext(World world, int id, Operation<SRPSaveData> original, EnumSRPSaveDataMethod method){
        if(CustomPhaseContext.getPlayer() == null && CustomPhaseContext.getPos() == null) return original.call(world, id);
        return SRPSaveDataInterface.get(world, CustomPhaseContext.getPlayer(), CustomPhaseContext.getPos(), method);
    }
}
