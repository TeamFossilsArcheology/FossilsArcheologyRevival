package com.github.teamfossilsarcheology.fossil.forge.data.providers;

import com.github.teamfossilsarcheology.fossil.food.FoodValueProvider;
import net.minecraft.data.DataGenerator;
import org.jetbrains.annotations.NotNull;


public class ModFoodValueProvider extends FoodValueProvider {

    public ModFoodValueProvider(DataGenerator generator) {
        super(generator, false);
    }

    protected void buildFoodValues() {
        //Moved to https://github.com/TeamFossilsArcheology/FossilsArcheologyCompat
    }

    @Override
    public @NotNull String getName() {
        return "Fossil Food Values";
    }
}
