package com.github.teamfossilsarcheology.fossil.fabric.mixin;

import com.github.teamfossilsarcheology.fossil.enchantment.EnchantmentUtil;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ExperienceOrb.class)
public class ExperienceOrbMixin {

    @ModifyExpressionValue(method = "repairPlayerItems", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ExperienceOrb;xpToDurability(I)I"))
    private int increaseMendingRepair(int durability, @Local ItemStack stack) {
        return EnchantmentUtil.hasImprovedMending(stack) ? durability * 3 / 2 : durability;
    }

    @WrapOperation(method = "repairPlayerItems", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ExperienceOrb;durabilityToXp(I)I"))
    private int adjustMendingCost(ExperienceOrb orb, int durability, Operation<Integer> original, @Local ItemStack stack) {
        return original.call(orb, EnchantmentUtil.hasImprovedMending(stack) ? durability * 2 / 3 : durability);
    }
}
