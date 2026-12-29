package srpmixins.compat;

import energon.srpextra.entity.IWaterParasite;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;

public class SRPExtraCompat {
    public static boolean isWaterParasite(Entity entity) {
        return entity instanceof IWaterParasite;
    }

    public static boolean isWaterParasite(Class<? extends EntityLiving> entityClass) {
        return IWaterParasite.class.isAssignableFrom(entityClass);
    }
}
