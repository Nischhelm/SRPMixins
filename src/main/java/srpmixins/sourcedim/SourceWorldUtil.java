package srpmixins.sourcedim;

import net.minecraft.network.play.server.SPacketChunkData;
import net.minecraft.server.management.PlayerChunkMapEntry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;

import javax.annotation.Nullable;

public class SourceWorldUtil {

    /** A free spot (air or something replaceable like plants) right above a block with a solid top. */
    public static boolean isFloor(World world, BlockPos pos) {
        return world.getBlockState(pos).getBlock().isReplaceable(world, pos) && world.getBlockState(pos.down()).isTopSolid();
    }

    /** The first floor at or below y, searching down to (excluding) minY. */
    @Nullable
    public static BlockPos findFloorBelow(World world, int x, int y, int z, int minY) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (; y > minY; y--) {
            if (isFloor(world, pos.setPos(x, y, z))) return pos.toImmutable();
        }
        return null;
    }

    /**
     * Reads a (min, max) pair from the config. Min is at least lowest, max at least min.
     * Missing values fall back to defaultMin and min + defaultSpread.
     */
    public static int[] configRange(int[] config, int lowest, int defaultMin, int defaultSpread) {
        int min = Math.max(lowest, config.length > 0 ? config[0] : defaultMin);
        int max = config.length > 1 ? Math.max(min, config[1]) : min + defaultSpread;
        return new int[]{min, max};
    }

    /** Saves a chunk whose biomes changed and resends it to players that already have it, so they see the new biomes. */
    public static void resendChunkBiomes(World world, Chunk chunk) {
        chunk.markDirty();
        if (!(world instanceof WorldServer)) return;
        PlayerChunkMapEntry entry = ((WorldServer) world).getPlayerChunkMap().getEntry(chunk.x, chunk.z);
        if (entry != null && entry.isSentToPlayers()) entry.sendPacket(new SPacketChunkData(chunk, 65535));
    }
}
