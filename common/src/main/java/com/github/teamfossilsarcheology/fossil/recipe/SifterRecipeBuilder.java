package com.github.teamfossilsarcheology.fossil.recipe;

import com.github.teamfossilsarcheology.fossil.inventory.SifterMenu;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.NotNull;

import java.util.NavigableMap;
import java.util.function.Consumer;

public class SifterRecipeBuilder extends MultiOutputAndSlotsRecipeBuilder<SifterRecipeBuilder> {
    public SifterRecipeBuilder(String modId, ItemLike itemInput, int duration) {
        super(modId, itemInput, duration);
    }
    public SifterRecipeBuilder(String modId, ItemLike itemInput) {
        this(modId, itemInput, SifterMenu.DEFAULT_DURATION);
    }

    public SifterRecipeBuilder(String modId, TagKey<Item> tagInput, int duration) {
        super(modId, tagInput, duration);
    }

    public SifterRecipeBuilder(String modId, TagKey<Item> tagInput) {
        this(modId, tagInput, SifterMenu.DEFAULT_DURATION);
    }

    @Override
    public void save(Consumer<FinishedRecipe> consumer, @NotNull ResourceLocation recipeId) {
        consumer.accept(new Result(recipeId, itemInput != null ? Ingredient.of(itemInput) : Ingredient.of(tagInput), weightedOutputs, total, nothingWeight, duration));
    }

    @Override
    protected ResourceLocation getDefaultRecipeId() {
        if (itemInput != null) {
            return new ResourceLocation(modId, "sifter/" + BuiltInRegistries.ITEM.getKey(itemInput.asItem()).getPath());
        } else if (tagInput != null) {
            return new ResourceLocation(modId, "sifter/" + tagInput.location().getPath());
        }
        return BuiltInRegistries.ITEM.getKey(Items.ENDER_PEARL);
    }

    public static class Result extends MultiOutputAndSlotsRecipeBuilder.Result {

        public Result(ResourceLocation recipeLocation, Ingredient input, NavigableMap<ItemHolder, Double> weightedOutputs, double total, double nothingWeight, int duration) {
            super(recipeLocation, input, weightedOutputs, total, nothingWeight, duration, SifterMenu.DEFAULT_DURATION);
        }

        @Override
        public @NotNull RecipeSerializer<?> getType() {
            return SifterRecipe.Serializer.INSTANCE;
        }
    }
}
