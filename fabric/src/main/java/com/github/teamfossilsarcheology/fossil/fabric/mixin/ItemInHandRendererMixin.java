package com.github.teamfossilsarcheology.fossil.fabric.mixin;

import com.github.teamfossilsarcheology.fossil.item.ModItems;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {

    @WrapOperation(method = "evaluateWhichHandsToRender", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"))
    private static boolean addScarabBowCheck(ItemStack itemStack, Item item, Operation<Boolean> original) {
        if (item == Items.BOW && itemStack.is(ModItems.SCARAB_BOW.get())) {
            return true;
        }
        return original.call(itemStack, item);
    }

    @WrapOperation(method = "selectionUsingItemWhileHoldingBowLike", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"))
    private static boolean addScarabBowCheck2(ItemStack itemStack, Item item, Operation<Boolean> original) {
        if (item == Items.BOW && itemStack.is(ModItems.SCARAB_BOW.get())) {
            return true;
        }
        return original.call(itemStack, item);
    }
}
