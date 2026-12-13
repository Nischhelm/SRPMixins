package srpmixins.mixin.customphases.latest;

import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.dhanantry.scapeandrunparasites.world.SRPWorldData;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.OnlyLatestSRP;
import srpmixins.util.customphasemechanics.CustomPhaseModes;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;

import java.util.ArrayList;

//Vectors (EIVs) stay dimension wide, their phase dependent values use the phase of the closest player
@OnlyLatestSRP
@Mixin(SRPWorldData.class)
public abstract class SRPWorldDataMixin {
    @Shadow(remap = false) private ArrayList<Integer> originX;
    @Shadow(remap = false) private ArrayList<Integer> originY;
    @Shadow(remap = false) private ArrayList<Integer> originZ;

    //Vector cap and outbreak check when a vector gets created
    @WrapOperation(
            method = "setOrigin",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;", remap = false),
            remap = false
    )
    private SRPSaveData srpmixins_getPlayerData_newVector(World world, int id, Operation<SRPSaveData> original, @Local(argsOnly = true, ordinal = 0) int x, @Local(argsOnly = true, ordinal = 1) int y, @Local(argsOnly = true, ordinal = 2) int z) {
        return SRPSaveDataInterface.get(world, null, new BlockPos(x, y, z), EnumSRPSaveDataMethod.GET_PHASE);
    }

    //Outbreak penalty when a vector gains health
    @WrapOperation(
            method = "setOriginHealth",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;", remap = false),
            remap = false
    )
    private SRPSaveData srpmixins_getPlayerData_vectorHealth(World world, int id, Operation<SRPSaveData> original, @Local(argsOnly = true) BlockPos pos) {
        return SRPSaveDataInterface.get(world, null, pos, EnumSRPSaveDataMethod.GET_PHASE);
    }

    @WrapOperation(
            method = "updateOriginValues",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPWorldData;getPhaseSize(I)D"),
            remap = false
    )
    private double srpmixins_dailySizeByPlayerPhase(int phase, Operation<Double> original, @Local(argsOnly = true) World world, @Local(name = "i") int vectorIdx) {
        return original.call(this.srpmixins$getVectorPhase(world, vectorIdx, phase));
    }

    @WrapOperation(
            method = "updateOriginValues",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPWorldData;getPhaseHealth(I)D"),
            remap = false
    )
    private double srpmixins_dailyHealthByPlayerPhase(int phase, Operation<Double> original, @Local(argsOnly = true) World world, @Local(name = "i") int vectorIdx) {
        return original.call(this.srpmixins$getVectorPhase(world, vectorIdx, phase));
    }

    @Unique
    private int srpmixins$getVectorPhase(World world, int vectorIdx, int dimensionPhase) {
        if(!CustomPhaseModes.playerPhases()) return dimensionPhase;
        BlockPos pos = new BlockPos(this.originX.get(vectorIdx), this.originY.get(vectorIdx), this.originZ.get(vectorIdx));
        return SRPSaveDataInterface.get(world, null, pos, EnumSRPSaveDataMethod.GET_PHASE).getEvolutionPhase(world.provider.getDimension());
    }
}
