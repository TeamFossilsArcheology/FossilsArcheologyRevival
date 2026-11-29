package com.github.teamfossilsarcheology.fossil.fabric.compat.emi;

import com.github.teamfossilsarcheology.fossil.recipe.AnalyzerRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;

public class AnalyzerEmiRecipe extends MultiOutputEmiRecipe<AnalyzerRecipe> {
    public AnalyzerEmiRecipe(AnalyzerRecipe recipe) {
        super(recipe);
    }

    @Override
    public EmiRecipeCategory getCategory() {
        return FossilEmiPlugin.ANALYZER_CATEGORY;
    }
}
