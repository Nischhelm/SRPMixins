package srpmixins.sourcedim.portal;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagLong;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.storage.WorldSavedData;
import srpmixins.registry.ModBlocks;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

/**
 * The positions of all portal blocks of one dimension, saved with that dimension.
 * Used to find the closest portal ball to arrive at without scanning the world.
 */
public class SourcePortalData extends WorldSavedData {
    private static final String NAME = "srpmixins_source_portals";

    private final Set<BlockPos> portals = new HashSet<>();

    public SourcePortalData(String name) {
        super(name);
    }

    public static SourcePortalData get(World world) {
        MapStorage storage = world.getPerWorldStorage();
        SourcePortalData data = (SourcePortalData) storage.getOrLoadData(SourcePortalData.class, NAME);
        if (data == null) {
            data = new SourcePortalData(NAME);
            storage.setData(NAME, data);
        }
        return data;
    }

    public void add(BlockPos portal) {
        if (this.portals.add(portal.toImmutable())) this.markDirty();
    }

    /**
     * Finds the portal closest to x/z (only horizontal distance counts) within the given radius.
     * Portals whose block is gone (for example removed by a player in creative) get dropped from the list.
     */
    @Nullable
    public BlockPos findNearest(World world, double x, double z, double radius) {
        BlockPos best = null;
        double bestDistSq = radius * radius;
        boolean changed = false;

        for (Iterator<BlockPos> it = this.portals.iterator(); it.hasNext(); ) {
            BlockPos pos = it.next();
            double dx = pos.getX() + 0.5D - x;
            double dz = pos.getZ() + 0.5D - z;
            double distSq = dx * dx + dz * dz;
            if (distSq > bestDistSq) continue;

            if (world.getBlockState(pos).getBlock() != ModBlocks.SOURCE_PORTAL) {
                it.remove();
                changed = true;
                continue;
            }
            best = pos;
            bestDistSq = distSq;
        }

        if (changed) this.markDirty();
        return best;
    }

    public void remove(BlockPos portal) {
        if (this.portals.remove(portal)) this.markDirty();
    }

    /** Whether any portal is within the given horizontal distance. */
    public boolean isNear(int x, int z, double radius) {
        double radiusSq = radius * radius;
        for (BlockPos pos : this.portals) {
            double dx = pos.getX() - x, dz = pos.getZ() - z;
            if (dx * dx + dz * dz <= radiusSq) return true;
        }
        return false;
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        this.portals.clear();
        NBTTagList list = nbt.getTagList("portals", 4);
        for (int i = 0; i < list.tagCount(); i++) {
            this.portals.add(BlockPos.fromLong(((NBTTagLong) list.get(i)).getLong()));
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
        NBTTagList list = new NBTTagList();
        for (BlockPos pos : this.portals) list.appendTag(new NBTTagLong(pos.toLong()));
        nbt.setTag("portals", list);
        return nbt;
    }
}
