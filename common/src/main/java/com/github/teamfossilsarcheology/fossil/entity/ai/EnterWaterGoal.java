package com.github.teamfossilsarcheology.fossil.entity.ai;

import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.SwimmingAnimal;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;

import static com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricSwimming.MAX_TIME_ON_LAND;

/**
 * Will move an amphibious mob to a random spot in water if it has spent too much time on land
 */
public class EnterWaterGoal<T extends Prehistoric & SwimmingAnimal> extends MoveToBlockGoal {
    protected final T dino;
    private final int searchRange;

    public EnterWaterGoal(T dino, float speedModifier) {
        this(dino, 20, speedModifier);
    }

    public EnterWaterGoal(T dino, int searchRange, float speedModifier) {
        super(dino, speedModifier, 0);
        this.dino = dino;
        this.searchRange = searchRange;
    }

    @Override
    public boolean canUse() {
        if (dino.isInWater() || !dino.isAmphibious()) {
            return false;
        }
        if (dino.timeInWater() != 0 || dino.timeOnLand() <= MAX_TIME_ON_LAND) {
            return false;
        }
        return super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        return !dino.getNavigation().isDone();
    }

    @Override
    protected boolean findNearestBlock() {
        RandomSource random = dino.getRandom();
        Level level = dino.level();
        BlockPos original = dino.blockPosition();
        BlockPos.MutableBlockPos mutable = original.mutable();

        for (int i = 0; i < 10; i++) {
            mutable.set(original).move(random.nextInt(searchRange) - searchRange / 2, random.nextInt(6) - 3, random.nextInt(searchRange) - searchRange / 2);
            if (level.getFluidState(mutable).is(FluidTags.WATER)) {
                blockPos = mutable.below().immutable();
                return true;
            }
        }
        return false;
    }

    @Override
    protected boolean isValidTarget(LevelReader level, BlockPos pos) {
        return false;
    }
}
