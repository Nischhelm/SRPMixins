package srpmixins.mixin.customphases.latest;

import com.dhanantry.scapeandrunparasites.network.SRPCommandEvolution;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;
import srpmixins.util.SRPVersions;

@SRPVersions(since = "1.10.0")
@Mixin(SRPCommandEvolution.class)
public abstract class SRPCommandEvolutionMixin {
    @WrapOperation(
            method = "execute",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;", remap = false)
    )
    private SRPSaveData srpmixins_getPlayerData(World world, int id, Operation<SRPSaveData> original, @Local(argsOnly = true) ICommandSender sender) {
        Entity senderEntity = sender.getCommandSenderEntity();
        EntityPlayer player = senderEntity instanceof EntityPlayer ? (EntityPlayer) senderEntity : null;
        return SRPSaveDataInterface.get(world, player, null, EnumSRPSaveDataMethod.MULTIPLE_PLAYER);
    }
}
