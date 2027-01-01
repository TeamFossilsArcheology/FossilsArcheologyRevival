package com.github.teamfossilsarcheology.fossil.entity.prehistoric.system.riding;

import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class NonAquaticWaterTravel {

    public static void tick(Prehistoric dino, @NotNull LivingEntity rider, ClientRidingSystem ridingSystem) {
        double direction = Mth.sign(rider.zza);
        float riderYRot = Mth.wrapDegrees(rider.getYRot());
        float maxTurn = dino.getMaxTurnDistancePerTick();
        AquaticWaterTravel.rotateVehicle(dino, direction, riderYRot, rider.getXRot(), maxTurn);

        if (dino.isControlledByLocalInstance()) {
            Vec3 targetMoveDelta = calculateMoveDelta(dino, rider, ridingSystem, direction);
            dino.setDeltaMovement(targetMoveDelta);
            dino.move(MoverType.SELF, dino.getDeltaMovement());
        } else if (rider instanceof Player) {
            dino.setDeltaMovement(Vec3.ZERO);
        }
        dino.calculateEntityAnimation(dino, dino instanceof FlyingAnimal);
    }

    private static Vec3 calculateMoveDelta(Prehistoric dino, LivingEntity rider, ClientRidingSystem ridingSystem, double direction) {
        double speed = dino.swimSpeed * 0.5;
        final float accelerationTicks = 20;
        double acceleration = direction * speed / accelerationTicks;
        double zVelocity = ridingSystem.getPrevVelocity().z + acceleration;
        Vec3 newVelocity = new Vec3(0, 0, AquaticWaterTravel.applyFriction(zVelocity, direction, speed));
        //Remember velocity without rotation and y component
        ridingSystem.setPrevVelocity(newVelocity);

        //Apply gravity if too high (small dead zone above jump threshold)
        double downwardMovement = dino.getFluidHeight(FluidTags.WATER) < dino.getFluidJumpThreshold() - 0.1 ? -0.04 : 0;
        //Float if too low
        double upwardMovement = dino.getFluidHeight(FluidTags.WATER) > dino.getFluidJumpThreshold() ? 0.04 : 0;
        //Float when hitting a wall to get out of the water
        upwardMovement += dino.horizontalCollision ? 0.15 : 0;
        if (dino.getFluidHeight(FluidTags.WATER) < 0.5 && ridingSystem.canClimbOutOfWater(rider)) {
            //The shore is a little higher than the surface. With less speed the mob would fall back before it is on top of it
            upwardMovement += 0.15;
        }
        return RidingUtil.getInputVector(new Vec3(0, downwardMovement + upwardMovement, newVelocity.z), dino.getYRot());
    }
}
