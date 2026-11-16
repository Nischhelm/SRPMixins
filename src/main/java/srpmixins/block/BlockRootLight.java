package srpmixins.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import srpmixins.SRPMixins;

import javax.annotation.Nullable;
import java.util.Random;

/**
 * Invisible air that gives off light. Placed in the hollow around root organs, so they glow without any visible
 * light source. Behaves like air otherwise: no collision, can't be targeted, gets replaced when building, drops nothing.
 */
public class BlockRootLight extends Block {

    public BlockRootLight() {
        super(Material.AIR);
        this.setRegistryName(SRPMixins.MODID, "root_light");
        this.setTranslationKey(SRPMixins.MODID + ".root_light");
        this.setLightLevel(13.0F / 15.0F);
    }

    @Override public boolean isAir(IBlockState state, IBlockAccess world, BlockPos pos) { return true; }
    @Override public boolean isReplaceable(IBlockAccess world, BlockPos pos) { return true; }
    @Override public boolean canCollideCheck(IBlockState state, boolean hitIfLiquid) { return false; }
    @Override public boolean isOpaqueCube(IBlockState state) { return false; }
    @Override public boolean isFullCube(IBlockState state) { return false; }
    @Override public EnumBlockRenderType getRenderType(IBlockState state) { return EnumBlockRenderType.INVISIBLE; }
    @Override public int quantityDropped(Random random) { return 0; }
    @Override public Item getItemDropped(IBlockState state, Random rand, int fortune) { return Items.AIR; }

    @Nullable @Override
    public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        return NULL_AABB;
    }

    @Override
    public BlockFaceShape getBlockFaceShape(IBlockAccess world, IBlockState state, BlockPos pos, EnumFacing face) {
        return BlockFaceShape.UNDEFINED;
    }
}
