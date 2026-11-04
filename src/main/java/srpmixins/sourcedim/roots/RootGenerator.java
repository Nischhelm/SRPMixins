package srpmixins.sourcedim.roots;

import srpmixins.config.SRPMixinsConfigHandler;

import com.dhanantry.scapeandrunparasites.block.BlockParasiteBush;
import com.dhanantry.scapeandrunparasites.block.BlockParasiteRubble;
import com.dhanantry.scapeandrunparasites.block.BlockParasiteTrunk;
import com.dhanantry.scapeandrunparasites.init.SRPBlocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import srpmixins.registry.ModBlocks;
import srpmixins.sourcedim.SourceBlocks;
import srpmixins.sourcedim.SourceWorldUtil;
import srpmixins.sourcedim.portal.SourcePortalData;
import srpmixins.sourcedim.portal.SourcePortals;

import javax.annotation.Nullable;
import java.util.Random;

/**
 * Builds a root organ in the source dimension: a long fleshy spike hanging down from the cavern ceiling (the overworld
 * side), thick at the top and pointed at the bottom. SRP's node or colony core sits deep inside it, wrapped in hardened
 * rubble. A portal Big Ball on the cavern floor a bit away from it is the arrival point from the node's ball and the way back.
 */
public class RootGenerator {

    /** Look for the cavern ceiling from this y down. Just below the surface crust. */
    private static final int CEILING_SEARCH_TOP = 175;
    private static final int CEILING_SEARCH_BOTTOM = 24;

    /** If the column has no cavern, a chamber of this radius gets carved at {@link #CARVED_CHAMBER_Y}. */
    private static final int CARVED_CHAMBER_RADIUS = 14;
    private static final int CARVED_CHAMBER_Y = 100;

    /** Radius of the spike where it's thickest (right below the ceiling), for node and colony roots. */
    private static final double NODE_SPIKE_RADIUS = 4.0D;
    private static final double COLONY_SPIKE_RADIUS = 6.0D;

    /** The spike's tip never goes below this y, even if that makes it shorter than the minimum. */
    private static final int LOWEST_TIP_Y = 12;

    /** Free blocks between the spike's tip and the cavern floor. */
    private static final int GAP_ABOVE_FLOOR = 3;

    /** Where in the spike the core sits, as a share of its length counted from the tip. 0.7 is 70% up from the tip. */
    private static final double CORE_HEIGHT_SHARE = 0.7D;

    /** Extra radius of the swelling around the core, so it sits deep inside the spike. */
    private static final double CORE_SWELLING = 1.8D;

    /** The hollow around the spike is this many times as wide as the spike, plus {@link #HOLLOW_MARGIN} blocks. */
    private static final double HOLLOW_SCALE = 1.9D;
    private static final double HOLLOW_MARGIN = 4.0D;

    /** How much the hollow's outline bulges in and out (share of its radius). */
    private static final double HOLLOW_WOBBLE = 0.35D;

    /** Below the tip, the hollow widens by up to this many blocks towards the floor, which rises this many blocks towards the edge. */
    private static final double BOWL_EXTRA_RADIUS = 7.0D;
    private static final double BOWL_DEPTH = 4.0D;

    /** How far (horizontally) the portal ball is from the spike (min, max). */
    static int[] portalDistance() {
        return SourceWorldUtil.configRange(SRPMixinsConfigHandler.tweaks.sourcedim.roots.rootPortalBallDistance, 0, 50, 8);
    }

    public static class Result {
        public final BlockPos core;
        public final BlockPos portal;

        Result(BlockPos core, BlockPos portal) {
            this.core = core;
            this.portal = portal;
        }
    }

