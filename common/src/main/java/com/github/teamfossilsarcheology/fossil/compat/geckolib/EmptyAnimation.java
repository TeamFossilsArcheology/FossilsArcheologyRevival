package com.github.teamfossilsarcheology.fossil.compat.geckolib;

import software.bernie.geckolib3.core.builder.Animation;

import java.util.ArrayList;

/**
 * An animation without any bones that is available in every animation file. Used to fade out a controller instead of stopping it, because a stopped controller
 * instantly drops its contribution to the bones
 *
 * @see AnimationControllerOverride#addPreviousBonesToTransition
 */
public final class EmptyAnimation {
    public static final String NAME = "fossil:empty";

    private EmptyAnimation() {
    }

    /**
     * Returns a new instance each time because GeckoLib modifies the returned animation (e.g. {@link Animation#loop})
     */
    public static Animation create() {
        Animation animation = new Animation();
        animation.animationName = NAME;
        animation.animationLength = 20;
        animation.boneAnimations = new ArrayList<>();
        return animation;
    }
}
