package com.github.teamfossilsarcheology.fossil.entity.ai;

import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * Custom Implementation of {@link MoveToBlockGoal} that caches unreachable targets and removes them from the pool of targets. The cache will be
 * cleared after if it is full and a necessary amount of ticks has passed.
 */
public abstract class CacheMoveToBlockGoal extends Goal {
    /**
     * How much distance the entity must have moved since the last time it was stuck for the {@link CacheMoveToBlockGoal#stuckTicks stuckTicks} to be
     * reset
     */
    public static final int STUCK_DISTANCE = 2;
    protected static final int CLEAR_TICKS = 400;
    private static final int GIVE_UP_TICKS = 1200;
    private static final int STAY_TICKS = 1200;
    private static final int INTERVAL_TICKS = 160;
    public final double speedModifier;
    protected final Prehistoric entity;
    protected final int searchRange;
    /**
     * Cache that contains all block positions that should be avoided. Set for O(1) lookups
     */
    protected final LongSet avoidCache = new LongOpenHashSet();
    private final int verticalSearchRange;
    /**
     * Controls task execution delay
     */
    protected int nextStartTick;
    protected int tryTicks;
    /**
     * Controls cache clear delay and task execution delay
     */
    protected int clearTicks;
    protected int stuckTicks;
    /**
     * Block to move to
     */
    private BlockPos targetPos = BlockPos.ZERO;
    protected Block targetBlock = Blocks.AIR;
    protected boolean reachedTarget;
    protected Path path;
    private BlockPos lastStuckPos;

    protected CacheMoveToBlockGoal(Prehistoric entity, double speedModifier, int searchRange) {
        this(entity, speedModifier, searchRange, 1);
    }

