package com.github.teamfossilsarcheology.fossil.entity.ai;

import com.github.teamfossilsarcheology.fossil.block.entity.FeederBlockEntity;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricFlying;
import com.github.teamfossilsarcheology.fossil.entity.util.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.Map;
import java.util.Optional;

/**
 * This goal just tries to land the mob near a feeder. Afterward {@link FlyingEatFromFeederGoal} will do the rest.
 * <p>
 * It keeps running until the mob has landed (or gave up) so that lower priority goals like {@link FlyingWanderGoal} can't override the landing target in the meantime.
 */
public class FlyingLandNearFoodGoal extends MoveToFoodGoal {
    private static final int LANDING_GIVE_UP_TICKS = 600;
    protected final PrehistoricFlying dino;
    private final int chunkRadius;
    private Vec3 landingPos;

    public FlyingLandNearFoodGoal(PrehistoricFlying dino) {
        super(dino, 0.75f, 32);
        this.dino = dino;
        this.chunkRadius = 2;
    }

    @Override
    public boolean canUse() {
        if (!dino.isFlying()) {
            return false;
        }
        return super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        if (!dino.isFlying()) {
            return false;
        }
        return super.canContinueToUse();
    }

    @Override
    protected boolean createPath() {
        return landingPos != null;
    }

    @Override
    protected void moveMobToBlock() {
        dino.moveTo(landingPos, true, true);
    }

    @Override
    public void tick() {
        tryTicks++;
        if (tryTicks > LANDING_GIVE_UP_TICKS) {
            avoidCache.add(getMoveToTarget().asLong());
        } else if (!dino.getMoveControl().hasWanted() && dino.getRandom().nextInt(20) == 0) {
            moveMobToBlock();
        }
    }

    @Override
    protected boolean findNearestBlock() {
        BlockPos mobPos = dino.blockPosition();
        //chunkRadius of 2 is 25 chunks. Should not be too slow
        Optional<BlockPos> target = ChunkPos.rangeClosed(new ChunkPos(mobPos), chunkRadius)
                .flatMap(chunkPos -> dino.level().getChunk(chunkPos.x, chunkPos.z).getBlockEntities().entrySet().stream())
                .filter(entry -> isValidTarget(entry.getKey(), entry.getValue()) && Util.canSeeFood(dino, entry.getKey()))
                .map(Map.Entry::getKey)
                .min(Comparator.comparingInt(pos -> pos.distManhattan(mobPos)));
        if (target.isPresent()) {
            setTargetPos(target.get());
            landingPos = findFreeLandingPos(target.get());
            return true;
        }
        return false;
    }

    private Vec3 findFreeLandingPos(BlockPos target) {
        //TODO: find free landing pos
        return Vec3.atBottomCenterOf(target.above());
    }

    @Override
    protected boolean isValidTarget(LevelReader level, BlockPos pos) {
        return isValidTarget(pos, level.getBlockEntity(pos));
    }

    protected boolean isValidTarget(BlockPos pos, BlockEntity blockEntity) {
        if (avoidCache.contains(pos.asLong())) {
            return false;
        }
        return blockEntity instanceof FeederBlockEntity feeder && !feeder.isEmpty(entity.data().diet());
    }
}
