package com.github.teamfossilsarcheology.fossil.entity.prehistoric.system.riding;

import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricFlying;
import com.github.teamfossilsarcheology.fossil.entity.util.Util;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class GlideTravel {
    public static final float MIN_PITCH = -25f;
    private static final float MAX_PITCH = 90f;
    private static final float PITCH_SPEED = 10f;
    private static final float MAX_YAW = 60f;
    private static final float YAW_SPEED = 9f;
    /** Vanilla elytra uses 0.99 */
    private static final double HORIZONTAL_DRAG = 0.99;
    /** Fraction of the horizontal speed kept each tick at full dive boost (during and shortly after a dive) */
    private static final double HORIZONTAL_DRAG_DIVE = 0.999;
    /** Vanilla elytra uses 0.98 */
    private static final double VERTICAL_DRAG = 0.98;

    //TODO: Implement a speed bost with spacebar?
    public static void tick(PrehistoricFlying dino, @NotNull LivingEntity rider, ClientRidingSystem ridingSystem) {
        float targetXRot = ridingSystem.isUnlockedCamera() ? dino.getXRot() : rider.getXRot();
        float targetYRot = ridingSystem.isUnlockedCamera() ? dino.getYRot() : rider.getYRot();
        float brake = AirTravel.calculateBrakeFactor(dino, ridingSystem, rider.getXRot());
        float visualTargetXRot = AirTravel.calculateBrakePitch(rider.getXRot(), brake);
        float maxTurn = dino.getMaxTurnDistancePerTick();
        rotateVehicle(dino, ridingSystem, visualTargetXRot, targetYRot, maxTurn);

        if (dino.isControlledByLocalInstance()) {
            Vec3 targetMoveDelta = calculateMoveDeltaGlide(dino, ridingSystem, targetXRot, brake);
            //Less drag during and after a dive so the momentum carries over
            double horizontalDrag = Mth.lerp(AirTravel.updateDiveBoost(dino, ridingSystem), HORIZONTAL_DRAG, HORIZONTAL_DRAG_DIVE);
            dino.setDeltaMovement(targetMoveDelta.multiply(horizontalDrag, VERTICAL_DRAG, horizontalDrag));
            ridingSystem.setPrevPos(dino.position());
            dino.move(MoverType.SELF, dino.getDeltaMovement());
        } else if (rider instanceof Player) {
            dino.setDeltaMovement(Vec3.ZERO);
        }
        dino.calculateEntityAnimation(dino, true);
    }

    private static void rotateVehicle(PrehistoricFlying dino, ClientRidingSystem ridingSystem, float targetXRot, float targetYRot, float maxTurn) {
        dino.prevYaw = dino.currentYaw;
        dino.prevPitch = dino.currentPitch;
        dino.yBodyRot = RidingUtil.rotlerp(dino.getYRot(), targetYRot, maxTurn);
        dino.yHeadRot = RidingUtil.rotlerp(dino.yHeadRot, targetYRot, maxTurn);
        dino.setYRot(dino.yBodyRot);

        float targetYaw = Util.clampedMap(Mth.wrapDegrees(targetYRot - dino.yBodyRot), 90, MAX_YAW);
        dino.currentYaw = Mth.approach(dino.currentYaw, -targetYaw, YAW_SPEED);

        //Tail rotations are delayed by some ticks
        ridingSystem.getTailRotations().add(targetYRot);
        //Limit x rotation to ensure the players view isn't blocked
        float targetX = Mth.clamp(targetXRot, MIN_PITCH, MAX_PITCH);
        dino.setXRot(Mth.approach(dino.getXRot(), targetX, PITCH_SPEED));
        dino.currentPitch = dino.getXRot();
    }

    private static Vec3 calculateMoveDeltaGlide(PrehistoricFlying dino, ClientRidingSystem ridingSystem, float targetXRot, float brake) {
        Vec3 move = dino.getDeltaMovement();
        float physicsXRot = Mth.lerp(brake, dino.getXRot(), targetXRot);
        Vec3 look = Vec3.directionFromRotation(physicsXRot, dino.getYRot());
        float xRotRad = dino.getXRot() * Mth.DEG_TO_RAD;
        double lookDist = look.horizontalDistance();
        double prevDist = move.horizontalDistance();
        double lookLength = look.length();
        double l = Math.cos(xRotRad);
        l = l * l * Math.min(1.0, lookLength / 0.4);
        double d = 0.08;
        move = dino.getDeltaMovement().add(0.0, d * (-1.0 + l * 0.75), 0.0);
        if (move.y < 0.0 && lookDist > 0.0) {
            double m = move.y * -0.1 * l;
            move = move.add(look.x * m / lookDist, m, look.z * m / lookDist);
        }

        if (xRotRad < 0.0F && lookDist > 0.0) {
            double m = prevDist * (-Mth.sin(xRotRad)) * 0.04;
            move = move.add(-look.x * m / lookDist, m * 3.2, -look.z * m / lookDist);
        }

        if (lookDist > 0.0) {
            move = move.add((look.x / lookDist * prevDist - move.x) * 0.1, 0.0, (look.z / lookDist * prevDist - move.z) * 0.1);
        }

        if (brake > 0) {
            double speed = move.length();
            if (speed > 0.3) {
                final double targetSpeed = 0.3;
                final double drag = 0.3;
                double newSpeed = Mth.lerp(drag * brake, speed, targetSpeed);
                move = move.scale(newSpeed / speed);
            }
        }

        if (look.y < -0.75 && brake <= 0) {
            dino.setDiving(true);
        } else if (look.y > -0.5 || brake > 0) {
            dino.setDiving(false);
        }
        return move;
    }

    private static double applyFriction(double velocity, double direction, double targetSpeed) {
        //Slow down mob when no movement key is pressed or when switching from sprinting to walking
        if (direction == 0 || velocity > targetSpeed) {
            float friction = 0.95f;//Water friction
            velocity *= friction;
        }
        //No flying backwards
        if (velocity < 0) {
            velocity = 0;
        }
        return velocity;
    }
}
