package srpmixins.mixin.customphases.latest;

import com.dhanantry.scapeandrunparasites.util.handlers.SRPEventHandlerBus;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.SRPVersions;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;

//SRP 1.10.10+ counts player assimilations in playerDeath
@SRPVersions(since = "1.10.10")
@Mixin(SRPEventHandlerBus.class)
public abstract class SRPEventHandlerBusMixin_PlayerDeath {
    @WrapOperation(
            method = "playerDeath",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;", remap = false),
            remap = false
    )
    private SRPSaveData srpmixins_getPlayerData_playerDeath(World world, int id, Operation<SRPSaveData> original, @Local(argsOnly = true) LivingDeathEvent event) {
        return SRPSaveDataInterface.get(world, null, event.getEntity().getPosition(), EnumSRPSaveDataMethod.INC_ASSIMCOUNT);
    }
}
