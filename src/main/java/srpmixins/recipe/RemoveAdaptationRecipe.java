package srpmixins.recipe;

import com.dhanantry.scapeandrunparasites.init.SRPItems;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.common.crafting.IShapedRecipe;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistryEntry;
import srpmixins.capability.adaptation.CapabilityAdaptationHandler;
import srpmixins.capability.adaptation.ICapabilityAdaptation;
import srpmixins.config.ConfigHandler;

import javax.annotation.Nonnull;

public class RemoveAdaptationRecipe extends IForgeRegistryEntry.Impl<IRecipe> implements IShapedRecipe {
    private ItemStack outputStack = ItemStack.EMPTY;

    @Override
    public boolean matches(InventoryCrafting inv, @Nonnull World unused) {
        if(!isAdaptingArmor(inv.getStackInSlot(4).getItem())) return false;
        for(int i : new int[]{0,2,6,8}) {
            ItemStack stack = inv.getStackInSlot(i);
            if(stack.isEmpty() && ConfigHandler.tweaks.adaptation.adaptationResetItemTwo.isEmpty()) continue;
            if(!matchesConfigItem(stack, ConfigHandler.tweaks.adaptation.adaptationResetItemTwo)) return false;
        }
        for(int i : new int[]{1,3,5,7}) {
            ItemStack stack = inv.getStackInSlot(i);
            if(!matchesConfigItem(stack, ConfigHandler.tweaks.adaptation.adaptationResetItem)) return false;
        }

        outputStack = inv.getStackInSlot(4).copy();
        return true;
    }

    private static boolean matchesConfigItem(ItemStack stack, String configItem) {
        if(stack.isEmpty()) return false;
        ResourceLocation loc = stack.getItem().getRegistryName();
        if(loc == null) return false;
        String[] split = configItem.split(":");
        int meta = 0;
        if(split.length > 2) {
            try {
                meta = Integer.parseInt(split[2]);
            } catch(NumberFormatException e) {
                return false;
            }
        }
        if(split.length < 2 || !loc.toString().equals(split[0] + ":" + split[1])) return false;
        return stack.getMetadata() == meta;
    }

    public static ItemStack getConfigItemStack(String configItem) {
        String[] split = configItem.split(":");
        if(split.length < 2) return ItemStack.EMPTY;
        int meta = 0;
        if(split.length > 2) {
            try {
                meta = Integer.parseInt(split[2]);
            } catch(NumberFormatException e) {
                return ItemStack.EMPTY;
            }
        }
        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(split[0], split[1]));
        if(item == null) return ItemStack.EMPTY;
        return new ItemStack(item, 1, meta);
    }

    public static boolean isAdaptingArmor(Item item) {
        if(!(item instanceof ItemArmor)) return false;
        ItemArmor.ArmorMaterial material = ((ItemArmor) item).getArmorMaterial();
        return material == SRPItems.ARMOR_LIVING || material == SRPItems.ARMOR_SENTIENT;
    }

    @Override
    @Nonnull
    public ItemStack getRecipeOutput() {
        ICapabilityAdaptation capAdaptation = outputStack.getCapability(CapabilityAdaptationHandler.CAP_ADAPTATION, null);
        if(capAdaptation != null)
            capAdaptation.resetAdaptations();
        else if(outputStack.hasTagCompound()) {
            NBTTagCompound nbt = outputStack.getTagCompound();
            nbt.removeTag("sprresistances");
            nbt.removeTag("sprresistancei");
            nbt.removeTag("sprresistanceb");
        }
        return outputStack;
    }

    @Override
    @Nonnull
    public ItemStack getCraftingResult(@Nonnull InventoryCrafting inv) {
        return this.getRecipeOutput().copy();
    }

    @Override
    public int getRecipeWidth() {
        return 3;
    }

    @Override
    public int getRecipeHeight() {
        return 3;
    }

    @Override
    public boolean canFit(int width, int height) {
        return width == 3 && height == 3;
    }
}
