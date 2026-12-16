package srpmixins.mixin.modcompat.srpextra.customphases.latest;

import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;
import srpmixins.util.SRPVersions;

//Points for breaking SRPExtra's spreading blocks (SRPExtra for SRP 1.10+ only)
@Pseudo
@SRPVersions(since = "1.10.0")
@Mixin(targets = {
        "energon.srpextra.blocks.SRPESpreadBlock",
        "energon.srpextra.blocks.SRPESpreadHiveBlock"
})
public abstract class SRPESpreadBlockMixin {
    @WrapOperation(
            method = "removedByPlayer",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;"),
            remap = false
    )
    private SRPSaveData srpmixins_useCustomPhases(World world, int id, Operation<SRPSaveData> original, @Local(argsOnly = true) EntityPlayer player){
        return SRPSaveDataInterface.get(world, player, null, EnumSRPSaveDataMethod.ADD_POINTS);
    }
}
