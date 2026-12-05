package com.github.teamfossilsarcheology.fossil.entity.ai;

import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import com.github.teamfossilsarcheology.fossil.entity.util.Util;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

/**
 * Tracks whether a mob is making progress towards its current target, so that target goals can give up on targets the mob can't reach or attack
 * <p>
 * This should hopefully keep some goals from blocking the {@link net.minecraft.world.entity.ai.goal.Goal.Flag#TARGET TARGET} flag
 */
public class TargetProgressTracker {
    private final Prehistoric dino;
    private final int giveUpTicks;
    private final int playerGiveUpTicks;
    @Nullable
    private LivingEntity trackedTarget;
    private double closestDistSqr;
    private long lastProgressTime;

    public TargetProgressTracker(Prehistoric dino, int giveUpTicks, int playerGiveUpTicks) {
        this.dino = dino;
        this.giveUpTicks = giveUpTicks;
        this.playerGiveUpTicks = playerGiveUpTicks;
    }

    public void reset() {
        trackedTarget = null;
        closestDistSqr = Double.MAX_VALUE;
        lastProgressTime = dino.level().getGameTime();
    }

    public boolean isMakingProgress(LivingEntity target) {
        if (target != trackedTarget) {
            reset();
            trackedTarget = target;
        }
        long time = dino.level().getGameTime();
        double distSqr = dino.distanceToSqr(target);
        if (distSqr < closestDistSqr - 1 || Util.canReachPrey(dino, target) || dino.hasPassenger(target)) {
            closestDistSqr = Math.min(closestDistSqr, distSqr);
            lastProgressTime = time;
            return true;
        }
        if (target instanceof Player) {
            return time - lastProgressTime <= playerGiveUpTicks;
        }
        return time - lastProgressTime <= giveUpTicks;
    }
}
