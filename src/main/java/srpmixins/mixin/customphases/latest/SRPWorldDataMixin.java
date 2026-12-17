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
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;
import srpmixins.util.customphasemechanics.SRPWorldDataVectors;

import java.util.ArrayList;
import srpmixins.util.SRPVersions;

//Vectors (EIVs) stay dimension wide, their phase dependent values use the phase of the closest player or the chunk region they are in
@SRPVersions(since = "1.10.2")
@Mixin(SRPWorldData.class)
public abstract class SRPWorldDataMixin implements SRPWorldDataVectors {
    @Shadow(remap = false) private ArrayList<Integer> originX;
    @Shadow(remap = false) private ArrayList<Integer> originY;
    @Shadow(remap = false) private ArrayList<Integer> originZ;
    @Shadow(remap = false) private ArrayList<Integer> originH;

    @Override
    public int srpmixins$getVectorCount() {
        return this.originX.size();
    }

    @Override
    public BlockPos srpmixins$getVectorPos(int idx) {
        return new BlockPos(this.originX.get(idx), this.originY.get(idx), this.originZ.get(idx));
    }

    @Override
    public int srpmixins$getVectorHealth(int idx) {
        return this.originH.get(idx);
    }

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
        return original.call(this.srpmixins$getVectorPhase(world, vectorIdx));
    }

    @WrapOperation(
            method = "updateOriginValues",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPWorldData;getPhaseHealth(I)D"),
            remap = false
    )
    private double srpmixins_dailyHealthByPlayerPhase(int phase, Operation<Double> original, @Local(argsOnly = true) World world, @Local(name = "i") int vectorIdx) {
        return original.call(this.srpmixins$getVectorPhase(world, vectorIdx));
    }

    @Unique
    private int srpmixins$getVectorPhase(World world, int vectorIdx) {
        return SRPSaveDataInterface.get(world, null, this.srpmixins$getVectorPos(vectorIdx), EnumSRPSaveDataMethod.GET_PHASE).getEvolutionPhase(world.provider.getDimension());
    }
}
