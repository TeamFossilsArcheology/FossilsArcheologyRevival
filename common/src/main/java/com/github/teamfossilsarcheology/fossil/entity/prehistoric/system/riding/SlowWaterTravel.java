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

public class SlowWaterTravel {

    public static void tick(Prehistoric dino, @NotNull LivingEntity rider, ClientRidingSystem ridingSystem) {
        double direction = Mth.sign(rider.zza);
        float riderYRot = Mth.wrapDegrees(rider.getYRot());
        float maxTurn = dino.getMaxTurnDistancePerTick();
        WaterTravel.rotateVehicle(dino, ridingSystem, direction, riderYRot, maxTurn);

        if (dino.isControlledByLocalInstance()) {
            Vec3 targetMoveDelta = calculateMoveDelta(dino, ridingSystem, direction);
            dino.setDeltaMovement(targetMoveDelta);
            dino.move(MoverType.SELF, dino.getDeltaMovement());
        } else if (rider instanceof Player) {
            dino.setDeltaMovement(Vec3.ZERO);
        }
        dino.calculateEntityAnimation(dino, dino instanceof FlyingAnimal);
    }

    private static Vec3 calculateMoveDelta(Prehistoric dino, ClientRidingSystem ridingSystem, double direction) {
        double speed = dino.getAttributeValue(Attributes.MOVEMENT_SPEED) * 0.5;
        //Apply gravity if too high (small dead zone above jump threshold)
        double downwardMovement = dino.getFluidHeight(FluidTags.WATER) < dino.getFluidJumpThreshold() - 0.1 ? -0.04 : 0;
        //Float if too low
        double upwardMovement = dino.getFluidHeight(FluidTags.WATER) > dino.getFluidJumpThreshold() ? 0.04 : 0;
        //Float when hitting a wall to get out of the water
        upwardMovement += dino.horizontalCollision ? 0.15 : 0;
        Vec3 newVelocity = new Vec3(0, downwardMovement + upwardMovement, ridingSystem.getPrevVelocity().z + (direction * speed / 20));
        //Slow down mob when no movement key is pressed or when max speed is reached
        if (direction == 0 || newVelocity.z > speed) {
            final float friction = 0.915f;//Water friction
            newVelocity = newVelocity.multiply(0, 1, friction);
        }
        //No swimming backwards
        if (newVelocity.z < 0) {
            newVelocity = new Vec3(0, newVelocity.y, 0);
        }
        ridingSystem.setPrevVelocity(newVelocity);
        return Util.getInputVector(newVelocity, dino.getYRot());
    }
}
