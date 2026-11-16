package srpmixins.sourcedim.ruins;

import com.dhanantry.scapeandrunparasites.init.SRPFluids;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import srpmixins.registry.ModBlocks;
import srpmixins.sourcedim.SourceBlocks;
import srpmixins.sourcedim.SourceWorldUtil;
import srpmixins.sourcedim.biomes.SourceBiomes;

import javax.annotation.Nullable;
import java.util.Random;

/**
 * Smaller world features of the source dimension, picked per biome (see {@link SourceBiomes.Settings}):
 * deadblood falls, ribcages, egg mounds and giant jaws.
 * <p>
 * Everything stays within 15 blocks of the middle of the 2x2 populated chunks, so nothing reaches into chunks that
 * aren't generated yet. Features only grow into air and soft blocks.
 */
public class SourceFeatures {

    /** Features stay this close (horizontally) to the middle of the populated chunks. */
    private static final int MAX_REACH = 15;

    public static void generate(World world, Random rand, BlockPos chunkCorner, SourceBiomes.Settings biome, int caveTopY) {
        BlockPos center = chunkCorner.add(16, 0, 16);
        for (int i = 0; i < biome.deadbloodFalls; i++) deadbloodFall(world, rand, center, caveTopY);
        if (rand.nextDouble() < biome.ribcageChance) ribcage(world, rand, center);
        if (rand.nextDouble() < biome.eggMoundChance) eggMound(world, rand, center);
        if (rand.nextDouble() < biome.giantJawChance) {
            //Too big for worldgen, gets built once its surroundings are loaded (see LargeFeatures).
            //Only the floor in the middle of the populated chunks is looked up here.
            BlockPos floor = findFloor(world, center.up(8 + rand.nextInt(world.getHeight() - 24)), 60);
            if (floor != null) LargeFeatures.addJaw(world, floor, rand.nextLong());
        }
    }

    // ---------------------------------------------------------------------------------------------------------------
    // Giant teeth
    // ---------------------------------------------------------------------------------------------------------------

    /** Height of a giant tooth per block of its depth, the average slope of its front edge. */
    private static final double TOOTH_SLOPE = 3.0D;

    /**
     * How much the tooth's sides curve inwards. 1 gives straight edges, higher values flare the base out and make the
     * upper part long and pointed, like a horn.
     */
    private static final double TOOTH_CONCAVITY = 1.8D;

    /** Number of teeth in a giant jaw, and the radius of the arc they stand on. */
    private static final int MIN_JAW_TEETH = 9;
    private static final int MAX_JAW_TEETH = 11;
    private static final double MIN_JAW_ARC_RADIUS = 20.0D;
    private static final double MAX_JAW_ARC_RADIUS = 26.0D;
    /** Distance between neighbouring teeth as a share of their width. Below 1 they overlap. */
    private static final double JAW_SPACING = 0.75D;

    /**
     * A row of giant teeth on an arc, like the lower jaw of something huge buried in the ground. Each tooth faces
     * the inside of the jaw, its tip leaning outwards. Neighbouring teeth overlap a bit.
     * Reaches about 35 blocks from its center, so it's built later (see {@link LargeFeatures}).
     */
    public static void giantJaw(World world, Random rand, BlockPos floor) {
        int teeth = MIN_JAW_TEETH + rand.nextInt(MAX_JAW_TEETH - MIN_JAW_TEETH + 1);
        double arcRadius = MIN_JAW_ARC_RADIUS + rand.nextDouble() * (MAX_JAW_ARC_RADIUS - MIN_JAW_ARC_RADIUS);
        double halfWidth = 4.0D + rand.nextDouble();
        double spacing = 2 * halfWidth * JAW_SPACING;
        double step = spacing / arcRadius;
        double facing = rand.nextDouble() * Math.PI * 2;
        //The arc's center lies behind the floor position, the middle tooth stands at the floor position
        double arcX = floor.getX() - Math.cos(facing) * arcRadius, arcZ = floor.getZ() - Math.sin(facing) * arcRadius;

        for (int i = 0; i < teeth; i++) {
            double angle = facing + (i - (teeth - 1) / 2.0D) * step;
            int x = (int) Math.round(arcX + Math.cos(angle) * arcRadius), z = (int) Math.round(arcZ + Math.sin(angle) * arcRadius);
            BlockPos base = findFloor(world, new BlockPos(x, floor.getY() + 8, z), 16);
            if (base == null) continue;
            double size = 0.9D + rand.nextDouble() * 0.2D;
            //Front faces the inside of the jaw, so the tips lean outwards
            giantTooth(world, base, (halfWidth + 1.0D) * size, halfWidth * size, angle + Math.PI);
        }
    }

