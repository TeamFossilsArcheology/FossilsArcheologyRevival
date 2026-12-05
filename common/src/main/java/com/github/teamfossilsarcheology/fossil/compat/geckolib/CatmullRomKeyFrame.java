package com.github.teamfossilsarcheology.fossil.compat.geckolib;

import software.bernie.geckolib.core.animation.EasingType;
import software.bernie.geckolib.core.keyframe.Keyframe;
import software.bernie.shadowed.eliotlash.mclib.math.IValue;

import java.util.List;

/**
 * A {@link EasingType#CATMULLROM} {@link Keyframe} that stores the two neighboring values in its {@link Keyframe#easingArgs()}.
 * GeckoLib 4 keyframes are records, so this can't be a subclass
 */
public class CatmullRomKeyFrame {

    public static Keyframe<IValue> create(double length, IValue startValue, IValue endValue, IValue p0, IValue p3) {
        return new Keyframe<>(length, startValue, endValue, EasingType.CATMULLROM, List.of(p0, p3));
    }

    public static boolean isCatmullRom(Keyframe<?> keyFrame) {
        return keyFrame != null && keyFrame.easingType() == EasingType.CATMULLROM && keyFrame.easingArgs().size() == 2;
    }

    public static IValue p0(Keyframe<?> keyFrame) {
        return keyFrame.easingArgs().get(0);
    }

    public static IValue p3(Keyframe<?> keyFrame) {
        return keyFrame.easingArgs().get(1);
    }

    public static Keyframe<IValue> reversed(Keyframe<IValue> keyFrame) {
        return create(keyFrame.length(), keyFrame.endValue(), keyFrame.startValue(), p3(keyFrame), p0(keyFrame));
    }
}
