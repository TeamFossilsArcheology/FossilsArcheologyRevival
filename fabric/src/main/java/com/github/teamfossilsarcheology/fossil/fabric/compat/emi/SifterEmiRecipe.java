package com.github.teamfossilsarcheology.fossil.fabric.compat.emi;

import com.github.teamfossilsarcheology.fossil.recipe.SifterRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;

public class SifterEmiRecipe extends MultiOutputEmiRecipe<SifterRecipe> {
    public SifterEmiRecipe(SifterRecipe recipe) {
        super(recipe);
    }

    @Override
    public EmiRecipeCategory getCategory() {
        return FossilEmiPlugin.SIFTER_CATEGORY;
    }
}
