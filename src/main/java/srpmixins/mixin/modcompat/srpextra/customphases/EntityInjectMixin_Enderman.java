package srpmixins.mixin.modcompat.srpextra.customphases;

import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.sugar.Local;
import energon.srpextra.events.EntityInject;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;
import srpmixins.util.SRPVersions;

@SRPVersions(until = "1.10.0")
@Mixin(EntityInject.class)
public abstract class EntityInjectMixin_Enderman {
    @Redirect(
            method = "onEntityUpdate",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;"),
            remap = false
    )
    private static SRPSaveData srpmixins_useCustomPhasesWaterWeak(World world, @Local(argsOnly = true) LivingEvent.LivingUpdateEvent event){
        return SRPSaveDataInterface.get(world, null, event.getEntityLiving().getPosition());
    }

    @Redirect(
            method = "onDeathEvent",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;"),
            remap = false
    )
    private static SRPSaveData srpmixins_useCustomPhasesWendigo(World world, @Local(argsOnly = true) LivingDeathEvent event){
        return SRPSaveDataInterface.get(world, null, event.getEntityLiving().getPosition());
    }
}