    public static Result generate(World world, int x, int z, boolean colony) {
        Random rand = new Random(new BlockPos(x, 0, z).toLong() ^ world.getSeed());
        double radius = colony ? COLONY_SPIKE_RADIUS : NODE_SPIKE_RADIUS;

        //Highest cavern air in this column, the block above is the ceiling
        int airTop = findAirTop(world, x, z);
        if (airTop < 0) {
            carveSphere(world, new BlockPos(x, CARVED_CHAMBER_Y, z), CARVED_CHAMBER_RADIUS);
            airTop = CARVED_CHAMBER_Y + CARVED_CHAMBER_RADIUS - 1;
        }
        int floorY = findFloorBelow(world, x, airTop, z);

        //The spike reaches down almost to the floor. In low caverns, the hollow around it digs the floor deeper.
        int[] spikeLength = SourceWorldUtil.configRange(SRPMixinsConfigHandler.tweaks.sourcedim.roots.rootSpikeLength, 4, 45, 0);
        int minLength = spikeLength[0], maxLength = spikeLength[1];
        int length = Math.min(maxLength, airTop - floorY - GAP_ABOVE_FLOOR);
        if (length < minLength) {
            int longest = airTop - LOWEST_TIP_Y;
            int target = Math.min(minLength, longest);
            floorY -= target - length;
            length = target;
        }

        BlockPos top = new BlockPos(x, airTop + 3, z);
        int tipY = airTop - length;
        int coreY = tipY + (int) Math.round(length * CORE_HEIGHT_SHARE);
        BlockPos core = new BlockPos(x, coreY, z);

        SpikeShape shape = new SpikeShape(rand, top, tipY, radius);
        carveHollow(world, rand, shape, airTop, Math.max(4, floorY));
        buildSpike(world, rand, shape);
        placeLights(world, shape);
        buildCoreChamber(world, core, radius);
        world.setBlockState(core, (colony ? SRPBlocks.ColonyHeart : SRPBlocks.BiomeHeart).getDefaultState(), 2);

        //A portal ball on the cavern floor nearby is the way back. Only if none fits, a portal floats over a pad of flesh.
        BlockPos portal = SourcePortals.growPortalBallNear(world, x, airTop, z, portalDistance()[0], portalDistance()[1]);
        if (portal == null) portal = buildPortalPad(world, rand, x, z, airTop);
        return new Result(core, portal);
    }

    private static int findAirTop(World world, int x, int z) {
        for (int y = CEILING_SEARCH_TOP; y > CEILING_SEARCH_BOTTOM; y--) {
            if (world.isAirBlock(new BlockPos(x, y, z)) && !world.isAirBlock(new BlockPos(x, y + 1, z))) return y;
        }
        return -1;
    }

    /** y of the lowest air block above the floor under the given y. */
    private static int findFloorBelow(World world, int x, int y, int z) {
        while (y > 2 && world.isAirBlock(new BlockPos(x, y - 1, z))) y--;
        return y;
    }

    /**
     * A wobbly spike of veinwood wrapped in flesh. Its radius shrinks from the ceiling down to a point at the tip,
     * with a bulge around the core. Bines hang off its sides.
     */
    private static void buildSpike(World world, Random rand, SpikeShape shape) {
        BlockPos top = shape.top;
        int tipY = shape.tipY;
        IBlockState trunk = SRPBlocks.ParasiteTrunk.getDefaultState().withProperty(BlockParasiteTrunk.VARIANT, BlockParasiteTrunk.EnumType.TREE);
        IBlockState fleshRubble = SRPBlocks.ParasiteRubble.getDefaultState().withProperty(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.FLESH);
        IBlockState bine = SRPBlocks.ParasiteBush.getDefaultState().withProperty(BlockParasiteBush.VARIANT, BlockParasiteBush.EnumType.BINE);
        int reach = (int) Math.ceil(shape.radius + CORE_SWELLING) + 4;

        for (int y = top.getY(); y >= tipY; y--) {
            double t = shape.t(y);
            double cx = shape.axisX(y), cz = shape.axisZ(y);
            double r = shape.radiusAt(y);

            for (int dx = -reach; dx <= reach; dx++) for (int dz = -reach; dz <= reach; dz++) {
                double px = top.getX() + dx + 0.5D - cx, pz = top.getZ() + dz + 0.5D - cz;
                double dist = Math.sqrt(px * px + pz * pz);
                if (dist > r + 0.4D) continue;
                BlockPos pos = new BlockPos(top.getX() + dx, y, top.getZ() + dz);
                IBlockState state;
                if (dist <= r - 1.2D) state = trunk;
                else if (dist <= r - 0.4D) state = fleshRubble;
                else if (rand.nextDouble() < 0.75D) state = SourceBlocks.FLESH;
                else continue;
                world.setBlockState(pos, state, 2);
            }

            //Bines on the outside, more towards the bottom
            if (rand.nextDouble() < 0.3D * t) {
                double angle = rand.nextDouble() * Math.PI * 2;
                BlockPos pos = new BlockPos(cx + Math.cos(angle) * (r + 1.0D), y - 1, cz + Math.sin(angle) * (r + 1.0D));
                int bineLength = 2 + rand.nextInt(4);
                for (int l = 0; l < bineLength && world.isAirBlock(pos); l++, pos = pos.down()) world.setBlockState(pos, bine, 2);
            }
        }
    }

