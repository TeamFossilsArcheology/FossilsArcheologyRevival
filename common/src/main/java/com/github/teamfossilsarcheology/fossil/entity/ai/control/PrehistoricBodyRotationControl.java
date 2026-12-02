package com.github.teamfossilsarcheology.fossil.entity.ai.control;

import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.player.Player;

public class PrehistoricBodyRotationControl extends BodyRotationControl {
    private final Prehistoric mob;
    private float yawVelocity;
    private boolean turningInPlace;

    //TODO: Flying mobs?
    //TODO: Head pitch
    public PrehistoricBodyRotationControl(Prehistoric mob) {
        super(mob);
        this.mob = mob;
    }

    @Override
    public void clientTick() {
        if (mob.getControllingPassenger() instanceof Player) {
            super.clientTick();
            return;
        }
        if (isMoving2()) {
            mob.yBodyRot = mob.getYRot();
            yawVelocity = 0;
            turningInPlace = false;
        } else if (!(mob.getFirstPassenger() instanceof Mob)) {
            turnInPlace();
        }
        mob.yHeadRot = Mth.rotateIfNecessary(mob.yHeadRot, mob.yBodyRot, mob.getMaxHeadYRot());
    }

    private void turnInPlace() {
        float diff = Mth.degreesDifference(mob.yBodyRot, mob.yHeadRot);
        float absDiff = Mth.abs(diff);
        float startTurnLimit = mob.getMaxHeadYRot() * 0.6f;
        if (!turningInPlace && absDiff >startTurnLimit) {
            turningInPlace = true;
        }
        float maxSpeed = mob.getMaxTurnDistancePerTick() * 0.5f;
        float acceleration = maxSpeed * 0.2f;
        float desiredVelocity = 0;
        if (turningInPlace) {
            float remaining = Math.max(0, absDiff - 5);
            //Highest turn speed from which the body can still slow down before reaching the head
            float limit = Mth.sqrt(2 * acceleration * remaining);
            desiredVelocity = Math.copySign(Math.min(maxSpeed, limit), diff);
            if (remaining == 0) {
                turningInPlace = false;
            }
        }
        yawVelocity = Mth.approach(yawVelocity, desiredVelocity, acceleration);
        if (yawVelocity == 0) {
            return;
        }
        mob.yBodyRot = Mth.wrapDegrees(mob.yBodyRot + yawVelocity);
        if (!mob.level.isClientSide) {
            //Keep yRot in sync so that the body doesn't snap back mid-rotation once the mob starts moving
            mob.setYRot(mob.yBodyRot);
        }
    }

    private boolean isMoving2() {
        double x = mob.getX() - mob.xo;
        double z = mob.getZ() - mob.zo;
        return x * x + z * z > 2.5E-7;
    }
}
