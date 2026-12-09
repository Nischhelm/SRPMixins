package srpmixins.mixin.weaponfixes;

import com.dhanantry.scapeandrunparasites.init.SRPItems;
import com.dhanantry.scapeandrunparasites.item.tool.WeaponToolRangeBase;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.WeaponTweaks;
import srpmixins.util.SupportsLatestSRP;

import javax.annotation.Nonnull;

@SupportsLatestSRP
@Mixin(WeaponToolRangeBase.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = WeaponTweaks.DIR, defaultEnabled = true,
        name = WeaponTweaks.REPAIRABLE_GEAR
)
public abstract class RepairableBow extends Item {
    @Override
    public boolean getIsRepairable(ItemStack toRepair, @Nonnull ItemStack repair) {
        return toRepair.getItem() instanceof WeaponToolRangeBase && repair.getItem().equals(SRPItems.tendrons);
    }
}