    /**
     * The spike's form: a sway along its length and a radius that shrinks from the ceiling to a point at the tip,
     * swollen around the core. Shared by the spike and the hollow carved around it.
     */
    private static class SpikeShape {
        final BlockPos top;
        final int tipY;
        final double radius;
        final double phaseX, phaseZ;

        SpikeShape(Random rand, BlockPos top, int tipY, double radius) {
            this.top = top;
            this.tipY = tipY;
            this.radius = radius;
            this.phaseX = rand.nextDouble() * Math.PI * 2;
            this.phaseZ = rand.nextDouble() * Math.PI * 2;
        }

        /** 0 at the top, 1 at the tip, more than 1 below the tip. */
        double t(int y) {
            return (double) (this.top.getY() - y) / Math.max(1, this.top.getY() - this.tipY);
        }

        double axisX(int y) {
            double t = Math.min(1.0D, this.t(y));
            return this.top.getX() + 0.5D + Math.sin(t * 5.0D + this.phaseX) * Math.sin(t * Math.PI) * 2.0D;
        }

        double axisZ(int y) {
            double t = Math.min(1.0D, this.t(y));
            return this.top.getZ() + 0.5D + Math.cos(t * 4.0D + this.phaseZ) * Math.sin(t * Math.PI) * 2.0D;
        }

        /** Thick where it grows out of the ceiling, pointed at the tip, swollen around the core. */
        double radiusAt(int y) {
            double t = Math.min(1.0D, this.t(y));
            return this.radius * Math.pow(1.0D - t, 0.6D) + 0.4D
                    + Math.max(0.0D, 2.0D - (this.top.getY() - y) * 0.4D)
                    + CORE_SWELLING * Math.exp(-Math.pow((t - (1.0D - CORE_HEIGHT_SHARE)) * 6.0D, 2));
        }
    }

