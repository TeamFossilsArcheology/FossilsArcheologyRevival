package com.github.teamfossilsarcheology.fossil.item;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class FoodBucketItem extends Item {
    public FoodBucketItem(Properties properties) {
        super(properties);
    }

    @Override
    public @NotNull ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        ItemStack result = super.finishUsingItem(stack, level, livingEntity);
        if (livingEntity instanceof Player player && player.getAbilities().instabuild) {
            return result;
        }
        if (result.isEmpty()) {
            return new ItemStack(Items.BUCKET);
        }
        if (livingEntity instanceof Player player && !player.getInventory().add(new ItemStack(Items.BUCKET))) {
            player.drop(new ItemStack(Items.BUCKET), false);
        }
        return result;
    }
}
