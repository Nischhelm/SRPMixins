package srpmixins.mixin.sourcedim;

import com.dhanantry.scapeandrunparasites.block.BlockParasiteStain;
import com.dhanantry.scapeandrunparasites.block.BlockParasiteTrunk;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.SourceDimConfig;
import srpmixins.sourcedim.SourceDimAtmosphere;

import java.util.Random;
import srpmixins.util.SupportsLatestSRP;

/**
 * Infested blocks spread a lot less in the source dimension. Everything there is infested already,
 * so their random ticks mostly just cost server time. See {@link SlowSourceSpreadMixin#BLOCK_SPREAD_CHANCE}.
 */
@SupportsLatestSRP
@Mixin({BlockParasiteStain.class, BlockParasiteTrunk.class})
@MixinConfig.ConfigToggle(file = Tags.MODID, category = SourceDimConfig.DIR, defaultEnabled = false,
        name = SourceDimConfig.ENABLE_SOURCE_DIMENSION
)
public abstract class SlowSourceSpreadMixin {
    @Unique
    private static final double BLOCK_SPREAD_CHANCE = 0.1D;

    @WrapMethod(method = "updateTick")
    private void srpmixins_slowSourceSpread(World world, BlockPos pos, IBlockState state, Random rand, Operation<Void> original) {
        if (SourceDimAtmosphere.isSourceDimension(world) && rand.nextDouble() >= BLOCK_SPREAD_CHANCE)
            return; // don't run the block tick
        original.call(world, pos, state, rand);
    }
}
