package srpmixins.sourcedim.portal;

import srpmixins.config.ConfigHandler;

import com.dhanantry.scapeandrunparasites.block.BlockParasiteTrunk;
import com.dhanantry.scapeandrunparasites.init.SRPBiomes;
import com.dhanantry.scapeandrunparasites.util.ParasiteEventEntity;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigWorld;
import com.dhanantry.scapeandrunparasites.world.biome.BiomeParasite;
import com.dhanantry.scapeandrunparasites.init.SRPBlocks;
import com.dhanantry.scapeandrunparasites.init.SRPFluids;
import com.dhanantry.scapeandrunparasites.world.gen.feature.WorldGenParasiteBigBall;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.SoundEvents;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.play.server.SPacketSoundEffect;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import srpmixins.registry.ModBlocks;
import srpmixins.sourcedim.SRPWorldProvider;
import srpmixins.sourcedim.SourceWorldUtil;
import srpmixins.sourcedim.roots.SourceRoots;

import javax.annotation.Nullable;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

/**
 * Big Balls as portals between the overworld and the source dimension.
 * <p>
 * Every Big Ball that generates (see {@link srpmixins.mixin.sourcedim.BigBallPortalMixin}) gets closed off completely,
 * its hollow inside filled with deadblood and a portal block put in its center.
 * Touching the portal for a moment moves you to the closest portal ball at the same x/z in the other dimension.
 * If there's none close enough, a new Big Ball grows there. Outside the source dimension, a new ball also turns
 * the chunks around it into parasite biome.
 */
public class SourcePortals {

    // Positions inside the "ballbig" structure (13x21x13), relative to its corner

    /** Center of the hollow inside, where the portal block goes. */
    private static final BlockPos BALL_CENTER = new BlockPos(6, 14, 6);
    /** The structure has a small hole at the top. The outer block closes the ball off, the inner one becomes a light. */
    private static final BlockPos BALL_HOLE_OUTER = new BlockPos(6, 20, 6);
    private static final BlockPos BALL_HOLE_INNER = new BlockPos(6, 19, 6);
    /** Arrivals get put here, next to the portal (not touching it), in the deadblood. */
    private static final BlockPos ARRIVAL_OFFSET = new BlockPos(2, -1, 0);
    private static final BlockPos BALL_SIZE = new BlockPos(13, 21, 13);

    /** How far from a portal the arrival spot can be, for portals without room right next to them. */
    private static final int ARRIVAL_SEARCH_RADIUS = 6;

    /** How far (horizontally) an existing portal ball can be from the destination to get used instead of a new one. */
    private static final double SEARCH_RADIUS = 96.0D;

    /** New portal balls outside the source dimension turn a blob of about this radius (in blocks) around them into parasite biome. */
    private static final int INFESTED_BIOME_RADIUS = 24;

    /**
     * How much the blob's radius bulges out and dents in, as a share of {@link #INFESTED_BIOME_RADIUS}.
     * 0 gives a perfect circle, 0.25 lets it go roughly between 75% and 125% of the radius.
     */
    private static final double INFESTED_BIOME_SHAPE_VARIATION = 0.25D;

    /** Random blocks added to or removed from the blob's edge per column, for a ragged outline. */
    private static final int INFESTED_BIOME_EDGE_JITTER = 2;

    /** The ground within this many blocks of a new portal ball (outside the source dimension) becomes stain. */
    private static final int STAIN_SEED_RADIUS = 3;

    /** How many spots a new portal ball tries before it clears space for itself. */
    private static final int CREATE_TRIES = 24;

    /** How far from the destination those spots can be, horizontally. */
    private static final int CREATE_SPREAD = 24;

    /** In the source dimension, new portal balls go on a floor at about the height you left from, kept within these. */
    private static final int SOURCE_MIN_Y = 24;
    private static final int SOURCE_MAX_Y = 150;

    private static final String NBT_TICKS = "srpmixinsSourcePortalTicks";
    private static final String NBT_LAST = "srpmixinsSourcePortalLast";

    // ---------------------------------------------------------------------------------------------------------------
    // Turning Big Balls into portals
    // ---------------------------------------------------------------------------------------------------------------

