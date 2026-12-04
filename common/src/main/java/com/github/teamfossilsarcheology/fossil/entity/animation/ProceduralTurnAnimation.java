package com.github.teamfossilsarcheology.fossil.entity.animation;

import com.github.teamfossilsarcheology.fossil.compat.geckolib.ProceduralBoneRotations;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricAnimatable;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricFlying;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricSwimming;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

/**
 * Client side procedural rotations for head, body and tail
 * <p>
 * Tail is simulated as a chain of segments that gets sort of mapped to a curve. The actual bones will later take a slice from that curve.
 * This is done separately for the yaw (turning left/right) and the pitch (swimming up/down). For the pitch the body itself follows
 * {@link PrehistoricAnimatable#getProceduralBodyXRot()} and the neck/head lead by a mirrored version of the tail curve.
 *
 * @see ProceduralBoneRotations
 */
public class ProceduralTurnAnimation {
    /** Number of segments. Independent of the actual tail bones, which get mapped onto them */
    private static final int TAIL_SEGMENTS = 4;
    /** Max angle between segments in degrees */
    private static final float MAX_TAIL_SEGMENT_ANGLE = 15;
    private static final float TAIL_LAG_FACTOR = 0.4f;
    private static final float MAX_BODY_PITCH_SPEED = 8;

    private final Mob mob;
    private final LaggingChain tailYRot = new LaggingChain(TAIL_SEGMENTS, TAIL_LAG_FACTOR, MAX_TAIL_SEGMENT_ANGLE);
    private LaggingChain tailXRot;
    private SpinePitchSettings pitchSettings = SpinePitchSettings.DEFAULT;
    private float bodyXRot;
    private float bodyXRotO;
    private boolean initialized;

    public ProceduralTurnAnimation(Mob mob) {
        this.mob = mob;
    }

    /**
     * Should be called on the client after the super.tick() call
     */
    public void tick() {
        float yBodyRot = mob.yBodyRot;
        float targetXRot = mob instanceof PrehistoricAnimatable<?> animatable ? animatable.getProceduralBodyXRot() : 0;
        if (!initialized) {
            initialized = true;
            if (mob instanceof PrehistoricAnimatable<?> animatable) {
                pitchSettings = animatable.getSpinePitchSettings();
            }
            tailXRot = new LaggingChain(TAIL_SEGMENTS, pitchSettings.lagFactor(), pitchSettings.maxSegmentAngle());
            bodyXRot = targetXRot;
            bodyXRotO = targetXRot;
            tailYRot.reset(yBodyRot);
            tailXRot.reset(bodyXRot);
            return;
        }
        tailYRot.tick(yBodyRot);
        bodyXRotO = bodyXRot;
        bodyXRot = Mth.approach(bodyXRot, targetXRot, MAX_BODY_PITCH_SPEED);
        tailXRot.tick(bodyXRot);
    }

    /**
     * @return yRot of the head relative to the body in degrees
     */
    public float getHeadYRot(float partialTick) {
        float head = Mth.rotLerp(partialTick, mob.yHeadRotO, mob.yHeadRot);
        float body = Mth.rotLerp(partialTick, mob.yBodyRotO, mob.yBodyRot);
        float debugmaxRotation = 60;
        return Mth.clamp(Mth.degreesDifference(body, head), -debugmaxRotation, debugmaxRotation);
    }

    /**
     * @return xRot of the head in degrees, positive is looking down
     */
    public float getHeadXRot(float partialTick) {
        if (!(mob instanceof Prehistoric prehistoric)) {
            return 0;
        }
        if (mob instanceof PrehistoricSwimming && mob.isInWater() || mob instanceof PrehistoricFlying flying && (flying.isFlying() || flying.isFallFlying())) {
            //These mobs use x rot to rotate the body
            return 0;
        }
        if (mob.getControllingPassenger() instanceof Player || prehistoric.isClimbing()) {
            return 0;
        }
        float maxRotation = 45;
        return Mth.clamp(Mth.lerp(partialTick, mob.xRotO, mob.getXRot()), -maxRotation, maxRotation);
    }

    /**
     * @param position position along the tail from 0 (base) to 1 (tip)
     * @return yRot of the tail at that position relative to the body in degrees
     */
    public float getTailYRot(float position, float partialTick) {
        return tailYRot.get(position, partialTick);
    }

    /**
     * @return xRot of the whole body in degrees, positive is looking down
     */
    public float getBodyXRot(float partialTick) {
        return Mth.lerp(partialTick, bodyXRotO, bodyXRot);
    }

    /**
     * @param position position along the tail from 0 (base) to 1 (tip)
     * @return xRot of the tail at that position relative to the body in degrees, positive is looking down
     */
    public float getTailXRot(float position, float partialTick) {
        return tailXRot == null ? 0 : tailXRot.get(position, partialTick);
    }

    /**
     * The front of the body leads in the direction the body is pitching. It mirrors how much the tail trails behind
     *
     * @param position position along the front from 0 (hips) to 1 (head)
     * @return xRot of the front at that position relative to the body in degrees, positive is looking down
     */
    public float getFrontXRot(float position, float partialTick) {
        return -getTailXRot(position, partialTick) * pitchSettings.frontLead();
    }

    /**
     * A chain of segments where each segment lags behind its parent. The first segment follows the body
     */
    private static class LaggingChain {
        private final int segments;
        private final float lagFactor;
        private final float maxSegmentAngle;
        private final float[] worldRot;
        /** Rotation of each segment relative to the body. Index 0 is the base of the chain */
        private final float[] offset;
        private final float[] offsetPrev;

        private LaggingChain(int segments, float lagFactor, float maxSegmentAngle) {
            this.segments = segments;
            this.lagFactor = lagFactor;
            this.maxSegmentAngle = maxSegmentAngle;
            this.worldRot = new float[segments];
            this.offset = new float[segments];
            this.offsetPrev = new float[segments];
        }

        private void reset(float bodyRot) {
            for (int i = 0; i < segments; i++) {
                worldRot[i] = bodyRot;
                offset[i] = 0;
                offsetPrev[i] = 0;
            }
        }

        private void tick(float bodyRot) {
            float parentRot = bodyRot;
            for (int i = 0; i < segments; i++) {
                offsetPrev[i] = offset[i];
                float lag = Mth.degreesDifference(worldRot[i], parentRot) * lagFactor;
                float rot = worldRot[i] + lag;
                float relative = Mth.clamp(Mth.degreesDifference(parentRot, rot), -maxSegmentAngle, maxSegmentAngle);
                worldRot[i] = Mth.wrapDegrees(parentRot + relative);
                offset[i] = Mth.degreesDifference(bodyRot, worldRot[i]);
                parentRot = worldRot[i];
            }
        }

        private float get(float position, float partialTick) {
            //position gets mapped to [floor(pos) - 1, floor(pos)] (pos = 2.4 is between segment 2 and 3 -> result = [1] + 0.4 * ([2] - [1]))
            float pos = Mth.clamp(position, 0, 1) * segments;
            int index = Mth.floor(pos);
            float start = index == 0 ? 0 : lerpOffset(index - 1, partialTick);
            if (index >= segments) {
                return start;
            }
            return Mth.lerp(pos - index, start, lerpOffset(index, partialTick));
        }

        private float lerpOffset(int index, float partialTick) {
            return Mth.lerp(partialTick, offsetPrev[index], offset[index]);
        }
    }
}
