package com.github.teamfossilsarcheology.fossil.entity.prehistoric.system.riding;

import net.minecraft.world.entity.Entity;

public class IdleDeadzone {
    private static final double DEADZONE = 0.05;
    private static final double MOVEMENT_DISTANCE = 0.05;
    private static final double RESET_DISTANCE = 0.5;
    private double prevValue;

    public double apply(Entity vehicle, double target) {
        if (vehicle.position().subtract(vehicle.xo, vehicle.yo, vehicle.zo).horizontalDistance() > MOVEMENT_DISTANCE) {
            prevValue = target;
        } else if (Math.abs(target - prevValue) > RESET_DISTANCE) {
            prevValue = target;
        } else {
            double diff = target - prevValue;
            if (diff > DEADZONE) {
                prevValue = target - DEADZONE;
            } else if (diff < -DEADZONE) {
                prevValue = target + DEADZONE;
            }
        }
        return prevValue;
    }
}
