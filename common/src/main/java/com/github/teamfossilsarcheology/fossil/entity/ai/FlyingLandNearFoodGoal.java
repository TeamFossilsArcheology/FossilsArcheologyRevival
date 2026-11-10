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
 * This goal just tries to land the mob near a feeder. Afterward {@link FlyingEatFromFeederGoal} will do the rest
 */
public class FlyingLandNearFoodGoal extends MoveToFoodGoal {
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
    }

    @Override
    protected boolean findNearestBlock() {
        BlockPos mobPos = dino.blockPosition();
        //chunkRadius of 2 is 25 chunks. Should not be too slow
        Optional<BlockPos> target = ChunkPos.rangeClosed(new ChunkPos(mobPos), chunkRadius)
                .flatMap(chunkPos -> dino.level.getChunk(chunkPos.x, chunkPos.z).getBlockEntities().entrySet().stream())
                .filter(entry -> isValidTarget(entry.getKey(), entry.getValue()))
                .map(Map.Entry::getKey)
                .min(Comparator.comparingInt(pos -> pos.distManhattan(mobPos)));
        if (target.isPresent()) {
            landingPos = findFreeLandingPos(target.get());
            return true;
        }
        return false;
    }

    private Vec3 findFreeLandingPos(BlockPos target) {
        //TODO: find free landing pos
        return Vec3.atCenterOf(target).add(0, 1, 0);
    }

    @Override
    protected boolean isValidTarget(LevelReader level, BlockPos pos) {
        return isValidTarget(pos, level.getBlockEntity(pos));
    }

    protected boolean isValidTarget(BlockPos pos, BlockEntity blockEntity) {
        if (avoidCache.contains(pos.asLong())) {
            return false;
        }
        return blockEntity instanceof FeederBlockEntity feeder && !feeder.isEmpty(entity.data().diet()) && Util.canSeeFood(dino, pos);
    }
}
