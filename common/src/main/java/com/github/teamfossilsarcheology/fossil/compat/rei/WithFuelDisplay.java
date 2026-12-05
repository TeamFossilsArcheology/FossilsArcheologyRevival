package com.github.teamfossilsarcheology.fossil.compat.rei;

import com.github.teamfossilsarcheology.fossil.compat.RecipeCompatUtil;
import com.github.teamfossilsarcheology.fossil.recipe.MachineFuel;
import com.github.teamfossilsarcheology.fossil.recipe.ModRecipes;
import com.github.teamfossilsarcheology.fossil.recipe.WithFuelRecipe;
import com.google.common.collect.Lists;
import me.shedaniel.rei.api.common.display.Display;
import me.shedaniel.rei.api.common.display.DisplaySerializer;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.entry.EntryStack;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import me.shedaniel.rei.api.common.util.EntryStacks;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.Collections;
import java.util.List;
import java.util.Optional;


public abstract class WithFuelDisplay implements Display {
    protected final EntryIngredient input;
    protected final EntryIngredient fuel;
    protected final EntryStack<?> output;
    protected final ResourceLocation location;
    protected final int duration;


    protected WithFuelDisplay(WithFuelRecipe recipe, RecipeManager recipeManager) {
        this(EntryIngredients.ofIngredient(recipe.getInput()), EntryIngredients.ofIngredient(ModRecipes.getDisplayFuel(recipeManager, recipe)),
                EntryStacks.of(recipe.getResultItem(null)), recipe.getId(), recipe.getDuration());
    }

    protected WithFuelDisplay(EntryIngredient input, EntryIngredient fuel, EntryStack<?> output, ResourceLocation location, int duration) {
        this.input = input;
        this.fuel = fuel;
        this.output = output;
        this.location = location;
        this.duration = duration;
    }

    public static EntryIngredient withFuelDurations(EntryIngredient fuel, RecipeType<MachineFuel> fuelType) {
        return fuel.map(stack -> {
            if (stack.getValue() instanceof ItemStack itemStack) {
                Component duration = RecipeCompatUtil.fuelDuration(fuelType, itemStack);
                if (duration != null) {
                    return stack.copy().tooltip(duration);
                }
            }
            return stack;
        });
    }

    @Override
    public List<EntryIngredient> getInputEntries() {
        return Lists.newArrayList(input, fuel);
    }

    @Override
    public List<EntryIngredient> getOutputEntries() {
        return Collections.singletonList(EntryIngredient.of(output));
    }

    @Override
    public Optional<ResourceLocation> getDisplayLocation() {
        return Optional.of(location);
    }

    public int getDuration() {
        return duration;
    }

    public static class Serializer<T extends WithFuelDisplay> implements DisplaySerializer<T> {
        protected final Constructor<T> constructor;

        protected Serializer(Constructor<T> constructor) {
            this.constructor = constructor;
        }

        @Override
        public CompoundTag save(CompoundTag tag, T display) {
            tag.put("Input", display.input.saveIngredient());
            tag.put("Fuel", display.fuel.saveIngredient());
            tag.put("Output", display.output.saveStack());
            tag.putString("Location", display.location.toString());
            tag.putInt("Duration", display.duration);
            return tag;
        }

        @Override
        public T read(CompoundTag tag) {
            EntryIngredient input = EntryIngredient.read(tag.getList("Input", Tag.TAG_COMPOUND));
            EntryIngredient fuel = EntryIngredient.read(tag.getList("Fuel", Tag.TAG_COMPOUND));
            EntryStack<?> output = EntryStack.read(tag.getCompound("Output"));
            ResourceLocation location = new ResourceLocation(tag.getString("Location"));
            return constructor.construct(input, fuel, output, location, tag.getInt("Duration"));
        }

        @FunctionalInterface
        public interface Constructor<R> {
            R construct(EntryIngredient input, EntryIngredient fuel, EntryStack<?> output, ResourceLocation location, int duration);
        }
    }
}
