package srpmixins.mixin.sourcedim;

import com.dhanantry.scapeandrunparasites.block.BlockParasiteStain;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.SourceDimConfig;
import srpmixins.sourcedim.SourceDimAtmosphere;
import srpmixins.util.SRPVersions;

import java.util.Random;

/** {@link SlowSourceSpreadMixin} for stain blocks, which inherit updateTick from BlockParasiteSpreading (SRP 1.10+) before SRP 1.10.10 */
@SRPVersions(since = "1.10.0", until = "1.10.10")
@Pseudo
@Mixin(targets = "com.dhanantry.scapeandrunparasites.block.BlockParasiteSpreading")
@MixinConfig.ConfigToggle(file = Tags.MODID, category = SourceDimConfig.DIR, defaultEnabled = false,
        name = SourceDimConfig.ENABLE_SOURCE_DIMENSION
)
public abstract class SlowSourceSpreadMixin_Stain {
    @WrapMethod(method = {"updateTick", "func_180650_b"}, remap = false)
    private void srpmixins_slowSourceStainSpread(World world, BlockPos pos, IBlockState state, Random rand, Operation<Void> original) {
        if ((Object) this instanceof BlockParasiteStain && SourceDimAtmosphere.skipSpreadTick(world, rand))
            return; // don't run the block tick
        original.call(world, pos, state, rand);
    }
}
