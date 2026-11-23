package srpmixins.block;

import srpmixins.Tags;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import srpmixins.sourcedim.portal.SourcePortals;

import javax.annotation.Nullable;
import java.util.Random;

/**
 * The portal block in the center of a Big Ball. Entities touching it for a moment get moved to a portal ball
 * in the other dimension, see {@link SourcePortals}.
 */
public class BlockSourcePortal extends Block {

    public BlockSourcePortal() {
        super(Material.PORTAL);
        this.setRegistryName(Tags.MODID, "source_portal");
        this.setTranslationKey(Tags.MODID + ".source_portal");
        this.setBlockUnbreakable();
        this.setResistance(6000000.0F);
        this.setLightLevel(0.6F);
    }

    @Override
    public void onEntityCollision(World world, BlockPos pos, IBlockState state, Entity entity) {
        SourcePortals.onEntityInPortal(world, entity);
    }

    @Nullable @Override
    public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        return NULL_AABB;
    }

    @Override public boolean isOpaqueCube(IBlockState state) { return false; }
    @Override public boolean isFullCube(IBlockState state) { return false; }
    @Override public int quantityDropped(Random random) { return 0; }
    @Override public Item getItemDropped(IBlockState state, Random rand, int fortune) { return Items.AIR; }

    @Override
    public BlockFaceShape getBlockFaceShape(IBlockAccess world, IBlockState state, BlockPos pos, EnumFacing face) {
        return BlockFaceShape.UNDEFINED;
    }

    @Override @SideOnly(Side.CLIENT)
    public BlockRenderLayer getRenderLayer() {
        return BlockRenderLayer.TRANSLUCENT;
    }

    @Override @SideOnly(Side.CLIENT)
    public void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random rand) {
        if (rand.nextInt(100) == 0) {
            world.playSound(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, SoundEvents.BLOCK_PORTAL_AMBIENT,
                    SoundCategory.BLOCKS, 0.5F, rand.nextFloat() * 0.3F + 0.5F, false);
        }
        for (int i = 0; i < 2; i++) {
            world.spawnParticle(EnumParticleTypes.REDSTONE,
                    pos.getX() + rand.nextDouble(), pos.getY() + rand.nextDouble(), pos.getZ() + rand.nextDouble(),
                    0.4D, 0.0D, 0.05D);
        }
    }
}
