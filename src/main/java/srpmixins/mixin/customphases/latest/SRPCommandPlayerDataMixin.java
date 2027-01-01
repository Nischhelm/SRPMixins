package srpmixins.mixin.customphases.latest;

import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.SRPVersions;
import srpmixins.util.customphasemechanics.CustomPhaseModes;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;

//Generations and the ubiq development level are per player with player phases.
//Both method names are listed as the commands don't exist in the SRP version the refmap is made with
@Pseudo
@SRPVersions(since = "1.10.9")
@Mixin(targets = {
        "com.dhanantry.scapeandrunparasites.network.SRPCommandGeneration",
        "com.dhanantry.scapeandrunparasites.network.SRPCommandUDevelopment"
})
public abstract class SRPCommandPlayerDataMixin {
    @WrapOperation(
            method = {"execute", "func_184881_a"},
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;"),
            remap = false
    )
    private SRPSaveData srpmixins_getPlayerData(World world, int id, Operation<SRPSaveData> original, @Local(argsOnly = true) ICommandSender sender) {
        if (!CustomPhaseModes.playerPhases() || !(sender.getCommandSenderEntity() instanceof EntityPlayer)) return original.call(world, id);
        return SRPSaveDataInterface.get(world, (EntityPlayer) sender.getCommandSenderEntity(), null, EnumSRPSaveDataMethod.MULTIPLE_PLAYER);
    }
}
