package com.github.teamfossilsarcheology.fossil.mixin;

import com.github.teamfossilsarcheology.fossil.datafixers.ModDataFixers;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.HotbarManager;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(HotbarManager.class)
public abstract class HotbarManagerMixin {

    @ModifyExpressionValue(method = "save", at = @At(value = "INVOKE", target = "Lnet/minecraft/nbt/NbtUtils;addCurrentDataVersion(Lnet/minecraft/nbt/CompoundTag;)Lnet/minecraft/nbt/CompoundTag;"))
    private CompoundTag writeModDataVersion(CompoundTag compoundTag) {
        ModDataFixers.writeModDataVersion(compoundTag);
        return compoundTag;
    }
}
