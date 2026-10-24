package com.github.teamfossilsarcheology.fossil.entity.prehistoric.system.riding;

import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricFlying;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class AirTravel {

    public static void tick(PrehistoricFlying dino, @NotNull LivingEntity rider, ClientRidingSystem ridingSystem) {
        float targetYRot = rider.getYRot();
        float maxTurn = dino.getMaxTurnDistancePerTick();
        rotateVehicle(dino, ridingSystem, rider.getXRot(), targetYRot, maxTurn);

        if (dino.isControlledByLocalInstance()) {
            Vec3 targetMoveDelta = calculateMoveDelta(dino, ridingSystem, rider, targetYRot, maxTurn);
            dino.setDeltaMovement(dino.getDeltaMovement().scale(0.9).add(targetMoveDelta.scale(0.1)));
            dino.setDeltaMovement(targetMoveDelta);
            dino.move(MoverType.SELF, dino.getDeltaMovement());
        } else if (rider instanceof Player) {
            dino.setDeltaMovement(Vec3.ZERO);
        }
        dino.calculateEntityAnimation(dino, true);
    }

    private static void rotateVehicle(PrehistoricFlying dino, ClientRidingSystem ridingSystem, float targetXRot, float targetYRot, float maxTurn) {
        dino.setYRot(Util.rotlerp(dino.getYRot(), targetYRot, maxTurn));
        dino.yBodyRot = dino.getYRot();
        dino.yHeadRot = targetYRot;
        float yawDiff = dino.yBodyRot - dino.yBodyRotO;
        dino.prevYaw = dino.currentYaw;
        dino.prevPitch = dino.currentPitch;
        if (yawDiff < -1) {
            dino.currentYaw = Mth.approach(dino.currentYaw, 60, 9);
        } else if (yawDiff > 1) {
            dino.currentYaw = Mth.approach(dino.currentYaw, -60, 9);
        } else {
            dino.currentYaw = Mth.approach(dino.currentYaw, 0, 3);
        }
        dino.currentYaw = -Mth.clamp(Mth.wrapDegrees(dino.yHeadRot - dino.yBodyRot) / 90, -1, 1) * 60;

        //Tail rotations are delayed by some ticks
        ridingSystem.getTailRotations().add(targetYRot);
        //Limit x rotation to ensure the players view isn't blocked
        float targetX = Mth.clamp(targetXRot, -75f, 75f);
        dino.setXRot(Mth.approach(dino.getXRot(), targetX, 10));
        dino.currentPitch = dino.getXRot();
        float b = Mth.clamp(Math.abs(targetXRot) / 90, 0, 1);
        float a = (1 - b * b);
        if (a != 1) {
            //dino.currentYaw = dino.currentYaw * a;
        }
    }

    private static Vec3 calculateMoveDelta(Prehistoric dino, ClientRidingSystem ridingSystem, LivingEntity rider, float targetYRot, float maxTurn) {
        float accelerationTicks = ridingSystem.isSprinting() ? dino.getBbWidth() * 20 : dino.getBbWidth() * 7;
        double speed = dino.getAttributeValue(Attributes.MOVEMENT_SPEED) * 2;
        Vec3 look = Util.calculateViewVector(rider.getXRot(), dino.getYRot());
        //Vertical speed is proportional to look angle
        double yVelocity = look.y < -0.3 || look.y > 0.2 ? look.y / 5 : 0;
        if (ridingSystem.isSprinting()) {
            speed *= dino.attributes().sprintMod() * 1.5;
            yVelocity *= dino.attributes().sprintMod() * 1.5;
        }
        double targetSpeed = Mth.sign(rider.zza) * speed / accelerationTicks;
        double zVelocity = ridingSystem.getPrevVelocity().z + targetSpeed;
        float turnDiff = Math.max(0, Mth.degreesDifferenceAbs(dino.getYRot(), targetYRot) - maxTurn);
        float turnMod = Mth.lerp(turnDiff / 180f, 1, 0.95f);
        zVelocity *= turnMod;
        if (rider.zza == 0 || zVelocity > speed) {
            //Slow down mob when no movement key is pressed or when switching from sprinting to walking
            float friction = 0.95f;//Water friction
            zVelocity *= friction;
        }

        ridingSystem.setPrevVelocity(new Vec3(0, 0, zVelocity));
        return new Vec3(zVelocity * look.x, yVelocity, zVelocity * look.z);
    }
}
