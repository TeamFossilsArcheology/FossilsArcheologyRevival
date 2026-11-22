package com.github.teamfossilsarcheology.fossil.recipe;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.inventory.AnalyzerMenu;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.NotNull;

import java.util.NavigableMap;
import java.util.TreeMap;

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

    public static class Builder {

        public final ItemLike item;
        private final NavigableMap<Double, ItemStack> map = new TreeMap<>();
        private double total;
        private int duration = AnalyzerMenu.DEFAULT_DURATION;

        public Builder(ItemLike item) {
            this.item = item;
        }

        public Builder addOutput(ItemLike itemLike, double weight) {
            total += weight;
            map.put(total, new ItemStack(itemLike));
            return this;
        }

        public Builder duration(int duration) {
            this.duration = duration;
            return this;
        }

        public AnalyzerRecipe build() {
            return new AnalyzerRecipe(FossilMod.location(item.toString()), Ingredient.of(item), map, duration);
        }
    }
}
