package com.github.teamfossilsarcheology.fossil.entity.animation;

import software.bernie.geckolib3.core.builder.Animation;

public class ClientAnimationInfo extends AnimationInfo {
    /**
     * move speed at which the animation looks best
     */
    public final double blocksPerSecond;

    public ClientAnimationInfo(Animation animation, double blocksPerSecond) {
        super(copyOf(animation));
        this.blocksPerSecond = blocksPerSecond;
    }

    /**
     * GeckoLib's {@code AnimationController#setAnimation} overwrites {@link Animation#loop} on the cached instance with the new loop type.
     * Keeping our own shallow copy preserves the loop type from the animation file.
     */
    private static Animation copyOf(Animation animation) {
        Animation copy = new Animation();
        copy.animationName = animation.animationName;
        copy.animationLength = animation.animationLength;
        copy.loop = animation.loop;
        copy.boneAnimations = animation.boneAnimations;
        copy.soundKeyFrames = animation.soundKeyFrames;
        copy.particleKeyFrames = animation.particleKeyFrames;
        copy.customInstructionKeyframes = animation.customInstructionKeyframes;
        return copy;
    }
}
