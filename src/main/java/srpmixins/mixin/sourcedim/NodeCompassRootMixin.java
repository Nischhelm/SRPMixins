package srpmixins.mixin.sourcedim;

import com.dhanantry.scapeandrunparasites.item.ItemNodeColonyCompass;
import com.dhanantry.scapeandrunparasites.world.SRPWorldData;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.SourceDimConfig;
import srpmixins.sourcedim.SRPWorldProvider;
import srpmixins.sourcedim.roots.SourceRoots;
import srpmixins.util.SRPVersions;

/** In the source dimension, the node compass points to the closest node root instead (there are no nodes there). */
@SRPVersions(until = "1.10.0")
@Mixin(ItemNodeColonyCompass.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = SourceDimConfig.DIR, defaultEnabled = false,
        name = SourceDimConfig.ENABLE_SOURCE_DIMENSION
)
public abstract class NodeCompassRootMixin {
    @WrapOperation(
            method = "onUpdate",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPWorldData;nearestHeartAgePosition(Lnet/minecraft/util/math/BlockPos;I)Lnet/minecraft/util/math/BlockPos;", remap = false)
    )
    private BlockPos srpmixins_pointToRoots(SRPWorldData instance, BlockPos currentPos, int day, Operation<BlockPos> original, @Local(argsOnly = true) World world) {
        if (world.isRemote || !SRPWorldProvider.isSourceDimension(world)) return original.call(instance, currentPos, day);
        return SourceRoots.nearestNodeRootForCompass(world, currentPos);
    }
}
