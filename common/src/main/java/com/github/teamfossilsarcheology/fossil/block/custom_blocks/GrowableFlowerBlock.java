package com.github.teamfossilsarcheology.fossil.block.custom_blocks;

import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Random;

public class GrowableFlowerBlock extends ShortFlowerBlock {

    private final RegistrySupplier<TallFlowerBlock> tallFlower;

    public GrowableFlowerBlock(RegistrySupplier<TallFlowerBlock> tallFlower, VoxelShape shape) {
        super(shape);
        this.tallFlower = tallFlower;
    }

    @Override
    public boolean isValidBonemealTarget(BlockGetter level, BlockPos pos, BlockState state, boolean isClient) {
        return level.getBlockState(pos.above()).isAir();
    }

    @Override
    public void performBonemeal(ServerLevel level, Random random, BlockPos pos, BlockState state) {
        if (!level.isEmptyBlock(pos.above())) {
            return;
        }
        level.setBlock(pos, tallFlower.get().defaultBlockState().setValue(TallFlowerBlock.HALF, DoubleBlockHalf.LOWER), 2);
        level.setBlock(pos.above(), tallFlower.get().defaultBlockState().setValue(TallFlowerBlock.HALF, DoubleBlockHalf.UPPER), 2);
    }
}
