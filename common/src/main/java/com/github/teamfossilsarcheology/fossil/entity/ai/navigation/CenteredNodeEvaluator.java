package com.github.teamfossilsarcheology.fossil.entity.ai.navigation;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.*;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * Overwrites the vanilla {@link WalkNodeEvaluator} to make entities move in the middle of the path instead of the edges.
 * Every node is treated as the center of the mob and the blocks are checked around it, instead of the node being the
 * north-west corner of the area like in vanilla. See {@link NavUtil#footprintSize(float)} for the convention
 *
 * @see CenteredPath
 */
public class CenteredNodeEvaluator extends WalkNodeEvaluator {
    protected int footprint = 1;
    protected int footprintMin;
    protected double centerOffset = 0.5;

    @Override
    public void prepare(PathNavigationRegion level, Mob mob) {
        super.prepare(level, mob);
        footprint = NavUtil.footprintSize(mob.getBbWidth());
        footprintMin = NavUtil.footprintMin(footprint);
        centerOffset = NavUtil.footprintCenterOffset(footprint);
        entityWidth = footprint;
        entityDepth = footprint;
        entityHeight = Math.max(1, Mth.ceil(mob.getBbHeight() - 1.0E-4F));
    }

    public double getCenterOffset() {
        return centerOffset;
    }

    /**
     * @implNote Same y level calculation as vanilla, but the x and z coordinates are picked so that the node center is as close as possible to the mob center.
     * If that node is not passable, the closest passable neighbour is used.
     */
    @Override
    public @NotNull Node getStart() {
        //Unchanged original code
        BlockPos blockPos;
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        int i = this.mob.getBlockY();
        BlockState blockState = this.level.getBlockState(mutableBlockPos.set(this.mob.getX(), i, this.mob.getZ()));
        if (this.mob.canStandOnFluid(blockState.getFluidState())) {
            while (this.mob.canStandOnFluid(blockState.getFluidState())) {
                blockState = this.level.getBlockState(mutableBlockPos.set(this.mob.getX(), ++i, this.mob.getZ()));
            }
            --i;
        } else if (this.canFloat() && this.mob.isInWater()) {
            while (blockState.is(Blocks.WATER) || blockState.getFluidState() == Fluids.WATER.getSource(false)) {
                blockState = this.level.getBlockState(mutableBlockPos.set(this.mob.getX(), ++i, this.mob.getZ()));
            }
            --i;
        } else if (this.mob.isOnGround()) {
            i = Mth.floor(this.mob.getY() + 0.5);
        } else {
            blockPos = this.mob.blockPosition();
            while ((this.level.getBlockState(blockPos).isAir() || this.level.getBlockState(blockPos).isPathfindable(this.level, blockPos,
                    PathComputationType.LAND)) && blockPos.getY() > this.mob.level.getMinBuildHeight()) {
                blockPos = blockPos.below();
            }
            i = blockPos.above().getY();
        }
        //Changed code
        int x = NavUtil.toNodeCoord(mob.getX(), footprint);
        int z = NavUtil.toNodeCoord(mob.getZ(), footprint);
        Node start = createStartNode(x, i, z);
        if (canStartAt(start)) {
            return start;
        }
        Node best = null;
        double bestDist = Double.MAX_VALUE;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                Node node = createStartNode(x + dx, i, z + dz);
                if (!canStartAt(node) || hasCollisions(node, i)) {
                    continue;
                }
                double distX = x + dx + centerOffset - mob.getX();
                double distZ = z + dz + centerOffset - mob.getZ();
                double dist = distX * distX + distZ * distZ;
                if (dist < bestDist) {
                    bestDist = dist;
                    best = node;
                }
            }
        }
        return best != null ? best : start;
    }

    /**
     * Same as vanilla {@link WalkNodeEvaluator#canStartAt} but for our centered nodes
     */
    private boolean canStartAt(Node node) {
        return node.type != BlockPathTypes.OPEN && node.costMalus >= 0;
    }

    private Node createStartNode(int x, int y, int z) {
        Node node = getNode(x, y, z);
        node.type = getCachedBlockType(mob, x, y, z);
        node.costMalus = mob.getPathfindingMalus(node.type);
        return node;
    }

    @Override
    public @NotNull Target getGoal(double x, double y, double z) {
        int nodeX = Mth.floor(x);
        int nodeZ = Mth.floor(z);
        if (centerOffset == 0) {
            if (mob.getX() > nodeX + 0.5) nodeX++;
            if (mob.getZ() > nodeZ + 0.5) nodeZ++;
        }
        return new Target(super.getNode(nodeX, Mth.floor(y), nodeZ));
    }

    @Nullable
    @Override
    protected Node findAcceptedNode(int x, int y, int z, int n, double d, Direction direction, BlockPathTypes currentType) {
        if (!doesBlockHavePartialCollision(currentType)) {
            return super.findAcceptedNode(x, y, z, n, d, direction, currentType);
        }
        //vanilla would do a collision check here that assumes that the node is the corner of the mob. We do our own instead
        Node node = super.findAcceptedNode(x, y, z, n, d, direction, BlockPathTypes.BLOCKED);
        if (node != null && node.costMalus >= 0 && hasCollisions(node, node.y)) {
            return null;
        }
        return node;
    }

    /**
     * Same types as vanilla {@code WalkNodeEvaluator#doesBlockHavePartialCollision}
     */
    private static boolean doesBlockHavePartialCollision(BlockPathTypes type) {
        return type == BlockPathTypes.FENCE || type == BlockPathTypes.DOOR_WOOD_CLOSED || type == BlockPathTypes.DOOR_IRON_CLOSED;
    }

    protected boolean hasCollisions(Node node, int y) {
        double halfWidth = mob.getBbWidth() / 2;
        double centerX = node.x + centerOffset;
        double centerZ = node.z + centerOffset;
        double floor = getFloorLevel(new BlockPos(node.x, y, node.z));
        AABB aabb = new AABB(centerX - halfWidth, floor + 0.001, centerZ - halfWidth, centerX + halfWidth, floor + mob.getBbHeight() - 0.002, centerZ + halfWidth);
        return !level.noCollision(mob, aabb);
    }

    /**
     * @implNote This implementation checks neighbours around the target instead of shifted to a positive x and z
     */
    @Override
    public @NotNull BlockPathTypes getBlockPathTypes(BlockGetter level, int x, int y, int z, int xSize, int ySize, int zSize, boolean canOpenDoors,
                                                     boolean canEnterDoors, EnumSet<BlockPathTypes> nodeTypeEnum, BlockPathTypes nodeType, BlockPos pos) {
        int minX = x + NavUtil.footprintMin(xSize);
        int minZ = z + NavUtil.footprintMin(zSize);
        for (int i = 0; i < xSize; i++) {
            for (int j = 0; j < ySize; j++) {
                for (int k = 0; k < zSize; k++) {
                    int blockX = minX + i;
                    int blockY = y + j;
                    int blockZ = minZ + k;
                    BlockPathTypes blockPathType = getBlockPathType(level, blockX, blockY, blockZ);
                    blockPathType = evaluateBlockPathType(level, canOpenDoors, canEnterDoors, pos, blockPathType);
                    if (blockX == x && blockY == y && blockZ == z) {
                        nodeType = blockPathType;
                    }
                    nodeTypeEnum.add(blockPathType);
                }
            }
        }
        return nodeType;
    }
}
