package srpmixins.sourcedim.biomes;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import srpmixins.sourcedim.SRPWorldProvider;

/**
 * Makes some biomes of the source dimension more crowded: every natural parasite spawn there has a chance
 * ({@link SourceBiomes.Settings#extraSpawnChance}) to bring a second parasite of the same kind right next to it.
 * The extra one doesn't count for the current spawn cycle, but for the mob cap in the next one, so it can't snowball.
 */
public class SourceSpawnHandler {

    /** How far (horizontally) from the first parasite the extra one may spawn. */
    private static final int EXTRA_SPAWN_RANGE = 2;

    private static final int EXTRA_SPAWN_TRIES = 4;

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onSpecialSpawn(LivingSpawnEvent.SpecialSpawn event) {
        World world = event.getWorld();
        if (world.isRemote || event.getSpawner() != null || !SRPWorldProvider.isSourceDimension(world)) return;
        if (!(event.getEntityLiving() instanceof EntityParasiteBase)) return;

        EntityLiving first = (EntityLiving) event.getEntityLiving();
        BlockPos pos = new BlockPos(event.getX(), event.getY(), event.getZ());
        double chance = SourceBiomes.settings(world.getBiome(pos)).extraSpawnChance;
        if (chance <= 0 || world.rand.nextDouble() >= chance) return;

        for (int i = 0; i < EXTRA_SPAWN_TRIES; i++) {
            Entity created = EntityList.newEntity(first.getClass(), world);
            if (!(created instanceof EntityLiving)) return;
            EntityLiving extra = (EntityLiving) created;
            double x = event.getX() + world.rand.nextInt(2 * EXTRA_SPAWN_RANGE + 1) - EXTRA_SPAWN_RANGE;
            double z = event.getZ() + world.rand.nextInt(2 * EXTRA_SPAWN_RANGE + 1) - EXTRA_SPAWN_RANGE;
            extra.setLocationAndAngles(x, event.getY(), z, world.rand.nextFloat() * 360.0F, 0.0F);
            if (!extra.getCanSpawnHere() || !extra.isNotColliding()) continue;

            extra.onInitialSpawn(world.getDifficultyForLocation(new BlockPos(extra)), null);
            world.spawnEntity(extra);
            return;
        }
    }
}
