package srpmixins.sourcedim.portal;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.ITeleporter;

/** Puts entities into the portal ball at their x/z in the destination dimension, see {@link SourcePortals}. */
public class SourceTeleporter implements ITeleporter {
    @Override
    public void placeEntity(World world, Entity entity, float yaw) {
        BlockPos arrival = SourcePortals.getArrivalPosition((WorldServer) world, entity.posX, entity.posY, entity.posZ);
        entity.motionX = entity.motionY = entity.motionZ = 0.0D;
        entity.fallDistance = 0.0F;
        entity.setLocationAndAngles(arrival.getX() + 0.5D, arrival.getY(), arrival.getZ() + 0.5D, yaw, entity.rotationPitch);
    }
}
