package srpmixins.util;

import com.dhanantry.scapeandrunparasites.init.SRPBlocks;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import srpmixins.registry.ModBlocks;

public class ColonyCoreProtection {
    /** Node/colony cores and source portals must not be overwritten by colony buildings. */
    public static boolean isProtected(World world, BlockPos pos) {
        Block block = world.getBlockState(pos).getBlock();
        return block == SRPBlocks.BiomeHeart || block == SRPBlocks.ColonyHeart || block == ModBlocks.SOURCE_PORTAL;
    }
}
