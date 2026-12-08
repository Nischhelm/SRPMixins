package srpmixins.sourcedim.roots;

import srpmixins.config.ConfigHandler;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.init.SRPSounds;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import srpmixins.sourcedim.SRPWorldProvider;

import javax.annotation.Nullable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * Mining a root's core sets off an alarm at the core. Until nobody has started mining it for a while, the alarm keeps
 * calling the parasites around it: those that can reach a player near the core attack them, the others walk towards the core.
 * <p>
 * Paths straight to the core would be unreachable (it's buried in rubble), which makes the pathfinder search the
 * whole follow range. So parasites only walk a short stretch towards it per call, and ones still walking get skipped.
 * <p>
 * Setting a target is cheap, but every mob then starts pathfinding, which isn't. So the parasites get called a few
 * per tick, closest first, which also looks like a wave of awareness spreading out from the root.
 */
public class RootAlert {

    /** How far (horizontally/vertically) parasites out of reach walk towards the core per call. */
    private static final int STEP_LENGTH = 16;
    private static final int STEP_HEIGHT = 7;

    /** Root cores with an active alarm. */
    private static final Map<BlockPos, Alarm> alarms = new HashMap<>();
    /** Parasites still to be called, per core. */
    private static final Map<BlockPos, Deque<EntityParasiteBase>> pending = new HashMap<>();

    private static class Alarm {
        long lastMined;
        long nextPing;
        /** Players near the core at the last ping, the ones parasites get set on. */
        List<EntityPlayer> players = new ArrayList<>();
    }

    @SubscribeEvent
    public void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        World world = event.getWorld();
        EntityPlayer player = event.getEntityPlayer();
        if (world.isRemote || player.isCreative() || !SRPWorldProvider.isSourceDimension(world)) return;
        if (!isRootCore(world, event.getPos())) return;

        long now = world.getTotalWorldTime();
        Alarm alarm = alarms.get(event.getPos());
        if (alarm == null) {
            alarm = new Alarm();
            alarm.nextPing = now;
            alarms.put(event.getPos().toImmutable(), alarm);
        }
        alarm.lastMined = now;
    }

    @SubscribeEvent
    public void onWorldUnload(WorldEvent.Unload event) {
        if (!event.getWorld().isRemote && SRPWorldProvider.isSourceDimension(event.getWorld())) {
            alarms.clear();
            pending.clear();
        }
    }

    private static boolean isRootCore(World world, BlockPos pos) {
        if (!world.isBlockLoaded(pos) || !SourceRoots.isCore(world.getBlockState(pos).getBlock())) return false;
        for (SourceRootData.Root root : SourceRootData.get(world).roots)
            if (!root.pendingKill && pos.equals(root.rootCorePos)) return true;
        return false;
    }

    /** Called every tick by the source dimension's world tick. */
    static void tick(World world) {
        long now = world.getTotalWorldTime();
        for (Iterator<Map.Entry<BlockPos, Alarm>> it = alarms.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<BlockPos, Alarm> entry = it.next();
            BlockPos core = entry.getKey();
            Alarm alarm = entry.getValue();
            if (now - alarm.lastMined > ConfigHandler.tweaks.sourcedim.roots.alarmDuration || !isRootCore(world, core)) {
                it.remove();
                pending.remove(core);
                continue;
            }
            if (now >= alarm.nextPing) {
                ping(world, core, alarm);
                alarm.nextPing = now + Math.max(1, ConfigHandler.tweaks.sourcedim.roots.alarmInterval);
            }
        }

        for (Iterator<Map.Entry<BlockPos, Deque<EntityParasiteBase>>> it = pending.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<BlockPos, Deque<EntityParasiteBase>> entry = it.next();
            Alarm alarm = alarms.get(entry.getKey());
            Deque<EntityParasiteBase> parasites = entry.getValue();
            int called = 0;
            while (alarm != null && called < Math.max(1, ConfigHandler.tweaks.sourcedim.roots.alertsPerTick) && !parasites.isEmpty()) {
                if (call(world, entry.getKey(), alarm, parasites.poll())) called++;
            }
            if (alarm == null || parasites.isEmpty()) it.remove();
        }
    }

    private static void ping(World world, BlockPos core, Alarm alarm) {
        world.playSound(null, core, SRPSounds.SCENTWAVE, SoundCategory.HOSTILE, 2.0F, 0.7F);

        AxisAlignedBB area = new AxisAlignedBB(core).grow(ConfigHandler.tweaks.sourcedim.roots.alertRadius);
        alarm.players = world.getEntitiesWithinAABB(EntityPlayer.class, area, p -> p != null && !p.isCreative() && !p.isSpectator());

        List<EntityParasiteBase> parasites = world.getEntitiesWithinAABB(EntityParasiteBase.class, area);
        parasites.sort(Comparator.comparingDouble(p -> p.getDistanceSq(core)));
        //Replaces what's left of the last ping, so a slow queue doesn't pile up
        pending.put(core, new ArrayDeque<>(parasites));
    }

    /** @return whether this cost a pathfinding attempt (a new target leads to one too) */
    private static boolean call(World world, BlockPos core, Alarm alarm, EntityParasiteBase parasite) {
        if (parasite.isDead || parasite.world != world) return false;
        EntityLivingBase target = parasite.getAttackTarget();
        if (target != null && target.isEntityAlive()) return false;

        //Mobs drop targets beyond their follow range right away, so those only walk towards the core
        IAttributeInstance followRange = parasite.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE);
        double range = followRange != null ? followRange.getAttributeValue() : 16.0D;
        EntityPlayer player = closestPlayer(parasite, alarm.players, range);
        if (player != null) {
            parasite.setAttackTarget(player);
            return true;
        }
        if (!parasite.getNavigator().noPath()) return false;
        Vec3d step = RandomPositionGenerator.findRandomTargetBlockTowards(parasite, STEP_LENGTH, STEP_HEIGHT, new Vec3d(core.getX() + 0.5D, core.getY(), core.getZ() + 0.5D));
        if (step == null) return false;
        parasite.getNavigator().tryMoveToXYZ(step.x, step.y, step.z, 1.0D);
        return true;
    }

    @Nullable
    private static EntityPlayer closestPlayer(EntityParasiteBase parasite, List<EntityPlayer> players, double range) {
        EntityPlayer closest = null;
        double closestDistSq = range * range;
        for (EntityPlayer player : players) {
            if (player.isDead || player.world != parasite.world) continue;
            double distSq = parasite.getDistanceSq(player);
            if (distSq <= closestDistSq) {
                closest = player;
                closestDistSq = distSq;
            }
        }
        return closest;
    }
}
