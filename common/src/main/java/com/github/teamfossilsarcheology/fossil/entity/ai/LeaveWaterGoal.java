package com.github.teamfossilsarcheology.fossil.entity.ai;

import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.SwimmingAnimal;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.Vec3;

import java.util.Random;

import static com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricSwimming.MAX_TIME_IN_WATER;
import static com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricSwimming.MAX_TIME_ON_LAND;

/**
 * A Goal that will move an amphibious entity out of the water if it has been in there for too long
 */
public class LeaveWaterGoal<T extends Prehistoric & SwimmingAnimal> extends MoveToBlockGoal {
    private final T dino;
    private BlockPos shelterPos;

    public LeaveWaterGoal(T dino, double speedModifier) {
        super(dino, speedModifier, 0);
        this.dino = dino;
    }

    @Override
    public boolean canUse() {
        if (!dino.isInWater() || !dino.isAmphibious()) {
            return false;
        }
        if (dino.timeInWater() <= MAX_TIME_IN_WATER || dino.timeOnLand() >= MAX_TIME_ON_LAND) {
            return false;
        }
        return super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        return dino.isInWater() && !dino.getNavigation().isDone();
    }

    @Override
    public void start() {
        dino.getNavigation().moveTo(shelterPos.getX(), shelterPos.getY(), shelterPos.getZ(), speedModifier);
    }

    @Override
    protected boolean findNearestBlock() {
        Random random = dino.getRandom();
        Level level = dino.level;
        BlockPos original = dino.blockPosition();
        BlockPos.MutableBlockPos mutable = original.mutable();

        for (int i = 0; i < 10; i++) {
            mutable.set(original).move(random.nextInt(20) - 10, 1 + random.nextInt(6), random.nextInt(20) - 10);
            if (level.getBlockState(mutable).isFaceSturdy(level, mutable, Direction.UP) && level.getBlockState(mutable.move(0, 1, 0)).isAir()) {
                //shelterPos = the air block due to the move
                shelterPos = mutable.immutable();
                return true;
            }
        }
        Vec3 land = LandRandomPos.getPos(dino, 10, 7);
        if (land != null) {
            shelterPos = new BlockPos(land);
            return true;
        }
        return false;
    }

    @Override
    protected boolean isValidTarget(LevelReader level, BlockPos pos) {
        return false;
    }
}
