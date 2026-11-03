package com.github.teamfossilsarcheology.fossil.fabric.mixin;

import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {

    @Shadow
    @Nullable
    public LocalPlayer player;

    @Inject(method = "startAttack", at = @At(value = "HEAD"), cancellable = true)
    private void replaceAttackWhenRiding(CallbackInfoReturnable<Boolean> cir) {
        if (player == null || !(player.getVehicle() instanceof Prehistoric dino)) {
            return;
        }
        dino.attackSystem.startRidingAttack();
        cir.setReturnValue(false);
    }

    @Inject(method = "continueAttack", at = @At(value = "HEAD"), cancellable = true)
    private void debugCancelLeftClick(boolean leftClick, CallbackInfo ci) {
        if (player == null || !(player.getVehicle() instanceof Prehistoric)) {
            return;
        }
        ci.cancel();
    }
}
