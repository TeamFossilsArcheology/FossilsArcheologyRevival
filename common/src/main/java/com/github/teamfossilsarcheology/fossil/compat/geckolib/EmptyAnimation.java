package com.github.teamfossilsarcheology.fossil.compat.geckolib;

import com.github.teamfossilsarcheology.fossil.client.model.AdditiveAnimationModel;
import software.bernie.geckolib.core.animation.Animation;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.keyframe.BoneAnimation;
import software.bernie.geckolib.core.keyframe.event.data.CustomInstructionKeyframeData;
import software.bernie.geckolib.core.keyframe.event.data.ParticleKeyframeData;
import software.bernie.geckolib.core.keyframe.event.data.SoundKeyframeData;

/**
 * An animation without any bones that is available to every {@link AdditiveAnimationModel}. Used to fade out a controller instead of stopping it, because a
 * stopped controller instantly drops its contribution to the bones
 *
 * @see AnimationControllerOverride#addPreviousBonesToTransition
 */
public final class EmptyAnimation {
    public static final String NAME = "fossil:empty";
    public static final Animation ANIMATION = new Animation(NAME, 20, Animation.LoopType.LOOP, new BoneAnimation[0],
            new Animation.Keyframes(new SoundKeyframeData[0], new ParticleKeyframeData[0], new CustomInstructionKeyframeData[0]));
    public static final RawAnimation RAW_ANIMATION = RawAnimation.begin().thenLoop(NAME);

    private EmptyAnimation() {
    }
}
