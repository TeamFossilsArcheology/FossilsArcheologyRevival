package com.github.teamfossilsarcheology.fossil.entity.prehistoric.system.riding;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class IdleDeadzone {
    private static final double DEADZONE = 0.05;
    private static final double MOVEMENT_THRESHOLD = 0.05;
    private static final double RESET_DISTANCE = 0.5;
    private Vec3 prevValue = Vec3.ZERO;

    /**
     * Filters out small changes in entity position
     */
    public Vec3 apply(Entity vehicle, Vec3 target) {
        if (vehicle.position().subtract(vehicle.xo, vehicle.yo, vehicle.zo).horizontalDistance() > MOVEMENT_THRESHOLD) {
            prevValue = target;
        } else {
            prevValue = new Vec3(apply(prevValue.x, target.x), apply(prevValue.y, target.y), apply(prevValue.z, target.z));
        }
        return prevValue;
    }

    private static double apply(double prev, double target) {
        if (Math.abs(target - prev) > RESET_DISTANCE) {
            return target;
        } else {
            double diff = target - prev;
            if (diff > DEADZONE) {
                return target - DEADZONE;
            } else if (diff < -DEADZONE) {
                return target + DEADZONE;
            }
        }
        return prev;
    }
}
