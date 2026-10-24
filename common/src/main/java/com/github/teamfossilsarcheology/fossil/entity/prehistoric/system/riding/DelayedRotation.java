package com.github.teamfossilsarcheology.fossil.entity.prehistoric.system.riding;

import net.minecraft.util.Mth;

import java.util.LinkedList;

public class DelayedRotation {
    private final LinkedList<Float> rotations = new LinkedList<>();
    private final int delay;

    public DelayedRotation(int delay) {
        this.delay = delay;
    }

    /**
     * Initializes the history with the given rotation if nothing has been recorded yet
     */
    public void initIfEmpty(float initialRotation) {
        if (rotations.isEmpty()) {
            rotations.add(initialRotation);
        }
    }

    /**
     * Appends a rotation to the history. If the difference in rotation is larger than {@code stepSize} it will be clamped.
     * Only at most {@code delay} entries will be held.
     *
     * @param stepSize the max number of degrees the new rotation will differ from the last
     */
    public void addMax(float rotation, int stepSize) {
        if (rotations.isEmpty()) {
            add(rotation);
        } else {
            add(Mth.approachDegrees(rotations.getLast(), rotation, stepSize));
        }
    }

    /**
     * Appends a rotation to the history. Only at most {@code delay} entries will be held
     */
    public void add(float rotation) {
        rotations.add(rotation);
        if (rotations.size() > delay) {
            rotations.pop();
        }
    }

    /**
     * Returns the rotation delayed by {@code delay} ticks, interpolated between the oldest recorded entries
     *
     * @return the delayed rotation in degrees, wrapped to the range -180 to +180, or {@code fallback} if fewer than {@code delay} entries have been recorded
     */
    public float getDelayed(float partialTick, float fallback) {
        if (rotations.size() < delay) {
            return fallback;
        }
        float newer = rotations.get(1);
        float older = rotations.get(0);
        //Can't use Mth.lerp since current can be -180 and prev can be +180
        return Mth.wrapDegrees(older + partialTick * Mth.degreesDifference(older, newer));
    }
}
