package srpmixins.mixin.modcompat.srpextra.customphases.latest;

import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import energon.srpextra.events.EntityInject;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;
import srpmixins.util.SRPVersions;

@SRPVersions(since = "1.10.0")
@Mixin(EntityInject.class)
public abstract class EntityInjectMixin_Enderman {
    @WrapOperation(
            method = "onDeathEvent",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;"),
            remap = false
    )
    private static SRPSaveData srpmixins_useCustomPhasesWendigo(World world, int id, Operation<SRPSaveData> original, @Local(argsOnly = true) LivingDeathEvent event){
        return SRPSaveDataInterface.get(world, null, event.getEntityLiving().getPosition(), EnumSRPSaveDataMethod.MULTIPLE_BOTH);
    }
}
