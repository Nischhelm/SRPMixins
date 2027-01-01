package srpmixins.mixin.customphases.latest;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.SRPVersions;
import srpmixins.util.customphasemechanics.CustomPhaseModes;

//SRP 1.10.11+ only sends it to the holder itself. Both method names are listed for the same reason as in ItemClockMixin
@Pseudo
@SRPVersions(since = "1.10.9", until = "1.10.11")
@Mixin(targets = {
        "com.dhanantry.scapeandrunparasites.item.ItemClockEvolution",
        "com.dhanantry.scapeandrunparasites.item.ItemClockDevelopment"
})
public abstract class ItemClockMixin_SendToHolder {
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
