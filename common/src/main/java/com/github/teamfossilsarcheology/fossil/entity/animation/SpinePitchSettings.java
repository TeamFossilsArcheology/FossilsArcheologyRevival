package com.github.teamfossilsarcheology.fossil.entity.animation;

/**
 * Controls how flexible the spine is when a mob changes its pitch
 *
 * @param lagFactor       how fast each tail segment catches up with its parent per tick (0-1). Lower values bend more
 * @param maxSegmentAngle max angle in degrees between two tail segments
 * @param frontLead       how much the neck and head lead the body, relative to how much the tail trails behind
 * @see ProceduralTurnAnimation
 */
public record SpinePitchSettings(float lagFactor, float maxSegmentAngle, float frontLead) {
    public static final SpinePitchSettings DEFAULT = new SpinePitchSettings(0.45f, 12, 0.5f);
}
