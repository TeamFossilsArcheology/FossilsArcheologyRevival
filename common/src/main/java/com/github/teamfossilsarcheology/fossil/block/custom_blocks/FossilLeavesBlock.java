package com.github.teamfossilsarcheology.fossil.block.custom_blocks;

import dev.architectury.injectables.annotations.ExpectPlatform;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

/**
 * These blocks connect to other FossilLeavesBlock blocks diagonally (all 26 neighbours). This allows our custom tree shapes to have diagonal leaves without them decaying.
 * Logs (and non-fossil leaves) still only count if they share a face
 */
public class FossilLeavesBlock extends LeavesBlock {
    public FossilLeavesBlock(Properties properties) {
        super(properties);
    }

    @ExpectPlatform
    public static FossilLeavesBlock get(BlockBehaviour.Properties properties) {
        throw new AssertionError();
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.setBlock(pos, updateDistance(state, level, pos), 3);
    }

    @Override
    public @NotNull BlockState getStateForPlacement(BlockPlaceContext context) {
        return updateDistance(this.defaultBlockState().setValue(PERSISTENT, Boolean.TRUE), context.getLevel(), context.getClickedPos());
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!newState.is(this) || !Objects.equals(newState.getValue(DISTANCE), state.getValue(DISTANCE))) {
            scheduleDiagonalLeaves(level, pos);
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    private static void scheduleDiagonalLeaves(LevelAccessor level, BlockPos pos) {
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -1; z <= 1; z++) {
                    if (Math.abs(x) + Math.abs(y) + Math.abs(z) < 2) {
                        //Skip self and face neighbours
                        continue;
                    }
                    mutableBlockPos.setWithOffset(pos, x, y, z);
                    BlockState neighbor = level.getBlockState(mutableBlockPos);
                    if (neighbor.getBlock() instanceof FossilLeavesBlock) {
                        level.scheduleTick(mutableBlockPos, neighbor.getBlock(), 1);
                    }
                }
            }
        }
    }

    public static BlockState updateDistance(BlockState state, LevelAccessor level, BlockPos pos) {
        int i = 7;
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -1; z <= 1; z++) {
                    if (x == 0 && y == 0 && z == 0) {
                        continue;
                    }
                    boolean diagonal = Math.abs(x) + Math.abs(y) + Math.abs(z) > 1;
                    mutableBlockPos.setWithOffset(pos, x, y, z);
                    i = Math.min(i, getDistanceAt(level.getBlockState(mutableBlockPos), diagonal) + 1);
                    if (i == 1) {
                        return state.setValue(DISTANCE, 1);
                    }
                }
            }
        }
        return state.setValue(DISTANCE, i);
    }

    private static int getDistanceAt(BlockState neighbor, boolean diagonal) {
        if (diagonal) {
            if (neighbor.getBlock() instanceof FossilLeavesBlock) {
                return neighbor.getValue(DISTANCE);
            }
            return 7;
        }
        if (neighbor.is(BlockTags.LOGS)) {
            return 0;
        }
        if (neighbor.getBlock() instanceof LeavesBlock) {
            return neighbor.getValue(DISTANCE);
        }
        return 7;
    }
}