    /**
     * Turns a freshly generated Big Ball into a portal: closes the top hole, fills the inside with deadblood,
     * puts the portal block in the center and remembers its position.
     *
     * @param structureCorner the corner the "ballbig" structure got placed at
     */
    public static void makePortalBall(World world, BlockPos structureCorner) {
        if (world.isRemote) return;
        BlockPos center = structureCorner.add(BALL_CENTER);
        //Big Balls that couldn't place their structure (missing template) or got cut by something else are skipped
        if (world.isOutsideBuildHeight(center) || !world.isAirBlock(center)) return;
        Set<BlockPos> inside = findInside(world, structureCorner);
        if (inside == null) return;

        IBlockState shell = SRPBlocks.ParasiteTrunk.getDefaultState().withProperty(BlockParasiteTrunk.VARIANT, BlockParasiteTrunk.EnumType.BALL);
        world.setBlockState(structureCorner.add(BALL_HOLE_OUTER), shell, 2);
        world.setBlockState(structureCorner.add(BALL_HOLE_INNER), shell, 2);

        IBlockState deadblood = SRPFluids.DEADBLOOD_FLUID.getBlock().getDefaultState();
        for (BlockPos pos : inside) {
            world.setBlockState(pos, deadblood, 2);
        }

        //Invisible light right above the inside, lights up the deadblood from the top.
        //Only after filling: the light counts as air, the filling would replace it otherwise.
        world.setBlockState(structureCorner.add(BALL_HOLE_INNER), ModBlocks.ROOT_LIGHT.getDefaultState(), 2);

        world.setBlockState(center, ModBlocks.SOURCE_PORTAL.getDefaultState(), 2);
        SourcePortalData.get(world).add(center);
    }

    /**
     * All air blocks connected to the center of the ball. The top hole counts as closed and blocks outside the world
     * count as walls, so balls cut off by the world height still work.
     * @return null if the inside is open somewhere, so it reaches the edge of the structure's area
     */
    @Nullable
    private static Set<BlockPos> findInside(World world, BlockPos corner) {
        BlockPos holeOuter = corner.add(BALL_HOLE_OUTER), holeInner = corner.add(BALL_HOLE_INNER);
        Set<BlockPos> inside = new HashSet<>();
        Deque<BlockPos> todo = new ArrayDeque<>();
        BlockPos start = corner.add(BALL_CENTER);
        inside.add(start);
        todo.add(start);

        while (!todo.isEmpty()) {
            BlockPos pos = todo.poll();
            for (BlockPos next : new BlockPos[]{pos.up(), pos.down(), pos.north(), pos.south(), pos.east(), pos.west()}) {
                if (inside.contains(next) || world.isOutsideBuildHeight(next) || next.equals(holeOuter) || next.equals(holeInner) || !world.isAirBlock(next)) continue;
                int rx = next.getX() - corner.getX(), ry = next.getY() - corner.getY(), rz = next.getZ() - corner.getZ();
                if (rx <= 0 || ry <= 0 || rz <= 0 || rx >= BALL_SIZE.getX() - 1 || ry >= BALL_SIZE.getY() - 1 || rz >= BALL_SIZE.getZ() - 1) return null;
                inside.add(next);
                todo.add(next);
            }
        }
        return inside;
    }

    // ---------------------------------------------------------------------------------------------------------------
    // Using the portal
    // ---------------------------------------------------------------------------------------------------------------

