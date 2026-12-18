package com.github.teamfossilsarcheology.fossil.entity.prehistoric.system.riding;

import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricFlying;
import com.github.teamfossilsarcheology.fossil.entity.util.Util;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class AirTravel {
    private static final float MAX_PITCH = 75f;
    private static final float PITCH_SPEED = 10f;
    private static final float MAX_YAW = 60f;
    private static final float YAW_SPEED = 9f;

    /** Rider looks up past this -> will stop braking */
    private static final float BRAKE_RIDER_RELEASE_PITCH = -10;
    /** The x rotation the mob will target when braking */
    private static final float BRAKE_PULL_UP_PITCH = -25f;
    /** How far from the ground the braking will stop */
    private static final float BRAKE_RELEASE_DISTANCE = 6;
    /** The minimum distance to the ground at which any mob will start braking */
    private static final float BRAKE_MIN_DISTANCE = 4;
    /** Multiplied with the descent speed to have faster mobs start braking sooner than BRAKE_MIN_DISTANCE */
    private static final float BRAKE_LOOKAHEAD = 5;
    private static final float BRAKE_MIN_DESCENT_SPEED = 0.05f;
    /** How much the mob slows down at full brake */
    private static final float BRAKE_MIN_SPEED_FRACTION = 0.3f;
    /** How fast the mob slows down */
    private static final float BRAKE_DRAG = 0.15f;
    private static final float BRAKE_RAMP_UP = 0.25f;
    private static final float BRAKE_RAMP_DOWN = 0.1f;
    /** The minimum distance to the ground for a dive to start. Prevents diving right after take-off */
    private static final float DIVE_MIN_DISTANCE = BRAKE_MIN_DISTANCE;
    /** Speed multiplier while diving */
    private static final float DIVE_BOOST = 2;
    /** How fast the dive boost builds up per tick while diving (0-1) */
    private static final float DIVE_BOOST_RAMP_UP = 0.1f;
    /** How fast the dive boost decays per tick after the dive is over (0-1) */
    private static final float DIVE_BOOST_RAMP_DOWN = 0.005f;
    private static final float WATER_DRAG = 0.9f;


    public static void tick(PrehistoricFlying dino, @NotNull LivingEntity rider, ClientRidingSystem ridingSystem) {
        double direction = Mth.sign(rider.zza);
        float targetXRot = dino.isUnlockedCamera() ? dino.getXRot() : rider.getXRot();
        float brake = calculateBrakeFactor(dino, ridingSystem, targetXRot);
        float visualTargetXRot = calculateBrakePitch(targetXRot, brake);
        float targetYRot = dino.isUnlockedCamera() ? dino.getYRot() : rider.getYRot();
        float maxTurn = dino.getMaxTurnDistancePerTick();
        rotateVehicle(dino, direction, visualTargetXRot, targetYRot, maxTurn);

        if (dino.isControlledByLocalInstance()) {
            Vec3 targetMoveDelta = calculateMoveDelta(dino, ridingSystem, direction, targetXRot, targetYRot, maxTurn, brake);
            targetMoveDelta = preventDiving(dino, targetMoveDelta);
            dino.setDeltaMovement(targetMoveDelta);
            ridingSystem.setPrevPos(dino.position());
            dino.move(MoverType.SELF, dino.getDeltaMovement());
        } else if (rider instanceof Player) {
            dino.setDeltaMovement(Vec3.ZERO);
        }
        dino.calculateEntityAnimation(dino, true);
    }

    private static Vec3 preventDiving(PrehistoricFlying dino, Vec3 moveDelta) {
        if (moveDelta.y >= 0) {
            return moveDelta;
        }
        double bottom = Math.min(dino.getBoundingBox().minY, dino.getY());
        Vec3 start = new Vec3(dino.getX(), bottom, dino.getZ());
        BlockHitResult hit = dino.level.clip(new ClipContext(start, start.add(moveDelta), ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, dino));
        if (hit.getType() == HitResult.Type.MISS) {
            return moveDelta;
        }
        FluidState fluid = dino.level.getFluidState(hit.getBlockPos());
        if (fluid.isEmpty()) {
            return moveDelta;
        }
        double surface = hit.getLocation().y;
        //Mobs touching the water will switch to a different Travel class
        double offset = dino.canSwim() && fluid.is(FluidTags.WATER) ? -0.1 : 0.01;
        double maxDescent = Math.min(0, surface + offset - bottom);
        return new Vec3(moveDelta.x, Math.max(moveDelta.y, maxDescent), moveDelta.z);
    }

    public static float calculateBrakeFactor(PrehistoricFlying dino, ClientRidingSystem ridingSystem, float riderXRot) {
        boolean braking = dino.isBraking();
        if (dino.isControlledByLocalInstance()) {
            braking = shouldBrake(dino, ridingSystem, riderXRot, braking);
            ridingSystem.setBraking(braking);
        }
        float target = braking ? 1f : 0f;
        float factor = Mth.approach(dino.getBrakeDegree(), target, braking ? BRAKE_RAMP_UP : BRAKE_RAMP_DOWN);
        dino.setBrakeDegree(factor);
        return factor;
    }

    private static boolean shouldBrake(PrehistoricFlying dino, ClientRidingSystem ridingSystem, float riderXRot, boolean braking) {
        Vec3 pos = dino.position();
        Vec3 last = ridingSystem.getPrevPos();
        Vec3 vel = pos.subtract(last);

        if (vel.lengthSqr() > 25) {
            braking = false;
        } else if (!braking) {
            double speed = vel.length();
            double descent = -vel.y;

            if (descent >= BRAKE_MIN_DESCENT_SPEED && speed > Mth.EPSILON) {
                double steepness = descent / speed;
                if (steepness > 0.15) {
                    //TODO: More lookahead and less min because right now it starts too early during a slow descend
                    double brakeStart = BRAKE_MIN_DISTANCE + descent * BRAKE_LOOKAHEAD;
                    braking = groundDistance(dino, brakeStart) < brakeStart;
                }
            }
        } else {
            boolean pullUp = riderXRot < BRAKE_RIDER_RELEASE_PITCH;
            braking = !pullUp && groundDistance(dino, BRAKE_RELEASE_DISTANCE) < BRAKE_RELEASE_DISTANCE;
        }
        return braking;
    }

    public static float calculateBrakePitch(float riderXRot, float brake) {
        if (brake <= 0) {
            return riderXRot;
        }
        float pullUp = Math.min(riderXRot, BRAKE_PULL_UP_PITCH);
        return Mth.lerp(brake, riderXRot, pullUp);
    }

    private static void rotateVehicleOnlyWhenMoving(PrehistoricFlying dino, double direction, float targetXRot, float targetYRot, float maxTurn) {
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

    private static void rotateVehicle(PrehistoricFlying dino, double direction, float targetXRot, float targetYRot, float maxTurn) {
        dino.prevYaw = dino.currentYaw;
        dino.prevPitch = dino.currentPitch;
        dino.yBodyRot = RidingUtil.rotlerp(dino.getYRot(), targetYRot, maxTurn);
        dino.yHeadRot = RidingUtil.rotlerp(dino.yHeadRot, targetYRot, maxTurn);
        dino.setYRot(dino.yBodyRot);

        float targetYaw = Util.clampedMap(Mth.wrapDegrees(targetYRot - dino.yBodyRot), 90, MAX_YAW);
        dino.currentYaw = Mth.approach(dino.currentYaw, -targetYaw, YAW_SPEED);
        //Limit x rotation to ensure the players view isn't blocked
        float targetX = Mth.clamp(targetXRot, -MAX_PITCH, MAX_PITCH);
        dino.setXRot(Mth.approach(dino.getXRot(), targetX, PITCH_SPEED));
        dino.currentPitch = dino.getXRot();
    }

    private static Vec3 calculateMoveDelta(PrehistoricFlying dino, ClientRidingSystem ridingSystem, double direction, float targetXRot, float targetYRot, float maxTurn, float brake) {
        float accelerationTicks = ridingSystem.isSprinting() ? dino.getBbWidth() * 20 : dino.getBbWidth() * 7;
        double speed = dino.getAttributeValue(Attributes.MOVEMENT_SPEED) * (ridingSystem.isSprinting() ? dino.attributes().sprintMod() * 2 : 2);
        Vec3 look = Vec3.directionFromRotation(targetXRot, dino.getYRot());
        if (look.y < -0.75 && direction != 0 && brake <= 0 && !dino.isDiving() && groundDistance(dino, DIVE_MIN_DISTANCE) >= DIVE_MIN_DISTANCE) {
            ridingSystem.setDiving(true);
        } else if (look.y > -0.5 || direction == 0 || brake > 0) {
            ridingSystem.setDiving(false);
        }
        speed *= Mth.lerp(updateDiveBoost(dino, ridingSystem), 1, DIVE_BOOST);
        double acceleration = direction * speed / accelerationTicks;
        double zVelocity = ridingSystem.getPrevVelocity().z + acceleration;
        float turnDiff = Math.max(0, Mth.degreesDifferenceAbs(dino.getYRot(), targetYRot) - maxTurn);
        float turnMod = Mth.lerp(turnDiff / 180f, 1, 0.95f);
        zVelocity = applyFriction(zVelocity * turnMod, direction, speed);
        if (brake > 0) {
            double landingSpeed = speed * BRAKE_MIN_SPEED_FRACTION;
            double maxSpeed = Mth.lerp(brake, speed, landingSpeed);
            if (zVelocity > maxSpeed) {
                zVelocity = Mth.lerp(BRAKE_DRAG, zVelocity, maxSpeed);
            }
        }
        if (dino.isInWater()) {
            zVelocity *= WATER_DRAG;
        }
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
        //No flying backwards
        if (velocity < 0) {
            velocity = 0;
        }
        return velocity;
    }

    public static float updateDiveBoost(PrehistoricFlying dino, ClientRidingSystem ridingSystem) {
        float diveBoost = dino.isDiving()
                ? Mth.approach(ridingSystem.getDiveBoost(), 1, DIVE_BOOST_RAMP_UP)
                : Mth.approach(ridingSystem.getDiveBoost(), 0, DIVE_BOOST_RAMP_DOWN);
        ridingSystem.setDiveBoost(diveBoost);
        return diveBoost;
    }

    public static double groundDistance(PrehistoricFlying dino, double maxDistance) {
        //With Prehistoric#getBoundingBoxYOffset the bounding box can differ from the position
        double legHeight = Math.max(0, dino.getBoundingBox().minY - dino.getY());
        Vec3 start = new Vec3(dino.getX(), dino.getY() + legHeight, dino.getZ());
        Vec3 end = start.add(0, -maxDistance - legHeight, 0);
        HitResult hit = dino.level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, dino));
        return hit.getType() == HitResult.Type.MISS ? Double.MAX_VALUE : Math.max(0, start.y - hit.getLocation().y - legHeight);
    }
}
