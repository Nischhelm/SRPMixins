package srpmixins.mixin.sourcedim;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.sourcedim.SRPWorldProvider;

/** Like vanilla compasses, the node compass spins outside surface worlds. The source dimension isn't one, but it should work there. */
@Mixin(targets = "com.dhanantry.scapeandrunparasites.item.ItemNodeColonyCompass$1")
public abstract class NodeCompassSpinMixin {
    @ModifyExpressionValue(
            method = "apply",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/WorldProvider;isSurfaceWorld()Z")
    )
    private boolean srpmixins_workInSource(boolean original, ItemStack stack, World world, EntityLivingBase entity) {
        if (original) return true;
        World actual = world != null ? world : entity != null ? entity.world : null;
        return actual != null && SRPWorldProvider.isSourceDimension(actual);
    }
}