    /**
     * A giant tooth is a hollow triangular shells: the footprint is a V (point at the front, the two arm ends at
     * the back like roots), and every point of it rises to the tip, which sits above the middle between the two arm ends.
     */
    private static void giantTooth(World world, BlockPos base, double depth, double halfWidth, double facing) {
        IBlockState bone = ModBlocks.BLEACHED_BONE.getDefaultState();
        int height = (int) Math.round(TOOTH_SLOPE * depth);
        double thickness = 1.2D;
        //Local coordinates: x from the front (-) to the back (+), z across. The tip stands above (depth/2, 0).
        double[] front = {-depth / 2, 0}, left = {depth / 2, -halfWidth}, right = {depth / 2, halfWidth}, tip = {depth / 2, 0};
        double cos = Math.cos(facing), sin = Math.sin(facing);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (double[] end : new double[][]{left, right}) {
            int samples = (int) (Math.hypot(end[0] - front[0], end[1] - front[1]) * 4) + 1;
            for (int i = 0; i <= samples; i++) {
                double gx = front[0] + (end[0] - front[0]) * i / samples, gz = front[1] + (end[1] - front[1]) * i / samples;
                for (int y = 0; y <= height; y++) {
                    double t = (double) y / height;
                    //The V point moves towards the tip as it rises, fast near the ground and slow near the top,
                    //so the sides curve inwards. The shell gets thinner the same way.
                    double remaining = Math.pow(1.0D - t, TOOTH_CONCAVITY);
                    double lx = tip[0] + (gx - tip[0]) * remaining, lz = tip[1] + (gz - tip[1]) * remaining;
                    double r = thickness * remaining + 0.45D;
                    double wx = base.getX() + 0.5D + lx * cos - lz * sin, wz = base.getZ() + 0.5D + lx * sin + lz * cos;
                    int minX = (int) Math.floor(wx - r), maxX = (int) Math.floor(wx + r);
                    int minZ = (int) Math.floor(wz - r), maxZ = (int) Math.floor(wz + r);
                    for (int bx = minX; bx <= maxX; bx++) for (int bz = minZ; bz <= maxZ; bz++) {
                        double dx = bx + 0.5D - wx, dz = bz + 0.5D - wz;
                        //Always at least the block the line passes through, so the thin tip stays whole
                        boolean onLine = bx == (int) Math.floor(wx) && bz == (int) Math.floor(wz);
                        if (dx * dx + dz * dz > r * r && !onLine) continue;
                        pos.setPos(bx, base.getY() + y, bz);
                        place(world, pos, bone);
                        //Reaches down to the ground on uneven floors
                        if (y == 0) {
                            BlockPos below = pos.down();
                            for (int d = 0; d < 6 && world.getBlockState(below).getBlock().isReplaceable(world, below); d++, below = below.down())
                                place(world, below, bone);
                        }
                    }
                }
            }
        }
    }

    // ---------------------------------------------------------------------------------------------------------------
    // Deadblood falls
    // ---------------------------------------------------------------------------------------------------------------

    /**
     * Deadblood leaking out of a cavern ceiling (solid on all sides, air below) or wall (solid above, below and on
     * three sides, open on one), like lavafalls in the nether.
     */
    private static void deadbloodFall(World world, Random rand, BlockPos center, int caveTopY) {
        BlockPos pos = center.add(rand.nextInt(25) - 12, 12 + rand.nextInt(Math.max(1, caveTopY - 12)), rand.nextInt(25) - 12);
        if (!isSolid(world, pos) || !isSolid(world, pos.up())) return;

        int openSides = 0;
        for (EnumFacing side : EnumFacing.HORIZONTALS) if (world.isAirBlock(pos.offset(side))) openSides++;
        boolean ceiling = openSides == 0 && world.isAirBlock(pos.down());
        boolean wall = openSides == 1 && isSolid(world, pos.down());
        if (!ceiling && !wall) return;

        IBlockState deadblood = SRPFluids.DEADBLOOD_FLUID.getBlock().getDefaultState();
        world.setBlockState(pos, deadblood, 2);
        //Like vanilla's lava and water falls: tick it once right away so it starts flowing
        world.immediateBlockTick(pos, deadblood, rand);
    }

    // ---------------------------------------------------------------------------------------------------------------
    // Ribcages
    // ---------------------------------------------------------------------------------------------------------------

