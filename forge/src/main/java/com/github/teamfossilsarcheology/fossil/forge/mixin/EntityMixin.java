package com.github.teamfossilsarcheology.fossil.forge.mixin;

import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricSwimming;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Entity.class)
public abstract class EntityMixin {

    /**
     * If this block is a short block in water (for example mud or farmland) it will instead be considered water. This way tiny aquatic mobs can't suffocate for being on land
     */
    @WrapOperation(method = {"updateFluidHeightAndDoFluidPushing()V", "updateFluidOnEyes"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getFluidState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/material/FluidState;"))
    private FluidState treatShortBlocksAsWater(Level level, BlockPos blockPos, Operation<FluidState> original) {
        FluidState actual = original.call(level, blockPos);
        if (!((Entity) (Object) this instanceof PrehistoricSwimming dino) || dino.canBreatheOnLand()) {
            return actual;
        }
        //Only if water is above this block can we consider this water
        if (!actual.isEmpty() || !level.getFluidState(blockPos.above()).is(FluidTags.WATER)) {
            return actual;
        }
        BlockState state = level.getBlockState(blockPos);
        //Air or blocks that can be waterlogged but aren't should suffocate
        if (state.isAir() && state.getBlock() instanceof SimpleWaterloggedBlock) {
            return actual;
        }
        VoxelShape shape = state.getCollisionShape(level, blockPos);
        if (shape.isEmpty() || shape.max(Direction.Axis.Y) >= 1) {
            return actual;
        }
        //Blocks like mud are considered water
        return Fluids.WATER.getSource(false);
    }
}
