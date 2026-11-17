package srpmixins.mixin.cothtweaks;

import com.dhanantry.scapeandrunparasites.util.ParasiteEventEntity;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.PickedUpItemDrops;

@Mixin(ParasiteEventEntity.class)
public abstract class ConversionDropsPickedUpItems {
    @WrapOperation(
            method = {"convertEntity", "convertEntityFeral", "hijackEntity", "spawnInsider"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;removeEntity(Lnet/minecraft/entity/Entity;)V")
    )
    private static void srpmixins_dropPickedUpItems(World world, Entity entity, Operation<Void> original) {
        PickedUpItemDrops.dropPickedUpItems(entity);
        original.call(world, entity);
    }
}
