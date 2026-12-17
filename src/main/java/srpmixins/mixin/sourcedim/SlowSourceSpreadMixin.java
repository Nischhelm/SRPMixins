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
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.SourceDimConfig;
import srpmixins.sourcedim.SourceDimAtmosphere;

import java.util.Random;

/** Infested blocks spread a lot less in the source dimension, see {@link SourceDimAtmosphere#skipSpreadTick} */
@Mixin({BlockParasiteStain.class, BlockParasiteTrunk.class})
@MixinConfig.ConfigToggle(file = Tags.MODID, category = SourceDimConfig.DIR, defaultEnabled = false,
        name = SourceDimConfig.ENABLE_SOURCE_DIMENSION
)
public abstract class SlowSourceSpreadMixin {
    @WrapMethod(method = "updateTick")
    private void srpmixins_slowSourceSpread(World world, BlockPos pos, IBlockState state, Random rand, Operation<Void> original) {
        if (SourceDimAtmosphere.skipSpreadTick(world, rand))
            return; // don't run the block tick
        original.call(world, pos, state, rand);
    }
}
