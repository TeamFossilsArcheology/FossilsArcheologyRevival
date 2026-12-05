package com.github.teamfossilsarcheology.fossil.compat.geckolib;

import software.bernie.geckolib.core.keyframe.AnimationPoint;
import software.bernie.geckolib.core.keyframe.Keyframe;
import software.bernie.geckolib.core.object.Axis;
import software.bernie.shadowed.eliotlash.mclib.math.Constant;
import software.bernie.shadowed.eliotlash.mclib.math.IValue;

/**
 * An {@link AnimationPoint} of a {@link CatmullRomKeyFrame} that is calculated at runtime.
 * GeckoLib 4 points are records, so the calculated neighbors are stored as constants in a copy of the {@link CatmullRomKeyFrame}
 */
public class CatmullRomAnimationPoint {

    public static double p0(AnimationPoint point) {
        return CatmullRomKeyFrame.p0(point.keyFrame()).get();
    }

    public static double p3(AnimationPoint point) {
        return CatmullRomKeyFrame.p3(point.keyFrame()).get();
    }

    public static AnimationPoint convert(AnimationPoint point, boolean isRotation, Axis axis) {
        if (!CatmullRomKeyFrame.isCatmullRom(point.keyFrame())) {
            return point;
        }
        Keyframe<IValue> keyFrame = (Keyframe<IValue>) point.keyFrame();
        //Copy of AnimationController#getAnimationPointAtTick
        double startValue = CatmullRomKeyFrame.p0(keyFrame).get();
        double endValue = CatmullRomKeyFrame.p3(keyFrame).get();
        if (isRotation) {
            if (!(CatmullRomKeyFrame.p0(keyFrame) instanceof Constant)) {
                startValue = Math.toRadians(startValue);
                if (axis == Axis.X || axis == Axis.Y) {
                    startValue *= -1;
                }
            }
            if (!(CatmullRomKeyFrame.p3(keyFrame) instanceof Constant)) {
                endValue = Math.toRadians(endValue);
                if (axis == Axis.X || axis == Axis.Y) {
                    endValue *= -1;
                }
            }
        }
        Keyframe<IValue> evaluated = CatmullRomKeyFrame.create(keyFrame.length(), keyFrame.startValue(), keyFrame.endValue(), new Constant(startValue), new Constant(endValue));
        return new AnimationPoint(evaluated, point.currentTick(), point.transitionLength(), point.animationStartValue(), point.animationEndValue());
    }
}
