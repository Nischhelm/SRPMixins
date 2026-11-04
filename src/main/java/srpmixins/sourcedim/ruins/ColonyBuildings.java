package srpmixins.sourcedim.ruins;

import srpmixins.config.SRPMixinsConfigHandler;

import com.dhanantry.scapeandrunparasites.block.BlockBase;
import com.dhanantry.scapeandrunparasites.world.gen.feature.WorldGenParasiteColonyB1;
import com.dhanantry.scapeandrunparasites.world.gen.feature.WorldGenParasiteColonyB2;
import com.dhanantry.scapeandrunparasites.world.gen.feature.WorldGenParasiteColonyB3;
import com.dhanantry.scapeandrunparasites.world.gen.feature.WorldGenParasiteColonyBS1;
import com.dhanantry.scapeandrunparasites.world.gen.feature.WorldGenParasiteColonyBase;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import srpmixins.util.ColonyCoreProtection;
import srpmixins.sourcedim.SourceBlocks;
import srpmixins.sourcedim.SourceWorldUtil;

import javax.annotation.Nullable;
import java.util.Random;

/**
 * SRP's colony buildings with their flesh pillars, as decoration in the source dimension.
 * In the overworld, colonies grow these over time. Here there are no real colonies, they just stand around.
 * The buildings are only decoration blocks, nothing in them depends on a real colony.
 * <p>
 * Built the way SRP does it: the pillar clears the area around it level by level (everything that isn't an SRP block),
 * grows up from the floor, and the building gets generated at the pillar's base, growing up around it.
 * Without the clearing, plants and the like leave gaps in the walls, which SRP's floor filling doesn't expect.
 */
public class ColonyBuildings {

    /** Chance for a small building (short pillar) instead of a big one. */
    private static final double SMALL_CHANCE = 0.4D;

    /** Pillar heights like in SRP's colonies: big buildings stand on 23 blocks, small ones on 13. */
    private static final int BIG_PILLAR = 23;
    private static final int SMALL_PILLAR = 13;

    /** The pillar clears this many blocks around it on every level, like SRP's colony pillars. */
    private static final int CLEAR_RANGE = 10;

    /** Chance for a building to try a cavern floor instead of the surface. Caverns need enough room above. */
    private static final double CAVERN_CHANCE = 0.35D;

    private static final int FLOOR_TRIES = 6;

    /**
     * @param chunkCorner corner of the chunk being populated. The pillar stands in the middle of the 2x2 populated chunks,
     *                    so the building and the cleared area (up to about 12 blocks to each side) stay inside them.
     * @param surfaceMinY lowest y that counts as surface
     */
    public static void generate(World world, Random rand, BlockPos chunkCorner, int surfaceMinY, double chanceMultiplier) {
        if (rand.nextDouble() >= SRPMixinsConfigHandler.tweaks.sourcedim.structures.colonyBuildingChance * chanceMultiplier) return;
        boolean small = rand.nextDouble() < SMALL_CHANCE;
        int pillar = small ? SMALL_PILLAR : BIG_PILLAR;
        boolean cavern = rand.nextDouble() < CAVERN_CHANCE;

        for (int i = 0; i < FLOOR_TRIES; i++) {
            int x = chunkCorner.getX() + 14 + rand.nextInt(5);
            int z = chunkCorner.getZ() + 14 + rand.nextInt(5);
            BlockPos floor = cavern ? findCavernFloor(world, rand, x, z, pillar, surfaceMinY) : findSurface(world, x, z, surfaceMinY);
            if (floor == null) continue;

            clearAround(world, floor, pillar);
            buildPillar(world, floor, pillar);
            WorldGenParasiteColonyBase building = small ? new WorldGenParasiteColonyBS1(false, 2) : pickBig(rand);
            building.generate(world, rand, floor);
            return;
        }
    }

    private static WorldGenParasiteColonyBase pickBig(Random rand) {
        switch (rand.nextInt(3)) {
            case 0: return new WorldGenParasiteColonyB1(false, 2);
            case 1: return new WorldGenParasiteColonyB2(false, 2);
            default: return new WorldGenParasiteColonyB3(false, 2);
        }
    }

    /** A column of flesh like SRP's colony pillars, from the floor up. */
    private static void buildPillar(World world, BlockPos floor, int height) {
        for (int i = 0; i < height; i++) world.setBlockState(floor.up(i), SourceBlocks.FLESH, 2);
    }

    /**
     * Clears everything around the pillar that isn't an SRP block, on every level of it, like SRP's colony pillars do.
     * Leaves cores and portals alone.
     */
    private static void clearAround(World world, BlockPos floor, int height) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        IBlockState air = Blocks.AIR.getDefaultState();
        for (int dy = 0; dy < height; dy++)
            for (int dx = -CLEAR_RANGE; dx <= CLEAR_RANGE; dx++) for (int dz = -CLEAR_RANGE; dz <= CLEAR_RANGE; dz++) {
                pos.setPos(floor.getX() + dx, floor.getY() + dy, floor.getZ() + dz);
                IBlockState state = world.getBlockState(pos);
                if (state.getMaterial() == Material.AIR || state.getBlock() instanceof BlockBase) continue;
                float hardness = state.getBlockHardness(world, pos);
                if (hardness < 0 || hardness > 7 || ColonyCoreProtection.isProtected(world, pos)) continue;
                world.setBlockState(pos, air, 2);
            }
    }

    @Nullable
    private static BlockPos findSurface(World world, int x, int z, int surfaceMinY) {
        for (int y = world.getHeight() - 2; y > surfaceMinY; y--) {
            BlockPos pos = new BlockPos(x, y, z);
            boolean free = world.getBlockState(pos).getBlock().isReplaceable(world, pos); //Air, bushes, bines
            if (free && world.getBlockState(pos.down()).isTopSolid()) return pos;
            if (!free) return null; //Top is something else, like a tree
        }
        return null;
    }

    /** A cavern floor below the surface with room for the pillar and the building above it. */
    @Nullable
    private static BlockPos findCavernFloor(World world, Random rand, int x, int z, int pillar, int maxY) {
        BlockPos floor = SourceWorldUtil.findFloorBelow(world, x, 8 + rand.nextInt(Math.max(1, maxY - 8)), z, 4);
        if (floor == null) return null;
        for (int dy = 0; dy < pillar; dy++)
            if (!world.isAirBlock(floor.up(dy))) return null;
        return floor;
    }
}
