package com.github.teamfossilsarcheology.fossil.entity.prehistoric.system.riding;

import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfoAI;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricFlying;
import com.github.teamfossilsarcheology.fossil.network.C2SRidingActionMessage;
import com.github.teamfossilsarcheology.fossil.network.MessageHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class ClientRidingSystem {
    private final Prehistoric dino;
    private final DelayedRotation tailRotations = new DelayedRotation(4);
    //TODO: Need more when vehicle has multiple riders
    private final Vec3Deadzone deadzone = new Vec3Deadzone();
    private Vec3 prevVelocity = Vec3.ZERO;
    private Vec3 prevPos = Vec3.ZERO;
    private float diveBoost;
    private int sprintTriggerTime;
    private boolean sprinting;
    private boolean prevForward;
    private float playerJumpPendingScale;
    private boolean unlockedCamera;
    private boolean wasFlying;
    /** True while a mob that started flying in water is still in the water */
    private boolean takingOffFromWater;
    private boolean requestedWaterLanding;

    public ClientRidingSystem(Prehistoric dino) {
        this.dino = dino;
    }

    public void tick(LivingEntity rider) {
        if (dino.isControlledByLocalInstance()) {
            updateSprint();
        }
        tickTravel(rider);
    }

    private void updateSprint() {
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
        if (!isSprinting() && Minecraft.getInstance().options.keySprint.isDown()) {
            setSprinting(true);
        }
        if (isSprinting() && !forwardPressed) {
            setSprinting(false);
        }

        prevForward = forwardPressed;
    }

    private void tickTravel(LivingEntity rider) {
        if (dino.aiMovingType() == PrehistoricEntityInfoAI.Moving.AQUATIC || (dino.aiMovingType() == PrehistoricEntityInfoAI.Moving.SEMI_AQUATIC && dino.isInWater())) {
            AquaticWaterTravel.tick(dino, rider, this);
        } else if (dino instanceof PrehistoricFlying flying && isLandingInWater(flying)) {
            NonAquaticWaterTravel.tick(dino, rider, this);
        } else if (dino instanceof PrehistoricFlying flying && flying.isFlying()) {
            AirTravel.tick(flying, rider, this);
        } else if (dino instanceof PrehistoricFlying flying && flying.isFallFlying()) {
            GlideTravel.tick(flying, rider, this);
        } else if (hasToSwim()) {
            NonAquaticWaterTravel.tick(dino, rider, this);
        } else {
            LandTravel.tick(dino, rider, this);
        }
    }

    /**
     * Mobs that can swim switch to swimming as soon as they fly into water. Make sure not to affect taking off
     */
    private boolean isLandingInWater(PrehistoricFlying flying) {
        boolean isFlying = flying.isFlying();
        if (isFlying && !wasFlying) {
            takingOffFromWater = flying.isInWater();
        }
        if (!flying.isInWater()) {
            takingOffFromWater = false;
        }
        if (!isFlying) {
            requestedWaterLanding = false;
        }
        wasFlying = isFlying;
        if (!isFlying || takingOffFromWater || !flying.isInWater() || !flying.canSwim()) {
            return false;
        }
        if (!requestedWaterLanding && dino.isControlledByLocalInstance()) {
            requestedWaterLanding = true;
            MessageHandler.SYNC_CHANNEL.sendToServer(new C2SRidingActionMessage(dino.getId(), C2SRidingActionMessage.Action.STOP_FLYING));
        }
        return true;
    }

    private boolean hasToSwim() {
        if (dino.aiMovingType() == PrehistoricEntityInfoAI.Moving.AQUATIC) {
            //Shouldn't be called by purely aquatic mobs but just to be sure
            return true;
        }
        if (!dino.isInWater()) {
            return false;
        }
        int maxWaterHeightToStand = Math.max(0, Mth.floor(dino.getEyeHeight() - 0.12));
        if (dino.isEyeInFluid(FluidTags.WATER) || maxWaterHeightToStand == 0) {
            return true;
        } else {
            BlockPos groundPos = null;
            //Find ground
            BlockPos.MutableBlockPos below = dino.blockPosition().mutable();
            for (int i = 0; i < maxWaterHeightToStand; i++) {
                below.move(0, -1, 0);
                if (!dino.level.getBlockState(below).getCollisionShape(dino.level, below).isEmpty()) {
                    groundPos = below;
                    break;
                }
            }
            //If water column above ground too high
            if (groundPos == null || !dino.level.getFluidState(groundPos.above(maxWaterHeightToStand)).isEmpty()) {
                return true;
            }
        }
        return false;
    }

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
                        Vec3 newOffset = deadzone.apply(dino, new Vec3(pos.x, targetY, pos.z).subtract(dino.position()));
                        passenger.setPos(newOffset.add(dino.position()));
                    }
                } else {
                    passenger.setPos(pos.x, pos.y + passenger.getMyRidingOffset() - 0.2, pos.z);
                }
            } else {
                passenger.setPos(pos.x, pos.y + passenger.getMyRidingOffset(), pos.z);
            }
        });
    }

    public Vec3 tickJump(Vec3 vec3) {
        if (playerJumpPendingScale > 0) {
            //TODO: Rework. Maybe increase with running speed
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

    public Prehistoric getDino() {
        return dino;
    }

    public DelayedRotation getTailRotations() {
        return tailRotations;
    }

    public float getTailRotationDelta(float partialTick) {
        return Mth.wrapDegrees(getTailRotations().getDelayed(partialTick, dino.getYRot()) - Mth.lerp(partialTick, dino.yBodyRotO, dino.yBodyRot));
    }

    public float getHeadRotationDelta(float partialTick) {
        return Mth.wrapDegrees(Mth.lerp(partialTick, dino.yHeadRotO, dino.yHeadRot) - Mth.lerp(partialTick, dino.yBodyRotO, dino.yBodyRot));
    }

    public Vec3 getPrevVelocity() {
        return prevVelocity;
    }

    public void setPrevVelocity(Vec3 prevVelocity) {
        this.prevVelocity = prevVelocity;
    }

    public float getDiveBoost() {
        return diveBoost;
    }

    public void setDiveBoost(float diveBoost) {
        this.diveBoost = diveBoost;
    }

    public Vec3 getPrevPos() {
        return prevPos;
    }

    public void setPrevPos(Vec3 prevPos) {
        this.prevPos = prevPos;
    }

    public boolean isSprinting() {
        return sprinting;
    }

    public boolean isUnlockedCamera() {
        return unlockedCamera;
    }

    public void setUnlockedCamera(boolean unlockedCamera) {
        this.unlockedCamera = unlockedCamera;
    }

    public void setSprinting(boolean sprinting) {
        this.sprinting = sprinting;
        dino.setSprinting(sprinting);
        C2SRidingActionMessage.Action action = sprinting ? C2SRidingActionMessage.Action.START_SPRINTING : C2SRidingActionMessage.Action.STOP_SPRINTING;
        MessageHandler.SYNC_CHANNEL.sendToServer(new C2SRidingActionMessage(dino.getId(), action));
    }
}
