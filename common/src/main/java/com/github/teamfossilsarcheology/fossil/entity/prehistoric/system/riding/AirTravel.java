package com.github.teamfossilsarcheology.fossil.entity.prehistoric.system.riding;

import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricFlying;
import com.github.teamfossilsarcheology.fossil.entity.util.Util;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class AirTravel {
    private static final float MAX_PITCH = 75f;
    private static final float PITCH_SPEED = 10f;
    private static final float MAX_YAW = 60f;
    private static final float YAW_SPEED = 9f;


    public static void tick(PrehistoricFlying dino, @NotNull LivingEntity rider, ClientRidingSystem ridingSystem) {
        double direction = Mth.sign(rider.zza);
        float targetXRot = rider.getXRot();
        float targetYRot = rider.getYRot();
        float maxTurn = dino.getMaxTurnDistancePerTick();
        rotateVehicle(dino, ridingSystem, direction, targetXRot, targetYRot, maxTurn);

        if (dino.isControlledByLocalInstance()) {
            Vec3 targetMoveDelta = calculateMoveDelta(dino, ridingSystem, direction, targetXRot, targetYRot, maxTurn);
            dino.setDeltaMovement(dino.getDeltaMovement().scale(0.9).add(targetMoveDelta.scale(0.1)));
            dino.setDeltaMovement(targetMoveDelta);
            dino.move(MoverType.SELF, dino.getDeltaMovement());
        } else if (rider instanceof Player) {
            dino.setDeltaMovement(Vec3.ZERO);
        }
        dino.calculateEntityAnimation(dino, true);
    }

    private static void rotateVehicleOnlyWhenMoving(PrehistoricFlying dino, ClientRidingSystem ridingSystem, double direction, float targetXRot, float targetYRot, float maxTurn) {
        dino.prevYaw = dino.currentYaw;
        dino.prevPitch = dino.currentPitch;
        boolean local = dino.isControlledByLocalInstance();
        boolean isMoving = local ? direction != 0 : dino.position().subtract(dino.xo, dino.getY(), dino.zo).horizontalDistance() > 0.01;
        if (isMoving) {
            dino.setYRot(RidingUtil.rotlerp(dino.getYRot(), targetYRot, maxTurn));
            dino.yBodyRot = dino.getYRot();
            dino.yHeadRot = targetYRot;
            float yawDiff = dino.yBodyRot - dino.yBodyRotO;
            if (yawDiff < -1) {
                dino.currentYaw = Mth.approach(dino.currentYaw, MAX_YAW, YAW_SPEED);
            } else if (yawDiff > 1) {
                dino.currentYaw = Mth.approach(dino.currentYaw, -MAX_YAW, YAW_SPEED);
            } else {
                dino.currentYaw = Mth.approach(dino.currentYaw, 0, 3);
            }
            dino.currentYaw = -Util.clampedMap(Mth.wrapDegrees(dino.yHeadRot - dino.yBodyRot), 90, MAX_YAW);

            //Tail rotations are delayed by some ticks
            ridingSystem.getTailRotations().add(targetYRot);
            //Limit x rotation to ensure the players view isn't blocked
            float targetX = Mth.clamp(targetXRot, -MAX_PITCH, MAX_PITCH);
            if (direction != 0 || Math.abs(targetX) - 10 < Mth.EPSILON) {
                dino.setXRot(Mth.approach(dino.getXRot(), targetX, PITCH_SPEED));
            }
        } else {
            dino.currentYaw = Mth.approachDegrees(dino.currentYaw, 0, 5);
            dino.setXRot(Mth.approach(dino.getXRot(), 0, 5));
        }
        dino.currentPitch = dino.getXRot();
    }

    private static void rotateVehicle(PrehistoricFlying dino, ClientRidingSystem ridingSystem, double direction, float targetXRot, float targetYRot, float maxTurn) {
        //TODO: autopitch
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
        float targetX = Mth.clamp(targetXRot, -MAX_PITCH, MAX_PITCH);
        dino.setXRot(Mth.approach(dino.getXRot(), targetX, PITCH_SPEED));
        dino.currentPitch = dino.getXRot();

        //TODO:
        float b = Mth.clamp(Math.abs(targetXRot) / 90, 0, 1);
        float a = (1 - b * b);
        if (a != 1) {
            //dino.currentYaw = dino.currentYaw * a;
        }
    }

    private static Vec3 calculateMoveDelta(Prehistoric dino, ClientRidingSystem ridingSystem, double direction, float targetXRot, float targetYRot, float maxTurn) {
        float accelerationTicks = ridingSystem.isSprinting() ? dino.getBbWidth() * 20 : dino.getBbWidth() * 7;
        double speed = dino.getAttributeValue(Attributes.MOVEMENT_SPEED) * (ridingSystem.isSprinting() ? 3 : 2);
        Vec3 look = RidingUtil.calculateViewVector(targetXRot, dino.getYRot());
        //Vertical speed is proportional to look angle
        double yVelocity = look.y < -0.3 || look.y > 0.2 ? look.y / 5 : 0;
        if (ridingSystem.isSprinting()) {
            speed *= dino.attributes().sprintMod() * 1.5;
            yVelocity *= dino.attributes().sprintMod() * 1.5;
        }
        double acceleration = direction * speed / accelerationTicks;
        double zVelocity = ridingSystem.getPrevVelocity().z + acceleration;
        float turnDiff = Math.max(0, Mth.degreesDifferenceAbs(dino.getYRot(), targetYRot) - maxTurn);
        float turnMod = Mth.lerp(turnDiff / 180f, 1, 0.95f);
        zVelocity = applyFriction(zVelocity * turnMod, direction, speed);
        //Remember velocity without rotation and y component
        ridingSystem.setPrevVelocity(new Vec3(0, 0, zVelocity));
        //Rotate velocity vector
        return new Vec3(zVelocity * look.x, zVelocity * look.y, zVelocity * look.z);
    }

    private static double applyFriction(double velocity, double direction, double targetSpeed) {
        //Slow down mob when no movement key is pressed or when switching from sprinting to walking
        if (direction == 0 || velocity > targetSpeed) {
            float friction = 0.95f;//Water friction
            velocity *= friction;
        }
        return velocity;
    }
}
