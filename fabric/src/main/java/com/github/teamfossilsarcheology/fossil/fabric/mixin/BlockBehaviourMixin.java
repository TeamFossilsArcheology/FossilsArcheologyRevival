package com.github.teamfossilsarcheology.fossil.fabric.mixin;

import com.github.teamfossilsarcheology.fossil.enchantment.EnchantmentUtil;
import com.google.common.collect.Lists;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(BlockBehaviour.class)
public abstract class BlockBehaviourMixin {

    @Inject(method = "getDrops", at = @At("HEAD"), cancellable = true)
    private void applyImprovedSilkTouch(BlockState state, LootContext.Builder builder, CallbackInfoReturnable<List<ItemStack>> cir) {
        ItemStack tool = builder.getOptionalParameter(LootContextParams.TOOL);
        if (tool == null || !EnchantmentUtil.hasImprovedSilkTouch(tool)) {
            return;
        }
        if (EnchantmentUtil.dropsSelfWithImprovedSilkTouch(state)) {
            cir.setReturnValue(Lists.newArrayList(new ItemStack(state.getBlock())));
        } else if (EnchantmentUtil.isShearedWithImprovedSilkTouch(state)) {
            builder.withParameter(LootContextParams.TOOL, new ItemStack(Items.SHEARS));
        }
    }
}
