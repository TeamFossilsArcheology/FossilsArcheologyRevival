package com.github.teamfossilsarcheology.fossil.entity.prehistoric.system.riding;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class RidingUtil {

    public static Vec3 getInputVector(Vec3 relative, float facing) {
        double d = relative.lengthSqr();
        if (d < 1.0E-7) {
            return Vec3.ZERO;
        } else {
            float sin = Mth.sin(facing * Mth.DEG_TO_RAD);
            float cos = Mth.cos(facing * Mth.DEG_TO_RAD);
            return new Vec3(relative.x * cos - relative.z * sin, relative.y, relative.z * cos + relative.x * sin);
        }
    }

    /**
     * Attempt to rotate the first angle to become the second angle, but only allow overall direction change to at max be third parameter
     */
    public static float rotlerp(float sourceAngle, float targetAngle, float maximumChange) {
        float f = Mth.wrapDegrees(targetAngle - sourceAngle);
        if (f > maximumChange) {
            f = maximumChange;
        }

        if (f < -maximumChange) {
            f = -maximumChange;
        }

        float g = sourceAngle + f;
        if (g < 0.0F) {
            g += 360.0F;
        } else if (g > 360.0F) {
            g -= 360.0F;
        }

        return g;
    }

    /**
     * Attempt to rotate the first angle to become the second angle, but only allow overall direction change to at max be third parameter
     */
    static float rotlerp2(float sourceAngle, float targetAngle, float maximumChange) {
        float f = Mth.wrapDegrees(targetAngle - sourceAngle);
        if (f > maximumChange) {
            f = maximumChange;
        }

        if (f < -maximumChange) {
            f = -maximumChange;
        }

        float g = sourceAngle + f;
        if (g < -360.0F) {
            g += 360.0F;
        } else if (g > 360.0F) {
            g -= 360.0F;
        }

        return g;
    }

    //Use Vec3.directionFromRotation instead
    public static Vec3 calculateViewVector(float xRot, float yRot) {
        float f = xRot * (float) (Math.PI / 180.0);
        float g = -yRot * (float) (Math.PI / 180.0);
        float h = Mth.cos(g);
        float i = Mth.sin(g);
        float j = Mth.cos(f);
        float k = Mth.sin(f);
        return new Vec3((i * j), (-k), (h * j));
    }
}
