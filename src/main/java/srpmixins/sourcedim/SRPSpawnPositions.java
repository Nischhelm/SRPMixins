package srpmixins.sourcedim;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/**
 * Spawn positions for the source dimension, used by {@link srpmixins.mixin.sourcedim.SourceDimSpawningMixin}.
 * <p>
 * Vanilla picks one random y per chunk between 0 and the highest block, and the spawn pack keeps that exact y.
 * A mob only spawns if that y happens to be right above a floor. In a 256 high cave world that rarely works,
 * and the few mobs that do spawn are spread over every cavern layer, mostly far above or below the player.
 * Here, the start y is picked near the nearest player's height and then moved down to the next floor,
 * and every pack member gets moved to a floor close to its own position.
 */
public class SRPSpawnPositions {

    /** The start y of a spawn attempt is picked within this many blocks above or below the nearest player. */
    private static final int PLAYER_Y_RANGE = 24;

    /** From the picked y, look this many blocks down for a floor to spawn on. */
    private static final int FLOOR_SEARCH_DOWN = 48;

    /** How many random positions a chunk tries before its spawn attempt gets skipped. */
    private static final int POSITION_TRIES = 4;

    /** Pack members look for a floor this many blocks up and down from the pack's y. */
    private static final int PACK_FLOOR_SEARCH = 4;

    /**
     * Replaces vanilla's random spawn position for a chunk.
     *
     * @return the air block above a floor where the pack starts, or a position inside the bedrock floor if nothing
     * was found, which makes vanilla skip this chunk (it skips positions that are normal cubes)
     */
    public static BlockPos getChunkSpawnPosition(World world, int chunkX, int chunkZ) {
        EntityPlayer player = getHorizontallyClosestPlayer(world, chunkX * 16 + 8, chunkZ * 16 + 8);
        int maxY = world.getHeight() - 2;

        for (int i = 0; i < POSITION_TRIES; i++) {
            int x = chunkX * 16 + world.rand.nextInt(16);
            int z = chunkZ * 16 + world.rand.nextInt(16);
            int y = player != null
                    ? (int) player.posY + world.rand.nextInt(2 * PLAYER_Y_RANGE + 1) - PLAYER_Y_RANGE
                    : 1 + world.rand.nextInt(maxY);
            y = Math.max(1, Math.min(maxY, y));

            BlockPos floor = findFloorBelow(world, x, y, z, FLOOR_SEARCH_DOWN);
            if (floor != null) return floor;
        }

        return new BlockPos(chunkX * 16, 0, chunkZ * 16);
    }

    /**
     * Moves a pack member to the closest floor within {@link #PACK_FLOOR_SEARCH} blocks of its y, checking
     * the same y first, then 1 below, 1 above, 2 below and so on.
     *
     * @return the new y, or the given y if there's no floor nearby (vanilla then rejects the spot like before)
     */
    public static int snapToFloor(World world, int x, int y, int z) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, y, z);
        if (!world.isBlockLoaded(pos)) return y;

        for (int dist = 0; dist <= PACK_FLOOR_SEARCH; dist++) {
            if (isSpawnableFloor(world, pos.setPos(x, y - dist, z))) return y - dist;
            if (dist > 0 && isSpawnableFloor(world, pos.setPos(x, y + dist, z))) return y + dist;
        }
        return y;
    }

    @Nullable
    private static BlockPos findFloorBelow(World world, int x, int y, int z, int maxDown) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dy = 0; dy <= maxDown && y - dy > 0; dy++) {
            if (isSpawnableFloor(world, pos.setPos(x, y - dy, z))) return pos.toImmutable();
        }
        return null;
    }

    /** Two blocks of room with a solid top below, roughly what vanilla needs for ground mobs. */
    private static boolean isSpawnableFloor(World world, BlockPos pos) {
        if (pos.getY() < 1 || pos.getY() >= world.getHeight() - 1) return false;
        IBlockState state = world.getBlockState(pos);
        if (state.isNormalCube() || state.getMaterial().isLiquid()) return false;
        if (world.getBlockState(pos.up()).isNormalCube()) return false;
        return world.getBlockState(pos.down()).isTopSolid();
    }

    @Nullable
    private static EntityPlayer getHorizontallyClosestPlayer(World world, double x, double z) {
        EntityPlayer closest = null;
        double closestDistSq = Double.MAX_VALUE;
        for (EntityPlayer player : world.playerEntities) {
            if (player.isSpectator()) continue;
            double dx = player.posX - x;
            double dz = player.posZ - z;
            double distSq = dx * dx + dz * dz;
            if (distSq < closestDistSq) {
                closestDistSq = distSq;
                closest = player;
            }
        }
        return closest;
    }
}
