package com.github.teamfossilsarcheology.fossil.entity.animation;

import net.minecraft.util.Mth;

/**
 * Limits the pitch of a long swimming mob close to the water surface. Otherwise half of its body would rise out of the water when it swims up steeply.
 * All values are in model units
 *
 * @param pivotHeight the height of the pitch_root bone above the feet
 * @param frontLength the distance between the pitch_root bone and the snout
 * @param backLength  the distance between the pitch_root bone and the part of the tail that should stay in the water when the mob dives
 * @param maxRise     how far the snout and the tail can rise above the surface
 */
public record SurfacePitchSettings(float pivotHeight, float frontLength, float backLength, float maxRise) {

    /**
     * @param xRot  the wanted pitch in degrees, positive is looking down
     * @param depth the distance from the feet up to the surface
     */
    public float limit(float xRot, double depth) {
        return Mth.clamp(xRot, -maxAngle(depth, frontLength), maxAngle(depth, backLength));
    }

    /**
     * @return the depth from which on the pitch is not limited
     */
    public double maxDepth() {
        return pivotHeight - maxRise + Math.max(frontLength, backLength);
    }

    private float maxAngle(double depth, float length) {
        return (float) Math.asin(Mth.clamp((depth - pivotHeight + maxRise) / length, 0, 1)) * Mth.RAD_TO_DEG;
    }
}