    /**
     * Carves an irregular hollow around the spike that follows its form, just bigger: wider at the top, narrower
     * towards the tip, with a bowl below the tip. The outline is bent by a few waves that twist along the height,
     * so it doesn't come out as a clean cylinder.
     */
    private static void carveHollow(World world, Random rand, SpikeShape shape, int airTop, int floorY) {
        double p1 = rand.nextDouble() * Math.PI * 2, p2 = rand.nextDouble() * Math.PI * 2, p3 = rand.nextDouble() * Math.PI * 2;
        double tipRadius = shape.radiusAt(shape.tipY) * HOLLOW_SCALE + HOLLOW_MARGIN;
        int reach = (int) Math.ceil(((shape.radius + CORE_SWELLING + 2.4D) * HOLLOW_SCALE + HOLLOW_MARGIN + BOWL_EXTRA_RADIUS) * (1.0D + HOLLOW_WOBBLE)) + 3;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int y = airTop; y >= floorY; y--) {
            double cx = shape.axisX(y), cz = shape.axisZ(y);
            double base;
            double minEdgeFloor = 0.0D;
            if (y >= shape.tipY) {
                base = shape.radiusAt(y) * HOLLOW_SCALE + HOLLOW_MARGIN;
            } else {
                //Below the tip: a bowl that widens towards the floor
                double below = (double) (shape.tipY - y) / Math.max(1, shape.tipY - floorY);
                base = tipRadius + BOWL_EXTRA_RADIUS * below;
                minEdgeFloor = 1.0D; //Bowl rises towards its edge, see below
            }

            for (int dx = -reach; dx <= reach; dx++) for (int dz = -reach; dz <= reach; dz++) {
                double px = shape.top.getX() + dx + 0.5D - cx, pz = shape.top.getZ() + dz + 0.5D - cz;
                double dist = Math.sqrt(px * px + pz * pz);
                double angle = Math.atan2(pz, px);
                double wobble = 1.0D + HOLLOW_WOBBLE * (0.55D * Math.sin(2 * angle + p1 + y * 0.17D)
                        + 0.3D * Math.sin(3 * angle + p2 - y * 0.11D) + 0.15D * Math.sin(5 * angle + p3 + y * 0.29D));
                double edge = base * wobble + (rand.nextDouble() - 0.5D);
                if (dist > edge) continue;
                //Bowl bottom: the floor rises towards the edge of the hollow
                if (minEdgeFloor > 0 && y < floorY + BOWL_DEPTH * (dist / Math.max(1.0D, edge)) * (dist / Math.max(1.0D, edge))) continue;
                clear(world, pos.setPos(shape.top.getX() + dx, y, shape.top.getZ() + dz));
            }
        }
    }

    /** Rings of invisible light blocks every this many blocks of height, around the spike. */
    private static final int LIGHT_SPACING = 5;
    private static final int LIGHTS_PER_RING = 3;
    /** How far out from the spike's surface the lights sit. */
    private static final double LIGHT_DISTANCE = 1.5D;

    /** Makes the spike glow: rings of invisible light in the hollow around it, each ring turned a bit against the last. */
    private static void placeLights(World world, SpikeShape shape) {
        IBlockState light = ModBlocks.ROOT_LIGHT.getDefaultState();
        int ring = 0;
        for (int y = shape.top.getY() - 4; y >= shape.tipY; y -= LIGHT_SPACING, ring++) {
            double r = shape.radiusAt(y) + LIGHT_DISTANCE;
            for (int i = 0; i < LIGHTS_PER_RING; i++) {
                double angle = (i + ring * 0.5D) * Math.PI * 2 / LIGHTS_PER_RING;
                BlockPos pos = new BlockPos(shape.axisX(y) + Math.cos(angle) * r, y, shape.axisZ(y) + Math.sin(angle) * r);
                if (world.getBlockState(pos).getMaterial() == Material.AIR) world.setBlockState(pos, light, 2);
            }
        }
    }

    /** Hardened rubble around the core, so digging to it takes a while. */
    private static void buildCoreChamber(World world, BlockPos core, double radius) {
        IBlockState dense = SRPBlocks.ParasiteRubbleDense.getDefaultState();
        double shell = Math.max(1.6D, radius - 0.5D);
        int r = (int) Math.ceil(shell);
        for (int dx = -r; dx <= r; dx++) for (int dy = -r; dy <= r; dy++) for (int dz = -r; dz <= r; dz++) {
            if (dx * dx + dy * dy + dz * dz <= shell * shell) world.setBlockState(core.add(dx, dy, dz), dense, 2);
        }
    }

    /**
     * A pad of flesh on the cavern floor (as far from the spike as the portal ball would be), with the portal floating one
     * block above it. Tries a few directions to find open floor, otherwise puts it right below the spike.
     * @return the portal position
     */
    private static BlockPos buildPortalPad(World world, Random rand, int spikeX, int spikeZ, int airTop) {
        double startAngle = rand.nextDouble() * Math.PI * 2;
        BlockPos floor = null;
        for (int i = 0; i < 8 && floor == null; i++) {
            double angle = startAngle + i * Math.PI / 4;
            int x = spikeX + (int) Math.round(Math.cos(angle) * portalDistance()[0]);
            int z = spikeZ + (int) Math.round(Math.sin(angle) * portalDistance()[0]);
            floor = findOpenFloor(world, x, z, airTop);
        }
        if (floor == null) floor = new BlockPos(spikeX + 6, findFloorBelow(world, spikeX + 6, airTop, spikeZ), spikeZ);

        for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
            if (dx * dx + dz * dz > 10) continue;
            world.setBlockState(floor.add(dx, -1, dz), dx * dx + dz * dz <= 2 ? SourceBlocks.FLESH : SourceBlocks.MUD, 2);
            //Room to stand
            for (int dy = 0; dy <= 2; dy++) world.setBlockToAir(floor.add(dx, dy, dz));
        }

        BlockPos portal = floor.up();
        world.setBlockState(portal, ModBlocks.SOURCE_PORTAL.getDefaultState(), 2);
        SourcePortalData.get(world).add(portal);
        return portal;
    }

    /** A floor below the given y in this column with at least 3 blocks of air above it, in the same cavern. */
    @Nullable
    private static BlockPos findOpenFloor(World world, int x, int z, int fromY) {
        int y = fromY;
        //Find air first (the column could start inside a wall)
        while (y > 4 && !world.isAirBlock(new BlockPos(x, y, z))) y--;
        if (y <= 4) return null;
        int floorY = findFloorBelow(world, x, y, z);
        if (floorY <= 4) return null;
        for (int dy = 0; dy < 3; dy++) if (!world.isAirBlock(new BlockPos(x, floorY + dy, z))) return null;
        return new BlockPos(x, floorY, z);
    }

    private static void carveSphere(World world, BlockPos center, int radius) {
        for (int dx = -radius; dx <= radius; dx++) for (int dy = -radius; dy <= radius; dy++) for (int dz = -radius; dz <= radius; dz++) {
            if (dx * dx + dy * dy + dz * dz > radius * radius) continue;
            clear(world, center.add(dx, dy, dz));
        }
    }

    private static void clear(World world, BlockPos pos) {
        if (world.getBlockState(pos).getBlockHardness(world, pos) >= 0) world.setBlockState(pos, Blocks.AIR.getDefaultState(), 2);
    }
}
