package com.github.teamfossilsarcheology.fossil.client.model;

import com.github.teamfossilsarcheology.fossil.compat.geckolib.EmptyAnimation;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricAnimatable;
import net.minecraft.world.entity.Mob;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.builder.Animation;
import software.bernie.geckolib3.model.AnimatedGeoModel;

/**
 * Really just there to have an easy target for our {@code AnimationProcessor} mixin
 */
public abstract class PrehistoricAnimatableModel<T extends Mob & PrehistoricAnimatable<?>> extends AnimatedGeoModel<T> {

    @Override
    public Animation getAnimation(String name, IAnimatable animatable) {
        if (EmptyAnimation.NAME.equals(name)) {
            return EmptyAnimation.ANIMATION;
        }
        return super.getAnimation(name, animatable);
    }
}
