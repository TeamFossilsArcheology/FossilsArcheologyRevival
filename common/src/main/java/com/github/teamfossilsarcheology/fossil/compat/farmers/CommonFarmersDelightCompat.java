package com.github.teamfossilsarcheology.fossil.compat.farmers;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.util.ModConstants;
import dev.architectury.platform.Platform;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;

import java.util.List;

/**
 * Safe to call if mob not loaded
 */
public class CommonFarmersDelightCompat {
    public static final String COOKED_EGG_RECIPES = "cookable_eggs_to_cooked_egg";

    public static void removeConflictingRecipes(RecipeManager recipeManager) {
        if (!Platform.isModLoaded(ModConstants.FARMERS)) {
            return;
        }
        List<Recipe<?>> recipes = recipeManager.getRecipes().stream().filter(recipe -> !isConflicting(recipe.getId())).toList();
        int removed = recipeManager.getRecipes().size() - recipes.size();
        if (removed > 0) {
            recipeManager.replaceRecipes(recipes);
            FossilMod.LOGGER.info("Farmer's Delight detected and {} incompatible recipes removed.", removed);
        }
    }

    private static boolean isConflicting(ResourceLocation id) {
        return id.getNamespace().equals(FossilMod.MOD_ID) && id.getPath().startsWith(COOKED_EGG_RECIPES);
    }
}
