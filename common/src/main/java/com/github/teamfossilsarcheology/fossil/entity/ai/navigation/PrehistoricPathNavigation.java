package com.github.teamfossilsarcheology.fossil.entity.ai.navigation;

import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/*
 * Parts of the code are based off of "Mowzie's Mobs"
 * found at https://www.curseforge.com/minecraft/mc-mods/mowzies-mobs
 * with source code at https://github.com/BobMowzie/MowziesMobs/blob/master/src/main/java/com/bobmowzie/mowziesmobs/server/ai/MMPathNavigateGround.java
 */
public class PrehistoricPathNavigation extends GroundPathNavigation {
    private static final int GROUND_CACHE_TICKS = 20;
    /**
     * The results of {@link NavUtil#lowerToGround} for the positions of the current path. The same positions are needed multiple times per tick
     */
    private final Map<Vec3, Double> groundCache = new HashMap<>();
    @Nullable
    private Path groundCachePath;
    private int groundCacheMobY;
    private long groundCacheEndTick;

    public PrehistoricPathNavigation(Prehistoric prehistoric, Level level) {
        super(prehistoric, level);
    }

    @Override
    protected @NotNull PathFinder createPathFinder(int maxVisitedNodes) {
        nodeEvaluator = new PrehistoricNodeEvaluator();
        return new PrehistoricPathFinder(nodeEvaluator, maxVisitedNodes, mob);
    }

    @Override
    protected double getGroundY(Vec3 vec) {
        vec = lowerInWater(vec);
        BlockPos blockPos = new BlockPos(vec);
        if (Math.abs(blockPos.getY() - mob.getBlockY()) > 4) {
            return vec.y;
        }
        if (level.getBlockState(blockPos.below()).isPathfindable(level, blockPos, PathComputationType.LAND)) {
            if (blockPos.getY() >= mob.getY() + 2) {
                return vec.y - 1;
            }
            return vec.y;
        }
        return WalkNodeEvaluator.getFloorLevel(this.level, blockPos);
    }

    private Vec3 lowerInWater(Vec3 pos) {
        if (!((Prehistoric) mob).canStandInWater()) {
            return pos;
        }
        //The positions of a path have whole y values, so the exact height of the mob inside of its block does not matter
        if (groundCachePath != path || groundCacheMobY != mob.getBlockY() || level.getGameTime() >= groundCacheEndTick) {
            groundCache.clear();
            groundCachePath = path;
            groundCacheMobY = mob.getBlockY();
            //Blocks next to the path can change
            groundCacheEndTick = level.getGameTime() + GROUND_CACHE_TICKS;
        }
        return new Vec3(pos.x, groundCache.computeIfAbsent(pos, key -> NavUtil.lowerToGround(mob, key)), pos.z);
    }

    @Override
    protected void followThePath() {
        Path path = Objects.requireNonNull(this.path);
        //In water the temp position is at the surface
        Vec3 entityPos = ((Prehistoric) mob).canStandInWater() ? mob.position() : getTempMobPos();
        int pathLength = path.getNodeCount();
        for (int i = path.getNextNodeIndex(); i < path.getNodeCount(); i++) {
            if (Math.floor(lowerInWater(path.getEntityPosAtNode(mob, i)).y) != Math.floor(entityPos.y)) {
                pathLength = i;
                break;
            }
        }
        final Vec3 base = entityPos.add(-mob.getBbWidth() * 0.5F, 0, -mob.getBbWidth() * 0.5F);
        final Vec3 max = base.add(mob.getBbWidth(), mob.getBbHeight(), mob.getBbWidth());
        if (!tryShortcut(path, new Vec3(mob.getX(), mob.getY(), mob.getZ()), pathLength, base, max)) {
            Vec3 pathPos = lowerInWater(path.getNextEntityPos(mob));
            if (NavUtil.isAt(mob, pathPos, 0.5F, 1) || NavUtil.atElevationChange(mob, path) && NavUtil.isAt(mob, pathPos, mob.getBbWidth() * 0.75F, 1)) {
                path.advance();
                if (!path.isDone()) {
                    mob.getLookControl().setLookAt(path.getNextEntityPos(mob).add(0, mob.getEyeHeight(), 0));
                }
            }
        }
        doStuckDetection(getTempMobPos());
    }

    @Override
    public boolean moveTo(Entity entity, double d) {
        Path path = createPath(entity, 0);
        if (path != null) {
            return moveTo(path, d);
        }
        speedModifier = d;
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (!isDone() && getTargetPos() != null) {
            mob.getLookControl().setLookAt(getTargetPos().getX() + 0.5, getTargetPos().getY() + mob.getEyeHeight(), getTargetPos().getZ() + 0.5);
        }
    }

    private boolean tryShortcut(Path path, Vec3 entityPos, int pathLength, Vec3 base, Vec3 max) {
        for (int i = pathLength - 1; i > path.getNextNodeIndex(); i--) {
            final Vec3 vec = lowerInWater(path.getEntityPosAtNode(mob, i)).subtract(entityPos);
            if (NavUtil.isNoCollisionOnPath(vec, base, max, PathComputationType.LAND, mob, nodeEvaluator)) {
                path.setNextNodeIndex(i);
                return true;
            }
        }
        return false;
    }
}
