package srpmixins.sourcedim.roots;

import srpmixins.sourcedim.SourceBlocks;
import srpmixins.config.ConfigHandler;

import com.dhanantry.scapeandrunparasites.block.BlockGore;
import com.dhanantry.scapeandrunparasites.block.BlockParasiteRubble;
import com.dhanantry.scapeandrunparasites.init.SRPBlocks;
import com.dhanantry.scapeandrunparasites.init.SRPFluids;
import com.dhanantry.scapeandrunparasites.world.SRPWorldData;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Biomes;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.fluids.BlockFluidBase;
import srpmixins.mixin.sourcedim.SRPWorldDataAccessor;
import srpmixins.registry.ModBlocks;
import srpmixins.sourcedim.SourceWorldUtil;
import srpmixins.sourcedim.biomes.ParasiteBiomeCompat;
import srpmixins.sourcedim.portal.SourcePortalData;

import javax.annotation.Nullable;
import java.util.Iterator;
import java.util.List;

/**
 * After a node's root dies, its parasite biome dies off from the node outwards. Every column the edge passes
 * gets the biome back that the world generator would have put there, and its infested blocks decay: living soil and
 * flesh turn to thin deadblood that drains away, parasite wood and plants rot away, parasite stone crumbles to cobblestone.
 * Columns still in range of another living node are left alone.
 */
public class RootRecession {

    /** Level of the flowing deadblood living soil turns into (1-7, higher is thinner). It drains away on its own. */
    private static final int DRAINING_LEVEL = 6;

    /** Extra blocks around the node's spread range that get cleaned up too. */
    private static final int EXTRA_RADIUS = 8;

    /** Columns this close to a portal keep their blocks (so portal balls don't fall apart), only the biome changes. */
    private static final double PORTAL_PROTECTION_RADIUS = 9.0D;

    /** Starts the recession around a dead node. */
    static void start(World world, SourceRootData data, BlockPos center, int age) {
        SRPWorldData srp = SRPWorldData.get(world);
        int spread = srp.getDistanceSpreadByAge(Math.max(1, Math.min(3, age)), false);
        if (spread <= 0) spread = srp.getDistanceSpreadByAge(3, false);

        SourceRootData.RecedingArea area = new SourceRootData.RecedingArea();
        area.dimension = world.provider.getDimension();
        area.centerX = center.getX();
        area.centerZ = center.getZ();
        area.radius = Math.max(16, spread) + EXTRA_RADIUS;
        area.startTime = world.getTotalWorldTime();
        area.duration = Math.max(1, ConfigHandler.tweaks.sourcedim.roots.recedeDuration);
        data.recedingAreas.add(area);
        data.markDirty();
    }

