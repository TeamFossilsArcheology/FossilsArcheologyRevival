package com.github.teamfossilsarcheology.fossil.compat.geckolib;

import software.bernie.geckolib3.core.ConstantValue;
import software.bernie.geckolib3.core.keyframe.AnimationPoint;
import software.bernie.geckolib3.core.util.Axis;

/**
 * An {@link AnimationPoint} of a {@link CatmullRomKeyFrame} that is calculated at runtime
 */
public class CatmullRomAnimationPoint extends AnimationPoint {
    public final double p0;
    public final double p3;

    private CatmullRomAnimationPoint(AnimationPoint point, double p0, double p3) {
        super(point.keyframe, point.currentTick, point.animationEndTick, point.animationStartValue, point.animationEndValue);
        this.p0 = p0;
        this.p3 = p3;
    }

    public static AnimationPoint convert(AnimationPoint point, boolean isRotation, Axis axis) {
        if (!(point.keyframe instanceof CatmullRomKeyFrame keyFrame)) {
            return point;
        }
        //Copy of AnimationController#getAnimationPointAtTick
        double startValue = keyFrame.p0.get();
        double endValue = keyFrame.p3.get();
        if (isRotation) {
            if (!(keyFrame.p0 instanceof ConstantValue)) {
                startValue = Math.toRadians(startValue);
                if (axis == Axis.X || axis == Axis.Y) {
                    startValue *= -1;
                }
            }
            if (!(keyFrame.p3 instanceof ConstantValue)) {
                endValue = Math.toRadians(endValue);
                if (axis == Axis.X || axis == Axis.Y) {
                    endValue *= -1;
                }
            }
        }
        return new CatmullRomAnimationPoint(point, startValue, endValue);
    }
}
