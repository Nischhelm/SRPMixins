package srpmixins.mixin.customphases.latest;

import com.dhanantry.scapeandrunparasites.util.ParasiteEventWorld;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;
import srpmixins.util.SRPVersions;

@SRPVersions(since = "1.10.9")
@Mixin(ParasiteEventWorld.class)
public abstract class ParasiteEventWorldMixin {
    @WrapOperation(
            method = {"placeHeartInWorld", "placeColonyInWorld"},
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;", remap = false),
            remap = false
    )
    private static SRPSaveData srpmixins_getPlayerData(World world, int id, Operation<SRPSaveData> original, @Local(argsOnly = true) BlockPos pos) {
        return SRPSaveDataInterface.get(world, null, pos, EnumSRPSaveDataMethod.GET_PHASE);
    }

    //Health bonus of new vectors
    @WrapOperation(
            method = "placeOriginInWorld",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;", remap = false),
            remap = false
    )
    private static SRPSaveData srpmixins_getPlayerData_vectors(World world, int id, Operation<SRPSaveData> original, @Local(argsOnly = true) BlockPos pos) {
        return SRPSaveDataInterface.get(world, null, pos, EnumSRPSaveDataMethod.GET_PHASE);
    }

    //Breaking a node or colony core lets the player closest to it decide which dislodgements can start and pay for them
    @ModifyArg(
            method = {"removeHeartInWorld", "removeColonyInWorld"},
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/util/ParasiteEventWorld;setDisloWorldPhase(Lnet/minecraft/world/World;Lcom/dhanantry/scapeandrunparasites/world/dislodgement/DislodgementTrigger;Lnet/minecraft/util/math/BlockPos;)V"),
            index = 2,
            remap = false
    )
    private static BlockPos srpmixins_dislodgementAtCore(BlockPos dislodgementPos, @Local(argsOnly = true) BlockPos corePos) {
        return dislodgementPos == null ? corePos : dislodgementPos;
    }

    @ModifyArg(
            method = {"removeHeartInWorld", "removeColonyInWorld"},
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/util/ParasiteEventWorld;setDisloWorldPhase(Lnet/minecraft/world/World;Ljava/util/ArrayList;DILnet/minecraft/util/math/BlockPos;)V"),
            index = 4,
            remap = false
    )
    private static BlockPos srpmixins_dislodgementAtCore_1_10_9(BlockPos dislodgementPos, @Local(argsOnly = true) BlockPos corePos) {
        return dislodgementPos == null ? corePos : dislodgementPos;
    }

    //Dislodgements stay dimension wide, but only start if the closest player's phase is high enough, and cost that player's points
    @WrapOperation(
            method = "setDisloWorldPhase",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;", remap = false),
            remap = false
    )
    private static SRPSaveData srpmixins_getPlayerData_dislodgements(World world, int id, Operation<SRPSaveData> original, @Local(argsOnly = true) BlockPos pos) {
        return SRPSaveDataInterface.get(world, null, pos, EnumSRPSaveDataMethod.MULTIPLE_BOTH);
    }
}
