package srpmixins.util;

import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import srpmixins.config.ConfigHandler;

public abstract class FoodStealBlacklistHelper {
    /** Returns AIR for foods that parasites aren't allowed to steal, so SRP's isFood check fails */
    public static Item filterStealableFood(ItemStack stack, Item item) {
        if(!(item instanceof ItemFood)) return item;
        ResourceLocation loc = ForgeRegistries.ITEMS.getKey(item);
        if(loc == null) return item;
        String name = loc.toString();
        int metadata = stack.getMetadata();
        boolean isInList = ConfigHandler.tweaks.items.foodBlacklist.containsKey(name);
        int listedMetadata = ConfigHandler.tweaks.items.foodBlacklist.getOrDefault(name, -2);

        //true if item is in list with either metadata -1 (no metadata defined, any) or listed with the current metadata
        //false if item is not in list or listed but with different metadata
        boolean metadataIsListed = isInList && (listedMetadata == -1 || listedMetadata == metadata);

        //if item is listed with its metadata (or any) and it's a blacklist, return AIR, fail the isFood test after this
        //or if item is not listed at all or listed with different metadata and it's a whitelist, return AIR to also fail
        if(ConfigHandler.tweaks.items.foodBlacklistIsWhitelist != metadataIsListed) return Items.AIR;
        //otherwise just continue on
        return item;
    }
}
