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
        float targetYRot = Mth.wrapDegrees(rider.getYRot());
        float maxTurn = dino.getMaxTurnDistancePerTick() * 0.75f;
        //Limit x rotation to ensure the players view isn't blocked
        dino.setXRot(Mth.clamp(rider.getXRot(), -75f, 75f));
        rotateVehicle(dino, ridingSystem, direction, targetYRot, maxTurn);

        if (dino.isControlledByLocalInstance()) {
            Vec3 targetMoveDelta = calculateMoveDelta(dino, ridingSystem, rider, targetYRot, maxTurn);
            dino.setDeltaMovement(targetMoveDelta);
            dino.move(MoverType.SELF, dino.getDeltaMovement());
        } else if (rider instanceof Player) {
            dino.setDeltaMovement(Vec3.ZERO);
        }
        dino.calculateEntityAnimation(dino, dino instanceof FlyingAnimal);
    }

    public static void rotateVehicle(Prehistoric dino, ClientRidingSystem ridingSystem, double direction, float targetYRot, float maxTurn) {
        ridingSystem.getTailRotations().initIfEmpty(dino.getYRot());
        //is moving?
        boolean local = dino.isControlledByLocalInstance();
        if (local && direction > 0 || (!local && dino.position().subtract(dino.xo, dino.getY(), dino.zo).horizontalDistance() > 0.01)) {
            dino.setYRot(Util.rotlerp(dino.getYRot(), targetYRot, maxTurn));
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

    private static Vec3 calculateMoveDelta(Prehistoric dino, ClientRidingSystem ridingSystem, LivingEntity rider, float targetYRot, float maxTurn) {
        final float accelerationTicks = dino.getBbWidth() * 15;
        double speed = dino.getAttributeValue(Attributes.MOVEMENT_SPEED) * 2;
        Vec3 look = Util.calculateViewVector(rider.getXRot(), dino.getYRot());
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
        double targetSpeed = Mth.sign(rider.zza) * speed / accelerationTicks;
        double zVelocity = ridingSystem.getPrevVelocity().z + targetSpeed;
        float turnDiff = Math.max(0, Mth.degreesDifferenceAbs(dino.getYRot(), targetYRot) - maxTurn);
        float turnMod = Mth.lerp(turnDiff / 180f, 1, 0.94f);
        zVelocity *= turnMod;
        if (rider.zza == 0 || zVelocity > speed) {
            //Slow down mob when no movement key is pressed or when switching from sprinting to walking
            final float friction = 0.915f;//Water frictionw
            zVelocity *= friction;
        }
        //No swimming backwards
        if (zVelocity < 0) {
            zVelocity = 0;
        }

        ridingSystem.setPrevVelocity(new Vec3(0, 0, zVelocity));
        return new Vec3(zVelocity * look.x, yVelocity, zVelocity * look.z);
    }
}
