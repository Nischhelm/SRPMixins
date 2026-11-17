package srpmixins.compat.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.IModRegistry;
import mezz.jei.api.JEIPlugin;
import mezz.jei.api.recipe.VanillaRecipeCategoryUid;
import srpmixins.config.ConfigHandler;
import srpmixins.recipe.RemoveAdaptationRecipe;

import javax.annotation.Nonnull;

@JEIPlugin
public class SRPMixinsJEIPlugin implements IModPlugin {
    @Override
    public void register(@Nonnull IModRegistry registry) {
        if(!ConfigHandler.tweaks.adaptation.adaptationResetItem.isEmpty())
            registry.handleRecipes(RemoveAdaptationRecipe.class, RemoveAdaptationRecipeWrapper::new, VanillaRecipeCategoryUid.CRAFTING);
    }
}
