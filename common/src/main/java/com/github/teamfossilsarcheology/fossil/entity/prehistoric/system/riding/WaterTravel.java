package com.github.teamfossilsarcheology.fossil.entity.prehistoric.system.riding;

import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class WaterTravel {

    public static void tick(Prehistoric dino, @NotNull LivingEntity rider, ClientRidingSystem ridingSystem) {
        double direction = Mth.sign(rider.zza);
        float targetXRot = rider.getXRot();
        float targetYRot = Mth.wrapDegrees(rider.getYRot());
        float maxTurn = dino.getMaxTurnDistancePerTick() * 0.75f;
        //Limit x rotation to ensure the players view isn't blocked
        dino.setXRot(Mth.clamp(targetXRot, -75f, 75f));
        rotateVehicle(dino, ridingSystem, direction, targetYRot, maxTurn);

        if (dino.isControlledByLocalInstance()) {
            Vec3 targetMoveDelta = calculateMoveDelta(dino, ridingSystem, Mth.sign(rider.zza), targetXRot, targetYRot, maxTurn);
            dino.setDeltaMovement(targetMoveDelta);
            dino.move(MoverType.SELF, dino.getDeltaMovement());
        } else if (rider instanceof Player) {
            dino.setDeltaMovement(Vec3.ZERO);
        }
        dino.calculateEntityAnimation(dino, dino instanceof FlyingAnimal);
    }

    public static void rotateVehicle(Prehistoric dino, ClientRidingSystem ridingSystem, double direction, float targetYRot, float maxTurn) {
        ridingSystem.getTailRotations().initIfEmpty(dino.getYRot());
        boolean local = dino.isControlledByLocalInstance();
        boolean isMoving = local ? direction > 0 : dino.position().subtract(dino.xo, dino.getY(), dino.zo).horizontalDistance() > 0.01;
        if (isMoving) {
            dino.setYRot(RidingUtil.rotlerp(dino.getYRot(), targetYRot, maxTurn));
            //Tail rotations are delayed by some ticks
            float headTarget = Mth.clamp(Mth.degreesDifference(dino.getYRot(), targetYRot), -45, 45);
            dino.yHeadRot = Mth.wrapDegrees(Mth.approachDegrees(dino.yHeadRotO, dino.getYRot() + headTarget, maxTurn + 5));
            ridingSystem.getTailRotations().add(dino.yHeadRot);
        } else {
            dino.yHeadRot = Mth.approachDegrees(dino.yHeadRotO, dino.getYRot(), 5);
            ridingSystem.getTailRotations().addMax(dino.getYRot(), 5);
        }
        dino.yBodyRot = dino.getYRot();
    }

    private static Vec3 calculateMoveDelta(Prehistoric dino, ClientRidingSystem ridingSystem, double direction, float targetXRot, float targetYRot, float maxTurn) {
        double speed = dino.getAttributeValue(Attributes.MOVEMENT_SPEED) * 2;
        final float accelerationTicks = dino.getBbWidth() * 15;
        Vec3 look = RidingUtil.calculateViewVector(targetXRot, dino.getYRot());
        //Vertical speed is proportional to look angle
        double yVelocity = look.y < -0.3 || look.y > 0.2 ? look.y / 5 : 0;
        if (ridingSystem.isSprinting()) {
            speed *= dino.attributes().sprintMod();
            yVelocity *= dino.attributes().sprintMod();
        }
        if (!dino.level.getFluidState(dino.blockPosition().above(2)).is(FluidTags.WATER)) {
            //Prevent the mob from rising above the water
            //TODO: Different mobs might need different distance
            yVelocity = Math.min(0, yVelocity);
        }
        double acceleration = direction * speed / accelerationTicks;
        double zVelocity = ridingSystem.getPrevVelocity().z + acceleration;
        float turnDiff = Math.max(0, Mth.degreesDifferenceAbs(dino.getYRot(), targetYRot) - maxTurn);
        float turnMod = Mth.lerp(turnDiff / 180f, 1, 0.94f);
        Vec3 newVelocity = new Vec3(0, 0, applyFriction(zVelocity * turnMod, direction, speed));
        //Remember velocity without rotation and y component
        ridingSystem.setPrevVelocity(newVelocity);
        //Rotate velocity vector
        return new Vec3(newVelocity.z * look.x, yVelocity, newVelocity.z * look.z);
    }

    static double applyFriction(double velocity, double direction, double speed) {
        if (direction == 0 || velocity > speed) {
            //Slow down mob when no movement key is pressed or when switching from sprinting to walking
            final float friction = 0.915f;//Water friction
            velocity *= friction;
        }
        //No swimming backwards
        if (velocity < 0) {
            velocity = 0;
        }
        return velocity;
    }
}
