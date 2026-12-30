package com.github.teamfossilsarcheology.fossil.entity.prehistoric.base;

import com.github.teamfossilsarcheology.fossil.entity.ai.FlockBuildGoal;
import com.github.teamfossilsarcheology.fossil.entity.ai.FlockWanderGoal;
import com.github.teamfossilsarcheology.fossil.entity.ai.navigation.NavUtil;
import com.github.teamfossilsarcheology.fossil.entity.util.Util;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Stream;

public abstract class PrehistoricFlocking extends Prehistoric {
    protected int groupSize = 1;
    private final Set<PrehistoricFlocking> followers = new HashSet<>();
    protected PrehistoricFlocking groupLeader;
    protected long flockAttackedTick;
    protected LivingEntity flockAttackedTarget;

    protected PrehistoricFlocking(EntityType<? extends Prehistoric> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(0, new FlockBuildGoal(this));
        goalSelector.addGoal(Util.WANDER + 1, new FlockWanderGoal(this, 1));
    }

    public void setFlockAttacked(LivingEntity target) {
        flockAttackedTick = level.getGameTime();
        flockAttackedTarget = target;
    }

    public LivingEntity getFlockAttackedTarget() {
        return flockAttackedTarget;
    }

    public void leaveGroup() {
        if (groupLeader != null) {
            groupLeader.decreaseGroupSize(this);
            groupLeader = null;
        }
    }

    public boolean hasGroupLeader() {
        return groupLeader != null;
    }

    private void increaseGroupSize(PrehistoricFlocking follower) {
        followers.add(follower);
        groupSize = 1 + followers.size();
    }

    private void decreaseGroupSize(PrehistoricFlocking follower) {
        followers.remove(follower);
        groupSize = 1 + followers.size();
    }

    private void removeInvalidFollowers() {
        if (followers.removeIf(follower -> !follower.isAlive() || follower.groupLeader != this)) {
            groupSize = 1 + followers.size();
        }
    }

    public boolean canGroupGrow() {
        return isGroupLeader() && groupSize < getMaxGroupSize();
    }

    public boolean isGroupLeader() {
        return groupSize > 1;
    }

    public boolean inRangeOfGroupLeader() {
        return distanceToSqr(groupLeader) <= 151;
    }

    public boolean isPartOfSameFlock(PrehistoricFlocking other) {
        if (other.groupLeader == this) {
            return true;
        }
        return groupLeader != null && (groupLeader == other || other.groupLeader == groupLeader);
    }

    public void pathToGroupLeader(double speed) {
        if (hasGroupLeader()) {
            Vec3 vec;
            if (distanceTo(groupLeader) < 7) {
                if (!getNavigation().isDone()) {
                    return;
                }
                vec = LandRandomPos.getPos(this, 5, 7, pos -> NavUtil.canFitAt(this, pos) ? getWalkTargetValue(pos) : Double.NEGATIVE_INFINITY);
            } else {
                vec = LandRandomPos.getPos(groupLeader, 5, 7, pos -> NavUtil.canFitAt(this, pos) ? getWalkTargetValue(pos) : Double.NEGATIVE_INFINITY);
            }
            if (vec != null) {
                getNavigation().moveTo(vec.x, vec.y, vec.z, speed);
            }
        }
    }

    public PrehistoricFlocking startFollowing(PrehistoricFlocking groupLeader) {
        leaveGroup();
        this.groupLeader = groupLeader;
        groupLeader.increaseGroupSize(this);
        return groupLeader;
    }

    /**
     * Adds followers from a stream until the group size limit has been reached.
     */
    public void addFollowers(Stream<? extends PrehistoricFlocking> followers) {
        followers.filter(dino -> dino != this).limit(getMaxGroupSize() - groupSize).forEach(dino -> dino.startFollowing(this));
    }

    @Override
    public void aiStep() {
        if (hasGroupLeader() && !groupLeader.isAlive()) {
            leaveGroup();
        }
        if (!followers.isEmpty() && tickCount % 20 == 0) {
            removeInvalidFollowers();
        }
        super.aiStep();
        if (hasGroupLeader() && level.random.nextInt(200) == 1 && level.getEntitiesOfClass(getClass(), getBoundingBox().inflate(getFlockDistance()), flocking -> flocking == groupLeader).isEmpty()) {
            leaveGroup();
        }
        if (flockAttackedTarget != null && flockAttackedTick < level.getGameTime() - 100) {
            flockAttackedTarget = null;
        }
    }

    protected abstract int getMaxGroupSize();

    public int getFlockDistance() {
        return 32;
    }
}
