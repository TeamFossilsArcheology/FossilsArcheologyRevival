package com.github.teamfossilsarcheology.fossil.fabric.mixin;

import com.github.teamfossilsarcheology.fossil.client.renderer.RidingPlayerRenderer;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererMixin {

    @Inject(method = "render(Lnet/minecraft/client/player/AbstractClientPlayer;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At(value = "HEAD"))
    private void modifyPlayerModelOrientation(AbstractClientPlayer entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight, CallbackInfo ci) {
        if (!(entity.getVehicle() instanceof Prehistoric prehistoric) || !RidingPlayerRenderer.shouldApplyRidePose(prehistoric, entity)) {
            return;
        }

        RidingPlayerRenderer.applyRideOrientationToPoseStack(partialTicks, poseStack, prehistoric, entity);
    }

    @WrapOperation(method = "setupRotations(Lnet/minecraft/client/player/AbstractClientPlayer;Lcom/mojang/blaze3d/vertex/PoseStack;FFF)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;setupRotations(Lnet/minecraft/world/entity/LivingEntity;Lcom/mojang/blaze3d/vertex/PoseStack;FFF)V"))
    private void disablePlayerRotation(PlayerRenderer instance, LivingEntity entity, PoseStack poseStack, float ageInTicks, float rotationYaw, float partialTicks, Operation<Void> original) {
        if (entity instanceof Player player && player.getVehicle() instanceof Prehistoric prehistoric && RidingPlayerRenderer.shouldApplyRidePose(prehistoric, player)) {
            //Disable player model rotation
            original.call(instance, entity, poseStack, ageInTicks, RidingPlayerRenderer.getRotation(partialTicks, prehistoric, rotationYaw), partialTicks);
        } else {
            original.call(instance, entity, poseStack, ageInTicks, rotationYaw, partialTicks);
        }
    }
}
