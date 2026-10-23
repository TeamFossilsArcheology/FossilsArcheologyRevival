package com.github.teamfossilsarcheology.fossil.entity.prehistoric.system;

import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricFlying;
import com.github.teamfossilsarcheology.fossil.network.C2SRidingActionMessage;
import com.github.teamfossilsarcheology.fossil.network.MessageHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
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

import java.util.LinkedList;

public class ClientRidingSystem {
    private static final int TAIL_ROTATION_DELAY = 4;
    private final Prehistoric dino;
    private final LinkedList<Float> tailRotations = new LinkedList<>();
    private Vec3 prevVelocity = Vec3.ZERO;
    private int sprintTriggerTime;
    private boolean sprinting;
    private boolean prevForward;
    private float playerJumpPendingScale;


    public ClientRidingSystem(Prehistoric dino) {
        this.dino = dino;
    }

    public void tick(LivingEntity rider) {
        if (dino.isControlledByLocalInstance()) {
            if (this.sprintTriggerTime > 0) {
                this.sprintTriggerTime--;
            }
            boolean forwardPressed = Minecraft.getInstance().options.keyUp.isDown();
            if (!isSprinting() && forwardPressed && !prevForward) {
                if (sprintTriggerTime == 0) {
                    sprintTriggerTime = 7;
                } else {
                    setSprinting(true);
                }
            }
            if (!isSprinting() && Minecraft.getInstance().options.keySprint.isDown() && !(dino instanceof PrehistoricFlying)) {
                setSprinting(true);
            }
            if (isSprinting() && !forwardPressed) {
                setSprinting(false);
            }

            prevForward = forwardPressed;
        }
    }

