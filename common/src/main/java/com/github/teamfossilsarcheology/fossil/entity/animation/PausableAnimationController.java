package com.github.teamfossilsarcheology.fossil.entity.animation;

import org.apache.commons.lang3.tuple.Pair;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.molang.MolangParser;
import software.bernie.geckolib3.core.processor.IBone;
import software.bernie.geckolib3.core.snapshot.BoneSnapshot;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PausableAnimationController<T extends IAnimatable> extends AnimationController<T> {
    private boolean paused;
    private double lastTick;
    private final Map<String, BoneSnapshot> transitionSnapshot = new HashMap<>();

    public PausableAnimationController(T animatable, String name, float transitionLengthTicks, IAnimationPredicate<T> animationPredicate) {
        super(animatable, name, transitionLengthTicks, animationPredicate);
    }

    public boolean isPaused() {
        return paused;
    }

    /**
     * Pauses the current animation.
     *
     * @see #overrideTick(double)
     */
    public void pause(boolean paused) {
        this.paused = paused;
    }

    /**
     * Returns the current tick. If an animation is running the tick will be within its animation length.
     */
    public double getCurrentTick() {
        if (getCurrentAnimation() != null) {
            return lastTick % getCurrentAnimation().animationLength;
        }
        return lastTick;
    }

    /**
     * Overrides the current tick. Only works if the animation is paused.
     */
    public void overrideTick(double tick) {
        this.lastTick = tick;
    }

    @Override
    protected double adjustTick(double tick) {
        if (!paused) {
            lastTick = super.adjustTick(tick);
        }
        return lastTick;
    }

    /**
     * Updates the animation speed without changing the current point in the animation
     *
     * @param animationSpeed the new animation speed
     * @param animationTick  the current animation tick returned by event.getAnimationTick()
     */
    public void setAnimationSpeed(double animationSpeed, double animationTick) {
        //Updating the animation speed also retroactively changes the current tick/tickOffset of the animation
        if (animationSpeed == 0) {
            return;
        }
        if (animationSpeed != this.animationSpeed && getCurrentAnimation() != null) {
            double timeInAnim = animationTick - tickOffset;
            //Inverse of how much the tick will change after changing the animation speed
            double mult = this.animationSpeed / animationSpeed;
            tickOffset = animationTick - timeInAnim * mult;
            setAnimationSpeed(animationSpeed);
        }
    }

    @Override
    public void process(double tick, AnimationEvent<T> event, List<IBone> modelRendererList, Map<String, Pair<IBone, BoneSnapshot>> boneSnapshotCollection, MolangParser parser, boolean crashWhenCantFindBone) {
        initializeBoneSnapshots(modelRendererList);
        super.process(tick, event, modelRendererList, boneSnapshotCollection, parser, crashWhenCantFindBone);
    }

    private void initializeBoneSnapshots(List<IBone> modelRendererList) {
        for (IBone bone : modelRendererList) {
            transitionSnapshot.putIfAbsent(bone.getName(), new BoneSnapshot(bone.getInitialSnapshot()));
        }
    }

    /**
     * @see com.github.teamfossilsarcheology.fossil.compat.geckolib.AnimationControllerOverride#saveSnapshotPerController
     */
    public Map<String, BoneSnapshot> getTransitionSnapshot() {
        return transitionSnapshot;
    }
}
