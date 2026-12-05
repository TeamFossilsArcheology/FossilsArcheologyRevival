package com.github.teamfossilsarcheology.fossil.entity.ai;

import com.github.teamfossilsarcheology.fossil.config.FossilConfig;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import com.github.teamfossilsarcheology.fossil.util.Gender;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import net.minecraft.world.entity.ai.goal.Goal;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;

/**
 * Lets adult males move to the nearest female they can mate with. Females that the male could not reach in time are cached and ignored until the
 * cache gets cleared
 */
public class DinoMatingGoal extends Goal {
    private static final int GIVE_UP_TICKS = 1200;
    private static final int STUCK_PATIENCE = 150;
    private static final int CLEAR_TICKS = 2400;
    private final double speedModifier;
    private final Prehistoric male;
    private final StuckTracker stuckTracker;
    private final IntSet avoidCache = new IntOpenHashSet();
    private int nextSearchTick;
    private int clearCacheTick;
    private Prehistoric female;
    private int tryTicks;
    private int timeToRecalcPath;

    public DinoMatingGoal(Prehistoric dinosaur, double speed) {
        this.male = dinosaur;
        this.speedModifier = speed;
        this.stuckTracker = new StuckTracker(dinosaur);
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!avoidCache.isEmpty() && male.tickCount >= clearCacheTick) {
            avoidCache.clear();
        }
        if (!FossilConfig.isEnabled(FossilConfig.BREEDING_DINOS)) {
            return false;
        }
        if (male.getGender() != Gender.MALE || !male.isAdult() || male.getMatingCooldown() > 0 || male.moodSystem.getMood() <= 50) {
            return false;
        }
        if (male.tickCount < nextSearchTick) {
            return false;
        }
        nextSearchTick = male.tickCount + 40 + male.getRandom().nextInt(40);
        List<? extends Prehistoric> sameTypes = male.getNearbySpeciesMembers(64);
        if (sameTypes.size() + 1 >= male.data().maxPopulation()) {
            male.setMatingCooldown(male.getRandom().nextInt(5000) + 5000);
            return false;
        }
        double shortestDistance = Double.MAX_VALUE;
        for (Prehistoric sameType : sameTypes) {
            if (avoidCache.contains(sameType.getId()) || !male.canMate(sameType) || male.distanceToSqr(sameType) > shortestDistance) {
                continue;
            }
            female = sameType;
            shortestDistance = male.distanceToSqr(female);
        }
        return female != null;
    }

    @Override
    public boolean canContinueToUse() {
        return !hasGivenUp() && female.isAlive() && male.canMate(female);
    }

    @Override
    public void start() {
        tryTicks = 0;
        timeToRecalcPath = 0;
        stuckTracker.reset();
    }

    @Override
    public void stop() {
        if (hasGivenUp()) {
            if (avoidCache.isEmpty()) {
                clearCacheTick = male.tickCount + CLEAR_TICKS;
            }
            avoidCache.add(female.getId());
        }
        male.getNavigation().stop();
        female = null;
    }

    private boolean hasGivenUp() {
        return tryTicks >= GIVE_UP_TICKS || stuckTracker.isStuck(STUCK_PATIENCE);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        tryTicks++;
        if (tryTicks % 40 == 1) {
            male.level().broadcastEntityEvent(male, Prehistoric.MATING_PARTICLES);
        }
        male.getLookControl().setLookAt(female, 10, male.getMaxHeadXRot());
        if (--timeToRecalcPath <= 0) {
            timeToRecalcPath = adjustedTickDelay(10);
            male.getNavigation().moveTo(female, speedModifier);
        }
        if (male.closerThan(female, male.getBbWidth() * 1.5)) {
            female.procreate(male);
            male.procreate(female);
            male.setMatingCooldown(male.getRandom().nextInt(6000) + 6000);
            female.setMatingCooldown(male.getRandom().nextInt(12000) + 24000);
            return;
        }
        stuckTracker.tick(false);
    }

    @Nullable
    public Prehistoric getPartner() {
        return female;
    }
}
