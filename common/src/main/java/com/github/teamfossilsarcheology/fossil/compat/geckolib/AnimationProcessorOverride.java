package com.github.teamfossilsarcheology.fossil.compat.geckolib;

import com.github.teamfossilsarcheology.fossil.entity.animation.PausableAnimationController;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricAnimatable;
import it.unimi.dsi.fastutil.doubles.Double2DoubleFunction;
import org.apache.commons.lang3.tuple.Pair;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.easing.EasingType;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.keyframe.AnimationPoint;
import software.bernie.geckolib3.core.keyframe.BoneAnimationQueue;
import software.bernie.geckolib3.core.keyframe.KeyFrame;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.molang.MolangParser;
import software.bernie.geckolib3.core.processor.IBone;
import software.bernie.geckolib3.core.snapshot.BoneSnapshot;
import software.bernie.geckolib3.core.snapshot.DirtyTracker;
import software.bernie.geckolib3.core.util.MathUtil;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class AnimationProcessorOverride {

    /**
     * Replaces parts of  {@link software.bernie.geckolib3.core.processor.AnimationProcessor#tickAnimation(IAnimatable, int, double, AnimationEvent, MolangParser, boolean) AnimationProcessor#tickAnimation}
     * with the goal of making animations additive across controllers
     */
    public static <T extends IAnimatable> void tickAdditiveAnimations(double seekTime, AnimationEvent<T> event, boolean reloadAnimations,
                                                                      List<IBone> modelRendererList, MolangParser parser, boolean crashWhenCantFindBone,
                                                                      AnimationData manager, Map<String, DirtyTracker> modelTracker,
                                                                      Map<String, Pair<IBone, BoneSnapshot>> boneSnapshots) {
        for (AnimationController<T> controller : manager.getAnimationControllers().values()) {
            if (reloadAnimations) {
                controller.markNeedsReload();
                controller.getBoneAnimationQueues().clear();
            }

            controller.isJustStarting = manager.isFirstTick;

            // Set current controller to animation test event
            event.setController(controller);

            // Process animations and add new values to the point queues
            controller.process(seekTime, event, modelRendererList, boneSnapshots, parser, crashWhenCantFindBone);
        }

        //FA: Moved bone iteration to outer loop to have an easier time adding the animations
        for (IBone bone : modelRendererList) {
            DirtyTracker dirtyTracker = modelTracker.get(bone.getName());
            if (dirtyTracker == null) {
                continue;
            }
            //FA: These are only true for the first animation. When false the previous bone value will be added to the new one
            boolean firstRot = true;
            boolean firstPos = true;
            boolean firstScale = true;
            BoneSnapshot snapshot = boneSnapshots.get(bone.getName()).getRight();
            BoneSnapshot initialSnapshot = bone.getInitialSnapshot();
            for (AnimationController<T> controller : manager.getAnimationControllers().values()) {
                if (!(controller instanceof PausableAnimationController<T> pause)) {
                    continue;
                }
                //FA: Used to store the next bone snapshot but only the initialSnapshot(for rotations) + the anim values for this specific controller
                //FA: These are then used during transition to have only
                BoneSnapshot transitionSnapshot = pause.getTransitionSnapshot().get(bone.getName());
                // Loop through every single bone and lerp each property
                BoneAnimationQueue boneAnimation = controller.getBoneAnimationQueues().get(bone.getName());

                AnimationPoint rXPoint = boneAnimation.rotationXQueue().poll();
                AnimationPoint rYPoint = boneAnimation.rotationYQueue().poll();
                AnimationPoint rZPoint = boneAnimation.rotationZQueue().poll();

                AnimationPoint pXPoint = boneAnimation.positionXQueue().poll();
                AnimationPoint pYPoint = boneAnimation.positionYQueue().poll();
                AnimationPoint pZPoint = boneAnimation.positionZQueue().poll();

                AnimationPoint sXPoint = boneAnimation.scaleXQueue().poll();
                AnimationPoint sYPoint = boneAnimation.scaleYQueue().poll();
                AnimationPoint sZPoint = boneAnimation.scaleZQueue().poll();

                // If there's any rotation points for this bone
                if (rXPoint != null && rYPoint != null && rZPoint != null) {
                    //FA: If this is the first rotation we add the initial snapshot (model values). Otherwise, we add the result of the previous animations/controllers
                    float lerpRotX = lerpValues(rXPoint, controller.easingType, controller.customEasingMethod);
                    float lerpRotY = lerpValues(rYPoint, controller.easingType, controller.customEasingMethod);
                    float lerpRotZ = lerpValues(rZPoint, controller.easingType, controller.customEasingMethod);
                    transitionSnapshot.rotationValueX = lerpRotX + initialSnapshot.rotationValueX;
                    transitionSnapshot.rotationValueY = lerpRotY + initialSnapshot.rotationValueY;
                    transitionSnapshot.rotationValueZ = lerpRotZ + initialSnapshot.rotationValueZ;
                    bone.setRotationX(lerpRotX + (firstRot ? initialSnapshot.rotationValueX : bone.getRotationX()));
                    bone.setRotationY(lerpRotY + (firstRot ? initialSnapshot.rotationValueY : bone.getRotationY()));
                    bone.setRotationZ(lerpRotZ + (firstRot ? initialSnapshot.rotationValueZ : bone.getRotationZ()));
                    firstRot = false;
                } else {
                    //FA: This controller doesnt contribute to this bone. Reset so that a later transition doesn't start from an old value
                    transitionSnapshot.rotationValueX = initialSnapshot.rotationValueX;
                    transitionSnapshot.rotationValueY = initialSnapshot.rotationValueY;
                    transitionSnapshot.rotationValueZ = initialSnapshot.rotationValueZ;
                }

                // If there's any position points for this bone
                if (pXPoint != null && pYPoint != null && pZPoint != null) {
                    transitionSnapshot.positionOffsetX = lerpValues(pXPoint, controller.easingType, controller.customEasingMethod);
                    transitionSnapshot.positionOffsetY = lerpValues(pYPoint, controller.easingType, controller.customEasingMethod);
                    transitionSnapshot.positionOffsetZ = lerpValues(pZPoint, controller.easingType, controller.customEasingMethod);
                    bone.setPositionX(transitionSnapshot.positionOffsetX + (firstPos ? 0 : bone.getPositionX()));
                    bone.setPositionY(transitionSnapshot.positionOffsetY + (firstPos ? 0 : bone.getPositionY()));
                    bone.setPositionZ(transitionSnapshot.positionOffsetZ + (firstPos ? 0 : bone.getPositionZ()));
                    firstPos = false;
                } else {
                    transitionSnapshot.positionOffsetX = 0;
                    transitionSnapshot.positionOffsetY = 0;
                    transitionSnapshot.positionOffsetZ = 0;
                }

                // If there's any scale points for this bone
                if (sXPoint != null && sYPoint != null && sZPoint != null) {
                    transitionSnapshot.scaleValueX = lerpValues(sXPoint, controller.easingType, controller.customEasingMethod);
                    transitionSnapshot.scaleValueY = lerpValues(sYPoint, controller.easingType, controller.customEasingMethod);
                    transitionSnapshot.scaleValueZ = lerpValues(sZPoint, controller.easingType, controller.customEasingMethod);
                    bone.setScaleX(transitionSnapshot.scaleValueX * (firstScale ? 1 : bone.getScaleX()));
                    bone.setScaleY(transitionSnapshot.scaleValueY * (firstScale ? 1 : bone.getScaleY()));
                    bone.setScaleZ(transitionSnapshot.scaleValueZ * (firstScale ? 1 : bone.getScaleZ()));
                    firstScale = false;
                } else {
                    transitionSnapshot.scaleValueX = 1;
                    transitionSnapshot.scaleValueY = 1;
                    transitionSnapshot.scaleValueZ = 1;
                }
            }
            if (!firstRot) {
                snapshot.rotationValueX = bone.getRotationX();
                snapshot.rotationValueY = bone.getRotationY();
                snapshot.rotationValueZ = bone.getRotationZ();
                snapshot.isCurrentlyRunningRotationAnimation = true;
                dirtyTracker.hasRotationChanged = true;
            }
            if (!firstPos) {
                snapshot.positionOffsetX = bone.getPositionX();
                snapshot.positionOffsetY = bone.getPositionY();
                snapshot.positionOffsetZ = bone.getPositionZ();
                snapshot.isCurrentlyRunningPositionAnimation = true;
                dirtyTracker.hasPositionChanged = true;
            }
            if (!firstScale) {
                snapshot.scaleValueX = bone.getScaleX();
                snapshot.scaleValueY = bone.getScaleY();
                snapshot.scaleValueZ = bone.getScaleZ();
                snapshot.isCurrentlyRunningScaleAnimation = true;
                dirtyTracker.hasScaleChanged = true;
            }
        }
        //FA: Procedural head and tail rotations on top of the animations
        if (event.getAnimatable() instanceof PrehistoricAnimatable<?> animatable) {
            ProceduralBoneRotations.apply(animatable, event.getPartialTick(), modelRendererList, modelTracker, boneSnapshots);
        }
    }

    /**
     * Replacement for {@link MathUtil#lerpValues(AnimationPoint, EasingType, Function)} where catmullrom keyframes are evaluated. All other keyframes are passed on
     *
     * @see JsonKeyFrameUtilsOverride
     */
    private static float lerpValues(AnimationPoint animationPoint, EasingType easingType, Double2DoubleFunction customEasingMethod) {
        if (animationPoint.currentTick >= animationPoint.animationEndTick) {
            return (float) animationPoint.animationEndValue;
        }

        if (animationPoint instanceof CatmullRomAnimationPoint spline) {
            double lerpValue = animationPoint.currentTick / animationPoint.animationEndTick;
            return (float) getPointOnSpline(lerpValue, spline.p0, animationPoint.animationStartValue, animationPoint.animationEndValue, spline.p3);
        }
        KeyFrame<?> keyFrame = animationPoint.keyframe;
        if (keyFrame != null && keyFrame.easingType == EasingType.CUSTOM) {
            //Slightly different to how GeckoLib 4 does it to keep it simple
            return MathUtil.lerpValues(animationPoint, EasingType.Linear, null);
        }
        return MathUtil.lerpValues(animationPoint, easingType, customEasingMethod);
    }

    private static double getPointOnSpline(double delta, double p0, double p1, double p2, double p3) {
        return 0.5d * (2d * p1 + (p2 - p0) * delta +
                (2d * p0 - 5d * p1 + 4d * p2 - p3) * delta * delta +
                (3d * p1 - p0 - 3d * p2 + p3) * delta * delta * delta);
    }
}
