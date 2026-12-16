package srpmixins.mixin.sourcedim;

import com.dhanantry.scapeandrunparasites.util.ParasiteEventWorld;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.SourceDimConfig;
import srpmixins.sourcedim.SRPWorldProvider;
import srpmixins.util.SRPVersions;

/**
 * {@link NoNodesInSourceMixin} for SRP 1.10+, which added the node type. Also covers meteor nodes and colonies, which get placed through these,
 * and SRP 1.10+'s origins.
 */
@SRPVersions(since = "1.10.0")
@Mixin(ParasiteEventWorld.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = SourceDimConfig.DIR, defaultEnabled = false,
        name = SourceDimConfig.ENABLE_SOURCE_DIMENSION
)
public abstract class NoNodesInSourceMixinLatest {
    @WrapMethod(method = "placeHeartInWorld", remap = false)
    private static int srpmixins_noNodesInSource(World world, BlockPos pos, int type, Operation<Integer> original) {
        if (SRPWorldProvider.isSourceDimension(world)) return 2;
        return original.call(world, pos, type);
    }

    @WrapMethod(method = "placeColonyInWorld", remap = false)
    private static int srpmixins_noColoniesInSource(World world, BlockPos pos, Operation<Integer> original) {
        if (SRPWorldProvider.isSourceDimension(world)) return 2;
        return original.call(world, pos);
    }

    //Origins have no "dimension not allowed" result, returns "origins disabled" instead
    @WrapMethod(method = "placeOriginInWorld", remap = false)
    private static int srpmixins_noOriginsInSource(World world, BlockPos pos, int health, int radius, Operation<Integer> original) {
        if (SRPWorldProvider.isSourceDimension(world)) return 3;
        return original.call(world, pos, health, radius);
    }
}
