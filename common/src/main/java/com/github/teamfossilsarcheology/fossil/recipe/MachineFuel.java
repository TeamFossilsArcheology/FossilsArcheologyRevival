package com.github.teamfossilsarcheology.fossil.recipe;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

/**
 * Data driven fuel for a machine. Defines which items can be used as fuel and how long they burn
 * <p>
 * Not a real recipe just using the vanilla recipe loader
 *
 * @see ModRecipes#getFuelDuration(Level, RecipeType, ItemStack)
 */
public class MachineFuel implements Recipe<Container> {
    private final ResourceLocation id;
    private final Ingredient fuel;
    private final int duration;
    private final Serializer serializer;

    protected MachineFuel(ResourceLocation id, Ingredient fuel, int duration, Serializer serializer) {
        this.id = id;
        this.fuel = fuel;
        this.duration = duration;
        this.serializer = serializer;
    }

    @Override
    public boolean matches(Container container, @NotNull Level level) {
        return fuel.test(container.getItem(0));
    }

    @Override
    public @NotNull ItemStack assemble(@NotNull Container container, @NotNull RegistryAccess registryAccess) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return false;
    }

    @Override
    public @NotNull ItemStack getResultItem(@NotNull RegistryAccess registryAccess) {
        return ItemStack.EMPTY;
    }

    @Override
    public @NotNull NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, fuel);
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public @NotNull ResourceLocation getId() {
        return id;
    }

    @Override
    public @NotNull RecipeSerializer<?> getSerializer() {
        return serializer;
    }

    @Override
    public @NotNull RecipeType<?> getType() {
        return serializer.type.get();
    }

    public Ingredient getFuel() {
        return fuel;
    }

    public int getDuration() {
        return duration;
    }

    public static class Serializer implements RecipeSerializer<MachineFuel> {
        private final Supplier<RecipeType<MachineFuel>> type;

        public Serializer(Supplier<RecipeType<MachineFuel>> type) {
            this.type = type;
        }

        @Override
        public @NotNull MachineFuel fromJson(@NotNull ResourceLocation recipeId, @NotNull JsonObject json) {
            JsonElement fuelJson = GsonHelper.isArrayNode(json, "fuel") ? GsonHelper.getAsJsonArray(json, "fuel") : GsonHelper.getAsJsonObject(json, "fuel");
            Ingredient fuel = Ingredient.fromJson(fuelJson);
            int duration = GsonHelper.getAsInt(json, "duration");
            if (duration <= 0) {
                throw new JsonParseException("Fuel duration must be positive but was " + duration + " in " + recipeId);
            }
            return new MachineFuel(recipeId, fuel, duration, this);
        }

        @Override
        public @NotNull MachineFuel fromNetwork(@NotNull ResourceLocation recipeId, @NotNull FriendlyByteBuf buffer) {
            Ingredient fuel = Ingredient.fromNetwork(buffer);
            int duration = buffer.readVarInt();
            return new MachineFuel(recipeId, fuel, duration, this);
        }

        @Override
        public void toNetwork(@NotNull FriendlyByteBuf buffer, MachineFuel recipe) {
            recipe.fuel.toNetwork(buffer);
            buffer.writeVarInt(recipe.duration);
        }
    }
}
