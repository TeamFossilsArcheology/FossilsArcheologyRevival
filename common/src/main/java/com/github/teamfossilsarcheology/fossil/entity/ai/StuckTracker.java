package com.github.teamfossilsarcheology.fossil.entity.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import org.jetbrains.annotations.Nullable;

/**
 * Tracks how long a mob has been unable to make progress towards a target
 */
public class StuckTracker {
    /**
     * How much distance the entity must have moved since the last time it was stuck for the {@link StuckTracker#stuckTicks stuckTicks} to be
     * reset
     */
    private static final int STUCK_DISTANCE = 2;
    private final Mob mob;
    private int stuckTicks;
    @Nullable
    private BlockPos lastStuckPos;

    public StuckTracker(Mob mob) {
        this.mob = mob;
    }

    public void reset() {
        stuckTicks = 0;
        lastStuckPos = null;
    }

    /**
     * Should be called every tick while the mob is moving towards its target
     */
    public void tick(boolean reachedTarget) {
        PathNavigation navigation = mob.getNavigation();
        if ((!reachedTarget && navigation.isDone()) || navigation.isStuck()) {
            /*
            Stuck detection based on the following navigation behaviour:
            If the navigation is done but hasn't reached the target, there is no complete path to the target.
            If the navigation is stuck, the entity is stuck before reaching the end of the current path.
            However, we can't reset stuckTicks everytime the above condition is false like we did in the initial commit because any moveTo() call in
            moveMobToBlock() will set the navigation stuck variable to false.
             */
            if (lastStuckPos != null && !lastStuckPos.closerToCenterThan(mob.position(), STUCK_DISTANCE)) {
                stuckTicks = 0;
            }
            stuckTicks++;
            lastStuckPos = mob.blockPosition();
        }
    }

    public boolean isStuck(int patience) {
        return stuckTicks > patience;
    }
}
