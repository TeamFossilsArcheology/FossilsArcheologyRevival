package com.github.teamfossilsarcheology.fossil.recipe;

import com.github.teamfossilsarcheology.fossil.inventory.AnalyzerMenu;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import org.jetbrains.annotations.NotNull;

import java.util.NavigableMap;

public class AnalyzerRecipe extends MultiOutputAndSlotsRecipe {

    public AnalyzerRecipe(ResourceLocation resourceLocation, Ingredient input, NavigableMap<Double, ItemStack> weightedOutputs, int duration) {
        super(resourceLocation, input, weightedOutputs, duration);
    }

    @Override
    public @NotNull RecipeSerializer<?> getSerializer() {
        return Serializer.INSTANCE;
    }

    @Override
    public @NotNull RecipeType<?> getType() {
        return Type.INSTANCE;
    }

    public static class Type implements RecipeType<AnalyzerRecipe> {
        public static final Type INSTANCE = new Type();

        private Type() {
        }
    }

    public static class Serializer extends MultiOutputAndSlotsRecipe.Serializer<AnalyzerRecipe> {
        public static final AnalyzerRecipe.Serializer INSTANCE = new AnalyzerRecipe.Serializer(AnalyzerRecipe::new);

        public Serializer(Constructor<AnalyzerRecipe> constructor) {
            super(constructor, AnalyzerMenu.DEFAULT_DURATION);
        }
    }
}
