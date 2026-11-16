package srpmixins.block;

import com.dhanantry.scapeandrunparasites.block.IMetaName;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import srpmixins.SRPMixins;

import java.util.Random;

/**
 * White bone of the eaten world's creatures, used for the ribcages in the bone fields. Looks like a bone block.
 * Implements SRP's IMetaName marker, which SRP's infestation skips (like it does for its own variant blocks),
 * so it doesn't slowly turn into Hivestone like real bone blocks would.
 */
public class BlockBleachedBone extends Block implements IMetaName {

    public BlockBleachedBone() {
        super(Material.ROCK, MapColor.SAND);
        this.setRegistryName(SRPMixins.MODID, "bleached_bone");
        this.setTranslationKey(SRPMixins.MODID + ".bleached_bone");
        this.setHardness(2.0F);
        this.setSoundType(SoundType.STONE);
    }

    @Override
    public Item getItemDropped(IBlockState state, Random rand, int fortune) {
        return Items.BONE;
    }

    @Override
    public int quantityDropped(Random random) {
        return 1 + random.nextInt(2);
    }

    //IMetaName only marks the block, there's no item or variants
    @Override public ItemBlock getItemBlock() { return null; }
    @Override public Enum[] getVariants() { return new Enum[0]; }
}
