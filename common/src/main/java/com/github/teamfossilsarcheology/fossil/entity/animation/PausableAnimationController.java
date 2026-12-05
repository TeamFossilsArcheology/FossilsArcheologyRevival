package com.github.teamfossilsarcheology.fossil.entity.animation;

import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animatable.model.CoreGeoModel;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.state.BoneSnapshot;

import java.util.HashMap;
import java.util.Map;

public class PausableAnimationController<T extends GeoAnimatable> extends AnimationController<T> {
    private boolean paused;
    private double lastTick;
    private final Map<String, BoneSnapshot> transitionSnapshot = new HashMap<>();

    public PausableAnimationController(T animatable, String name, int transitionTickTime, AnimationStateHandler<T> animationHandler) {
        super(animatable, name, transitionTickTime, animationHandler);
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
            return lastTick % getCurrentAnimation().animation().length();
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
        if (animationSpeed != getAnimationSpeed() && getCurrentAnimation() != null) {
            double timeInAnim = animationTick - tickOffset;
            //Inverse of how much the tick will change after changing the animation speed
            double mult = getAnimationSpeed() / animationSpeed;
            tickOffset = animationTick - timeInAnim * mult;
            setAnimationSpeed(animationSpeed);
        }
    }

    @Override
    public void process(CoreGeoModel<T> model, AnimationState<T> state, Map<String, CoreGeoBone> bones, Map<String, BoneSnapshot> snapshots,
                        double seekTime, boolean crashWhenCantFindBone) {
        initializeBoneSnapshots(bones);
        super.process(model, state, bones, snapshots, seekTime, crashWhenCantFindBone);
    }

    private void initializeBoneSnapshots(Map<String, CoreGeoBone> bones) {
        for (CoreGeoBone bone : bones.values()) {
            transitionSnapshot.computeIfAbsent(bone.getName(), name -> BoneSnapshot.copy(bone.getInitialSnapshot()));
        }
    }

    /**
     * @see com.github.teamfossilsarcheology.fossil.compat.geckolib.AnimationControllerOverride#saveSnapshotPerController
     */
    public Map<String, BoneSnapshot> getTransitionSnapshot() {
        return transitionSnapshot;
    }
}
