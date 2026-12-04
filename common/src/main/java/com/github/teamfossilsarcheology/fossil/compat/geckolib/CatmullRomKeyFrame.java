package com.github.teamfossilsarcheology.fossil.compat.geckolib;

import software.bernie.geckolib3.core.easing.EasingType;
import software.bernie.geckolib3.core.keyframe.KeyFrame;
import software.bernie.shadowed.eliotlash.mclib.math.IValue;

public class CatmullRomKeyFrame extends KeyFrame<IValue> {
    public final IValue p0;
    public final IValue p3;

    public CatmullRomKeyFrame(Double length, IValue startValue, IValue endValue, IValue p0, IValue p3) {
        super(length, startValue, endValue, EasingType.CUSTOM);
        this.p0 = p0;
        this.p3 = p3;
    }

    public CatmullRomKeyFrame reversed() {
        return new CatmullRomKeyFrame(getLength(), getEndValue(), getStartValue(), p3, p0);
    }
}
