package srpmixins.sourcedim.roots;

import it.unimi.dsi.fastutil.longs.Long2DoubleMap;
import it.unimi.dsi.fastutil.longs.Long2DoubleOpenHashMap;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.storage.WorldSavedData;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * Every node/colony that has (or will get) a root organ in the source dimension, plus the areas where the parasite
 * biome is receding after a root died. Saved once for all dimensions, since a root links two of them.
 */
public class SourceRootData extends WorldSavedData {
    private static final String NAME = "srpmixins_source_roots";

    public final List<Root> roots = new ArrayList<>();
    public final List<RecedingArea> recedingAreas = new ArrayList<>();

    public SourceRootData(String name) {
        super(name);
    }

    public static SourceRootData get(World world) {
        MapStorage storage = world.getMapStorage();
        SourceRootData data = (SourceRootData) storage.getOrLoadData(SourceRootData.class, NAME);
        if (data == null) {
            data = new SourceRootData(NAME);
            storage.setData(NAME, data);
        }
        return data;
    }

    /** The root of the node/colony at x/z in that dimension. Matching ignores y, since the core gets moved down by one. */
    @Nullable
    public Root find(int dimension, boolean colony, int x, int z) {
        for (Root root : this.roots)
            if (root.dimension == dimension && root.colony == colony && root.corePos.getX() == x && root.corePos.getZ() == z) return root;
        return null;
    }

    public static class Root {
        public int dimension;
        public boolean colony;
        /** Where the node/colony core is in its own dimension. */
        public BlockPos corePos;
        /** The portal ball near the node/colony has grown (or there was no room for it). */
        public boolean converted;
        /** The portal of that ball, null if there was no room for it. */
        @Nullable public BlockPos nodePortalPos;
        /** The core block of the root organ in the source dimension, null until the root has grown. */
        @Nullable public BlockPos rootCorePos;
        /** The root core got destroyed. The node/colony still has to be killed in its own dimension. */
        public boolean pendingKill;

        NBTTagCompound write() {
            NBTTagCompound nbt = new NBTTagCompound();
            nbt.setInteger("dim", this.dimension);
            nbt.setBoolean("colony", this.colony);
            nbt.setLong("core", this.corePos.toLong());
            nbt.setBoolean("converted", this.converted);
            if (this.nodePortalPos != null) nbt.setLong("nodePortal", this.nodePortalPos.toLong());
            if (this.rootCorePos != null) nbt.setLong("rootCore", this.rootCorePos.toLong());
            nbt.setBoolean("pendingKill", this.pendingKill);
            return nbt;
        }

        static Root read(NBTTagCompound nbt) {
            Root root = new Root();
            root.dimension = nbt.getInteger("dim");
            root.colony = nbt.getBoolean("colony");
            root.corePos = BlockPos.fromLong(nbt.getLong("core"));
            root.converted = nbt.getBoolean("converted");
            root.nodePortalPos = nbt.hasKey("nodePortal") ? BlockPos.fromLong(nbt.getLong("nodePortal")) : null;
            root.rootCorePos = nbt.hasKey("rootCore") ? BlockPos.fromLong(nbt.getLong("rootCore")) : null;
            root.pendingKill = nbt.getBoolean("pendingKill");
            return root;
        }
    }

    /**
     * Where a dead node's parasite biome is dying off. The edge moves from the center out to {@link #radius} over
     * {@link #duration} ticks. Chunks remember how far they've been handled, so chunks that weren't loaded catch up later.
     */
    public static class RecedingArea {
        public int dimension;
        public int centerX, centerZ;
        public int radius;
        public long startTime;
        public long duration;
        /** Chunk (as ChunkPos long) -> radius down to which its columns have been handled. */
        public final Long2DoubleOpenHashMap handledRadius = new Long2DoubleOpenHashMap();

        NBTTagCompound write() {
            NBTTagCompound nbt = new NBTTagCompound();
            nbt.setInteger("dim", this.dimension);
            nbt.setInteger("x", this.centerX);
            nbt.setInteger("z", this.centerZ);
            nbt.setInteger("radius", this.radius);
            nbt.setLong("start", this.startTime);
            nbt.setLong("duration", this.duration);
            NBTTagList chunks = new NBTTagList();
            for (Long2DoubleMap.Entry entry : this.handledRadius.long2DoubleEntrySet()) {
                NBTTagCompound chunk = new NBTTagCompound();
                chunk.setLong("c", entry.getLongKey());
                chunk.setDouble("r", entry.getDoubleValue());
                chunks.appendTag(chunk);
            }
            nbt.setTag("chunks", chunks);
            return nbt;
        }

        static RecedingArea read(NBTTagCompound nbt) {
            RecedingArea area = new RecedingArea();
            area.dimension = nbt.getInteger("dim");
            area.centerX = nbt.getInteger("x");
            area.centerZ = nbt.getInteger("z");
            area.radius = nbt.getInteger("radius");
            area.startTime = nbt.getLong("start");
            area.duration = nbt.getLong("duration");
            NBTTagList chunks = nbt.getTagList("chunks", 10);
            for (int i = 0; i < chunks.tagCount(); i++) {
                NBTTagCompound chunk = chunks.getCompoundTagAt(i);
                area.handledRadius.put(chunk.getLong("c"), chunk.getDouble("r"));
            }
            return area;
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        this.roots.clear();
        NBTTagList roots = nbt.getTagList("roots", 10);
        for (int i = 0; i < roots.tagCount(); i++) this.roots.add(Root.read(roots.getCompoundTagAt(i)));
        this.recedingAreas.clear();
        NBTTagList areas = nbt.getTagList("receding", 10);
        for (int i = 0; i < areas.tagCount(); i++) this.recedingAreas.add(RecedingArea.read(areas.getCompoundTagAt(i)));
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
        NBTTagList roots = new NBTTagList();
        for (Root root : this.roots) roots.appendTag(root.write());
        nbt.setTag("roots", roots);
        NBTTagList areas = new NBTTagList();
        for (RecedingArea area : this.recedingAreas) areas.appendTag(area.write());
        nbt.setTag("receding", areas);
        return nbt;
    }
}