    /**
     * Called every tick an entity touches a portal block. Counts how long it has been touching it and teleports it
     * once that's long enough. Like nether portals, after a teleport the entity has to leave the portal before it
     * can be used again.
     */
    public static void onEntityInPortal(World world, Entity entity) {
        if (world.isRemote || !(entity instanceof EntityLivingBase)) return;
        if (entity.isRiding() || entity.isBeingRidden() || !entity.isNonBoss()) return;
        if (!(entity instanceof EntityPlayer) && !ConfigHandler.tweaks.sourcedim.portals.mobsCanUsePortals) return;

        if (entity.timeUntilPortal > 0) {
            entity.timeUntilPortal = entity.getPortalCooldown();
            return;
        }

        NBTTagCompound data = entity.getEntityData();
        long now = world.getTotalWorldTime();
        long last = data.getLong(NBT_LAST);
        if (last == now) return;
        int ticks = last == now - 1 ? data.getInteger(NBT_TICKS) + 1 : 1;
        data.setLong(NBT_LAST, now);
        data.setInteger(NBT_TICKS, ticks);

        //Only the player in the portal hears it, like nether portals. The travel sound gets played by changeDimension.
        if (ticks == 1 && entity instanceof EntityPlayerMP) {
            ((EntityPlayerMP) entity).connection.sendPacket(new SPacketSoundEffect(SoundEvents.BLOCK_PORTAL_TRIGGER, SoundCategory.BLOCKS,
                    entity.posX, entity.posY, entity.posZ, 1.0F, world.rand.nextFloat() * 0.3F + 0.6F));
        }

        //Same as nether portals: 80 ticks for players (1 in creative), mobs go right away
        if (ticks < entity.getMaxInPortalTime()) return;

        data.removeTag(NBT_TICKS);
        data.removeTag(NBT_LAST);
        entity.timeUntilPortal = entity.getPortalCooldown();
        int target = SRPWorldProvider.isSourceDimension(world) ? 0 : SRPWorldProvider.DIMENSION_ID;
        entity.changeDimension(target, new SourceTeleporter());
    }

    /**
     * Where an entity arriving through a portal at x/y/z gets put. Finds or grows the portal ball for it.
     * In the source dimension, roots close by grow first, so trips from a node's portal arrive at its root.
     */
    public static BlockPos getArrivalPosition(WorldServer world, double x, double y, double z) {
        if (SRPWorldProvider.isSourceDimension(world)) SourceRoots.growRootsNear(world, x, z);
        BlockPos portal = findOrCreatePortal(world, x, y, z);
        return findFreeSpotNear(world, portal);
    }

