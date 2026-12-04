package com.github.teamfossilsarcheology.fossil.compat.rei;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.recipe.WorktableRecipe;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.entry.EntryStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeManager;

public class WorktableDisplay extends WithFuelDisplay {
    public static final CategoryIdentifier<WorktableDisplay> ID = CategoryIdentifier.of(FossilMod.location("worktable"));

    public WorktableDisplay(WorktableRecipe recipe, RecipeManager recipeManager) {
        super(recipe, recipeManager);
    }

    protected WorktableDisplay(EntryIngredient input, EntryIngredient fuel, EntryStack<?> output, ResourceLocation location, int duration) {
        super(input, fuel, output, location, duration);
    }

    @Override
    public CategoryIdentifier<?> getCategoryIdentifier() {
        return ID;
    }
}