    public void tickLand(@NotNull LivingEntity rider) {
        double direction = Mth.sign(rider.zza);
        float riderYRot = Mth.wrapDegrees(rider.getYRot());
        float targetYRot = riderYRot;
        float maxTurn = dino.getMaxTurnDistancePerTick();
        if (direction < 0) {
            //Slow down turn while walking backwards
            maxTurn /= 2;
        }
        if (tailRotations.isEmpty()) {
            tailRotations.add(dino.getYRot());
        }
        //is moving?
        boolean local = dino.isControlledByLocalInstance();
        if (local && direction != 0 || (!local && dino.position().subtract(dino.xo, dino.getY(), dino.zo).horizontalDistance() > 0.01)) {
            dino.setYRot(rotlerp(dino.getYRot(), targetYRot, maxTurn));
            //Tail rotations are delayed by some ticks

            float headTarget = Mth.clamp(Mth.degreesDifference(dino.getYRot(), riderYRot), -45, 45);
            headTarget = direction < 0 ? -headTarget : headTarget;
            dino.yHeadRot = Mth.wrapDegrees(Mth.approachDegrees(dino.yHeadRotO, dino.getYRot() + headTarget, maxTurn + 5));

            float tail = dino.yHeadRot;
            if (direction < 0) {
                //flip tail but turn it only half as wide
                tail += 1.5f * (Mth.degreesDifference(dino.yHeadRot, dino.getYRot()));
            }
            tailRotations.add(tail);
        } else {
            dino.yHeadRot = Mth.approachDegrees(dino.yHeadRotO, dino.getYRot(), 5);
            tailRotations.add(Mth.approachDegrees(tailRotations.getLast(), dino.getYRot(), 5));
        }

        dino.yBodyRot = dino.getYRot();
        if (tailRotations.size() > TAIL_ROTATION_DELAY) {//TODO: Maybe move this to a separate class. Could initialize first entry
            tailRotations.pop();
        }

        if (dino.isControlledByLocalInstance()) {
            //Faster acceleration while sprinting (but also higher max speed)
            double speed = dino.getAttributeValue(Attributes.MOVEMENT_SPEED) * (isSprinting() && !dino.horizontalCollision ? dino.attributes().sprintMod() * 1.5 : 1);
            float accelerationTicks = isSprinting() ? dino.getBbWidth() * 20 : dino.getBbWidth() * 7;
            Vec3 targetVelocitay = new Vec3(0, 0, direction * speed / accelerationTicks);
            //Slow down mob while turning. Similar to SmoothTurningMoveControl
            //Turn of 180 becomes 180-maxTurn to speed up smaller mobs
            float turnDiff = Math.max(0, Mth.degreesDifferenceAbs(dino.getYRot(), targetYRot) - maxTurn);
            float turnMod = Mth.lerp(turnDiff / 180f, 1, 0.95f);
            boolean slowDownTargetVelocity = true;//TODO: Probably stick with this option
            if (slowDownTargetVelocity) {
                targetVelocitay = targetVelocitay.multiply(0, 0, turnMod);
            }
            Vec3 newVelocity = prevVelocity.add(targetVelocitay);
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
                float friction = dino.level.getBlockState(getBlockPosBelowThatAffectsMyMovement()).getBlock().getFriction();
                friction = Mth.lerp(friction, 0.86f, 0.95f);
                newVelocity = newVelocity.multiply(0, 1, friction);
            }

            newVelocity = calcGravity(newVelocity);
            newVelocity = tickJump(newVelocity);

            //Remember velocity without rotation
            prevVelocity = newVelocity;
            //Rotate velocity vector
            Vec3 targetMoveDelta = getInputVector(newVelocity, dino.getYRot());
            dino.setDeltaMovement(targetMoveDelta.multiply(1, 1 / 0.98f, 1));
            dino.move(MoverType.SELF, dino.getDeltaMovement());
        } else if (rider instanceof Player) {
            dino.setDeltaMovement(Vec3.ZERO);
        }
        dino.calculateEntityAnimation(dino, this instanceof FlyingAnimal);
        //TODO: Extract methods

    }

    public void slowWater(@NotNull LivingEntity rider) {
        double direction = Mth.sign(rider.zza);
        float riderYRot = Mth.wrapDegrees(rider.getYRot());
        float maxTurn = dino.getMaxTurnDistancePerTick();
        if (tailRotations.isEmpty()) {
            tailRotations.add(dino.getYRot());
        }
        boolean local = dino.isControlledByLocalInstance();
        if (local && direction > 0 || (!local && dino.position().subtract(dino.xo, dino.getY(), dino.zo).horizontalDistance() > 0.01)) {
            dino.setYRot(rotlerp(dino.getYRot(), riderYRot, maxTurn));
            float headTarget = Mth.clamp(Mth.degreesDifference(dino.getYRot(), riderYRot), -45, 45);
            dino.yHeadRot = Mth.wrapDegrees(Mth.approachDegrees(dino.yHeadRotO, dino.getYRot() + headTarget, maxTurn + 5));
            tailRotations.add(dino.yHeadRot);
        } else {
            dino.yHeadRot = Mth.approachDegrees(dino.yHeadRotO, dino.getYRot(), 5);
            tailRotations.add(Mth.approachDegrees(tailRotations.getLast(), dino.getYRot(), 5));
        }
        dino.yBodyRot = dino.getYRot();
        if (tailRotations.size() > TAIL_ROTATION_DELAY) {
            tailRotations.pop();
        }

        if (dino.isControlledByLocalInstance()) {
            double speed = dino.getAttributeValue(Attributes.MOVEMENT_SPEED) * 0.5;
            //Apply gravity if too high (small dead zone above jump threshold)
            double downwardMovement = dino.getFluidHeight(FluidTags.WATER) < dino.getFluidJumpThreshold() - 0.1 ? -0.04 : 0;
            //Float if too low
            double upwardMovement = dino.getFluidHeight(FluidTags.WATER) > dino.getFluidJumpThreshold() ? 0.04 : 0;
            //Float when hitting a wall to get out of the water
            upwardMovement += dino.horizontalCollision ? 0.15 : 0;
            Vec3 newVelocity = new Vec3(0, downwardMovement + upwardMovement, prevVelocity.z + (direction * speed / 20));
            //Slow down mob when no movement key is pressed or when max speed is reached
            if (direction == 0 || newVelocity.z > speed) {
                final float friction = 0.915f;//Water friction
                newVelocity = newVelocity.multiply(0, 1, friction);
            }
            //No swimming backwards
            if (newVelocity.z < 0) {
                newVelocity = new Vec3(0, newVelocity.y, 0);
            }

            prevVelocity = newVelocity;
            Vec3 targetMoveDelta = getInputVector(newVelocity, dino.getYRot());
            dino.setDeltaMovement(targetMoveDelta);
            dino.move(MoverType.SELF, dino.getDeltaMovement());
        } else if (rider instanceof Player) {
            dino.setDeltaMovement(Vec3.ZERO);
        }
        dino.calculateEntityAnimation(dino, this instanceof FlyingAnimal);
    }

    public void waterTravel(@NotNull LivingEntity rider) {
        double direction = Mth.sign(rider.zza);
        float riderYRot = Mth.wrapDegrees(rider.getYRot());
        float maxTurn = dino.getMaxTurnDistancePerTick() * 0.75f;
        //Limit x rotation to ensure the players view isn't blocked
        dino.setXRot(Mth.clamp(rider.getXRot(), -75f, 75f));


        if (tailRotations.isEmpty()) {
            tailRotations.add(dino.getYRot());
        }
        //is moving?
        boolean local = dino.isControlledByLocalInstance();
        if (local && direction > 0 || (!local && dino.position().subtract(dino.xo, dino.getY(), dino.zo).horizontalDistance() > 0.01)) {
            dino.setYRot(rotlerp(dino.getYRot(), riderYRot, maxTurn));
            //Tail rotations are delayed by some ticks

            float headTarget = Mth.clamp(Mth.degreesDifference(dino.getYRot(), riderYRot), -45, 45);
            dino.yHeadRot = Mth.wrapDegrees(Mth.approachDegrees(dino.yHeadRotO, dino.getYRot() + headTarget, maxTurn + 5));

            float tail = dino.yHeadRot;
            tailRotations.add(tail);
        } else {
            dino.yHeadRot = Mth.approachDegrees(dino.yHeadRotO, dino.getYRot(), 5);
            tailRotations.add(Mth.approachDegrees(tailRotations.getLast(), dino.getYRot(), 5));
        }

        dino.yBodyRot = dino.getYRot();
        if (tailRotations.size() > TAIL_ROTATION_DELAY) {
            tailRotations.pop();
        }


        if (dino.isControlledByLocalInstance()) {
            final float accelerationTicks = dino.getBbWidth() * 15;
            double speed = dino.getAttributeValue(Attributes.MOVEMENT_SPEED) * 2;
            Vec3 look = calculateViewVector(rider.getXRot(), dino.getYRot());
            //Vertical speed is proportional to look angle
            double yVelocity = look.y < -0.3 || look.y > 0.2 ? look.y / 5 : 0;
            if (isSprinting()) {
                speed *= dino.attributes().sprintMod();
                yVelocity *= dino.attributes().sprintMod();
            }
            if (!dino.level.getFluidState(dino.blockPosition().above(2)).is(FluidTags.WATER)) {
                //Prevent the mob from rising above the water
                //TODO: Different mobs might need different distance
                yVelocity = Math.min(0, yVelocity);
            }
            double targetSpeed = Mth.sign(rider.zza) * speed / accelerationTicks;
            double zVelocity = prevVelocity.z + targetSpeed;
            float turnDiff = Math.max(0, Mth.degreesDifferenceAbs(dino.getYRot(), riderYRot) - maxTurn);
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
            prevVelocity = new Vec3(0, 0, zVelocity);
            Vec3 targetMoveDelta = new Vec3(zVelocity * look.x, yVelocity, zVelocity * look.z);
            dino.setDeltaMovement(targetMoveDelta);
            dino.move(MoverType.SELF, dino.getDeltaMovement());
        } else if (rider instanceof Player) {
            dino.setDeltaMovement(Vec3.ZERO);
        }
        dino.calculateEntityAnimation(dino, this instanceof FlyingAnimal);
    }

    public void airTravel(@NotNull LivingEntity rider) {
        if (dino instanceof PrehistoricFlying flying) {
            float targetYRot = rider.getYRot();
            float maxTurn = dino.getMaxTurnDistancePerTick();
            dino.setYRot(rotlerp(dino.getYRot(), targetYRot, maxTurn));
            dino.yBodyRot = dino.getYRot();
            dino.yHeadRot = rider.getYRot();
            float yawDiff = dino.yBodyRot - dino.yBodyRotO;
            flying.prevYaw = flying.currentYaw;
            flying.prevPitch = flying.currentPitch;
            if (yawDiff < -1) {
                flying.currentYaw = Mth.approach(flying.currentYaw, 60, 9);
            } else if (yawDiff > 1) {
                flying.currentYaw = Mth.approach(flying.currentYaw, -60, 9);
            } else {
                flying.currentYaw = Mth.approach(flying.currentYaw, 0, 3);
            }
            flying.currentYaw = -Mth.clamp(Mth.wrapDegrees(dino.yHeadRot - dino.yBodyRot) / 90, -1, 1) * 60;

            //Tail rotations are delayed by some ticks
            tailRotations.add(rider.getYRot());
            if (tailRotations.size() > TAIL_ROTATION_DELAY) {
                tailRotations.pop();
            }
            //Limit x rotation to ensure the players view isn't blocked
            float targetX = Mth.clamp(rider.getXRot(), -75f, 75f);
            dino.setXRot(Mth.approach(dino.getXRot(), targetX, 10));
            flying.currentPitch = dino.getXRot();
            float b = Mth.clamp(Math.abs(rider.getXRot()) / 90, 0, 1);
            float a = (1 - b * b);
            if (a != 1) {
                //flying.currentYaw = flying.currentYaw * a;
            }
            float accelerationTicks = isSprinting() ? dino.getBbWidth() * 20 : dino.getBbWidth() * 7;
            double speed = dino.getAttributeValue(Attributes.MOVEMENT_SPEED) * 2;
            Vec3 look = calculateViewVector(rider.getXRot(), dino.getYRot());
            //Vertical speed is proportional to look angle
            double yVelocity = look.y < -0.3 || look.y > 0.2 ? look.y / 5 : 0;
            if (isSprinting()) {
                speed *= dino.attributes().sprintMod() * 1.5;
                yVelocity *= dino.attributes().sprintMod() * 1.5;
            }
            double targetSpeed = Mth.sign(rider.zza) * speed / accelerationTicks;
            double zVelocity = prevVelocity.z + targetSpeed;
            float turnDiff = Math.max(0, Mth.degreesDifferenceAbs(dino.getYRot(), targetYRot) - maxTurn);
            float turnMod = Mth.lerp(turnDiff / 180f, 1, 0.95f);
            zVelocity *= turnMod;
            if (rider.zza == 0 || zVelocity > speed) {
                //Slow down mob when no movement key is pressed or when switching from sprinting to walking
                float friction = 0.95f;//Water friction
                zVelocity *= friction;
            }
            prevVelocity = new Vec3(0, 0, zVelocity);
            Vec3 targetMoveDelta = new Vec3(zVelocity * look.x, yVelocity, zVelocity * look.z);
            dino.setDeltaMovement(dino.getDeltaMovement().scale(0.9).add(targetMoveDelta.scale(0.1)));
            dino.setDeltaMovement(targetMoveDelta);
            dino.move(MoverType.SELF, dino.getDeltaMovement());
            dino.calculateEntityAnimation(dino, this instanceof FlyingAnimal);
        }


    }

    //TODO: Multiple riders
    private final IdleDeadzone riderX = new IdleDeadzone();
    private final IdleDeadzone riderY = new IdleDeadzone();
    private final IdleDeadzone riderZ = new IdleDeadzone();

    public void positionRider(Entity passenger) {
        dino.getEntityHitboxData().getAnchorData().getAnchorPos("rider_pos").ifPresent(pos -> {
            if (passenger instanceof Player player) {
                if (player.isLocalPlayer()) {
                    //Small changes in camera positions when the player isn't moving cause wavering in distant blocks
                    //we try to ignore the movement from for example idle animations
                    if (dino.getY() - dino.yo >= 0.5) {
                        // Teleports like upStep (rider_pos is currently outdated by 1 tick so this can mask large jumps)
                        passenger.setPos(dino.getX(), dino.getY() + dino.getPassengersRidingOffset() + passenger.getMyRidingOffset(), dino.getZ());
                    } else {
                        double targetY = pos.y + passenger.getMyRidingOffset() - 0.2;
                        double newX = riderX.apply(pos.x - dino.getX()) + dino.getX();
                        double newY = riderY.apply(targetY - dino.getY()) + dino.getY();
                        double newZ = riderZ.apply(pos.z - dino.getZ()) + dino.getZ();
                        passenger.setPos(newX,  newY, newZ);
                    }
                } else {
                    passenger.setPos(pos.x, pos.y + passenger.getMyRidingOffset() - 0.2, pos.z);
                }
            } else {
                passenger.setPos(pos.x, pos.y + passenger.getMyRidingOffset(), pos.z);
            }
        });
    }

    private class IdleDeadzone {
        private static final double DEADZONE = 0.05;
        private static final double MOVEMENT_DISTANCE = 0.05;
        private static final double RESET_DISTANCE = 0.5;
        private double prevValue;

        double apply(double target) {
            if (dino.position().subtract(dino.xo, dino.yo, dino.zo).horizontalDistance() > MOVEMENT_DISTANCE) {
                prevValue = target;
            } else if (Math.abs(target - prevValue) > RESET_DISTANCE) {
                prevValue = target;
            } else {
                double diff = target - prevValue;
                if (diff > DEADZONE) {
                    prevValue = target - DEADZONE;
                } else if (diff < -DEADZONE) {
                    prevValue = target + DEADZONE;
                }
            }
            return prevValue;
        }
    }

    private Vec3 calcGravity(Vec3 vec3) {
        if (dino.isOnGround()) {
            vec3 = new Vec3(vec3.x, 0, vec3.z);
        }
        double d = 0.08;
        if (dino.getDeltaMovement().y <= 0.0 && dino.hasEffect(MobEffects.SLOW_FALLING)) {
            d = 0.01;
            dino.resetFallDistance();
        }
        double q = vec3.y;
        if (dino.hasEffect(MobEffects.LEVITATION)) {
            q += (0.05 * (double) (dino.getEffect(MobEffects.LEVITATION).getAmplifier() + 1) - vec3.y) * 0.2;
            dino.resetFallDistance();
        } else if (dino.level.isClientSide && !dino.level.hasChunkAt(getBlockPosBelowThatAffectsMyMovement())) {
            if (dino.getY() > dino.level.getMinBuildHeight()) {
                q = -0.1;
            } else {
                q = 0.0;
            }
        } else if (!dino.isNoGravity()) {
            q -= d;
        }
        return new Vec3(vec3.x, q * 0.98, vec3.z);
    }

    private Vec3 tickJump(Vec3 vec3) {
        if (playerJumpPendingScale > 0) {
            double newYMovement = playerJumpPendingScale * dino.getFullJumpStrength() + dino.getJumpBoostPower();
            if (dino.isOnGround()) {
                vec3 = new Vec3(vec3.x, newYMovement, vec3.z);
            }
            playerJumpPendingScale = 0;
            //TODO: Fall damage reset
        }
        return vec3;
    }

    private void doJump(double upwardMovement, double forwardMovement) {
        dino.hasImpulse = true;
        if (forwardMovement > 0) {
            float h = Mth.sin(dino.getYRot() * Mth.DEG_TO_RAD);
            float i = Mth.cos(dino.getYRot() * Mth.DEG_TO_RAD);
            dino.setDeltaMovement(dino.getDeltaMovement().add(-0.4f * h * playerJumpPendingScale, upwardMovement, 0.4f * i * playerJumpPendingScale));
        } else {
            dino.setDeltaMovement(dino.getDeltaMovement().x, upwardMovement, dino.getDeltaMovement().z);
        }
    }

    public void onPlayerJump(int jumpPower) {
        playerJumpPendingScale = jumpPower >= 90 ? 1.0f : 0.4f + 0.4f * jumpPower / 90.0f;
    }

    public float getDelayedTailRotation(float partialTick) {
        if (tailRotations.size() < TAIL_ROTATION_DELAY) {
            return dino.getYRot();
        }
        float prev = tailRotations.get(1);
        float current = tailRotations.get(0);
        //Can't use Mth.lerp since current can be -180 and prev can be +180
        return Mth.wrapDegrees(current + partialTick * Mth.degreesDifference(current, prev));
    }

    public float getTailRotationDelta(float partialTick) {
        return Mth.wrapDegrees(getDelayedTailRotation(partialTick) - Mth.lerp(partialTick, dino.yBodyRotO, dino.yBodyRot));
    }

    public float getHeadRotationDelta(float partialTick) {
        return Mth.wrapDegrees(Mth.lerp(partialTick, dino.yHeadRotO, dino.yHeadRot) - Mth.lerp(partialTick, dino.yBodyRotO, dino.yBodyRot));
    }

    public boolean isSprinting() {
        return sprinting;
    }

    public void setSprinting(boolean sprinting) {
        this.sprinting = sprinting;
        dino.setSprinting(sprinting);
        C2SRidingActionMessage.Action action = sprinting ? C2SRidingActionMessage.Action.START_SPRINTING : C2SRidingActionMessage.Action.STOP_SPRINTING;
        MessageHandler.SYNC_CHANNEL.sendToServer(new C2SRidingActionMessage(dino.getId(), action));
    }

    private BlockPos getBlockPosBelowThatAffectsMyMovement() {
        return new BlockPos(dino.position().x, dino.getBoundingBox().minY - 0.5000001, dino.position().z);
    }

    protected final Vec3 calculateViewVector(float xRot, float yRot) {
        float f = xRot * (float) (Math.PI / 180.0);
        float g = -yRot * (float) (Math.PI / 180.0);
        float h = Mth.cos(g);
        float i = Mth.sin(g);
        float j = Mth.cos(f);
        float k = Mth.sin(f);
        return new Vec3((i * j), (-k), (h * j));
    }

    private static Vec3 getInputVector(Vec3 relative, float facing) {
        double d = relative.lengthSqr();
        if (d < 1.0E-7) {
            return Vec3.ZERO;
        } else {
            float sin = Mth.sin(facing * Mth.DEG_TO_RAD);
            float cos = Mth.cos(facing * Mth.DEG_TO_RAD);
            return new Vec3(relative.x * cos - relative.z * sin, relative.y, relative.z * cos + relative.x * sin);
        }
    }

    /**
     * Attempt to rotate the first angle to become the second angle, but only allow overall direction change to at max be third parameter
     */
    private static float rotlerp(float sourceAngle, float targetAngle, float maximumChange) {
        float f = Mth.wrapDegrees(targetAngle - sourceAngle);
        if (f > maximumChange) {
            f = maximumChange;
        }

        if (f < -maximumChange) {
            f = -maximumChange;
        }

        float g = sourceAngle + f;
        if (g < 0.0F) {
            g += 360.0F;
        } else if (g > 360.0F) {
            g -= 360.0F;
        }

        return g;
    }

    /**
     * Attempt to rotate the first angle to become the second angle, but only allow overall direction change to at max be third parameter
     */
    private static float rotlerp2(float sourceAngle, float targetAngle, float maximumChange) {
        float f = Mth.wrapDegrees(targetAngle - sourceAngle);
        if (f > maximumChange) {
            f = maximumChange;
        }

        if (f < -maximumChange) {
            f = -maximumChange;
        }

        float g = sourceAngle + f;
        if (g < -360.0F) {
            g += 360.0F;
        } else if (g > 360.0F) {
            g -= 360.0F;
        }

        return g;
    }
}
