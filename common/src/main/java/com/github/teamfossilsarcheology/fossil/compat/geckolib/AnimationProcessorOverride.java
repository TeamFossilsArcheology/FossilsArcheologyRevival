package com.github.teamfossilsarcheology.fossil.compat.geckolib;

import com.github.teamfossilsarcheology.fossil.entity.animation.PausableAnimationController;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricAnimatable;
import com.github.teamfossilsarcheology.fossil.mixin.AnimatableManagerAccessor;
import com.github.teamfossilsarcheology.fossil.mixin.AnimationControllerAccessor;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animatable.model.CoreGeoModel;
import software.bernie.geckolib.core.animation.*;
import software.bernie.geckolib.core.keyframe.AnimationPoint;
import software.bernie.geckolib.core.keyframe.BoneAnimationQueue;
import software.bernie.geckolib.core.state.BoneSnapshot;

import java.util.Map;

public class AnimationProcessorOverride {

    /**
     * Replaces parts of  {@link AnimationProcessor#tickAnimation}
     * with the goal of making animations additive across controllers
     */
    public static <T extends GeoAnimatable> void tickAdditiveAnimations(T animatable, CoreGeoModel<T> model, double animTime, AnimationState<T> state, boolean reloadAnimations,
                                                                        Map<String, CoreGeoBone> bones, boolean crashWhenCantFindBone,
                                                                        AnimatableManager<T> manager, Map<String, BoneSnapshot> boneSnapshots) {
        for (AnimationController<T> controller : manager.getAnimationControllers().values()) {
            if (reloadAnimations) {
                controller.forceAnimationReset();
                controller.getBoneAnimationQueues().clear();
            }

            ((AnimationControllerAccessor<?>) controller).setIsJustStarting(((AnimatableManagerAccessor) manager).isFirstTick());

            state.withController(controller);
            // Process animations and add new values to the point queues
            controller.process(model, state, bones, boneSnapshots, animTime, crashWhenCantFindBone);
        }

        //FA: Moved bone iteration to outer loop to have an easier time adding the animations
        for (CoreGeoBone bone : bones.values()) {
            //FA: These are only true for the first animation. When false the previous bone value will be added to the new one
            boolean firstRot = true;
            boolean firstPos = true;
            boolean firstScale = true;
            BoneSnapshot snapshot = boneSnapshots.get(bone.getName());
            BoneSnapshot initialSnapshot = bone.getInitialSnapshot();
            for (AnimationController<T> controller : manager.getAnimationControllers().values()) {
                //FA: Stores only the initialSnapshot(for rotations) + the anim values of this specific controller.
                //FA: These are used as the start values when this controller transitions to a new animation
                BoneSnapshot transitionSnapshot = controller instanceof PausableAnimationController<T> pause ? pause.getTransitionSnapshot().get(bone.getName()) : null;
                BoneAnimationQueue boneAnimation = controller.getBoneAnimationQueues().get(bone.getName());
                if (boneAnimation == null) {
                    resetTransitionSnapshot(transitionSnapshot, initialSnapshot, true, true, true);
                    continue;
                }

                AnimationPoint rotXPoint = boneAnimation.rotationXQueue().poll();
                AnimationPoint rotYPoint = boneAnimation.rotationYQueue().poll();
                AnimationPoint rotZPoint = boneAnimation.rotationZQueue().poll();

                AnimationPoint posXPoint = boneAnimation.positionXQueue().poll();
                AnimationPoint posYPoint = boneAnimation.positionYQueue().poll();
                AnimationPoint posZPoint = boneAnimation.positionZQueue().poll();

                AnimationPoint scaleXPoint = boneAnimation.scaleXQueue().poll();
                AnimationPoint scaleYPoint = boneAnimation.scaleYQueue().poll();
                AnimationPoint scaleZPoint = boneAnimation.scaleZQueue().poll();
                EasingType easingType = ((AnimationControllerAccessor<T>) controller).getOverrideEasingTypeFunction().apply(animatable);

                boolean hasRot = rotXPoint != null && rotYPoint != null && rotZPoint != null;
                boolean hasPos = posXPoint != null && posYPoint != null && posZPoint != null;
                boolean hasScale = scaleXPoint != null && scaleYPoint != null && scaleZPoint != null;
                //FA: This controller doesn't contribute to these parts of the bone. Reset so that a later transition doesn't start from an old value
                resetTransitionSnapshot(transitionSnapshot, initialSnapshot, !hasRot, !hasPos, !hasScale);

                // If there's any rotation points for this bone
                if (hasRot) {
                    //FA: If this is the first rotation we add the initial snapshot (model values). Otherwise, we add the result of the previous animations/controllers
                    float lerpRotX = lerpValues(rotXPoint, easingType);
                    float lerpRotY = lerpValues(rotYPoint, easingType);
                    float lerpRotZ = lerpValues(rotZPoint, easingType);
                    if (transitionSnapshot != null) {
                        transitionSnapshot.updateRotation(lerpRotX + initialSnapshot.getRotX(), lerpRotY + initialSnapshot.getRotY(), lerpRotZ + initialSnapshot.getRotZ());
                    }
                    bone.setRotX(lerpRotX + (firstRot ? initialSnapshot.getRotX() : bone.getRotX()));
                    bone.setRotY(lerpRotY + (firstRot ? initialSnapshot.getRotY() : bone.getRotY()));
                    bone.setRotZ(lerpRotZ + (firstRot ? initialSnapshot.getRotZ() : bone.getRotZ()));
                    firstRot = false;
                }

                // If there's any position points for this bone
                if (hasPos) {
                    float lerpPosX = lerpValues(posXPoint, easingType);
                    float lerpPosY = lerpValues(posYPoint, easingType);
                    float lerpPosZ = lerpValues(posZPoint, easingType);
                    if (transitionSnapshot != null) {
                        transitionSnapshot.updateOffset(lerpPosX, lerpPosY, lerpPosZ);
                    }
                    bone.setPosX(lerpPosX + (firstPos ? 0 : bone.getPosX()));
                    bone.setPosY(lerpPosY + (firstPos ? 0 : bone.getPosY()));
                    bone.setPosZ(lerpPosZ + (firstPos ? 0 : bone.getPosZ()));
                    firstPos = false;
                }

                // If there's any scale points for this bone
                if (hasScale) {
                    float lerpScaleX = lerpValues(scaleXPoint, easingType);
                    float lerpScaleY = lerpValues(scaleYPoint, easingType);
                    float lerpScaleZ = lerpValues(scaleZPoint, easingType);
                    if (transitionSnapshot != null) {
                        transitionSnapshot.updateScale(lerpScaleX, lerpScaleY, lerpScaleZ);
                    }
                    bone.setScaleX(lerpScaleX * (firstScale ? 1 : bone.getScaleX()));
                    bone.setScaleY(lerpScaleY * (firstScale ? 1 : bone.getScaleY()));
                    bone.setScaleZ(lerpScaleZ * (firstScale ? 1 : bone.getScaleZ()));
                    firstScale = false;
                }
            }
            //FA: Only save the combined result of all controllers
            if (!firstRot) {
                snapshot.updateRotation(bone.getRotX(), bone.getRotY(), bone.getRotZ());
                snapshot.startRotAnim();
                bone.markRotationAsChanged();
            }
            if (!firstPos) {
                snapshot.updateOffset(bone.getPosX(), bone.getPosY(), bone.getPosZ());
                snapshot.startPosAnim();
                bone.markPositionAsChanged();
            }
            if (!firstScale) {
                snapshot.updateScale(bone.getScaleX(), bone.getScaleY(), bone.getScaleZ());
                snapshot.startScaleAnim();
                bone.markScaleAsChanged();
            }
        }
        //FA: Procedural head and tail rotations on top of the animations
        if (animatable instanceof PrehistoricAnimatable<?> prehistoric) {
            ProceduralBoneRotations.apply(prehistoric, state.getPartialTick(), bones, boneSnapshots);
        }
    }

