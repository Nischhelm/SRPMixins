package srpmixins.mixin.cothtweaks;

import net.minecraft.entity.EntityLiving;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EntityLiving.class)
public interface EntityLivingDropChancesAccessor {
    @Accessor("inventoryHandsDropChances")
    float[] srpmixins$getHandsDropChances();

    @Accessor("inventoryArmorDropChances")
    float[] srpmixins$getArmorDropChances();
}
