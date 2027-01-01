package com.github.teamfossilsarcheology.fossil.entity.prehistoric.base;

import com.github.teamfossilsarcheology.fossil.entity.animation.*;
import net.minecraft.world.entity.Mob;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib3.core.IAnimatable;

import java.util.Map;

public interface PrehistoricAnimatable<T extends Mob & PrehistoricAnimatable<T>> extends IAnimatable {
    default @Nullable AnimationInfo getRandomAnimation(AnimationCategory category) {
        var animations = getAnimations().get(category);
        return animations.getRandomAnimation((T) this);
    }

    Map<AnimationCategory, AnimationHolder> getAnimations();

    Map<String, ? extends AnimationInfo> getAllAnimations();

    AnimationInfo getAnimation(AnimationCategory category);

    default AnimationInfo getAnimation(String name) {
        return getAllAnimations().get(name);
    }

    Map<String, ServerAnimationInfo> getServerAnimationInfos();

    AnimationLogic<T> getAnimationLogic();

    ProceduralTurnAnimation getProceduralTurnAnimation();

    default boolean canRotateHeadProcedurally() {
        return true;
    }

    /**
     * Only used on the client.
     *
     * @return the xRot in degrees the whole body should have
     * @see ProceduralTurnAnimation
     */
    default float getProceduralBodyXRot() {
        return 0;
    }

    /**
     * Only used on the client.
     *
     * @return how far the model should be lowered in model units (1/16 block at scale 1)
     * @see ProceduralTurnAnimation
     */
    default float getProceduralSink() {
        return 0;
    }

    default SpinePitchSettings getSpinePitchSettings() {
        return SpinePitchSettings.DEFAULT;
    }

    default @NotNull AnimationInfo nextEatingAnimation() {
        return getAnimation(AnimationCategory.EAT);
    }

    default @Nullable AnimationInfo nextIdleAnimation() {
        return getAnimation(AnimationCategory.IDLE);
    }

    default @NotNull AnimationInfo nextSittingAnimation() {
        return getAnimation(AnimationCategory.SIT);
    }

    default @NotNull AnimationInfo nextSleepingAnimation() {
        return getAnimation(AnimationCategory.SLEEP);
    }

    default @NotNull AnimationInfo nextSprintingAnimation() {
        return getAnimation(AnimationCategory.SPRINT);
    }

    default @NotNull AnimationInfo nextSwimmingAnimation() {
        return getAnimation(AnimationCategory.SWIM);
    }

    default @NotNull AnimationInfo nextSwimFastAnimation() {
        return getAnimation(AnimationCategory.SWIM_FAST);
    }

    default @NotNull AnimationInfo nextWalkingAnimation() {
        return getAnimation(AnimationCategory.WALK);
    }
}
