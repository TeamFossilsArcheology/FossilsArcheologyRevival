package com.github.teamfossilsarcheology.fossil.entity.ai;

import com.github.teamfossilsarcheology.fossil.config.FossilConfig;
import com.github.teamfossilsarcheology.fossil.entity.ai.control.CustomFlightMoveControl;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricFlying;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * Lands the mob after it has been flying for too long. If there is no suitable landing spot nearby the mob keeps flying forward and searches again later.
 * <p>
 * It keeps running until the mob has landed so that lower priority goals like {@link FlyingWanderGoal} can't override the landing target in the meantime.
 */
public class FlyingExhaustedLandGoal extends Goal {
    private static final int SEARCH_COOLDOWN = 40;
    private final PrehistoricFlying dino;
    private boolean landing;
    private long nextSearchTick;

    public FlyingExhaustedLandGoal(PrehistoricFlying dino) {
        this.dino = dino;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (dino.isVehicle() || !dino.isFlying() || !dino.isExhausted()) {
            return false;
        }
        if (dino.level().getGameTime() < nextSearchTick) {
            return false;
        }
        return !hasLandingTarget();
    }

    @Override
    public boolean canContinueToUse() {
        if (dino.isVehicle() || !dino.isFlying() || !dino.getMoveControl().hasWanted()) {
            return false;
        }
        if (landing) {
            return hasLandingTarget();
        }
        return dino.level().getGameTime() < nextSearchTick;
    }

    @Override
    public void start() {
        BlockPos landPos = dino.findLandPosition(true);
        if (landPos != null) {
            landing = true;
            dino.moveTo(Vec3.atCenterOf(landPos), true, true);
        } else {
            landing = false;
            dino.moveTo(findExploreTarget(), false, true);
            nextSearchTick = dino.level().getGameTime() + SEARCH_COOLDOWN;
        }
    }

    @Override
    public void stop() {
        landing = false;
    }

    private boolean hasLandingTarget() {
        return dino.getMoveControl() instanceof CustomFlightMoveControl control && control.hasWanted() && control.isLandingAtTarget();
    }

    /**
     * @return a target far ahead of the mob in its current flight direction, used to leave an area without any landing spots
     */
    private Vec3 findExploreTarget() {
        float yRot = (dino.yBodyRot + (dino.getRandom().nextFloat() - 0.5f) * 60) * Mth.DEG_TO_RAD;
        double x = dino.getX() - Mth.sin(yRot) * 32;
        double z = dino.getZ() + Mth.cos(yRot) * 32;
        int surface = dino.level().getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z));
        double y = Math.max(dino.getY(), surface + 8);
        y = Math.min(y, FossilConfig.getInt(FossilConfig.FLYING_TARGET_MAX_HEIGHT));
        return new Vec3(x, y, z);
    }
}
