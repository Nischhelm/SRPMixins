package srpmixins.mixin.features;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPMalleable;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.FoodStealBlacklistHelper;
import srpmixins.util.SupportsLatestSRP;

//SRP 1.10+ moved attackEntityAsMobFood from EntityPMalleable to EntityParasiteBase
@SupportsLatestSRP
@Mixin({EntityPMalleable.class, EntityParasiteBase.class})
public abstract class FoodStealBlacklist {
    @WrapOperation(
            method = "attackEntityAsMobFood",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;getItem()Lnet/minecraft/item/Item;", remap = true),
            remap = false
    )
    private Item srpmixins_blacklistSomeFoods(ItemStack stack, Operation<Item> original) {
        return FoodStealBlacklistHelper.filterStealableFood(stack, original.call(stack));
    }
}
