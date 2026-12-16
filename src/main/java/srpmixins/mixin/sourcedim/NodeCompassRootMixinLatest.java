package srpmixins.mixin.sourcedim;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.SourceDimConfig;
import srpmixins.sourcedim.SRPWorldProvider;
import srpmixins.sourcedim.roots.SourceRoots;
import srpmixins.util.SRPVersions;

/** In the source dimension, the node compass points to the closest node root instead (there are no nodes there). */
//@Pseudo as this class doesn't exist in SRP 1.9.21
@Pseudo
@SRPVersions(since = "1.10.0")
@Mixin(targets = "com.dhanantry.scapeandrunparasites.item.CompassNode")
@MixinConfig.ConfigToggle(file = Tags.MODID, category = SourceDimConfig.DIR, defaultEnabled = false,
        name = SourceDimConfig.ENABLE_SOURCE_DIMENSION
)
public abstract class NodeCompassRootMixinLatest {
    @WrapMethod(method = "getOrigin", remap = false)
    private BlockPos srpmixins_pointToRoots(Entity entity, World world, Operation<BlockPos> original) {
        if (world.isRemote || !SRPWorldProvider.isSourceDimension(world)) return original.call(entity, world);
        return SourceRoots.nearestNodeRootForCompass(world, entity.getPosition());
    }
}
