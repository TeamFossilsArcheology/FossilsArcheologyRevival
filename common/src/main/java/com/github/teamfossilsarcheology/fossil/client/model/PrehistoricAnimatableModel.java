package com.github.teamfossilsarcheology.fossil.client.model;

import com.github.teamfossilsarcheology.fossil.compat.geckolib.EmptyAnimation;
import com.github.teamfossilsarcheology.fossil.entity.animation.ClientAnimationInfoLoader;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricAnimatable;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Mob;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.builder.Animation;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.resource.GeckoLibCache;

import java.util.Collections;

/**
 * Really just there to have an easy target for our {@code AnimationProcessor} mixin
 */
public abstract class PrehistoricAnimatableModel<T extends Mob & PrehistoricAnimatable<?>> extends AnimatedGeoModel<T> {
    private double seekTime;
    private double lastGameTickTime;

    @Override
    public Animation getAnimation(String name, IAnimatable animatable) {
        if (EmptyAnimation.NAME.equals(name)) {
            return EmptyAnimation.ANIMATION;
        }
        Animation animation = super.getAnimation(name, animatable);
        return animation != null ? animation : ClientAnimationInfoLoader.INSTANCE.getAnimation(getAnimationFileLocation((T) animatable), name);
    }

    /**
     * Same as {@link AnimatedGeoModel#setCustomAnimations} for living entities, except for how pausing is handled.
     * Fixes any issue where all mobs of a type shared the same pose and where the bones would sort of jitter back and forth
     */
    @Override
    public void setCustomAnimations(T animatable, int instanceId, AnimationEvent animationEvent) {
        AnimationData manager = animatable.getFactory().getOrCreateAnimationData(instanceId);
        float partialTick = animationEvent != null ? animationEvent.getPartialTick() : Minecraft.getInstance().getFrameTime();
        double gameTick = animatable.tickCount + partialTick;
        if (manager.startTick == -1) {
            manager.startTick = gameTick;
        }
        manager.tick = gameTick;
        seekTime += gameTick - lastGameTickTime;
        lastGameTickTime = gameTick;

        AnimationEvent<T> predicate = animationEvent != null ? animationEvent : new AnimationEvent<>(animatable, 0, 0, partialTick, false, Collections.emptyList());
        predicate.animationTick = seekTime;
        getAnimationProcessor().preAnimationSetup(animatable, seekTime);
        if (!getAnimationProcessor().getModelRendererList().isEmpty()) {
            getAnimationProcessor().tickAnimation(animatable, instanceId, seekTime, predicate, GeckoLibCache.getInstance().parser, shouldCrashOnMissing);
        }
    }
}
