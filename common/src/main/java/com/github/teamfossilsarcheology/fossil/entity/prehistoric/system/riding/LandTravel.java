package com.github.teamfossilsarcheology.fossil.entity.prehistoric.system.riding;

import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class LandTravel {

    public static void tick(Prehistoric dino, @NotNull LivingEntity rider, ClientRidingSystem ridingSystem) {
        double direction = Mth.sign(rider.zza);
        float targetYRot = Mth.wrapDegrees(rider.getYRot());
        float maxTurn = dino.getMaxTurnDistancePerTick();
        if (direction < 0) {
            //Slow down turn while walking backwards
            maxTurn /= 2;
        }
        rotateVehicle(dino, ridingSystem, direction, targetYRot, maxTurn);

        if (dino.isControlledByLocalInstance()) {
            Vec3 targetMoveDelta = calculateMoveDelta(dino, ridingSystem, direction, targetYRot, maxTurn);
            dino.setDeltaMovement(targetMoveDelta.multiply(1, 1 / 0.98f, 1));
            dino.move(MoverType.SELF, dino.getDeltaMovement());
        } else if (rider instanceof Player) {
            dino.setDeltaMovement(Vec3.ZERO);
        }
        dino.calculateEntityAnimation(dino, dino instanceof FlyingAnimal);

    }

    private static void rotateVehicle(Prehistoric dino, ClientRidingSystem ridingSystem, double direction, float targetYRot, float maxTurn) {
        ridingSystem.getTailRotations().initIfEmpty(dino.getYRot());
        //is moving?
        boolean local = dino.isControlledByLocalInstance();
        if (local && direction != 0 || (!local && dino.position().subtract(dino.xo, dino.getY(), dino.zo).horizontalDistance() > 0.01)) {
            dino.setYRot(Util.rotlerp(dino.getYRot(), targetYRot, maxTurn));
            //Tail rotations are delayed by some ticks
            float headTarget = Mth.clamp(Mth.degreesDifference(dino.getYRot(), targetYRot), -45, 45);
            headTarget = direction < 0 ? -headTarget : headTarget;
            dino.yHeadRot = Mth.wrapDegrees(Mth.approachDegrees(dino.yHeadRotO, dino.getYRot() + headTarget, maxTurn + 5));

            float tail = dino.yHeadRot;
            if (direction < 0) {
                //flip tail but turn it only half as wide
                tail += 1.5f * (Mth.degreesDifference(dino.yHeadRot, dino.getYRot()));
            }
            ridingSystem.getTailRotations().add(tail);
        } else {
            dino.yHeadRot = Mth.approachDegrees(dino.yHeadRotO, dino.getYRot(), 5);
            ridingSystem.getTailRotations().addMax(dino.getYRot(), 5);
        }
        dino.yBodyRot = dino.getYRot();
    }

    private static Vec3 calculateMoveDelta(Prehistoric dino, ClientRidingSystem ridingSystem, double direction, float targetYRot, float maxTurn) {
        //Faster acceleration while sprinting (but also higher max speed)
        double speed = dino.getAttributeValue(Attributes.MOVEMENT_SPEED) * (ridingSystem.isSprinting() && !dino.horizontalCollision ? dino.attributes().sprintMod() * 1.5 : 1);
        float accelerationTicks = ridingSystem.isSprinting() ? dino.getBbWidth() * 20 : dino.getBbWidth() * 7;
        Vec3 targetVelocitay = new Vec3(0, 0, direction * speed / accelerationTicks);
        //Slow down mob while turning. Similar to SmoothTurningMoveControl
        //Turn of 180 becomes 180-maxTurn to speed up smaller mobs
        float turnDiff = Math.max(0, Mth.degreesDifferenceAbs(dino.getYRot(), targetYRot) - maxTurn);
        float turnMod = Mth.lerp(turnDiff / 180f, 1, 0.95f);
        boolean slowDownTargetVelocity = true;//TODO: Probably stick with this option
        if (slowDownTargetVelocity) {
            targetVelocitay = targetVelocitay.multiply(0, 0, turnMod);
        }

        Vec3 newVelocity = ridingSystem.getPrevVelocity().add(targetVelocitay);
        if (!slowDownTargetVelocity) {
            //TODO: Use turnmod end = 0.9 for walking and 0.95 for sprinting. Or maybe subtract constant value instead. Or scale slowdown based on speed
            newVelocity = newVelocity.multiply(0, 1, turnMod);
        }
        //Slow down mob when no movement key is pressed or when reversing. Subtract a constant value to stop walking faster than sprinting
        if (direction == 0 || direction != Mth.sign(newVelocity.z)) {
            newVelocity = new Vec3(0, newVelocity.y, Math.max(0, newVelocity.z - Mth.sign(newVelocity.z) * 0.01));
        }
        //Slow down mob when no movement key is pressed or when switching from sprinting to walking. Also enforce a lower max speed when walking backwards
        if (direction == 0 || newVelocity.z > speed || newVelocity.z < -speed / 2) {
            float friction = dino.level.getBlockState(getBlockPosBelowThatAffectsMyMovement(dino)).getBlock().getFriction();
            friction = Mth.lerp(friction, 0.86f, 0.95f);
            newVelocity = newVelocity.multiply(0, 1, friction);
        }
        newVelocity = calcGravity(dino, newVelocity);
        newVelocity = ridingSystem.tickJump(newVelocity);
        //Remember velocity without rotation
        ridingSystem.setPrevVelocity(newVelocity);
        //Rotate velocity vector
        return Util.getInputVector(newVelocity, dino.getYRot());
    }

    private static Vec3 calcGravity(LivingEntity entity, Vec3 vec3) {
        if (entity.isOnGround()) {
            vec3 = new Vec3(vec3.x, 0, vec3.z);
        }
        double d = 0.08;
        if (entity.getDeltaMovement().y <= 0.0 && entity.hasEffect(MobEffects.SLOW_FALLING)) {
            d = 0.01;
            entity.resetFallDistance();
        }
        double q = vec3.y;
        if (entity.hasEffect(MobEffects.LEVITATION)) {
            q += (0.05 * (entity.getEffect(MobEffects.LEVITATION).getAmplifier() + 1) - vec3.y) * 0.2;
            entity.resetFallDistance();
        } else if (entity.level.isClientSide && !entity.level.hasChunkAt(getBlockPosBelowThatAffectsMyMovement(entity))) {
            if (entity.getY() > entity.level.getMinBuildHeight()) {
                q = -0.1;
            } else {
                q = 0.0;
            }
        } else if (!entity.isNoGravity()) {
            q -= d;
        }
        return new Vec3(vec3.x, q * 0.98, vec3.z);
    }

    private static BlockPos getBlockPosBelowThatAffectsMyMovement(Entity entity) {
        return new BlockPos(entity.position().x, entity.getBoundingBox().minY - 0.5000001, entity.position().z);
    }
}
