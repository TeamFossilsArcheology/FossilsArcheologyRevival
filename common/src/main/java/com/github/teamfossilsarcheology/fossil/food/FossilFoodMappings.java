package com.github.teamfossilsarcheology.fossil.food;

import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfo;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricMobType;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.VanillaEntityInfo;
import net.minecraft.world.level.ItemLike;

public class FossilFoodMappings {
    public static void register() {
        FoodMappingsManager.INSTANCE.listen(manager -> {
            for (PrehistoricEntityInfo info : PrehistoricEntityInfo.values()) {
                if (info.mobType == PrehistoricMobType.FISH) {
                    if (info.eggItem != null) manager.addItem(FoodType.FISH, (ItemLike) info.eggItem, 20);
                    if (info.foodItem != null) manager.addItem(FoodType.FISH, info.foodItem);
                    if (info.cookedFoodItem != null) manager.addItem(FoodType.FISH, info.cookedFoodItem);
                } else {
                    if (info.foodItem != null) manager.addItem(FoodType.MEAT, info.foodItem);
                    if (info.cookedFoodItem != null) manager.addItem(FoodType.MEAT, info.cookedFoodItem);
                }
                if (info.mobType == PrehistoricMobType.BIRD) {
                    manager.addItem(FoodType.EGG, (ItemLike) info.cultivatedBirdEggItem, 15);
                    manager.addItem(FoodType.EGG, (ItemLike) info.birdEggItem, 10);
                }
            }
            for (VanillaEntityInfo info : VanillaEntityInfo.values()) {
                if (info.mobType == PrehistoricMobType.VANILLA_BIRD) {
                    manager.addItem(FoodType.EGG, (ItemLike) info.cultivatedBirdEggItem, 15);
                }
            }
        });
    }
}
