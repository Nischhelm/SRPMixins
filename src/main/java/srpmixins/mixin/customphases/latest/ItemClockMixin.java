package srpmixins.mixin.customphases.latest;

import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.customphasemechanics.CustomPhaseModes;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;
import srpmixins.util.SRPVersions;

//@Pseudo as the clocks only exist in SRP 1.10+, which also means the target method isn't remapped, so both names are listed
@Pseudo
@SRPVersions(since = "1.10.9")
@Mixin(targets = {
        "com.dhanantry.scapeandrunparasites.item.ItemClockEvolution",
        "com.dhanantry.scapeandrunparasites.item.ItemClockDevelopment"
})
public abstract class ItemClockMixin {
    @WrapOperation(
            method = {"onUpdate", "func_77663_a"},
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;", remap = false),
            remap = false
    )
    private SRPSaveData srpmixins_getPlayerData(World world, int id, Operation<SRPSaveData> original, @Local(argsOnly = true) Entity entity) {
        return SRPSaveDataInterface.get(world, entity instanceof EntityPlayer ? (EntityPlayer) entity : null, entity.getPosition(), EnumSRPSaveDataMethod.MULTIPLE_BOTH);
    }

    //The clock shows the phase of the player holding it
    @WrapOperation(
            method = {"onUpdate", "func_77663_a"},
            at = @At(value = "INVOKE", target = "Lnet/minecraftforge/fml/common/network/simpleimpl/SimpleNetworkWrapper;sendToAll(Lnet/minecraftforge/fml/common/network/simpleimpl/IMessage;)V", remap = false),
            remap = false
    )
    private void srpmixins_sendToHolder(SimpleNetworkWrapper network, IMessage message, Operation<Void> original, @Local(argsOnly = true) Entity entity) {
        if((CustomPhaseModes.playerPhases() || CustomPhaseModes.chunkPhases()) && entity instanceof EntityPlayerMP) network.sendTo(message, (EntityPlayerMP) entity);
        else original.call(network, message);
    }
}
