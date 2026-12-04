package com.github.teamfossilsarcheology.fossil.entity.ai;

import com.github.teamfossilsarcheology.fossil.config.FossilConfig;
import com.github.teamfossilsarcheology.fossil.entity.animation.AnimationCategory;
import com.github.teamfossilsarcheology.fossil.entity.animation.AnimationInfo;
import com.github.teamfossilsarcheology.fossil.entity.animation.AnimationLogic;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import com.github.teamfossilsarcheology.fossil.entity.util.Util;
import com.github.teamfossilsarcheology.fossil.food.FoodMappings;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.gameevent.GameEvent;

/**
 * A Goal that will move the entity to the closest block if the entity is hungry, it can eat the plant and the entity can see it. Afterwards it will
 * destroy the block and feed the entity.
 */
public class EatBlockGoal extends MoveToFoodGoal {
    private boolean done;

    public EatBlockGoal(Prehistoric entity) {
        super(entity, 1, 32);
    }

    @Override
    public void start() {
        super.start();
        done = false;
    }

    @Override
    public boolean canUse() {
        if (!FossilConfig.isEnabled(FossilConfig.DINOS_EAT_BLOCKS)) {
            return false;
        }
        return super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        if (animEndTick != 0) {
            return entity.level.getGameTime() < animEndTick;
        }
        return super.canContinueToUse();
    }

    @Override
    public void tick() {
        super.tick();
        if (isReachedTarget() && !done) {
            int foodAmount = FoodMappings.getFoodAmount(entity.level.getBlockState(getMoveToTarget()).getBlock(), entity.data().diet());
            entity.feed(foodAmount);
            entity.heal(foodAmount / 10f);
            entity.level.destroyBlock(getMoveToTarget(), false);
            entity.gameEvent(GameEvent.EAT, entity.eyeBlockPosition());
            AnimationInfo animationInfo = entity.nextEatingAnimation();
            entity.getAnimationLogic().triggerAnimation(AnimationLogic.EAT_CTRL, animationInfo, AnimationCategory.EAT);
            animEndTick = (long) (entity.level.getGameTime() + animationInfo.animation.animationLength);
            done = true;
        }
    }

    @Override
    protected boolean isValidTarget(LevelReader level, BlockPos pos) {
        if (!super.isValidTarget(level, pos)) {
            return false;
        }
        return FoodMappings.getFoodAmount(level.getBlockState(pos).getBlock(), entity.data().diet()) > 0;
    }

    @Override
    protected boolean canSeeTarget(BlockPos pos) {
        return Util.canSeeFood(entity, pos);
    }
}
