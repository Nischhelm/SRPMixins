package srpmixins.mixin.modcompat.overlast.customphases.lite;

import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.overlast.cap.CapEvents;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;
import srpmixins.util.SRPVersions;

@SRPVersions(until = "1.10.0")
@Mixin(CapEvents.class)
public abstract class CapEventsMixin {
    @WrapOperation(
            method = {"onPlayerLogsIn", "onPlayerUpdate"},
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;"),
            remap = false
    )
    private SRPSaveData srpmixins_useCustomPhases(World world, Operation<SRPSaveData> original, @Local EntityPlayer player, @Share("saveddata") LocalRef<SRPSaveData> savedData){
        //just to keep calcs low we share it
        if(savedData.get() == null)
            savedData.set(SRPSaveDataInterface.get(world, player, null, EnumSRPSaveDataMethod.MULTIPLE_BOTH));
        return savedData.get();
    }
}
