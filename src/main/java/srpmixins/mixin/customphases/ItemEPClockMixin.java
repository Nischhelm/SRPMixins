package srpmixins.mixin.customphases;

import com.dhanantry.scapeandrunparasites.item.ItemEPClock;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;
import srpmixins.util.SRPVersions;

@SRPVersions(until = "1.10.0")
@Mixin(ItemEPClock.class)
public class ItemEPClockMixin {
    @Redirect(
            method = "onItemRightClick",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;", remap = false)
    )
    public SRPSaveData srpmixins_getPlayerData(World world, @Local(argsOnly = true) EntityPlayer player){
        return SRPSaveDataInterface.get(world, player, null, EnumSRPSaveDataMethod.MULTIPLE_BOTH);
    }
}
