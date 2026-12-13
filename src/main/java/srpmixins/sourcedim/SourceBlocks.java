package srpmixins.sourcedim;

import com.dhanantry.scapeandrunparasites.block.BlockParasiteCanister;
import com.dhanantry.scapeandrunparasites.block.BlockParasiteRubble;
import com.dhanantry.scapeandrunparasites.block.BlockParasiteRubbleDense;
import com.dhanantry.scapeandrunparasites.block.BlockParasiteStain;
import com.dhanantry.scapeandrunparasites.init.SRPBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;

import java.util.Random;

/**
 * SRP block states the source dimension builds with. Only used during world generation and later, so SRP's blocks
 * exist by the time this class loads.
 */
public class SourceBlocks {
    public static final IBlockState STAIN = SRPBlocks.ParasiteStain.getDefaultState();
    public static final IBlockState FLESH = STAIN.withProperty(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FLESH);
    public static final IBlockState MUD = STAIN.withProperty(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.MUD);
    public static final IBlockState BONE_RUBBLE = SRPBlocks.ParasiteRubble.getDefaultState().withProperty(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.BONE);
    public static final IBlockState COLONY_STONE = SRPBlocks.ParasiteRubbleDense.getDefaultState().withProperty(BlockParasiteRubbleDense.VARIANT, BlockParasiteRubbleDense.EnumType.COLONY);

    /** Rubble slabs. Read via reflection, their field type changed in SRP 1.10+ */
    public static final Block RUBBLE_SLAB_HALF = srpBlock("ParasiteRubbleSlabHalf");
    public static final Block RUBBLE_SLAB_DOUBLE = srpBlock("ParasiteRubbleSlabDouble");

    private static Block srpBlock(String field) {
        try {
            return (Block) SRPBlocks.class.getField(field).get(null);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("SRPMixins: could not find SRP block " + field, e);
        }
    }

    /** Canisters for floors. No "Sac of Flesh" (BAG), it looks bad. */
    private static final BlockParasiteCanister.EnumType[] FLOOR_CANISTERS = {BlockParasiteCanister.EnumType.SAC, BlockParasiteCanister.EnumType.CYST, BlockParasiteCanister.EnumType.LUMP};
    /** Canisters for ceilings. Cysts fall off ceilings. */
    private static final BlockParasiteCanister.EnumType[] CEILING_CANISTERS = {BlockParasiteCanister.EnumType.SAC, BlockParasiteCanister.EnumType.LUMP};

    public static IBlockState randomCanister(Random rand, boolean ceiling) {
        BlockParasiteCanister.EnumType[] types = ceiling ? CEILING_CANISTERS : FLOOR_CANISTERS;
        return SRPBlocks.ParasiteCanister.getDefaultState().withProperty(BlockParasiteCanister.VARIANT, types[rand.nextInt(types.length)]);
    }
}
