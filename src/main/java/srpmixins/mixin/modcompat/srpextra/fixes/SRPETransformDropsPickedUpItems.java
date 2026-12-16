package srpmixins.mixin.modcompat.srpextra.fixes;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import energon.srpextra.init.SRPETransform;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.CothFixes;
import srpmixins.util.PickedUpItemDrops;
import srpmixins.util.SRPVersions;

@SRPVersions(until = "1.10.0")
@Mixin(SRPETransform.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = CothFixes.DIR, defaultEnabled = true,
        name = CothFixes.DROP_PICKED_UP_ITEMS_ON_CONVERSION
)
public abstract class SRPETransformDropsPickedUpItems {
    @WrapOperation(
            method = {"convertEntity", "hijackEntity"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;removeEntity(Lnet/minecraft/entity/Entity;)V")
    )
    private static void srpmixins_dropPickedUpItems(World world, Entity entity, Operation<Void> original) {
        PickedUpItemDrops.dropPickedUpItems(entity);
        original.call(world, entity);
    }
}
