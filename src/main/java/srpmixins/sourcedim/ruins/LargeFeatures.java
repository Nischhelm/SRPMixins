package srpmixins.sourcedim.ruins;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.storage.WorldSavedData;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import srpmixins.sourcedim.SRPWorldProvider;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * Features too big for the 2x2 chunks that worldgen may write into (doing so would make neighbouring chunks generate,
 * which can chain on forever). The generator only notes down where one goes, and it gets built once all chunks
 * around it are loaded. Built from a stored seed, so it comes out the same whenever that happens.
 */
public class LargeFeatures {

    /** How far a large feature can reach from its center. All chunks within this get loaded before it's built. */
    private static final int MAX_RADIUS = 40;

    /** How often (in ticks) the source dimension checks whether a pending feature can be built. */
    private static final int CHECK_INTERVAL = 20;

    /** Notes down a jaw of giant teeth at this floor position, to be built later. */
    public static void addJaw(World world, BlockPos floor, long seed) {
        Data data = Data.get(world);
        data.pending.add(new Pending(floor, seed));
        data.markDirty();
    }

    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.world.isRemote) return;
        World world = event.world;
        if (!SRPWorldProvider.isSourceDimension(world) || world.getTotalWorldTime() % CHECK_INTERVAL != 0) return;

        Data data = Data.get(world);
        for (Iterator<Pending> it = data.pending.iterator(); it.hasNext(); ) {
            Pending pending = it.next();
            if (!world.isAreaLoaded(pending.pos, MAX_RADIUS)) continue;
            SourceFeatures.giantJaw(world, new Random(pending.seed), pending.pos);
            it.remove();
            data.markDirty();
        }
    }

    private static class Pending {
        final BlockPos pos;
        final long seed;

        Pending(BlockPos pos, long seed) {
            this.pos = pos;
            this.seed = seed;
        }
    }

    public static class Data extends WorldSavedData {
        private static final String NAME = "srpmixins_large_features";
        final List<Pending> pending = new ArrayList<>();

        public Data(String name) {
            super(name);
        }

        static Data get(World world) {
            MapStorage storage = world.getPerWorldStorage();
            Data data = (Data) storage.getOrLoadData(Data.class, NAME);
            if (data == null) {
                data = new Data(NAME);
                storage.setData(NAME, data);
            }
            return data;
        }

        @Override
        public void readFromNBT(NBTTagCompound nbt) {
            this.pending.clear();
            NBTTagList list = nbt.getTagList("pending", 10);
            for (int i = 0; i < list.tagCount(); i++) {
                NBTTagCompound entry = list.getCompoundTagAt(i);
                this.pending.add(new Pending(BlockPos.fromLong(entry.getLong("pos")), entry.getLong("seed")));
            }
        }

        @Override
        public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
            NBTTagList list = new NBTTagList();
            for (Pending pending : this.pending) {
                NBTTagCompound entry = new NBTTagCompound();
                entry.setLong("pos", pending.pos.toLong());
                entry.setLong("seed", pending.seed);
                list.appendTag(entry);
            }
            nbt.setTag("pending", list);
            return nbt;
        }
    }
}
