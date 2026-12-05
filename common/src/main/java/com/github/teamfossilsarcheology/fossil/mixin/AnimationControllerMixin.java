package com.github.teamfossilsarcheology.fossil.mixin;

import com.github.teamfossilsarcheology.fossil.client.model.AdditiveAnimationModel;
import com.github.teamfossilsarcheology.fossil.compat.geckolib.AnimationControllerOverride;
import com.github.teamfossilsarcheology.fossil.compat.geckolib.CatmullRomAnimationPoint;
import com.github.teamfossilsarcheology.fossil.entity.animation.PausableAnimationController;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animatable.model.CoreGeoModel;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationProcessor;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.keyframe.AnimationPoint;
import software.bernie.geckolib.core.keyframe.BoneAnimationQueue;
import software.bernie.geckolib.core.object.Axis;
import software.bernie.geckolib.core.state.BoneSnapshot;

import java.util.Map;

@Mixin(AnimationController.class)
public class AnimationControllerMixin<T extends GeoAnimatable> {

    @Shadow
    @Final
    protected Map<String, BoneAnimationQueue> boneAnimationQueues;

    @Shadow
    @Final
    protected Map<String, BoneSnapshot> boneSnapshots;

    @Shadow
    protected double transitionLength;

    @Shadow
    protected AnimationProcessor.QueuedAnimation currentAnimation;

    @Shadow
    protected CoreGeoModel<T> lastModel;

    /**
     * Fades out bones that the previous animation of this controller moved but the new one doesn't
     */
    @Inject(method = "process", remap = false, at = @At(value = "INVOKE", target = "Lsoftware/bernie/geckolib/core/molang/MolangParser;setValue(Ljava/lang/String;Ljava/util/function/DoubleSupplier;)V"))
    public void addPreviousBonesToTransition(CoreGeoModel<T> model, AnimationState<T> state, Map<String, CoreGeoBone> bones,
                                             Map<String, BoneSnapshot> snapshots, double seekTime, boolean crashWhenCantFindBone, CallbackInfo ci,
                                             @Local(name = "adjustedTick") double adjustedTick) {
        if (model instanceof AdditiveAnimationModel && (Object) this instanceof PausableAnimationController<?>) {
            AnimationControllerOverride.addPreviousBonesToTransition(bones, currentAnimation, boneSnapshots, adjustedTick, transitionLength, boneAnimationQueues);
        }
    }

    /**
     * Only transition the part of the bones that this controller contributed
     */
    @Inject(method = "saveSnapshotsForAnimation", remap = false, at = @At("HEAD"), cancellable = true)
    private void saveSnapshotPerController(AnimationProcessor.QueuedAnimation animation, Map<String, BoneSnapshot> snapshots, CallbackInfo ci) {
        if (lastModel instanceof AdditiveAnimationModel && (Object) this instanceof PausableAnimationController<?> pause) {
            AnimationControllerOverride.saveSnapshotPerController(animation, pause, boneSnapshots);
            ci.cancel();
        }
    }

    @ModifyReturnValue(method = "getAnimationPointAtTick", remap = false, at = @At("RETURN"))
    private AnimationPoint addCatmullRomControlPoints(AnimationPoint original, @Local(argsOnly = true) boolean isRotation, @Local(argsOnly = true) Axis axis) {
        return CatmullRomAnimationPoint.convert(original, isRotation, axis);
    }
}
