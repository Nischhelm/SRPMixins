package srpmixins.handlers;

import com.dhanantry.scapeandrunparasites.entity.projectile.EntityDropPod;
import com.dhanantry.scapeandrunparasites.entity.projectile.EntityProjectileBiomass;
import com.dhanantry.scapeandrunparasites.entity.projectile.EntitySRPProjectile;
import net.minecraft.entity.Entity;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class LazyChunkProjectileHandler {
    //Fired for entities that don't get ticked because they're in a lazy chunk
    @SubscribeEvent
    public static void onEntityCanUpdate(EntityEvent.CanUpdate event) {
        Entity entity = event.getEntity();
        if (entity.world.isRemote || event.getCanUpdate()) return;
        if (entity instanceof EntitySRPProjectile || entity instanceof EntityProjectileBiomass || entity instanceof EntityDropPod)
            entity.setDead();
    }
}
