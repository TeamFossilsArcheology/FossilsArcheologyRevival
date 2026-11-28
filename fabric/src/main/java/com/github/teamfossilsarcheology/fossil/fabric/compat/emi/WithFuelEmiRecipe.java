package com.github.teamfossilsarcheology.fossil.fabric.compat.emi;

import com.github.teamfossilsarcheology.fossil.recipe.MachineFuel;
import com.github.teamfossilsarcheology.fossil.recipe.ModRecipes;
import com.github.teamfossilsarcheology.fossil.recipe.WithFuelRecipe;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeManager;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public abstract class WithFuelEmiRecipe<T extends WithFuelRecipe> implements EmiRecipe {
    private final ResourceLocation id;
    protected final EmiIngredient input;
    protected final EmiIngredient fuel;
    protected final EmiStack output;
    protected final T recipe;
    protected final int fuelDuration;

    protected WithFuelEmiRecipe(T recipe, RecipeManager recipeManager) {
        this.id = recipe.getId();
        this.input = EmiIngredient.of(recipe.getInput());
        Ingredient displayFuel = ModRecipes.getDisplayFuel(recipeManager, recipe);
        this.fuel = EmiIngredient.of(displayFuel);
        this.output = EmiStack.of(recipe.getResultItem());
        this.recipe = recipe;
        ItemStack[] fuelItems = displayFuel.getItems();
        int duration = 0;
        if (fuelItems.length > 0) {
            for (MachineFuel machineFuel : recipeManager.getAllRecipesFor(recipe.getFuelType())) {
                if (machineFuel.getDuration() > duration && machineFuel.getFuel().test(fuelItems[0])) {
                    duration = machineFuel.getDuration();
                }
            }
        }
        this.fuelDuration = duration;
    }

    @Override
    public @Nullable ResourceLocation getId() {
        return id;
    }

    @Override
    public List<EmiIngredient> getInputs() {
        return List.of(input);
    }

    @Override
    public List<EmiStack> getOutputs() {
        return List.of(output);
    }

    @Override
    public int getDisplayWidth() {
        return 96;
    }

    @Override
    public int getDisplayHeight() {
        return 55;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        widgets.addSlot(input, 0, 0).output(true);
        widgets.addSlot(fuel, 39, 37);
        widgets.addSlot(output, 70, 0).output(true).recipeContext(this);
    }

    @Override
    public boolean supportsRecipeTree() {
        return false;
    }
}