    /**
     * A spot next to the portal (not touching it) with two blocks of room, preferring the usual one inside a ball.
     * Portals in node structures or root pads are surrounded differently, so this looks around for room.
     */
    private static BlockPos findFreeSpotNear(World world, BlockPos portal) {
        BlockPos preferred = portal.add(ARRIVAL_OFFSET);
        if (hasRoom(world, preferred)) return preferred;
        BlockPos fallback = null;
        for (int r = 2; r <= ARRIVAL_SEARCH_RADIUS; r++)
            for (int dy = -2; dy <= 3; dy++)
                for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                    BlockPos pos = portal.add(dx, dy, dz);
                    if (!hasRoom(world, pos)) continue;
                    if (world.getBlockState(pos.down()).isTopSolid()) return pos;
                    if (fallback == null) fallback = pos;
                }
        return fallback != null ? fallback : preferred;
    }

    /** Two blocks an entity can be in (air or liquid). */
    private static boolean hasRoom(World world, BlockPos pos) {
        return !world.getBlockState(pos).getMaterial().blocksMovement() && !world.getBlockState(pos.up()).getMaterial().blocksMovement()
                && world.getBlockState(pos).getBlock() != ModBlocks.SOURCE_PORTAL && world.getBlockState(pos.up()).getBlock() != ModBlocks.SOURCE_PORTAL;
    }

    private static BlockPos findOrCreatePortal(WorldServer world, double x, double y, double z) {
        SourcePortalData data = SourcePortalData.get(world);
        BlockPos portal = data.findNearest(world, x, z, SEARCH_RADIUS);
        if (portal != null) return portal;

        Random rand = world.rand;
        WorldGenParasiteBigBall ball = new WorldGenParasiteBigBall(false);
        boolean source = SRPWorldProvider.isSourceDimension(world);
        int startY = Math.max(SOURCE_MIN_Y, Math.min(SOURCE_MAX_Y, (int) y));

        for (int i = 0; i < CREATE_TRIES; i++) {
            //The first try is right at the destination, later ones spread out further
            int spread = CREATE_SPREAD * i / CREATE_TRIES;
            int bx = (int) Math.floor(x) + (spread == 0 ? 0 : rand.nextInt(2 * spread + 1) - spread);
            int bz = (int) Math.floor(z) + (spread == 0 ? 0 : rand.nextInt(2 * spread + 1) - spread);
            BlockPos floor = source ? findSourceFloor(world, bx, startY, bz) : findSurfaceFloor(world, bx, bz);
            if (floor == null) continue;

            if (generateBall(world, rand, ball, floor)) {
                portal = data.findNearest(world, floor.getX() + 0.5D, floor.getZ() + 0.5D, 2.0D);
                if (portal != null) return onPortalBallCreated(world, portal, floor, source);
            }
        }

        //No spot had enough room, so make some at the destination
        BlockPos floor = source ? findSourceFloor(world, (int) Math.floor(x), startY, (int) Math.floor(z)) : null;
        if (floor == null) floor = source
                ? new BlockPos((int) Math.floor(x), startY, (int) Math.floor(z))
                : findSurfaceFloor(world, (int) Math.floor(x), (int) Math.floor(z));
        clearSpaceForBall(world, floor);
        if (generateBall(world, rand, ball, floor)) {
            portal = data.findNearest(world, floor.getX() + 0.5D, floor.getZ() + 0.5D, 2.0D);
            if (portal != null) return onPortalBallCreated(world, portal, floor, source);
        }

        //Should never happen, but never leave anyone stuck inside a wall
        SourcePortals.makeFallbackPlatform(world, floor);
        return floor.up(1).add(-ARRIVAL_OFFSET.getX(), -ARRIVAL_OFFSET.getY(), -ARRIVAL_OFFSET.getZ());
    }

    /**
     * Grows a portal ball on a floor between minDist and maxDist blocks (horizontally) from x/z, used for node roots:
     * the node in the overworld and its root in the source dimension each get one nearby.
     * In the source dimension, the floor is searched downwards from y. If no spot has room, it clears space at minDist.
     * @return the new ball's portal, or null if not even that worked
     */
    @Nullable
    public static BlockPos growPortalBallNear(World world, int x, int y, int z, int minDist, int maxDist) {
        Random rand = world.rand;
        WorldGenParasiteBigBall ball = new WorldGenParasiteBigBall(false);
        SourcePortalData data = SourcePortalData.get(world);
        boolean source = SRPWorldProvider.isSourceDimension(world);
        double startAngle = rand.nextDouble() * Math.PI * 2;

        for (int i = 0; i <= CREATE_TRIES; i++) {
            double angle = startAngle + i * 2.4D; //Golden-ish angle, spreads the tries around
            int dist = i == CREATE_TRIES ? minDist : minDist + rand.nextInt(Math.max(1, maxDist - minDist + 1));
            int bx = x + (int) Math.round(Math.cos(angle) * dist);
            int bz = z + (int) Math.round(Math.sin(angle) * dist);
            BlockPos floor = source ? findSourceFloor(world, bx, y, bz) : findSurfaceFloor(world, bx, bz);
            if (floor == null) continue;
            //Last try: make room
            if (i == CREATE_TRIES) clearSpaceForBall(world, floor);
            if (generateBall(world, rand, ball, floor)) {
                BlockPos portal = data.findNearest(world, floor.getX() + 0.5D, floor.getZ() + 0.5D, 2.0D);
                if (portal != null) return portal;
            }
        }
        return null;
    }

    /**
     * Generates a Big Ball on the given floor, also under water (or any other liquid). Big Balls only grow into
     * air and plants, so the liquid where the ball checks for room gets removed first. The ball structure also
     * places air all around the ball, so afterwards every spot that was liquid before and is air now gets its
     * liquid back.
     */
    private static boolean generateBall(World world, Random rand, WorldGenParasiteBigBall ball, BlockPos floor) {
        //Covers the room check (9x9, 14 high), the structure (13x13, up to 37 above the floor) and some of the legs
        Map<BlockPos, IBlockState> liquids = new HashMap<>();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dx = -7; dx <= 7; dx++) for (int dz = -7; dz <= 7; dz++) for (int dy = 0; dy <= 40; dy++) {
            pos.setPos(floor.getX() + dx, floor.getY() + dy, floor.getZ() + dz);
            if (pos.getY() >= world.getHeight()) break;
            IBlockState state = world.getBlockState(pos);
            if (state.getMaterial().isLiquid()) liquids.put(pos.toImmutable(), state);
        }

        for (BlockPos liquid : liquids.keySet()) {
            int dx = liquid.getX() - floor.getX(), dy = liquid.getY() - floor.getY(), dz = liquid.getZ() - floor.getZ();
            if (Math.abs(dx) <= 4 && Math.abs(dz) <= 4 && dy <= 13) world.setBlockState(liquid, Blocks.AIR.getDefaultState(), 2);
        }

        boolean generated = ball.generate(world, rand, floor);

        for (Map.Entry<BlockPos, IBlockState> liquid : liquids.entrySet()) {
            if (world.isAirBlock(liquid.getKey())) world.setBlockState(liquid.getKey(), liquid.getValue(), 2);
        }
        return generated;
    }

    /**
     * The highest solid block's top in the overworld, skipping water, leaves and plants, so in oceans this is the
     * sea floor. Unlike World#getHeight, this loads the chunk (getHeight returns 0 for chunks that aren't loaded).
     */
    private static BlockPos findSurfaceFloor(World world, int x, int z) {
        return world.getTopSolidOrLiquidBlock(new BlockPos(x, 0, z));
    }

    /**
     * New portal balls outside the source dimension usually stand in uninfested land. They get a patch of
     * parasite biome around them and some infested stain on the ground below them. Stain spreads while it's in
     * the parasite biome, so the ground there slowly gets infested. The ball itself (trunk blocks) only infests wood.
     */
    private static BlockPos onPortalBallCreated(WorldServer world, BlockPos portal, BlockPos floor, boolean source) {
        if (!source) {
            infestBiomeAround(world, portal);
            seedStain(world, floor);
        }
        return portal;
    }

    /** Turns the top block of the ground within {@link #STAIN_SEED_RADIUS} of the ball's floor into stain. */
    private static void seedStain(World world, BlockPos floor) {
        IBlockState stain = SRPBlocks.ParasiteStain.getDefaultState();
        for (int dx = -STAIN_SEED_RADIUS; dx <= STAIN_SEED_RADIUS; dx++) for (int dz = -STAIN_SEED_RADIUS; dz <= STAIN_SEED_RADIUS; dz++) {
            if (dx * dx + dz * dz > STAIN_SEED_RADIUS * STAIN_SEED_RADIUS) continue;
            //The ball hangs above all of these columns, so look for the ground close to the floor's height
            for (int dy = 3; dy >= -4; dy--) {
                BlockPos ground = floor.add(dx, dy - 1, dz);
                IBlockState state = world.getBlockState(ground);
                Material material = state.getMaterial();
                if (material == Material.AIR || material.isLiquid() || !material.blocksMovement()) continue;
                //Only natural ground gets infested, not the ball's own legs or someone's house
                if (material == Material.GRASS || material == Material.GROUND || material == Material.SAND || material == Material.ROCK || material == Material.CLAY)
                    world.setBlockState(ground, stain, 2);
                break;
            }
        }
    }

    /**
     * Turns a blob of about {@link #INFESTED_BIOME_RADIUS} blocks radius around the position into SRP's parasite biome.
     * The outline is a circle bent by a few random waves (so it bulges out and dents in, differently for every ball)
     * with a ragged edge on top. Skips
     * biomes on SRP's biome blacklist like SRP's own biome spreading does. Changed chunks get resent to players
     * that already have them loaded, so they see the new biome.
     */
    private static void infestBiomeAround(WorldServer world, BlockPos pos) {
        byte parasiteBiome = (byte) Biome.getIdForBiome(SRPBiomes.biomeInfested);
        Random rand = new Random(pos.toLong());
        //A few waves around the circle: lower ones give big bulges and dents, higher ones smaller wobbles
        int waves = 3;
        double[] phases = new double[waves];
        double[] strengths = new double[waves];
        double strengthSum = 0.0D;
        for (int w = 0; w < waves; w++) {
            phases[w] = rand.nextDouble() * Math.PI * 2.0D;
            strengths[w] = (0.5D + rand.nextDouble()) / (w + 1);
            strengthSum += strengths[w];
        }
        //Scaled so the radius stays within 1 +- INFESTED_BIOME_SHAPE_VARIATION of INFESTED_BIOME_RADIUS
        for (int w = 0; w < waves; w++) strengths[w] *= INFESTED_BIOME_SHAPE_VARIATION / strengthSum;
        int maxRadius = (int) Math.ceil(INFESTED_BIOME_RADIUS * (1.0D + INFESTED_BIOME_SHAPE_VARIATION)) + INFESTED_BIOME_EDGE_JITTER;

        for (int cx = (pos.getX() - maxRadius) >> 4; cx <= (pos.getX() + maxRadius) >> 4; cx++)
            for (int cz = (pos.getZ() - maxRadius) >> 4; cz <= (pos.getZ() + maxRadius) >> 4; cz++) {
                Chunk chunk = world.getChunk(cx, cz);
                byte[] biomes = chunk.getBiomeArray();
                boolean changed = false;

                for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) {
                    int dx = (cx << 4) + x - pos.getX();
                    int dz = (cz << 4) + z - pos.getZ();
                    double angle = Math.atan2(dz, dx);
                    double shape = 1.0D;
                    for (int w = 0; w < waves; w++) shape += strengths[w] * Math.sin((w + 1) * angle + phases[w]);
                    double edge = INFESTED_BIOME_RADIUS * shape + (rand.nextDouble() * 2.0D - 1.0D) * INFESTED_BIOME_EDGE_JITTER;
                    if (dx * dx + dz * dz > edge * edge) continue;

                    int i = z << 4 | x;
                    Biome biome = Biome.getBiome(biomes[i] & 255);
                    if (biome == null || biome instanceof BiomeParasite) continue;
                    if (biome.getRegistryName() != null && ParasiteEventEntity.checkName(biome.getRegistryName().toString(),
                            SRPConfigWorld.biomeBlackList, SRPConfigWorld.biomeBlackListInverted)) continue;
                    biomes[i] = parasiteBiome;
                    changed = true;
                }

                if (changed) SourceWorldUtil.resendChunkBiomes(world, chunk);
            }
    }

    /** Closest floor at or below startY, then above it. */
    @Nullable
    private static BlockPos findSourceFloor(World world, int x, int startY, int z) {
        BlockPos below = SourceWorldUtil.findFloorBelow(world, x, startY, z, 4);
        if (below != null) return below;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int y = startY + 1; y < world.getHeight() - 40; y++) {
            if (SourceWorldUtil.isFloor(world, pos.setPos(x, y, z))) return pos.toImmutable();
        }
        return null;
    }

    /** Clears the area a Big Ball checks for room (9x9, 14 high) plus the space the ball itself takes. */
    private static void clearSpaceForBall(World world, BlockPos floor) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dx = -6; dx <= 6; dx++) for (int dz = -6; dz <= 6; dz++) for (int dy = 0; dy <= 38; dy++) {
            pos.setPos(floor.getX() + dx, floor.getY() + dy, floor.getZ() + dz);
            if (pos.getY() >= world.getHeight()) break;
            IBlockState state = world.getBlockState(pos);
            //Liquids are left alone, generateBall handles those
            if (!world.isAirBlock(pos) && !state.getMaterial().isLiquid() && state.getBlockHardness(world, pos) >= 0)
                world.setBlockState(pos, Blocks.AIR.getDefaultState(), 2);
        }
        //Big Balls need something solid to stand on
        if (world.isAirBlock(floor.down()))
            world.setBlockState(floor.down(), SRPBlocks.ParasiteStain.getDefaultState(), 2);
    }

    private static void makeFallbackPlatform(World world, BlockPos floor) {
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
            world.setBlockState(floor.add(dx, 0, dz), SRPBlocks.ParasiteStain.getDefaultState(), 2);
            world.setBlockToAir(floor.add(dx, 1, dz));
            world.setBlockToAir(floor.add(dx, 2, dz));
        }
    }
}
