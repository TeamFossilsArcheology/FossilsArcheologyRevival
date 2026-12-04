package com.github.teamfossilsarcheology.fossil.entity.ai.control;

import com.github.teamfossilsarcheology.fossil.entity.util.Util;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;

/**
 * {@link SmoothSwimmingLookControl} but while swimming without a look target the head turns towards the swim direction ahead of the body.
 * Also xRot is kept while idle.
 *
 * @see FishMoveControl
 * @see CustomSwimMoveControl
 */
public class SwimmingLookControl extends SmoothSwimmingLookControl {
    /** Max yRot of the head relative to the body while swimming */
    private static final float MAX_SWIM_HEAD_Y_ROT = 45;
    private static final float MAX_LOOK_X_ROT = 60;
    private static final float LOOK_X_ROT_SPEED = 3;

    public SwimmingLookControl(Mob mob, int maxYRotFromCenter) {
        super(mob, maxYRotFromCenter);
    }

    @Override
    public void tick() {
        MoveControl moveControl = mob.getMoveControl();
        if (lookAtCooldown <= 0 && !mob.getNavigation().isDone() && moveControl.hasWanted()) {
            double x = moveControl.getWantedX() - mob.getX();
            double z = moveControl.getWantedZ() - mob.getZ();
            if (x * x + z * z > 1.0E-4) {
                //Head always stays ahead of the body
                float wantedYRot = Util.yawToYRot(Mth.atan2(z, x) * Mth.RAD_TO_DEG);
                float remainingTurn = Mth.clamp(Mth.degreesDifference(mob.getYRot(), wantedYRot), -MAX_SWIM_HEAD_Y_ROT, MAX_SWIM_HEAD_Y_ROT);
                float bodyTurn = Mth.degreesDifferenceAbs(mob.yRotO, mob.getYRot());
                mob.yHeadRot = rotateTowards(mob.yHeadRot, mob.getYRot() + remainingTurn, 15 + bodyTurn);
                mob.yHeadRot = Mth.rotateIfNecessary(mob.yHeadRot, mob.getYRot(), MAX_SWIM_HEAD_Y_ROT);
                return;
            }
        }
        if (lookAtCooldown <= 0) {
            //Vanilla turns the head back to the body with yMaxRotSpeed
            yMaxRotSpeed = (float) mob.getHeadRotSpeed();
        }
        float xRot = mob.getXRot();
        if (lookAtCooldown > 0 && mob.getNavigation().isDone()) {
            //Only when not moving, because xRot also decides the swim direction
            float current = xRot;
            xRot = getXRotD().map(target -> rotateTowards(current, Mth.clamp(target, -MAX_LOOK_X_ROT, MAX_LOOK_X_ROT), LOOK_X_ROT_SPEED)).orElse(xRot);
        }
        super.tick();
        mob.setXRot(xRot);
    }
}
