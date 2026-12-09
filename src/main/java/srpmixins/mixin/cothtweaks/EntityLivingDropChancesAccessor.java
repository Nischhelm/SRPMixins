package srpmixins.mixin.cothtweaks;

import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.EntityLiving;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.CothFixes;
import srpmixins.util.SupportsLatestSRP;

@SupportsLatestSRP
@Mixin(EntityLiving.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = CothFixes.DIR, defaultEnabled = true,
        name = CothFixes.DROP_PICKED_UP_ITEMS_ON_CONVERSION
)
public interface EntityLivingDropChancesAccessor {
    @Accessor("inventoryHandsDropChances")
    float[] srpmixins$getHandsDropChances();

    @Accessor("inventoryArmorDropChances")
    float[] srpmixins$getArmorDropChances();
}
