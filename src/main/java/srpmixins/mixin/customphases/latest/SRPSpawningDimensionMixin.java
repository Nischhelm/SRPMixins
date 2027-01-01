package srpmixins.mixin.customphases.latest;

import com.dhanantry.scapeandrunparasites.init.SRPSpawning;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;
import srpmixins.util.SRPVersions;

@SRPVersions(since = "1.10.9")
@Mixin(SRPSpawning.DimensionHandler.class)
public abstract class SRPSpawningDimensionMixin {
    //SRP 1.10.11+ checks other mobs than parasites in onOtherSpawn
    @WrapOperation(
            method = {"onSpawn", "onOtherSpawn"},
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;", remap = false),
            remap = false
    )
    private static SRPSaveData srpmixins_getPlayerData(World world, int id, Operation<SRPSaveData> original, @Local(argsOnly = true) LivingSpawnEvent.CheckSpawn event, @Share("data") LocalRef<SRPSaveData> data) {
        if(data.get() == null) data.set(SRPSaveDataInterface.get(world, null, event.getEntity().getPosition(), EnumSRPSaveDataMethod.MULTIPLE_BOTH));
        return data.get();
    }
}