    private static void resetTransitionSnapshot(BoneSnapshot transitionSnapshot, BoneSnapshot initialSnapshot, boolean rot, boolean pos, boolean scale) {
        if (transitionSnapshot == null) {
            return;
        }
        if (rot) {
            transitionSnapshot.updateRotation(initialSnapshot.getRotX(), initialSnapshot.getRotY(), initialSnapshot.getRotZ());
        }
        if (pos) {
            transitionSnapshot.updateOffset(0, 0, 0);
        }
        if (scale) {
            transitionSnapshot.updateScale(1, 1, 1);
        }
    }

    /**
     * Replacement for {@link EasingType#lerpWithOverride(AnimationPoint, EasingType)} where catmullrom keyframes are evaluated. All other keyframes are passed on
     *
     * @see JsonKeyFrameUtilsOverride
     */
    private static float lerpValues(AnimationPoint animationPoint, EasingType override) {
        if (animationPoint.currentTick() >= animationPoint.transitionLength()) {
            return (float) animationPoint.animationEndValue();
        }

        if (CatmullRomKeyFrame.isCatmullRom(animationPoint.keyFrame())) {
            double lerpValue = animationPoint.currentTick() / animationPoint.transitionLength();
            return (float) getPointOnSpline(lerpValue, CatmullRomAnimationPoint.p0(animationPoint), animationPoint.animationStartValue(), animationPoint.animationEndValue(), CatmullRomAnimationPoint.p3(animationPoint));
        }
        return (float) EasingType.lerpWithOverride(animationPoint, override);
    }

    private static double getPointOnSpline(double delta, double p0, double p1, double p2, double p3) {
        return 0.5d * (2d * p1 + (p2 - p0) * delta +
                (2d * p0 - 5d * p1 + 4d * p2 - p3) * delta * delta +
                (3d * p1 - p0 - 3d * p2 + p3) * delta * delta * delta);
    }
}
