package com.github.teamfossilsarcheology.fossil.entity.ai;

import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricFlying;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * Makes flying mobs that cant swimm take off and fly to a random air target when they end up in water
 */
public class FlyingLeaveWaterGoal extends Goal {
    private final PrehistoricFlying dino;

    public FlyingLeaveWaterGoal(PrehistoricFlying dino) {
        this.dino = dino;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        return !dino.isVehicle() && dino.isInWater() && !dino.isFlying() && !dino.isTakingOff() && !dino.canSwim();
    }

    @Override
    public boolean canContinueToUse() {
        return !dino.isVehicle() && dino.isInWater() && (dino.isTakingOff() || dino.isFlying() && dino.getMoveControl().hasWanted());
    }

    @Override
    public void start() {
        Vec3 target = dino.generateAirTarget();
        if (target == null || target.y < dino.getY()) {
            target = dino.position().add(0, 6, 0);
        }
        dino.moveTo(target, false, true);
    }
}
