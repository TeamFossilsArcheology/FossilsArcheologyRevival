package com.github.teamfossilsarcheology.fossil.entity.animation;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public record AnimationCategory(String name, @Nullable AnimationCategory backup, float chance, int transitionIn, int transitionOut,
                                Predicate<String> predicate) {
    public static final List<AnimationCategory> CATEGORIES = new ArrayList<>();
    public static final AnimationCategory NONE = register("none", null, s -> s.contains("placeholder"));
    public static final AnimationCategory IDLE = register("idle", null);
    public static final AnimationCategory FALL = register("fall", IDLE);

    public static final AnimationCategory ATTACK = register("attack", IDLE);
    public static final AnimationCategory EAT = register("eat", IDLE);
    public static final AnimationCategory BEACHED = register("beached", IDLE, 0, 5);
    public static final AnimationCategory SLEEP = register("sleep", IDLE, 0.05f, 20);
    public static final AnimationCategory SIT = register("sit", SLEEP, 0.2f, 20);
    public static final AnimationCategory KNOCKOUT = register("knockout", SLEEP, 0, 15);

    public static final AnimationCategory FLY = register("fly", IDLE, s -> s.contains("fly") && !s.contains("fast"));
    public static final AnimationCategory FLY_FAST = register("fly_fast", FLY, s -> s.contains("fly") && s.contains("fast"));
    public static final AnimationCategory DIVE = register("dive", FLY_FAST, 1, 10);
    public static final AnimationCategory GLIDE = register("glide", FLY);
    public static final AnimationCategory BRAKE = register("brake", FLY, 1, 5, 10);

    public static final AnimationCategory WALK = register("walk", IDLE, s -> s.contains("walk") && !s.contains("backward"));
    public static final AnimationCategory WALK_BACKWARDS = register("walk_backward", WALK);
    public static final AnimationCategory SPRINT = register("sprint", WALK, s -> s.contains("sprint") || s.contains("run"));
    public static final AnimationCategory CLIMB = register("climb", WALK);
    public static final AnimationCategory SWIM = register("swim", WALK, s -> s.contains("swim") && !s.contains("fast"));
    public static final AnimationCategory SWIM_FAST = register("swim_fast", SWIM, s -> s.contains("swim") && s.contains("fast"));
    public static final AnimationCategory ROTATION = register("rotation", null);

    public boolean canMapAnimation(String key) {
        String name = key.substring(key.lastIndexOf('.') + 1);
        return predicate.test(name) && !key.contains("!") && !key.contains("demo");
    }

    public static int getTransitionLength(AnimationCategory from, AnimationCategory to) {
        if ((from == AnimationCategory.FLY || from == AnimationCategory.FLY_FAST || from == AnimationCategory.BRAKE) && to == AnimationCategory.WALK) {
            return 20;
        }
        //TODO: Always Math.max?
        return Math.max(from.transitionOut, to.transitionIn);
    }

    public static AnimationCategory register(String name, @Nullable AnimationCategory backup) {
        return register(name, backup, s -> s.contains(name));
    }

    public static AnimationCategory register(String name, @Nullable AnimationCategory backup, Predicate<String> test) {
        return register(name, backup, 1, 5, 5, test);
    }

    public static AnimationCategory register(String name, @Nullable AnimationCategory backup, float chance, int transitionLength) {
        return register(name, backup, chance, transitionLength, transitionLength);
    }

    public static AnimationCategory register(String name, @Nullable AnimationCategory backup, float chance, int transitionIn, int transitionOut) {
        return register(name, backup, chance, transitionIn, transitionOut, s -> s.contains(name));
    }

    public static AnimationCategory register(String name, @Nullable AnimationCategory backup, float chance, int transitionIn, int transitionOut, Predicate<String> test) {
        AnimationCategory animationCategory = new AnimationCategory(name, backup, chance, transitionIn, transitionOut, test);
        CATEGORIES.add(animationCategory);
        return animationCategory;
    }
}
