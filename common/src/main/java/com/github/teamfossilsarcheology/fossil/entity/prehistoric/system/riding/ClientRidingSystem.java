package com.github.teamfossilsarcheology.fossil.entity.prehistoric.system.riding;

import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfoAI;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricFlying;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricSwimming;
import com.github.teamfossilsarcheology.fossil.network.C2SRidingActionMessage;
import com.github.teamfossilsarcheology.fossil.network.MessageHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class ClientRidingSystem {
    private final Prehistoric dino;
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
    private boolean braking;
    private boolean diving;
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
        boolean air = false;
        boolean wading = dino instanceof PrehistoricSwimming swimming && swimming.isWading();
        if (dino.aiMovingType() == PrehistoricEntityInfoAI.Moving.AQUATIC || (dino.aiMovingType() == PrehistoricEntityInfoAI.Moving.SEMI_AQUATIC && dino.isInWater() && !wading)) {
            AquaticWaterTravel.tick(dino, rider, this);
        } else if (dino instanceof PrehistoricFlying flying && isLandingInWater(flying)) {
            NonAquaticWaterTravel.tick(dino, rider, this);
        } else if (dino instanceof PrehistoricFlying flying && flying.isFlying()) {
            AirTravel.tick(flying, rider, this);
            air = true;
        } else if (dino instanceof PrehistoricFlying flying && flying.isFallFlying()) {
            GlideTravel.tick(flying, rider, this);
            air = true;
        } else if (!wading && dino.hasToSwim() || canClimbOutOfWater(rider)) {
            NonAquaticWaterTravel.tick(dino, rider, this);
        } else {
            LandTravel.tick(dino, rider, this);
        }
        if (!air && dino.isControlledByLocalInstance()) {
            setBraking(false);
            setDiving(false);
        }
    }

    /**
     * A mob that walks in water can only step onto ledges of one block, so it swims up to higher ones. It does not do that next to cliffs,
     * otherwise it would move up and down all the time
     *
     * @return whether the mob touches a shore that is as high as the water
     */
    boolean canClimbOutOfWater(LivingEntity rider) {
        if (!dino.horizontalCollision || !dino.isInWater() || rider.zza <= 0) {
            return false;
        }
        Vec3 offset = Vec3.directionFromRotation(0, dino.getYRot()).scale(0.3).add(0, dino.getFluidHeight(FluidTags.WATER) + 0.25, 0);
        return dino.level.noCollision(dino, dino.getBoundingBox().move(offset));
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
        if (this.unlockedCamera != unlockedCamera) {
            this.unlockedCamera = unlockedCamera;
            sendAction(unlockedCamera ? C2SRidingActionMessage.Action.START_CAMERA_UNLOCK : C2SRidingActionMessage.Action.STOP_CAMERA_UNLOCK);
        }
    }

    public boolean isBraking() {
        return braking;
    }

    public void setBraking(boolean braking) {
        if (this.braking != braking) {
            this.braking = braking;
            sendAction(braking ? C2SRidingActionMessage.Action.START_BRAKING : C2SRidingActionMessage.Action.STOP_BRAKING);
        }
    }

    public boolean isDiving() {
        return diving;
    }

    public void setDiving(boolean diving) {
        if (this.diving != diving) {
            this.diving = diving;
            sendAction(diving ? C2SRidingActionMessage.Action.START_DIVING : C2SRidingActionMessage.Action.STOP_DIVING);
        }
    }

    public void resetRidingState() {
        unlockedCamera = false;
        braking = false;
        diving = false;
    }

    private void sendAction(C2SRidingActionMessage.Action action) {
        MessageHandler.SYNC_CHANNEL.sendToServer(new C2SRidingActionMessage(dino.getId(), action));
    }

    public void setSprinting(boolean sprinting) {
        this.sprinting = sprinting;
        dino.setSprinting(sprinting);
        C2SRidingActionMessage.Action action = sprinting ? C2SRidingActionMessage.Action.START_SPRINTING : C2SRidingActionMessage.Action.STOP_SPRINTING;
        MessageHandler.SYNC_CHANNEL.sendToServer(new C2SRidingActionMessage(dino.getId(), action));
    }
}
