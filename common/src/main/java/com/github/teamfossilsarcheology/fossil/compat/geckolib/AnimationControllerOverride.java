package com.github.teamfossilsarcheology.fossil.compat.geckolib;

import com.github.teamfossilsarcheology.fossil.entity.animation.PausableAnimationController;
import software.bernie.geckolib3.core.builder.Animation;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.keyframe.AnimationPoint;
import software.bernie.geckolib3.core.keyframe.BoneAnimationQueue;
import software.bernie.geckolib3.core.molang.MolangParser;
import software.bernie.geckolib3.core.processor.IBone;
import software.bernie.geckolib3.core.snapshot.BoneSnapshot;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class AnimationControllerOverride {

    /**
     * Adds transition logic to {@link software.bernie.geckolib3.core.controller.AnimationController#process(double, AnimationEvent, List, Map, MolangParser, boolean) AnimationController#process}
     * with the goal of adding a transition animation for bones that have no animation points in the new animation.
     * <p>
     * Only runs during the transition period. The snapshots in {@code boneSnapshots} only contain what this controller added
     * when the transition started (see {@link #saveSnapshotPerController}), so the transition fades out this controller's part only.
     */
    public static void addPreviousBonesToTransition(List<IBone> modelRendererList, Animation currentAnimation, Map<String, BoneSnapshot> boneSnapshots,
                                                    double adjustedTick, double transitionLengthTicks, Map<String, BoneAnimationQueue> boneAnimationQueues) {
        Set<String> newBones = currentAnimation.boneAnimations.stream().map(boneAnimation -> boneAnimation.boneName).collect(Collectors.toSet());
        for (IBone bone : modelRendererList) {
            String boneName = bone.getName();
            if (newBones.contains(boneName)) {
                continue;
            }
            //This controllers contribution at the start of the transition
            BoneSnapshot boneSnapshot = boneSnapshots.get(boneName);
            BoneAnimationQueue boneAnimationQueue = boneAnimationQueues.get(boneName);
            if (boneSnapshot == null || boneAnimationQueue == null) {
                continue;
            }
            //Model snapshot
            BoneSnapshot initialSnapshot = bone.getInitialSnapshot();
            double rotX = boneSnapshot.rotationValueX - initialSnapshot.rotationValueX;
            double rotY = boneSnapshot.rotationValueY - initialSnapshot.rotationValueY;
            double rotZ = boneSnapshot.rotationValueZ - initialSnapshot.rotationValueZ;
            if (rotX != 0 || rotY != 0 || rotZ != 0) {
                boneAnimationQueue.rotationXQueue().add(new AnimationPoint(null, adjustedTick, transitionLengthTicks, rotX, 0));
                boneAnimationQueue.rotationYQueue().add(new AnimationPoint(null, adjustedTick, transitionLengthTicks, rotY, 0));
                boneAnimationQueue.rotationZQueue().add(new AnimationPoint(null, adjustedTick, transitionLengthTicks, rotZ, 0));
            }
            if (boneSnapshot.positionOffsetX != 0 || boneSnapshot.positionOffsetY != 0 || boneSnapshot.positionOffsetZ != 0) {
                boneAnimationQueue.positionXQueue().add(new AnimationPoint(null, adjustedTick, transitionLengthTicks, boneSnapshot.positionOffsetX, 0));
                boneAnimationQueue.positionYQueue().add(new AnimationPoint(null, adjustedTick, transitionLengthTicks, boneSnapshot.positionOffsetY, 0));
                boneAnimationQueue.positionZQueue().add(new AnimationPoint(null, adjustedTick, transitionLengthTicks, boneSnapshot.positionOffsetZ, 0));
            }
            if (boneSnapshot.scaleValueX != 1 || boneSnapshot.scaleValueY != 1 || boneSnapshot.scaleValueZ != 1) {
                boneAnimationQueue.scaleXQueue().add(new AnimationPoint(null, adjustedTick, transitionLengthTicks, boneSnapshot.scaleValueX, 1));
                boneAnimationQueue.scaleYQueue().add(new AnimationPoint(null, adjustedTick, transitionLengthTicks, boneSnapshot.scaleValueY, 1));
                boneAnimationQueue.scaleZQueue().add(new AnimationPoint(null, adjustedTick, transitionLengthTicks, boneSnapshot.scaleValueZ, 1));
            }
        }
    }

    /**
     * Modifies which snapshots get saved during transition. Previously it would save the full bone snapshot (animation value + initial snapshot(for rotations))
     * so that the controller could transition from (snapshot - initial) to anim start value.
     * <p>
     * But with additive animations we instead save only the part that the given controller contributed so that only that parts gets transitioned.
     * Snapshots are saved for all bones (not just the ones in the new animation) so that {@link #addPreviousBonesToTransition} can fade out
     * bones that the previous animation of this controller moved but the new one doesn't.
     */
    public static void saveSnapshotPerController(Animation animation, PausableAnimationController<?> pause, Map<String, BoneSnapshot> boneSnapshots) {
        if (animation != null && animation.boneAnimations != null) {
            for (Map.Entry<String, BoneSnapshot> entry : pause.getTransitionSnapshot().entrySet()) {
                boneSnapshots.put(entry.getKey(), new BoneSnapshot(entry.getValue()));
            }
        }
    }
}