    /** Moves the edge of every receding area in this dimension outwards and handles the loaded chunks it passed. */
    static void tick(World world, SourceRootData data) {
        int dimension = world.provider.getDimension();
        long now = world.getTotalWorldTime();

        for (Iterator<SourceRootData.RecedingArea> it = data.recedingAreas.iterator(); it.hasNext(); ) {
            SourceRootData.RecedingArea area = it.next();
            if (area.dimension != dimension) continue;

            double progress = Math.min(1.0D, (double) (now - area.startTime) / Math.max(1L, area.duration));
            double edge = area.radius * progress;
            boolean allDone = true;

            int minChunkX = (area.centerX - area.radius) >> 4, maxChunkX = (area.centerX + area.radius) >> 4;
            int minChunkZ = (area.centerZ - area.radius) >> 4, maxChunkZ = (area.centerZ + area.radius) >> 4;
            for (int cx = minChunkX; cx <= maxChunkX; cx++) for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                long key = ChunkPos.asLong(cx, cz);
                //Below 0 so the center column gets handled too
                double handled = area.handledRadius.containsKey(key) ? area.handledRadius.get(key) : -1.0D;
                if (handled < area.radius) allDone = false;
                if (edge <= handled) continue;

                Chunk chunk = world.getChunkProvider().getLoadedChunk(cx, cz);
                if (chunk == null) continue;
                recedeColumns(world, chunk, area, edge, handled);
                area.handledRadius.put(key, edge);
                data.markDirty();
            }

            if (allDone) {
                it.remove();
                data.markDirty();
            }
        }
    }

    /** Handles the columns of a chunk with a distance to the center between handled (exclusive) and edge (inclusive). */
    private static void recedeColumns(World world, Chunk chunk, SourceRootData.RecedingArea area, double edge, double handled) {
        byte[] biomes = chunk.getBiomeArray();
        boolean biomeChanged = false;
        SRPWorldData srpData = SRPWorldData.get(world);
        SRPWorldDataAccessor srp = (SRPWorldDataAccessor) srpData;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int lx = 0; lx < 16; lx++) for (int lz = 0; lz < 16; lz++) {
            int x = (chunk.x << 4) + lx, z = (chunk.z << 4) + lz;
            double dx = x - area.centerX, dz = z - area.centerZ;
            double dist = Math.sqrt(dx * dx + dz * dz);
            if (dist <= handled || dist > edge) continue;
            if (isInRangeOfLivingNode(srpData, srp, x, z)) continue;

            int index = lz << 4 | lx;
            Biome biome = Biome.getBiome(biomes[index] & 255);
            if (ParasiteBiomeCompat.isParasiteBiome(biome)) {
                Biome original = world.getBiomeProvider().getBiome(new BlockPos(x, 0, z), Biomes.PLAINS);
                if (ParasiteBiomeCompat.isParasiteBiome(original)) original = Biomes.PLAINS;
                biomes[index] = (byte) Biome.getIdForBiome(original);
                biomeChanged = true;
            }

            if (!ConfigHandler.tweaks.sourcedim.roots.recedeBlocks || SourcePortalData.get(world).isNear(x, z, PORTAL_PROTECTION_RADIUS)) continue;
            for (int y = 1; y < world.getHeight(); y++) {
                IBlockState state = chunk.getBlockState(lx, y, lz);
                IBlockState decayed = getDecayedBlock(state);
                if (decayed == null) continue;
                //Liquids need block updates to flow and drain, everything else is fine without
                world.setBlockState(pos.setPos(x, y, z), decayed, decayed.getMaterial().isLiquid() ? 3 : 2);
            }
        }

        if (biomeChanged) SourceWorldUtil.resendChunkBiomes(world, chunk);
    }

    private static boolean isInRangeOfLivingNode(SRPWorldData srpData, SRPWorldDataAccessor srp, int x, int z) {
        List<Integer> xs = srp.srpmixins$getNodeX(), ys = srp.srpmixins$getNodeY(), zs = srp.srpmixins$getNodeZ();
        for (int i = 0; i < xs.size(); i++) {
            int age = srpData.getHeartPocition(new BlockPos(xs.get(i), ys.get(i), zs.get(i)), 0);
            int range = srpData.getDistanceSpreadByAge(Math.max(1, age), false);
            double dx = xs.get(i) - x, dz = zs.get(i) - z;
            if (dx * dx + dz * dz <= (double) range * range) return true;
        }
        return false;
    }

    /** What an infested block decays into, or null to leave it. */
    @Nullable
    private static IBlockState getDecayedBlock(IBlockState state) {
        Block block = state.getBlock();
        //Thin, flowing deadblood (level > 0 is flowing for Forge fluids), it drains away without a source
        IBlockState water = SRPFluids.DEADBLOOD_FLUID.getBlock().getDefaultState().withProperty(BlockFluidBase.LEVEL, DRAINING_LEVEL);
        IBlockState air = Blocks.AIR.getDefaultState();
        IBlockState cobble = Blocks.COBBLESTONE.getDefaultState();

        //Living soil and flesh liquefy and drain away
        if (block == SRPBlocks.ParasiteStain || block == SRPBlocks.InfestedStain) return water;
        if (block == SRPFluids.DEADBLOOD_FLUID.getBlock()) return water;

        if (block == SRPBlocks.ParasiteRubble) {
            switch (state.getValue(BlockParasiteRubble.VARIANT)) {
                case FLESH: return water;
                case WOOD:
                case FUNGUS: return air;
                case OBSIDIAN: return Blocks.OBSIDIAN.getDefaultState();
                default: return cobble;
            }
        }
        //Parasite stone crumbles
        if (block == SRPBlocks.InfestedRubble || block == SRPBlocks.ParasiteRubbleDense || block == SRPBlocks.InfestedOre
                || block == SRPBlocks.ParasiteRubbleBoneStair || block == SourceBlocks.RUBBLE_SLAB_HALF || block == SourceBlocks.RUBBLE_SLAB_DOUBLE)
            return cobble;

        //Parasite wood and plants rot away
        if (block == SRPBlocks.ParasiteTrunk || block == SRPBlocks.InfestedTrunk || block == SRPBlocks.ParasiteThin
                || block == SRPBlocks.ParasiteBush || block == SRPBlocks.InfestedBush || block == SRPBlocks.ParasiteVine
                || block instanceof BlockGore || block == SRPBlocks.ParasiteCanister || block == SRPBlocks.ParasiteMouth
                || block == SRPBlocks.ParasiteSapling || block == SRPBlocks.SRPWeb || block == SRPBlocks.ParasiteFog
                || block == SRPBlocks.ParasiteStainFleshStair || block == SRPBlocks.InfestRemain)
            return air;
        //What's left of a dead node's portal ball (portals still in use are protected, see PORTAL_PROTECTION_RADIUS)
        if (block == ModBlocks.SOURCE_PORTAL || block == ModBlocks.ROOT_LIGHT) return air;
        return null;
    }
}
