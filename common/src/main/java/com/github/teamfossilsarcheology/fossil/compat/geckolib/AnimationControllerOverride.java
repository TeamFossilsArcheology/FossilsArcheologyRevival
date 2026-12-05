package com.github.teamfossilsarcheology.fossil.compat.geckolib;

import com.github.teamfossilsarcheology.fossil.entity.animation.PausableAnimationController;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationProcessor;
import software.bernie.geckolib.core.keyframe.BoneAnimation;
import software.bernie.geckolib.core.keyframe.BoneAnimationQueue;
import software.bernie.geckolib.core.state.BoneSnapshot;

import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class AnimationControllerOverride {

    /**
     * Adds transition logic to {@link AnimationController#process}
     * with the goal of adding a transition animation for bones that have no animation points in the new animation.
     * <p>
     * Only runs during the transition period. The snapshots in {@code boneSnapshots} only contain what this controller added
     * when the transition started (see {@link #saveSnapshotPerController}), so the transition fades out this controller's part only.
     */
    public static void addPreviousBonesToTransition(Map<String, CoreGeoBone> bones, AnimationProcessor.QueuedAnimation currentAnimation,
                                                    Map<String, BoneSnapshot> boneSnapshots, double adjustedTick, double transitionLength,
                                                    Map<String, BoneAnimationQueue> boneAnimationQueues) {
        Set<String> newBones = Arrays.stream(currentAnimation.animation().boneAnimations()).map(BoneAnimation::boneName).collect(Collectors.toSet());
        for (CoreGeoBone bone : bones.values()) {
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
            double rotX = boneSnapshot.getRotX() - initialSnapshot.getRotX();
            double rotY = boneSnapshot.getRotY() - initialSnapshot.getRotY();
            double rotZ = boneSnapshot.getRotZ() - initialSnapshot.getRotZ();
            if (rotX != 0 || rotY != 0 || rotZ != 0) {
                boneAnimationQueue.addRotationXPoint(null, adjustedTick, transitionLength, rotX, 0);
                boneAnimationQueue.addRotationYPoint(null, adjustedTick, transitionLength, rotY, 0);
                boneAnimationQueue.addRotationZPoint(null, adjustedTick, transitionLength, rotZ, 0);
            }
            if (boneSnapshot.getOffsetX() != 0 || boneSnapshot.getOffsetY() != 0 || boneSnapshot.getOffsetZ() != 0) {
                boneAnimationQueue.addPosXPoint(null, adjustedTick, transitionLength, boneSnapshot.getOffsetX(), 0);
                boneAnimationQueue.addPosYPoint(null, adjustedTick, transitionLength, boneSnapshot.getOffsetY(), 0);
                boneAnimationQueue.addPosZPoint(null, adjustedTick, transitionLength, boneSnapshot.getOffsetZ(), 0);
            }
            if (boneSnapshot.getScaleX() != 1 || boneSnapshot.getScaleY() != 1 || boneSnapshot.getScaleZ() != 1) {
                boneAnimationQueue.addScaleXPoint(null, adjustedTick, transitionLength, boneSnapshot.getScaleX(), 1);
                boneAnimationQueue.addScaleYPoint(null, adjustedTick, transitionLength, boneSnapshot.getScaleY(), 1);
                boneAnimationQueue.addScaleZPoint(null, adjustedTick, transitionLength, boneSnapshot.getScaleZ(), 1);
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
    public static void saveSnapshotPerController(AnimationProcessor.QueuedAnimation animation, PausableAnimationController<?> pause,
                                                 Map<String, BoneSnapshot> boneSnapshots) {
        if (animation != null && animation.animation().boneAnimations() != null) {
            for (Map.Entry<String, BoneSnapshot> entry : pause.getTransitionSnapshot().entrySet()) {
                boneSnapshots.put(entry.getKey(), BoneSnapshot.copy(entry.getValue()));
            }
        }
    }
}
