package srpmixins.mixin.customphases.latest;

import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.dhanantry.scapeandrunparasites.world.SRPWorldEntitySpawner;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;
import srpmixins.util.SRPVersions;

//@Pseudo as SRPWorldParasiteSpawner only exists in SRP 1.10+
@Pseudo
@SRPVersions(since = "1.10.9")
@Mixin(value = SRPWorldEntitySpawner.class, targets = "com.dhanantry.scapeandrunparasites.world.SRPWorldParasiteSpawner")
public abstract class SRPWorldSpawnerMixin {
    @WrapOperation(
            method = "getSpawnListEntryForTypeAt",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;", remap = false),
            remap = false
    )
    private static SRPSaveData srpmixins_getPlayerData(World world, int id, Operation<SRPSaveData> original, @Local(argsOnly = true) BlockPos pos) {
        return SRPSaveDataInterface.get(world, null, pos, EnumSRPSaveDataMethod.GET_PHASE);
    }
}
