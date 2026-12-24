package com.github.teamfossilsarcheology.fossil.fabric.mixin;

import com.github.teamfossilsarcheology.fossil.enchantment.EnchantmentUtil;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * The higher priority prevents a crash when injecting into the overwritten method and require = 0 lets the injection be skipped.
 * Needed for mods like Apotheosis (doesn't exist on Fabric but won't hurt)
 */
@Mixin(value = EnchantmentHelper.class, priority = 1100)
public class EnchantmentHelperMixin {

    @Inject(method = "getAvailableEnchantmentResults", require = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/enchantment/Enchantment;getMaxLevel()I"))
    private static void increaseMaxLevelForScarabBow(int level, ItemStack stack, boolean allowTreasure, CallbackInfoReturnable<List<EnchantmentInstance>> cir, @Local List<EnchantmentInstance> list, @Local Enchantment enchantment) {
        EnchantmentUtil.increaseMaxLevelForTable(level, stack, list, enchantment);
    }
}
