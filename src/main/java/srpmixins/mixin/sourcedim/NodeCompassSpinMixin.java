package srpmixins.mixin.sourcedim;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.SourceDimConfig;
import srpmixins.sourcedim.SRPWorldProvider;

/** Like vanilla compasses, the node compass spins outside surface worlds. The source dimension isn't one, but it should work there. */
@Mixin(targets = "com.dhanantry.scapeandrunparasites.item.ItemNodeColonyCompass$1")
@MixinConfig.ConfigToggle(file = Tags.MODID, category = SourceDimConfig.DIR, defaultEnabled = false,
        name = SourceDimConfig.ENABLE_SOURCE_DIMENSION
)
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
