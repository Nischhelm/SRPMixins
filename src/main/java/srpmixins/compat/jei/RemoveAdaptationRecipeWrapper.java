package srpmixins.compat.jei;

import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.ingredients.VanillaTypes;
import mezz.jei.api.recipe.wrapper.IShapedCraftingRecipeWrapper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import srpmixins.config.ConfigHandler;
import srpmixins.recipe.RemoveAdaptationRecipe;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RemoveAdaptationRecipeWrapper implements IShapedCraftingRecipeWrapper {
    private final RemoveAdaptationRecipe recipe;

    public RemoveAdaptationRecipeWrapper(RemoveAdaptationRecipe recipe) {
        this.recipe = recipe;
    }

    @Override
    public void getIngredients(@Nonnull IIngredients ingredients) {
        List<ItemStack> armors = new ArrayList<>();
        for(Item item : ForgeRegistries.ITEMS)
            if(RemoveAdaptationRecipe.isAdaptingArmor(item))
                armors.add(new ItemStack(item));

        List<ItemStack> edgeItem = singletonOrEmpty(RemoveAdaptationRecipe.getConfigItemStack(ConfigHandler.tweaks.adaptation.adaptationResetItem));
        String cornerConfig = ConfigHandler.tweaks.adaptation.adaptationResetItemTwo;
        List<ItemStack> cornerItem = cornerConfig.isEmpty() ? Collections.emptyList() : singletonOrEmpty(RemoveAdaptationRecipe.getConfigItemStack(cornerConfig));

        List<List<ItemStack>> inputs = new ArrayList<>();
        for(int i = 0; i < 9; i++) {
            if(i == 4) inputs.add(armors);
            else if(i % 2 == 0) inputs.add(cornerItem);
            else inputs.add(edgeItem);
        }

        ingredients.setInputLists(VanillaTypes.ITEM, inputs);
        ingredients.setOutputLists(VanillaTypes.ITEM, Collections.singletonList(armors));
    }

    private static List<ItemStack> singletonOrEmpty(ItemStack stack) {
        return stack.isEmpty() ? Collections.emptyList() : Collections.singletonList(stack);
    }

    @Override
    @Nullable
    public ResourceLocation getRegistryName() {
        return recipe.getRegistryName();
    }

    @Override
    public int getWidth() {
        return 3;
    }

    @Override
    public int getHeight() {
        return 3;
    }
}
