package srpmixins.mixin.customphases;

import com.dhanantry.scapeandrunparasites.init.SRPSpawning;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;
import srpmixins.util.SRPVersions;

@SRPVersions(until = "1.10.0")
@Mixin(SRPSpawning.DimensionHandler.class)
public abstract class SRPSpawningDimensionMixin {
    @Redirect(
            method="onSpawn",
            at=@At(value="INVOKE",target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;"),
            remap=false
    )
    private static SRPSaveData srpmixins_getPlayerData(World world, @Local(argsOnly = true) LivingSpawnEvent.CheckSpawn event, @Share("data") LocalRef<SRPSaveData> data){
        if(data.get() == null) data.set(SRPSaveDataInterface.get(world,null,event.getEntity().getPosition(), EnumSRPSaveDataMethod.MULTIPLE_BOTH)); //mainly GET_PHASE, but also GET_ASSIMCOUNT and EVOLOCK_ISLOCKED
        return data.get();
    }
}