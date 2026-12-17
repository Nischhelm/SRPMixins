package srpmixins.mixin.modcompat.overlast.customphases.full.latest;

import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.overlast.cap.courage.CourageModifier;
import com.overlast.cap.sanity.SanityModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.customphasemechanics.CustomPhaseContext;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;
import srpmixins.util.SRPVersions;

//Sets the player for the OverUtil calls
@SRPVersions(since = "1.10.9")
@Mixin({
        CourageModifier.class,
        SanityModifier.class
})
public abstract class ModifierMixin {
    @WrapMethod(method = "onPlayerUpdate", remap = false)
    private void srpmixins_setContextPlayer(EntityPlayer player, Operation<Void> original){
        CustomPhaseContext.forPlayer(player, () -> original.call(player));
    }
}
