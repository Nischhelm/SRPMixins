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
 * No real nodes or colonies in the source dimension. The whole dimension is parasite biome already,
 * and their cores live in the roots there. Returns SRP's "dimension not allowed" result.
 */
@SRPVersions(until = "1.10.0")
@Mixin(ParasiteEventWorld.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = SourceDimConfig.DIR, defaultEnabled = false,
        name = SourceDimConfig.ENABLE_SOURCE_DIMENSION
)
public abstract class NoNodesInSourceMixin {
    @WrapMethod(method = {"placeHeartInWorld", "placeColonyInWorld"}, remap = false)
    private static int srpmixins_noNodesInSource(World world, BlockPos pos, Operation<Integer> original) {
        if (SRPWorldProvider.isSourceDimension(world)) return 2;
        return original.call(world, pos);
    }
}
