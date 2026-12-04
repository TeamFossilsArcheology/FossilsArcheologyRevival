package com.github.teamfossilsarcheology.fossil.entity.animation;

import com.github.teamfossilsarcheology.fossil.compat.geckolib.ProceduralBoneRotations;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricFlying;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricSwimming;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

/**
 * Client side procedural rotations for head and tail
 * <p>
 * Tail is simulated as a chain of segments that gets sort of mapped to a curve. The actual bones will later take a slice from that curve
 *
 * @see ProceduralBoneRotations
 */
public class ProceduralTurnAnimation {
    /** Number of segments. Independent of the actual tail bones, which get mapped onto them */
    private static final int TAIL_SEGMENTS = 4;
    /** Max angle between segments in degrees */
    private static final float MAX_TAIL_SEGMENT_ANGLE = 15;

    private final Mob mob;
    private final float[] tailWorldYRot = new float[TAIL_SEGMENTS];
    /** yRot of each tail segment relative to the body. Index 0 is the base of the tail */
    private final float[] tailOffset = new float[TAIL_SEGMENTS];
    private final float[] tailOffsetPrev = new float[TAIL_SEGMENTS];
    private boolean initialized;

    public ProceduralTurnAnimation(Mob mob) {
        this.mob = mob;
    }

    /**
     * Should be called on the client after the super.tick() call
     */
    public void tick() {
        float yBodyRot = mob.yBodyRot;
        if (!initialized) {
            initialized = true;
            for (int i = 0; i < TAIL_SEGMENTS; i++) {
                tailWorldYRot[i] = yBodyRot;
                tailOffset[i] = 0;
                tailOffsetPrev[i] = 0;
            }
            return;
        }
        float parentYRot = yBodyRot;
        for (int i = 0; i < TAIL_SEGMENTS; i++) {
            tailOffsetPrev[i] = tailOffset[i];
            float lag = Mth.degreesDifference(tailWorldYRot[i], parentYRot) * 0.4f;
            float yRot = tailWorldYRot[i] + lag;
            float relative = Mth.clamp(Mth.degreesDifference(parentYRot, yRot), -MAX_TAIL_SEGMENT_ANGLE, MAX_TAIL_SEGMENT_ANGLE);
            tailWorldYRot[i] = Mth.wrapDegrees(parentYRot + relative);
            tailOffset[i] = Mth.degreesDifference(yBodyRot, tailWorldYRot[i]);
            parentYRot = tailWorldYRot[i];
        }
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
        //position gets mapped to [floor(pos) - 1, floor(pos)] (pos = 2.4 is between segment 2 and 3 -> result = [1] + 0.4 * ([2] - [1]))
        float pos = Mth.clamp(position, 0, 1) * TAIL_SEGMENTS;
        int index = Mth.floor(pos);
        float start = index == 0 ? 0 : lerpTailOffset(index - 1, partialTick);
        if (index >= TAIL_SEGMENTS) {
            return start;
        }
        return Mth.lerp(pos - index, start, lerpTailOffset(index, partialTick));
    }

    private float lerpTailOffset(int index, float partialTick) {
        return Mth.lerp(partialTick, tailOffsetPrev[index], tailOffset[index]);
    }
}
