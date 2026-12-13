package srpmixins.mixin.sourcedim;

import com.dhanantry.scapeandrunparasites.block.BlockParasiteBush;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.block.BlockBush;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.SourceDimConfig;
import srpmixins.util.SupportsLatestSRP;
import srpmixins.sourcedim.SourceDimAtmosphere;

/** Eye bushes glow faintly in the source dimension, see {@link SourceDimAtmosphere#eyeBushLight()}. */
@SupportsLatestSRP
@Mixin(BlockParasiteBush.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = SourceDimConfig.DIR, defaultEnabled = false,
        name = SourceDimConfig.ENABLE_SOURCE_DIMENSION
)
public abstract class EyeBushGlowMixin extends BlockBush {
    protected EyeBushGlowMixin(Material material) {
        super(material);
    }

    @Override
    public int getLightValue(IBlockState state, IBlockAccess world, BlockPos pos) {
        if (state.getBlock() == this && state.getValue(BlockParasiteBush.VARIANT) == BlockParasiteBush.EnumType.EYE
                && SourceDimAtmosphere.eyeBushLight() > 0 && SourceDimAtmosphere.isSourceDimension(world))
            return SourceDimAtmosphere.eyeBushLight();
        return super.getLightValue(state, world, pos);
    }
}
