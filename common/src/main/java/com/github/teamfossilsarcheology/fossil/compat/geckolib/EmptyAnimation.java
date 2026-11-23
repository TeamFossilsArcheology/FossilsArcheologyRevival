package com.github.teamfossilsarcheology.fossil.compat.geckolib;

import software.bernie.geckolib3.core.builder.Animation;
import software.bernie.geckolib3.core.builder.AnimationBuilder;

import java.util.List;

import static software.bernie.geckolib3.core.builder.ILoopType.EDefaultLoopTypes.LOOP;

/**
 * An animation without any bones that is available in every animation file. Used to fade out a controller instead of stopping it, because a stopped controller
 * instantly drops its contribution to the bones
 *
 * @see AnimationControllerOverride#addPreviousBonesToTransition
 */
public final class EmptyAnimation {
    public static final String NAME = "fossil:empty";
    public static final Animation ANIMATION = new Animation();
    public static final AnimationBuilder BUILDER = new AnimationBuilder().addAnimation(NAME, LOOP);

    static {
        ANIMATION.animationName = NAME;
        ANIMATION.animationLength = 20;
        ANIMATION.boneAnimations = List.of();
    }

    private EmptyAnimation() {
    }
}