    /**
     * The ribcage of something huge lying on the ground: a spine of bleached bone with pairs of ribs curving up
     * from it on both sides, bending inwards at the top without meeting.
     */
    private static void ribcage(World world, Random rand, BlockPos center) {
        BlockPos floor = findFloor(world, center.up(8 + rand.nextInt(world.getHeight() - 24)), 60);
        if (floor == null) return;
        IBlockState bone = ModBlocks.BLEACHED_BONE.getDefaultState();
        EnumFacing along = EnumFacing.HORIZONTALS[rand.nextInt(4)];
        EnumFacing side = along.rotateY();
        int length = 10 + rand.nextInt(9);
        double radius = 4.0D + rand.nextDouble() * 2.5D;

        for (int s = 0; s < length; s++) {
            BlockPos spineColumn = floor.offset(along, s - length / 2);
            BlockPos spine = findFloor(world, spineColumn.up(4), 8);
            if (spine == null) continue;
            place(world, spine, bone);
            //A rib pair every 3 blocks, smaller towards the ends
            if (s % 3 != 1) continue;
            double t = (double) s / (length - 1);
            double r = radius * (0.55D + 0.45D * Math.sin(t * Math.PI));
            for (int dir = -1; dir <= 1; dir += 2) {
                BlockPos previous = null;
                //From the spine out and up, curving back in at the top, the two ribs don't meet
                for (double a = 0.05D; a <= 2.6D; a += 0.06D) {
                    double out = Math.sin(a) * r * 0.7D * dir;
                    double up = (1.0D - Math.cos(a)) * r * 0.9D;
                    BlockPos pos = spine.offset(side, (int) Math.round(out)).up((int) Math.round(up));
                    connect(world, previous, pos, bone);
                    previous = pos;
                }
            }
        }
    }

    // ---------------------------------------------------------------------------------------------------------------
    // Egg mounds
    // ---------------------------------------------------------------------------------------------------------------

    /** A mound of flesh covered in sacs and cysts, with a small pool of deadblood in its top. */
    private static void eggMound(World world, Random rand, BlockPos center) {
        BlockPos floor = findFloor(world, center.up(8 + rand.nextInt(world.getHeight() - 24)), 60);
        if (floor == null) return;
        IBlockState deadblood = SRPFluids.DEADBLOOD_FLUID.getBlock().getDefaultState();
        int radius = 3 + rand.nextInt(3);

        for (int dx = -radius; dx <= radius; dx++) for (int dz = -radius; dz <= radius; dz++) {
            double d = Math.sqrt(dx * dx + dz * dz);
            if (d > radius + 0.3D) continue;
            int height = (int) Math.round(Math.sqrt(Math.max(0, radius * radius - d * d)) * 0.6D);
            BlockPos ground = findFloor(world, floor.add(dx, 3, dz), 8);
            if (ground == null) continue;
            for (int y = 0; y < height; y++) place(world, ground.up(y), SourceBlocks.FLESH);
            BlockPos top = ground.up(height);
            //Pool in the middle, eggs on the slopes
            if (d < 1.2D && height > 1) {
                world.setBlockState(top.down(), deadblood, 2);
            } else if (rand.nextDouble() < 0.55D) {
                place(world, top, SourceBlocks.randomCanister(rand, false));
            }
        }
    }

    // ---------------------------------------------------------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------------------------------------------------------

    private static boolean isSolid(World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        return state.isFullCube() && state.getMaterial().isSolid();
    }

    private static void place(World world, BlockPos pos, IBlockState state) {
        if (world.getBlockState(pos).getBlock().isReplaceable(world, pos)) world.setBlockState(pos, state, 2);
    }

    /** Free spot right above solid ground, searching down from pos (at most range blocks). */
    @Nullable
    private static BlockPos findFloor(World world, BlockPos pos, int range) {
        return SourceWorldUtil.findFloorBelow(world, pos.getX(), pos.getY(), pos.getZ(), Math.max(2, pos.getY() - range - 1));
    }

    /** Places the block at pos and fills the corner to the previous one if they only touch diagonally. */
    private static void connect(World world, @Nullable BlockPos previous, BlockPos pos, IBlockState state) {
        if (previous != null && !previous.equals(pos)) {
            int dx = pos.getX() - previous.getX(), dy = pos.getY() - previous.getY(), dz = pos.getZ() - previous.getZ();
            BlockPos corner = previous;
            if (dx != 0 && (dy != 0 || dz != 0)) {
                corner = corner.add(dx, 0, 0);
                place(world, corner, state);
            }
            if (dy != 0 && dz != 0) place(world, corner.add(0, dy, 0), state);
        }
        place(world, pos, state);
    }
}
