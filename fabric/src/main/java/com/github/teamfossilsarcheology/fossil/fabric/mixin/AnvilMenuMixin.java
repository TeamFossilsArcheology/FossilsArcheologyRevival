package com.github.teamfossilsarcheology.fossil.fabric.mixin;

import com.github.teamfossilsarcheology.fossil.tags.ModItemTags;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Map;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin extends ItemCombinerMenu {
    protected AnvilMenuMixin(@Nullable MenuType<?> type, int containerId, Inventory playerInventory, ContainerLevelAccess access) {
        super(type, containerId, playerInventory, access);
    }

    @WrapOperation(method = "createResult", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;setEnchantments(Ljava/util/Map;Lnet/minecraft/world/item/ItemStack;)V"))
    private void increaseMaxLevelForScarabBow(Map<Enchantment, Integer> map, ItemStack stack, Operation<Void> original) {
        if (stack.is(ModItemTags.EXTRA_ENCHANT_LEVELS)) {
            ItemStack left = inputSlots.getItem(0);
            ItemStack right = inputSlots.getItem(1);
            Map<Enchantment, Integer> leftEnchantments = EnchantmentHelper.getEnchantments(left);
            Map<Enchantment, Integer> rightEnchanments = EnchantmentHelper.getEnchantments(right);
            for (Map.Entry<Enchantment, Integer> entry : map.entrySet()) {
                Enchantment enchantment = entry.getKey();
                int leftLevel = leftEnchantments.getOrDefault(enchantment, 0);
                int rightLevel = rightEnchanments.getOrDefault(enchantment, 0);
                int max = enchantment.getMaxLevel();
                int level = Math.max(leftLevel, rightLevel);
                if (leftLevel == max && rightLevel == max) {
                    level = max + 1;
                }
                if (level > entry.getValue()) {
                    entry.setValue(level);
                }
            }
        }
        original.call(map, stack);
    }
}
