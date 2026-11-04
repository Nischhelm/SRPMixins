package srpmixins.sourcedim.roots;

import srpmixins.config.SRPMixinsConfigHandler;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.init.SRPSounds;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import srpmixins.sourcedim.SRPWorldProvider;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Starting to mine a root's core makes the parasites around it aware of the player.
 * <p>
 * Setting a target is cheap, but every mob then starts pathfinding, which isn't. So the parasites get alerted a few
 * per tick, closest first, which also looks like a wave of awareness spreading out from the root.
 */
public class RootAlert {

    private static final Map<UUID, Long> lastAlert = new HashMap<>();
    private static final List<PendingAlert> pending = new ArrayList<>();

    private static class PendingAlert {
        final EntityPlayer player;
        final Deque<EntityParasiteBase> parasites;

        PendingAlert(EntityPlayer player, Deque<EntityParasiteBase> parasites) {
            this.player = player;
            this.parasites = parasites;
        }
    }

    @SubscribeEvent
    public void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        World world = event.getWorld();
        EntityPlayer player = event.getEntityPlayer();
        if (world.isRemote || player.isCreative() || !SRPWorldProvider.isSourceDimension(world)) return;
        if (!isRootCore(world, event.getPos())) return;

        long now = world.getTotalWorldTime();
        Long last = lastAlert.get(player.getUniqueID());
        if (last != null && now - last < SRPMixinsConfigHandler.tweaks.sourcedim.roots.alertCooldown) return;
        lastAlert.put(player.getUniqueID(), now);

        BlockPos core = event.getPos();
        world.playSound(null, core, SRPSounds.SCENTWAVE, SoundCategory.HOSTILE, 2.0F, 0.7F);

        List<EntityParasiteBase> parasites = world.getEntitiesWithinAABB(EntityParasiteBase.class, new AxisAlignedBB(core).grow(SRPMixinsConfigHandler.tweaks.sourcedim.roots.alertRadius));
        parasites.sort(Comparator.comparingDouble(p -> p.getDistanceSq(core)));
        pending.add(new PendingAlert(player, new ArrayDeque<>(parasites)));
    }

    private static boolean isRootCore(World world, BlockPos pos) {
        for (SourceRootData.Root root : SourceRootData.get(world).roots)
            if (!root.pendingKill && pos.equals(root.rootCorePos)) return true;
        return false;
    }

    /** Called every tick by the source dimension's world tick. */
    static void tick() {
        for (Iterator<PendingAlert> it = pending.iterator(); it.hasNext(); ) {
            PendingAlert alert = it.next();
            EntityPlayer player = alert.player;
            if (player.isDead || !SRPWorldProvider.isSourceDimension(player.world)) {
                it.remove();
                continue;
            }

            int alerted = 0;
            while (alerted < Math.max(1, SRPMixinsConfigHandler.tweaks.sourcedim.roots.alertsPerTick) && !alert.parasites.isEmpty()) {
                EntityParasiteBase parasite = alert.parasites.poll();
                if (parasite.isDead || parasite.world != player.world || parasite.getAttackTarget() == player) continue;
                //Mobs drop targets beyond their follow range right away, so they'd just waste a pathfinding attempt
                IAttributeInstance followRange = parasite.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE);
                double range = followRange != null ? followRange.getAttributeValue() : 16.0D;
                if (parasite.getDistanceSq(player) > range * range) continue;

                parasite.setAttackTarget(player);
                alerted++;
            }
            if (alert.parasites.isEmpty()) it.remove();
        }
    }
}
