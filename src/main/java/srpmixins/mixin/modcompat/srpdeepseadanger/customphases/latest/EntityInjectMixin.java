package srpmixins.mixin.modcompat.srpdeepseadanger.customphases.latest;

import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import energon.srpdeepseadanger.inject.EntityInject;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.ItemFishedEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;
import srpmixins.util.SRPVersions;

@SRPVersions(since = "1.10.9")
@Mixin(EntityInject.class)
public abstract class EntityInjectMixin {
    @WrapOperation(
            method = "playerFishing",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;"),
            remap = false
    )
    private SRPSaveData srpmixins_useCustomPhases(World world, int id, Operation<SRPSaveData> original, @Local(argsOnly = true) ItemFishedEvent event){
        return SRPSaveDataInterface.get(world, event.getEntityPlayer(), null, EnumSRPSaveDataMethod.GET_PHASE);
    }
}