    protected CacheMoveToBlockGoal(Prehistoric entity, double speedModifier, int searchRange, int verticalSearchRange) {
        this.entity = entity;
        this.speedModifier = speedModifier;
        this.searchRange = searchRange;
        this.verticalSearchRange = verticalSearchRange;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.JUMP));
    }

    /**
     * @implNote If the cache is set to be cleared this will return false until the cache has been cleared.
     */
    @Override
    public boolean canUse() {
        if (clearTicks > 0) {
            clearTicks--;
            if (clearTicks == 0) {
                avoidCache.clear();
            }
        }
        if (nextStartTick > 0) {
            nextStartTick--;
            return false;
        }

        if (!findNearestBlock()) {
            nextStartTick = 40;
            return false;
        }
        if (!createPath()) {
            nextStartTick = 20;
            return false;
        }
        if (entity.tickCount % 1200 == 0) {
            clearTicks = CLEAR_TICKS;
        }
        return true;
    }

    /**
     * Returns an integer that is used to the delay between two goal executions.
     *
     * @return an integer that is used to the delay between two goal executions
     * @implSpec Returns a random integer between {@value CacheMoveToBlockGoal#INTERVAL_TICKS} and 2x {@value CacheMoveToBlockGoal#INTERVAL_TICKS}
     */
    protected int nextStartTick() {
        return reducedTickDelay(INTERVAL_TICKS + entity.getRandom().nextInt(INTERVAL_TICKS));
    }

    /**
     * @implNote Will not continue if the execution took to long to reach the target or stayed too long at the target.
     */
    @Override
    public boolean canContinueToUse() {
        return tryTicks >= -STAY_TICKS && tryTicks < GIVE_UP_TICKS && isValidTarget(entity.level, getMoveToTarget());
    }

    @Override
    public void start() {
        moveMobToBlock();
        tryTicks = 0;
        stuckTicks = 0;
        lastStuckPos = null;
        reachedTarget = false;
    }

    @Override
    public void stop() {
        nextStartTick = nextStartTick();
    }

    protected boolean createPath() {
        //Needs to be this one because it will otherwise move to the target one block up
        path = entity.getNavigation().createPath(getMoveToTarget(), 1, 32);
        if (path == null || path.getEndNode() == null) {
            return false;
        }
        //Check if the mob can reach it
        Vec3 endPos = path.getEntityPosAtNode(entity, path.getNodeCount() - 1);
        if (path.getNodeCount() < 16 && !isInReach(endPos.x, endPos.y, endPos.z)) {
            avoidCache.add(getMoveToTarget().asLong());
            return false;
        }
        return true;
    }

    protected double calculateSpeedModifier() {
        return speedModifier;
    }

    protected void moveMobToBlock() {
        entity.getNavigation().moveTo(path, calculateSpeedModifier());
    }

    public double acceptedDistance() {
        if (entity.getEntityHitboxData().hasCustomParts() && entity.getEntityHitboxData().getHeadRadius() != 0) {
            return entity.getEntityHitboxData().getHeadRadius() * entity.getScale() + 0.7;
        }
        return entity.getBbWidth() / 2 + 1.5;
    }

    protected BlockPos getMoveToTarget() {
        return targetPos;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    /**
     * Returns the amount of ticks the entity will stay stuck before aborting the current execution of the goal.
     *
     * @return the amount of ticks the entity will stay stuck before aborting the current execution of the goal
     */
    protected int getStuckPatience() {
        return 150;
    }

    /**
     * @implNote Will stop the entity navigation when the target is reached.
     */
    @Override
    public void tick() {
        BlockPos blockPos = this.getMoveToTarget();
        if (checkReachedTarget()) {
            reachedTarget = true;
            entity.getNavigation().stop();
            --tryTicks;
        } else if (stuckTicks > getStuckPatience()) {
            reachedTarget = false;
            avoidCache.add(blockPos.asLong());
            tryTicks = GIVE_UP_TICKS;
        } else {
            reachedTarget = false;
            ++tryTicks;
            if (shouldRecalculatePath()) {
                if (!createPath()) return;
                moveMobToBlock();
            }
        }
        if ((!isReachedTarget() && entity.getNavigation().isDone()) || entity.getNavigation().isStuck()) {
            /*
            Stuck detection based on the following navigation behaviour:
            If the navigation is done but hasn't reached the target, there is no complete path to the target.
            If the navigation is stuck, the entity is stuck before reaching the end of the current path.
            However, we can't reset stuckTicks everytime the above condition is false like we did in the initial commit because any moveTo() call in
            moveMobToBlock() will set the navigation stuck variable to false.
             */

            if (lastStuckPos != null && !lastStuckPos.closerToCenterThan(entity.position(), STUCK_DISTANCE)) {
                stuckTicks = 0;
            }
            stuckTicks++;
            lastStuckPos = entity.blockPosition();
        }
    }

    public boolean shouldRecalculatePath() {
        return tryTicks > 0 && tryTicks % 40 == 0;
    }

    protected boolean checkReachedTarget() {
        return isInReach(entity.getX(), entity.getY(), entity.getZ());
    }

    /**
     * Distances are measured to the edges of the target block instead of its center. The entity reaches the block if its head reaches it or if its hitbox is at most one block away from it.
     * This is necessary because the hitbox of small mobs and medium-sized mobs might otherwise never get close enough (they only move on whole blocks)
     * <p>
     * Vertically the entity reaches the block if the gap between its hitbox and the block is less than a block. This allows small mobs to eat
     * from blocks that are slightly above them or that they are standing on.
     *
     * @param x the x coordinate of the center of the entity
     * @param y the y coordinate of the feet of the entity
     * @param z the z coordinate of the center of the entity
     */
    protected boolean isInReach(double x, double y, double z) {
        BlockPos target = getMoveToTarget();
        double distX = Math.max(0, Math.abs(target.getX() + 0.5 - x) - 0.5);
        double distZ = Math.max(0, Math.abs(target.getZ() + 0.5 - z) - 0.5);
        double reach = Math.max(acceptedDistance() - 0.5, entity.getBbWidth() / 2 + 1);
        if (Mth.square(distX) + Mth.square(distZ) > Mth.square(reach)) {
            return false;
        }
        double gapBelow = target.getY() - (y + entity.getBbHeight());
        double gapAbove = y - (target.getY() + 1);
        return Math.max(gapBelow, gapAbove) < 1;
    }

    protected boolean isReachedTarget() {
        return reachedTarget;
    }

    /**
     * Searches and sets new destination block and returns true if a suitable block (specified in {@link CacheMoveToBlockGoal#isValidTarget}) can be
     * found.
     *
     * @implNote If no block has been found the cache will be set to be cleared.
     */
    protected boolean findNearestBlock() {
        BlockPos pos = entity.blockPosition();
        Level level = entity.level;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int sX = pos.getX();
        int sY = pos.getY();
        int sZ = pos.getZ();
        //TODO: Maybe some of this could be optimized
        int maxDistance = searchRange + verticalSearchRange + searchRange;
        //Search outwards in a circle (-ish more like layer by layer)
        for (int dist = 0; dist <= maxDistance; dist++) {
            int maxDistY = Math.min(verticalSearchRange, dist);
            for (int distY = -maxDistY; distY <= maxDistY; distY++) {
                //Part of the distance that is remaining after "spending" it on distY
                int remaining = dist - Math.abs(distY);
                int maxDistX = Math.min(searchRange, remaining);
                for (int distX = -maxDistX; distX <= maxDistX; distX++) {
                    int distZ = remaining - Math.abs(distX);
                    if (distZ > searchRange || distX * distX + distY * distY + distZ * distZ > searchRange * searchRange) {
                        //Outside of circle
                        continue;
                    }
                    cursor.set(sX + distX, sY + distY, sZ + distZ);
                    if (isValidTarget(level, cursor) && canSeeTarget(cursor)) {
                        setTargetPos(cursor.immutable());
                        return true;
                    }
                    cursor.set(sX + distX, sY + distY, sZ - distZ);
                    if (distZ != 0 && isValidTarget(level, cursor) && canSeeTarget(cursor)) {
                        setTargetPos(cursor.immutable());
                        return true;
                    }
                }
            }
        }
        clearTicks = !avoidCache.isEmpty() ? CLEAR_TICKS : 0;
        return false;
    }

    /**
     * Return true to set given position as potential destination
     *
     * @implNote Returns false if the cache contains the block position
     */
    protected boolean isValidTarget(LevelReader level, BlockPos pos) {
        return !avoidCache.contains(pos.asLong());
    }

    /**
     * Return true to set given position as destination
     *
     * @implNote Returns false if the cache contains the block position
     */
    protected boolean canSeeTarget(BlockPos pos) {
        return true;
    }

    protected void setTargetPos(BlockPos targetPos) {
        this.targetPos = targetPos;
        this.targetBlock = entity.level.getBlockState(targetPos).getBlock();
    }
}
