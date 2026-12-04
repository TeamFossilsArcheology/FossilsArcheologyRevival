package com.github.teamfossilsarcheology.fossil.compat;

import com.github.teamfossilsarcheology.fossil.recipe.MachineFuel;
import com.github.teamfossilsarcheology.fossil.recipe.ModRecipes;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import org.jetbrains.annotations.Nullable;

import java.text.DecimalFormat;

public class RecipeCompatUtil {
    private static final DecimalFormat SECONDS = new DecimalFormat("#.##");

    public static Component recipeDuration(int ticks) {
        return Component.translatable("rei.fossil.recipe_duration", SECONDS.format(ticks / 20d));
    }

    @Nullable
    public static Component fuelDuration(RecipeType<MachineFuel> fuelType, ItemStack fuel) {
        int ticks = ModRecipes.getFuelDuration(Minecraft.getInstance().level, fuelType, fuel);
        if (ticks <= 0) {
            return null;
        }
        return Component.translatable("rei.fossil.fuel_duration", SECONDS.format(ticks / 20d));
    }
}
