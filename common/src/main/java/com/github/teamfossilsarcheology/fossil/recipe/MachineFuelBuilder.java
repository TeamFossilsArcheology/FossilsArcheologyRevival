package com.github.teamfossilsarcheology.fossil.recipe;

import com.google.gson.JsonObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

public class MachineFuelBuilder {
    private final String modId;
    private final String folder;
    private final MachineFuel.Serializer serializer;
    private final ItemLike fuel;
    private final int duration;

    private MachineFuelBuilder(String modId, String folder, MachineFuel.Serializer serializer, ItemLike fuel, int duration) {
        this.modId = modId;
        this.folder = folder;
        this.serializer = serializer;
        this.fuel = fuel;
        this.duration = duration;
    }

    public static MachineFuelBuilder cultureVat(String modId, ItemLike fuel, int duration) {
        return new MachineFuelBuilder(modId, "culture_vat_fuel", ModRecipes.CULTURE_VAT_FUEL_SERIALIZER.get(), fuel, duration);
    }

    public static MachineFuelBuilder worktable(String modId, ItemLike fuel, int duration) {
        return new MachineFuelBuilder(modId, "worktable_fuel", ModRecipes.WORKTABLE_FUEL_SERIALIZER.get(), fuel, duration);
    }

    public void save(Consumer<FinishedRecipe> consumer) {
        ResourceLocation id = new ResourceLocation(modId, folder + "/" + BuiltInRegistries.ITEM.getKey(fuel.asItem()).getPath());
        consumer.accept(new Result(id, Ingredient.of(fuel), duration, serializer));
    }

    public record Result(ResourceLocation id, Ingredient fuel, int duration, RecipeSerializer<?> serializer) implements FinishedRecipe {

        @Override
        public void serializeRecipeData(JsonObject json) {
            json.add("fuel", fuel.toJson());
            json.addProperty("duration", duration);
        }

        @Override
        public @NotNull ResourceLocation getId() {
            return id;
        }

        @Override
        public @NotNull RecipeSerializer<?> getType() {
            return serializer;
        }

        @Nullable
        @Override
        public JsonObject serializeAdvancement() {
            return null;
        }

        @Nullable
        @Override
        public ResourceLocation getAdvancementId() {
            return null;
        }
    }
}
